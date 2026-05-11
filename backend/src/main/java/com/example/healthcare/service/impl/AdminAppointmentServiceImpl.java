package com.example.healthcare.service.impl;

import com.example.healthcare.common.AppointmentStatus;
import com.example.healthcare.common.BusinessException;
import com.example.healthcare.common.MaskUtils;
import com.example.healthcare.common.OperationAction;
import com.example.healthcare.common.UserRole;
import com.example.healthcare.entity.Appointment;
import com.example.healthcare.repository.mapper.AppointmentMapper;
import com.example.healthcare.service.AdminAppointmentService;
import com.example.healthcare.service.OperationLogService;
import com.example.healthcare.service.vo.AdminAppointmentVO;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminAppointmentServiceImpl implements AdminAppointmentService {

    private final AppointmentMapper appointmentMapper;
    private final OperationLogService operationLogService;

    @Override
    public List<AdminAppointmentVO> list() {
        return appointmentMapper.selectAdminAppointments()
                .stream()
                .peek(appointment -> appointment.setPatientPhone(MaskUtils.maskPhone(appointment.getPatientPhone())))
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendNotification(Long adminUserId, Long appointmentId) {
        Appointment appointment = appointmentMapper.selectById(appointmentId);
        if (appointment == null) {
            throw new BusinessException("预约记录不存在");
        }
        appointment.setNotificationSent(true);
        appointment.setNotificationSentAt(LocalDateTime.now());
        appointmentMapper.updateById(appointment);
        operationLogService.record(
                adminUserId,
                UserRole.ADMIN,
                "APPOINTMENT",
                OperationAction.SEND_NOTIFICATION,
                appointment.getId(),
                "发送预约通知：" + appointment.getAppointmentNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkIn(Long adminUserId, Long appointmentId) {
        Appointment appointment = getAppointment(appointmentId);
        if (!AppointmentStatus.BOOKED.equals(appointment.getStatus())) {
            throw new BusinessException("只有待就诊状态可以签到");
        }
        validateCheckInTime(appointment);

        appointment.setStatus(AppointmentStatus.CHECKED_IN);
        appointmentMapper.updateById(appointment);
        operationLogService.record(
                adminUserId,
                UserRole.ADMIN,
                "APPOINTMENT",
                OperationAction.CHECK_IN_APPOINTMENT,
                appointment.getId(),
                "预约签到：" + appointment.getAppointmentNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void complete(Long adminUserId, Long appointmentId) {
        Appointment appointment = getAppointment(appointmentId);
        if (!AppointmentStatus.CHECKED_IN.equals(appointment.getStatus())) {
            throw new BusinessException("只有已签到状态可以完成就诊");
        }

        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointmentMapper.updateById(appointment);
        operationLogService.record(
                adminUserId,
                UserRole.ADMIN,
                "APPOINTMENT",
                OperationAction.COMPLETE_APPOINTMENT,
                appointment.getId(),
                "完成就诊：" + appointment.getAppointmentNo());
    }

    private Appointment getAppointment(Long appointmentId) {
        Appointment appointment = appointmentMapper.selectById(appointmentId);
        if (appointment == null) {
            throw new BusinessException("预约记录不存在");
        }
        return appointment;
    }

    private void validateCheckInTime(Appointment appointment) {
        LocalDate today = LocalDate.now();
        if (appointment.getVisitDate().isAfter(today)) {
            throw new BusinessException("未到就诊日期，不能签到");
        }
        if (appointment.getVisitDate().isBefore(today)
                || !LocalDateTime.now().isBefore(resolveVisitEndTime(appointment))) {
            throw new BusinessException("就诊时段已结束，不能签到");
        }
    }

    private LocalDateTime resolveVisitEndTime(Appointment appointment) {
        LocalTime endTime = "PM".equals(appointment.getPeriod())
                ? LocalTime.of(18, 0)
                : LocalTime.of(12, 0);
        return LocalDateTime.of(appointment.getVisitDate(), endTime);
    }
}
