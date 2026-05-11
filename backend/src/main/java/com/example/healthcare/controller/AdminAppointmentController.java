package com.example.healthcare.controller;

import com.example.healthcare.common.ApiResponse;
import com.example.healthcare.service.AdminAuthService;
import com.example.healthcare.service.AdminAppointmentService;
import com.example.healthcare.service.vo.AdminAppointmentVO;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/appointments")
public class AdminAppointmentController {

    private final AdminAppointmentService adminAppointmentService;
    private final AdminAuthService adminAuthService;

    @GetMapping
    public ApiResponse<List<AdminAppointmentVO>> list(@RequestParam("adminUserId") Long adminUserId) {
        adminAuthService.requireAdmin(adminUserId);
        return ApiResponse.success(adminAppointmentService.list());
    }

    @PostMapping("/{appointmentId}/send-notification")
    public ApiResponse<Void> sendNotification(
            @RequestParam("adminUserId") Long adminUserId,
            @PathVariable("appointmentId") Long appointmentId) {
        adminAuthService.requireAdmin(adminUserId);
        adminAppointmentService.sendNotification(adminUserId, appointmentId);
        return ApiResponse.success();
    }

    @PutMapping("/{appointmentId}/check-in")
    public ApiResponse<Void> checkIn(
            @RequestParam("adminUserId") Long adminUserId,
            @PathVariable("appointmentId") Long appointmentId) {
        adminAuthService.requireAdmin(adminUserId);
        adminAppointmentService.checkIn(adminUserId, appointmentId);
        return ApiResponse.success();
    }

    @PutMapping("/{appointmentId}/complete")
    public ApiResponse<Void> complete(
            @RequestParam("adminUserId") Long adminUserId,
            @PathVariable("appointmentId") Long appointmentId) {
        adminAuthService.requireAdmin(adminUserId);
        adminAppointmentService.complete(adminUserId, appointmentId);
        return ApiResponse.success();
    }
}
