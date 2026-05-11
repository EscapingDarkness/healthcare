package com.example.healthcare.service;

import com.example.healthcare.controller.dto.AdminScheduleRequest;
import com.example.healthcare.controller.dto.AdminScheduleUpdateRequest;
import com.example.healthcare.entity.DoctorSchedule;
import java.util.List;

public interface AdminScheduleService {

    List<DoctorSchedule> list(Long doctorId);

    DoctorSchedule create(AdminScheduleRequest request);

    DoctorSchedule update(Long scheduleId, AdminScheduleUpdateRequest request);
}
