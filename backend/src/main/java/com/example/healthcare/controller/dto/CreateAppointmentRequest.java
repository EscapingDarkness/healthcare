package com.example.healthcare.controller.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateAppointmentRequest {

    @NotNull
    private Long userId;

    @NotNull
    private Long patientId;

    @NotNull
    private Long scheduleId;
}
