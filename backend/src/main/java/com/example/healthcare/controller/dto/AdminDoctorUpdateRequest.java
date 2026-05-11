package com.example.healthcare.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AdminDoctorUpdateRequest {

    private Long adminUserId;

    @NotNull
    private Long departmentId;

    @NotBlank
    private String name;

    @NotBlank
    private String title;

    @NotBlank
    private String specialty;

    @NotBlank
    private String introduction;
}
