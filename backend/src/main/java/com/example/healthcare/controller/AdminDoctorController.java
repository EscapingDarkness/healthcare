package com.example.healthcare.controller;

import com.example.healthcare.common.ApiResponse;
import com.example.healthcare.controller.dto.AdminDoctorRequest;
import com.example.healthcare.controller.dto.AdminDoctorUpdateRequest;
import com.example.healthcare.entity.Doctor;
import com.example.healthcare.service.AdminAuthService;
import com.example.healthcare.service.AdminDoctorService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/admin/doctors")
public class AdminDoctorController {

    private final AdminDoctorService adminDoctorService;
    private final AdminAuthService adminAuthService;

    @GetMapping
    public ApiResponse<List<Doctor>> list(
            @RequestParam("adminUserId") Long adminUserId,
            @RequestParam(value = "departmentId", required = false) Long departmentId,
            @RequestParam(value = "keyword", required = false) String keyword) {
        adminAuthService.requireAdmin(adminUserId);
        return ApiResponse.success(adminDoctorService.list(departmentId, keyword));
    }

    @PostMapping
    public ApiResponse<Doctor> create(
            @RequestParam("adminUserId") Long adminUserId,
            @Valid @RequestBody AdminDoctorRequest request) {
        adminAuthService.requireAdmin(adminUserId);
        request.setAdminUserId(adminUserId);
        return ApiResponse.success(adminDoctorService.create(request));
    }

    @PutMapping("/{doctorId}")
    public ApiResponse<Doctor> update(
            @RequestParam("adminUserId") Long adminUserId,
            @PathVariable("doctorId") Long doctorId,
            @Valid @RequestBody AdminDoctorUpdateRequest request) {
        adminAuthService.requireAdmin(adminUserId);
        request.setAdminUserId(adminUserId);
        return ApiResponse.success(adminDoctorService.update(doctorId, request));
    }

    @DeleteMapping("/{doctorId}")
    public ApiResponse<Void> delete(
            @RequestParam("adminUserId") Long adminUserId,
            @PathVariable("doctorId") Long doctorId) {
        adminAuthService.requireAdmin(adminUserId);
        adminDoctorService.delete(adminUserId, doctorId);
        return ApiResponse.success();
    }
}
