package com.example.healthcare.controller;

import com.example.healthcare.common.ApiResponse;
import com.example.healthcare.service.AdminAuthService;
import com.example.healthcare.service.AdminStatisticsService;
import com.example.healthcare.service.vo.DailyAppointmentStatsVO;
import com.example.healthcare.service.vo.PopularDepartmentStatsVO;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/statistics")
public class AdminStatisticsController {

    private final AdminStatisticsService adminStatisticsService;
    private final AdminAuthService adminAuthService;

    @GetMapping("/daily-appointments")
    public ApiResponse<List<DailyAppointmentStatsVO>> dailyAppointments(@RequestParam("adminUserId") Long adminUserId) {
        adminAuthService.requireAdmin(adminUserId);
        return ApiResponse.success(adminStatisticsService.dailyAppointments());
    }

    @GetMapping("/popular-departments")
    public ApiResponse<List<PopularDepartmentStatsVO>> popularDepartments(@RequestParam("adminUserId") Long adminUserId) {
        adminAuthService.requireAdmin(adminUserId);
        return ApiResponse.success(adminStatisticsService.popularDepartments());
    }
}
