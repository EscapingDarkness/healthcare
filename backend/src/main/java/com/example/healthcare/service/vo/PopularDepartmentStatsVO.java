package com.example.healthcare.service.vo;

import lombok.Data;

@Data
public class PopularDepartmentStatsVO {

    private Long departmentId;

    private String departmentName;

    private Long appointmentCount;
}
