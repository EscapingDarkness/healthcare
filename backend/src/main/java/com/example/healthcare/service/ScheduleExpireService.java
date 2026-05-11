package com.example.healthcare.service;

import com.example.healthcare.entity.DoctorSchedule;
import java.time.LocalDateTime;

public interface ScheduleExpireService {

    boolean isExpired(DoctorSchedule schedule);

    LocalDateTime resolveStartTime(DoctorSchedule schedule);

    String resolveDisplayStatus(DoctorSchedule schedule);

    int expireAvailableSchedules();
}
