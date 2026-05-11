package com.example.healthcare.controller;

import com.example.healthcare.common.ApiResponse;
import com.example.healthcare.controller.dto.PatientProfileRequest;
import com.example.healthcare.entity.PatientProfile;
import com.example.healthcare.service.PatientProfileService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/patients")
public class PatientProfileController {

    private final PatientProfileService patientProfileService;

    @GetMapping
    public ApiResponse<List<PatientProfile>> list(@RequestParam("userId") Long userId) {
        return ApiResponse.success(patientProfileService.listByUserId(userId));
    }

    @PostMapping
    public ApiResponse<PatientProfile> create(@Valid @RequestBody PatientProfileRequest request) {
        return ApiResponse.success(patientProfileService.create(request));
    }

    @DeleteMapping("/{patientId}")
    public ApiResponse<Void> delete(
            @PathVariable("patientId") Long patientId,
            @RequestParam("userId") Long userId) {
        patientProfileService.delete(userId, patientId);
        return ApiResponse.success();
    }
}
