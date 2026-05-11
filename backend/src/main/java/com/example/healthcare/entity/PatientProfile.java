package com.example.healthcare.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("patient_profile")
public class PatientProfile {

    private Long id;

    private Long userId;

    private String name;

    private String idCard;

    private String phone;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
