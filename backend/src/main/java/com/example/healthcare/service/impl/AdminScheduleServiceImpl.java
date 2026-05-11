package com.example.healthcare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.healthcare.common.BusinessException;
import com.example.healthcare.common.OperationAction;
import com.example.healthcare.common.ScheduleStatus;
import com.example.healthcare.common.UserRole;
import com.example.healthcare.controller.dto.AdminScheduleRequest;
import com.example.healthcare.controller.dto.AdminScheduleUpdateRequest;
import com.example.healthcare.entity.Doctor;
import com.example.healthcare.entity.DoctorSchedule;
import com.example.healthcare.repository.mapper.DoctorMapper;
import com.example.healthcare.repository.mapper.DoctorScheduleMapper;
import com.example.healthcare.service.AdminScheduleService;
import com.example.healthcare.service.OperationLogService;
import com.example.healthcare.service.ScheduleExpireService;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminScheduleServiceImpl implements AdminScheduleService {

    private final DoctorMapper doctorMapper;
    private final DoctorScheduleMapper doctorScheduleMapper;
    private final OperationLogService operationLogService;
    private final ScheduleExpireService scheduleExpireService;

    @Override
    public List<DoctorSchedule> list(Long doctorId) {
        LambdaQueryWrapper<DoctorSchedule> query = new LambdaQueryWrapper<DoctorSchedule>()
                .ge(DoctorSchedule::getWorkDate, LocalDate.now())
                .orderByAsc(DoctorSchedule::getWorkDate)
                .orderByAsc(DoctorSchedule::getPeriod);
        if (doctorId != null) {
            query.eq(DoctorSchedule::getDoctorId, doctorId);
        }
        return doctorScheduleMapper.selectList(query)
                .stream()
                .peek(schedule -> schedule.setStatus(scheduleExpireService.resolveDisplayStatus(schedule)))
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DoctorSchedule create(AdminScheduleRequest request) {
        validateStatus(request.getStatus());
        validatePeriod(request.getPeriod());
        Doctor doctor = doctorMapper.selectById(request.getDoctorId());
        if (doctor == null) {
            throw new BusinessException("医生不存在");
        }
        if (request.getWorkDate().isBefore(LocalDate.now())) {
            throw new BusinessException("不能设置过去日期的排班");
        }
        validateNotExpired(request.getWorkDate(), request.getPeriod());

        DoctorSchedule schedule = new DoctorSchedule();
        schedule.setDoctorId(request.getDoctorId());
        schedule.setWorkDate(request.getWorkDate());
        schedule.setPeriod(request.getPeriod());
        schedule.setTotalQuota(request.getTotalQuota());
        schedule.setBookedQuota(0);
        schedule.setStatus(normalizeStatus(request.getStatus(), 0, request.getTotalQuota()));
        doctorScheduleMapper.insert(schedule);

        operationLogService.record(
                request.getAdminUserId(),
                UserRole.ADMIN,
                "SCHEDULE",
                OperationAction.CREATE_SCHEDULE,
                schedule.getId(),
                "新增医生排班，医生ID：" + schedule.getDoctorId());

        return schedule;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DoctorSchedule update(Long scheduleId, AdminScheduleUpdateRequest request) {
        validateStatus(request.getStatus());
        DoctorSchedule schedule = doctorScheduleMapper.selectById(scheduleId);
        if (schedule == null) {
            throw new BusinessException("排班不存在");
        }
        if (request.getTotalQuota() < schedule.getBookedQuota()) {
            throw new BusinessException("总号源数不能小于已预约数");
        }
        if (scheduleExpireService.isExpired(schedule) && ScheduleStatus.AVAILABLE.equals(request.getStatus())) {
            throw new BusinessException("已停止预约的排班不能改回可预约");
        }

        String detail = "修改排班，总号源：" + schedule.getTotalQuota() + " -> " + request.getTotalQuota()
                + "，状态：" + schedule.getStatus() + " -> " + request.getStatus();
        schedule.setTotalQuota(request.getTotalQuota());
        schedule.setStatus(normalizeStatus(request.getStatus(), schedule.getBookedQuota(), request.getTotalQuota()));
        doctorScheduleMapper.updateById(schedule);

        operationLogService.record(
                request.getAdminUserId(),
                UserRole.ADMIN,
                "SCHEDULE",
                OperationAction.UPDATE_SCHEDULE,
                schedule.getId(),
                detail);

        return schedule;
    }

    private String normalizeStatus(String status, int bookedQuota, int totalQuota) {
        if (ScheduleStatus.EXPIRED.equals(status)) {
            return ScheduleStatus.EXPIRED;
        }
        if (ScheduleStatus.STOPPED.equals(status)) {
            return ScheduleStatus.STOPPED;
        }
        if (bookedQuota >= totalQuota) {
            return ScheduleStatus.FULL;
        }
        return ScheduleStatus.AVAILABLE;
    }

    private void validateStatus(String status) {
        if (!ScheduleStatus.AVAILABLE.equals(status)
                && !ScheduleStatus.FULL.equals(status)
                && !ScheduleStatus.STOPPED.equals(status)
                && !ScheduleStatus.EXPIRED.equals(status)) {
            throw new BusinessException("排班状态不合法");
        }
    }

    private void validatePeriod(String period) {
        if (!"AM".equals(period) && !"PM".equals(period)) {
            throw new BusinessException("排班时段不合法");
        }
    }

    private void validateNotExpired(LocalDate workDate, String period) {
        DoctorSchedule schedule = new DoctorSchedule();
        schedule.setWorkDate(workDate);
        schedule.setPeriod(period);
        if (scheduleExpireService.isExpired(schedule)) {
            throw new BusinessException("不能新增已停止预约的排班");
        }
    }
}
