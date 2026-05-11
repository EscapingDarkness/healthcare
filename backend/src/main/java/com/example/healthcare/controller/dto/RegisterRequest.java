package com.example.healthcare.controller.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterRequest {

    private String phone;

    private String email;

    @NotBlank
    private String password;
}
