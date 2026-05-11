package com.example.healthcare.service.vo;

import lombok.Data;

@Data
public class DoctorVO {

    private Long id;

    private Long departmentId;

    private String name;

    private String title;

    private String specialty;

    private String introduction;
}
