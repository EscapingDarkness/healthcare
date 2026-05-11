package com.example.healthcare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.healthcare.common.ScheduleStatus;
import com.example.healthcare.entity.DoctorSchedule;
import com.example.healthcare.repository.mapper.DoctorScheduleMapper;
import com.example.healthcare.service.ScheduleExpireService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ScheduleExpireServiceImpl implements ScheduleExpireService {

    private final DoctorScheduleMapper doctorScheduleMapper;

    @Override
    public boolean isExpired(DoctorSchedule schedule) {
        return schedule != null && !LocalDateTime.now().isBefore(resolveStartTime(schedule));
    }

    @Override
    public LocalDateTime resolveStartTime(DoctorSchedule schedule) {
        LocalTime startTime = "PM".equals(schedule.getPeriod())
                ? LocalTime.of(14, 0)
                : LocalTime.of(8, 0);
        return LocalDateTime.of(schedule.getWorkDate(), startTime);
    }

    @Override
    public String resolveDisplayStatus(DoctorSchedule schedule) {
        if (ScheduleStatus.AVAILABLE.equals(schedule.getStatus()) && isExpired(schedule)) {
            return ScheduleStatus.EXPIRED;
        }
        return schedule.getStatus();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int expireAvailableSchedules() {
        List<DoctorSchedule> schedules = doctorScheduleMapper.selectList(new LambdaQueryWrapper<DoctorSchedule>()
                .eq(DoctorSchedule::getStatus, ScheduleStatus.AVAILABLE)
                .le(DoctorSchedule::getWorkDate, LocalDate.now()));
        int updated = 0;
        for (DoctorSchedule schedule : schedules) {
            if (isExpired(schedule)) {
                schedule.setStatus(ScheduleStatus.EXPIRED);
                updated += doctorScheduleMapper.updateById(schedule);
            }
        }
        return updated;
    }
}
