package com.example.healthcare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.healthcare.common.AppointmentStatus;
import com.example.healthcare.common.OperationAction;
import com.example.healthcare.common.UserRole;
import com.example.healthcare.entity.Appointment;
import com.example.healthcare.repository.mapper.AppointmentMapper;
import com.example.healthcare.service.AppointmentNoShowService;
import com.example.healthcare.service.OperationLogService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AppointmentNoShowServiceImpl implements AppointmentNoShowService {

    private final AppointmentMapper appointmentMapper;
    private final OperationLogService operationLogService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int markNoShowAppointments() {
        List<Appointment> appointments = appointmentMapper.selectList(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getStatus, AppointmentStatus.BOOKED)
                .le(Appointment::getVisitDate, LocalDate.now()));

        int updated = 0;
        for (Appointment appointment : appointments) {
            if (shouldMarkNoShow(appointment)) {
                appointment.setStatus(AppointmentStatus.NO_SHOW);
                updated += appointmentMapper.updateById(appointment);
                operationLogService.record(
                        null,
                        UserRole.SYSTEM,
                        "APPOINTMENT",
                        OperationAction.MARK_NO_SHOW,
                        appointment.getId(),
                        "系统标记爽约：" + appointment.getAppointmentNo());
            }
        }
        return updated;
    }

    private boolean shouldMarkNoShow(Appointment appointment) {
        return !LocalDateTime.now().isBefore(resolveVisitEndTime(appointment));
    }

    private LocalDateTime resolveVisitEndTime(Appointment appointment) {
        LocalTime endTime = "PM".equals(appointment.getPeriod())
                ? LocalTime.of(18, 0)
                : LocalTime.of(12, 0);
        return LocalDateTime.of(appointment.getVisitDate(), endTime);
    }
}
