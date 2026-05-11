package com.example.healthcare.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("doctor")
public class Doctor {

    private Long id;

    private Long departmentId;

    private String name;

    private String title;

    private String specialty;

    private String introduction;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
