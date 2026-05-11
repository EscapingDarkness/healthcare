package com.example.healthcare.controller.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AdminScheduleUpdateRequest {

    private Long adminUserId;

    @NotNull
    @Min(0)
    private Integer totalQuota;

    @NotBlank
    private String status;
}
