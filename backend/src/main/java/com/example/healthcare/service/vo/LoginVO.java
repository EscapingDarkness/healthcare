package com.example.healthcare.service.vo;

import lombok.Data;

@Data
public class LoginVO {

    private Long userId;

    private String phone;

    private String email;

    private String role;
}
