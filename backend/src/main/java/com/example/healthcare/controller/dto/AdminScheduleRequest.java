package com.example.healthcare.controller.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Data;

@Data
public class AdminScheduleRequest {

    private Long adminUserId;

    @NotNull
    private Long doctorId;

    @NotNull
    private LocalDate workDate;

    @NotBlank
    private String period;

    @NotNull
    @Min(0)
    private Integer totalQuota;

    @NotBlank
    private String status;
}
