package com.example.healthcare.controller;

import com.example.healthcare.common.ApiResponse;
import com.example.healthcare.controller.dto.AdminScheduleRequest;
import com.example.healthcare.controller.dto.AdminScheduleUpdateRequest;
import com.example.healthcare.entity.DoctorSchedule;
import com.example.healthcare.service.AdminAuthService;
import com.example.healthcare.service.AdminScheduleService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/schedules")
public class AdminScheduleController {

    private final AdminScheduleService adminScheduleService;
    private final AdminAuthService adminAuthService;

    @GetMapping
    public ApiResponse<List<DoctorSchedule>> list(
            @RequestParam("adminUserId") Long adminUserId,
            @RequestParam(value = "doctorId", required = false) Long doctorId) {
        adminAuthService.requireAdmin(adminUserId);
        return ApiResponse.success(adminScheduleService.list(doctorId));
    }

    @PostMapping
    public ApiResponse<DoctorSchedule> create(
            @RequestParam("adminUserId") Long adminUserId,
            @Valid @RequestBody AdminScheduleRequest request) {
        adminAuthService.requireAdmin(adminUserId);
        request.setAdminUserId(adminUserId);
        return ApiResponse.success(adminScheduleService.create(request));
    }

    @PutMapping("/{scheduleId}")
    public ApiResponse<DoctorSchedule> update(
            @RequestParam("adminUserId") Long adminUserId,
            @PathVariable("scheduleId") Long scheduleId,
            @Valid @RequestBody AdminScheduleUpdateRequest request) {
        adminAuthService.requireAdmin(adminUserId);
        request.setAdminUserId(adminUserId);
        return ApiResponse.success(adminScheduleService.update(scheduleId, request));
    }
}
