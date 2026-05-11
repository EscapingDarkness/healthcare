package com.example.healthcare.controller;

import com.example.healthcare.common.ApiResponse;
import com.example.healthcare.controller.dto.CreateAppointmentRequest;
import com.example.healthcare.service.AppointmentService;
import com.example.healthcare.service.vo.AppointmentDetailVO;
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
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping
    public ApiResponse<AppointmentDetailVO> create(@Valid @RequestBody CreateAppointmentRequest request) {
        return ApiResponse.success(appointmentService.create(request));
    }

    @GetMapping
    public ApiResponse<List<AppointmentDetailVO>> list(@RequestParam("userId") Long userId) {
        return ApiResponse.success(appointmentService.listByUserId(userId));
    }

    @PutMapping("/{appointmentId}/cancel")
    public ApiResponse<Void> cancel(
            @PathVariable("appointmentId") Long appointmentId,
            @RequestParam("userId") Long userId) {
        appointmentService.cancel(userId, appointmentId);
        return ApiResponse.success();
    }
}
