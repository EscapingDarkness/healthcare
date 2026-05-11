package com.example.healthcare.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("appointment_rule")
public class AppointmentRule {

    private Long id;

    private String ruleKey;

    private String ruleValue;

    private String description;

    private Boolean enabled;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
