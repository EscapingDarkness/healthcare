package com.example.healthcare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.healthcare.common.AppointmentRuleKey;
import com.example.healthcare.common.AppointmentStatus;
import com.example.healthcare.common.BusinessException;
import com.example.healthcare.common.MaskUtils;
import com.example.healthcare.common.OperationAction;
import com.example.healthcare.common.ScheduleStatus;
import com.example.healthcare.common.UserRole;
import com.example.healthcare.controller.dto.CreateAppointmentRequest;
import com.example.healthcare.entity.Appointment;
import com.example.healthcare.entity.Doctor;
import com.example.healthcare.entity.DoctorSchedule;
import com.example.healthcare.entity.PatientProfile;
import com.example.healthcare.repository.mapper.AppointmentMapper;
import com.example.healthcare.repository.mapper.DoctorMapper;
import com.example.healthcare.repository.mapper.DoctorScheduleMapper;
import com.example.healthcare.repository.mapper.PatientProfileMapper;
import com.example.healthcare.service.AppointmentRuleService;
import com.example.healthcare.service.AppointmentService;
import com.example.healthcare.service.OperationLogService;
import com.example.healthcare.service.ScheduleExpireService;
import com.example.healthcare.service.vo.AppointmentDetailVO;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {

    private static final int DEFAULT_CANCEL_BEFORE_VISIT_MINUTES = 60;
    private static final int DEFAULT_NO_SHOW_LIMIT = 3;
    private static final int DEFAULT_NO_SHOW_RESTRICT_DAYS = 15;

    private final AppointmentMapper appointmentMapper;
    private final DoctorMapper doctorMapper;
    private final DoctorScheduleMapper doctorScheduleMapper;
    private final PatientProfileMapper patientProfileMapper;
    private final AppointmentRuleService appointmentRuleService;
    private final ScheduleExpireService scheduleExpireService;
    private final OperationLogService operationLogService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppointmentDetailVO create(CreateAppointmentRequest request) {
        PatientProfile patient = patientProfileMapper.selectById(request.getPatientId());
        if (patient == null || !patient.getUserId().equals(request.getUserId())) {
            throw new BusinessException("就诊人不存在或不属于当前账号");
        }
        validateNoShowLimit(patient.getId());

        DoctorSchedule schedule = doctorScheduleMapper.selectById(request.getScheduleId());
        if (schedule == null) {
            throw new BusinessException("排班不存在");
        }
        if (schedule.getWorkDate().isBefore(LocalDate.now()) || schedule.getWorkDate().isAfter(LocalDate.now().plusDays(6))) {
            throw new BusinessException("只能预约未来7天内号源");
        }
        if (scheduleExpireService.isExpired(schedule)) {
            schedule.setStatus(ScheduleStatus.EXPIRED);
            doctorScheduleMapper.updateById(schedule);
            throw new BusinessException("该排班已停止预约");
        }
        if (!ScheduleStatus.AVAILABLE.equals(schedule.getStatus())) {
            throw new BusinessException("当前号源不可预约");
        }

        Doctor doctor = doctorMapper.selectById(schedule.getDoctorId());
        if (doctor == null) {
            throw new BusinessException("医生不存在");
        }

        // 条件更新扣减号源，避免并发预约时超卖。
        if (doctorScheduleMapper.reserveQuota(schedule.getId()) == 0) {
            throw new BusinessException("号源已约满");
        }

        Appointment appointment = new Appointment();
        appointment.setAppointmentNo(generateAppointmentNo());
        appointment.setUserId(request.getUserId());
        appointment.setPatientId(request.getPatientId());
        appointment.setDepartmentId(doctor.getDepartmentId());
        appointment.setDoctorId(doctor.getId());
        appointment.setScheduleId(schedule.getId());
        appointment.setVisitDate(schedule.getWorkDate());
        appointment.setPeriod(schedule.getPeriod());
        appointment.setStatus(AppointmentStatus.BOOKED);
        appointment.setCancelDeadline(scheduleExpireService.resolveStartTime(schedule).minusMinutes(getCancelBeforeVisitMinutes()));

        try {
            appointmentMapper.insert(appointment);
        } catch (DuplicateKeyException ex) {
            doctorScheduleMapper.releaseQuota(schedule.getId());
            throw new BusinessException("同一就诊人同一科室同一天只能预约一次");
        }

        operationLogService.record(
                request.getUserId(),
                UserRole.PATIENT,
                "APPOINTMENT",
                OperationAction.CREATE_APPOINTMENT,
                appointment.getId(),
                "创建预约：" + appointment.getAppointmentNo());

        return maskAppointment(appointmentMapper.selectDetailById(appointment.getId()));
    }

    @Override
    public List<AppointmentDetailVO> listByUserId(Long userId) {
        return appointmentMapper.selectDetailsByUserId(userId)
                .stream()
                .map(this::maskAppointment)
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long userId, Long appointmentId) {
        Appointment appointment = appointmentMapper.selectOne(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getId, appointmentId)
                .eq(Appointment::getUserId, userId));
        if (appointment == null) {
            throw new BusinessException("预约记录不存在");
        }
        if (!AppointmentStatus.BOOKED.equals(appointment.getStatus())) {
            throw new BusinessException("只有待就诊状态可以取消");
        }
        if (LocalDateTime.now().isAfter(appointment.getCancelDeadline())) {
            throw new BusinessException("已到就诊前" + getCancelBeforeVisitMinutes() + "分钟内，不可取消预约");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancelledAt(LocalDateTime.now());
        appointmentMapper.updateById(appointment);
        doctorScheduleMapper.releaseQuota(appointment.getScheduleId());

        operationLogService.record(
                userId,
                UserRole.PATIENT,
                "APPOINTMENT",
                OperationAction.CANCEL_APPOINTMENT,
                appointment.getId(),
                "取消预约：" + appointment.getAppointmentNo());
    }

    private void validateNoShowLimit(Long patientId) {
        int noShowLimit = appointmentRuleService.getIntRule(
                AppointmentRuleKey.NO_SHOW_LIMIT,
                DEFAULT_NO_SHOW_LIMIT);
        int noShowCount = appointmentMapper.countNoShowByPatientId(patientId);
        if (noShowCount < noShowLimit) {
            return;
        }

        int restrictDays = appointmentRuleService.getIntRule(
                AppointmentRuleKey.NO_SHOW_RESTRICT_DAYS,
                DEFAULT_NO_SHOW_RESTRICT_DAYS);
        LocalDateTime latestNoShowTime = appointmentMapper.selectLatestNoShowTimeByPatientId(patientId);
        if (latestNoShowTime == null) {
            return;
        }

        LocalDateTime restrictedUntil = latestNoShowTime.plusDays(restrictDays);
        if (LocalDateTime.now().isBefore(restrictedUntil)) {
            throw new BusinessException("该就诊人爽约次数已达" + noShowLimit
                    + "次，限制挂号至" + restrictedUntil.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        }
    }

    private int getCancelBeforeVisitMinutes() {
        return appointmentRuleService.getIntRule(
                AppointmentRuleKey.CANCEL_BEFORE_VISIT_MINUTES,
                DEFAULT_CANCEL_BEFORE_VISIT_MINUTES);
    }

    private String generateAppointmentNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = ThreadLocalRandom.current().nextInt(100000, 1000000);
        return "YY" + timestamp + random;
    }

    private AppointmentDetailVO maskAppointment(AppointmentDetailVO appointment) {
        if (appointment == null) {
            return null;
        }
        appointment.setPatientPhone(MaskUtils.maskPhone(appointment.getPatientPhone()));
        appointment.setPatientIdCard(MaskUtils.maskIdCard(appointment.getPatientIdCard()));
        return appointment;
    }
}
