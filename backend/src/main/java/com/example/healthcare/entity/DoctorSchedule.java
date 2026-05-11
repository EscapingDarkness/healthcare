package com.example.healthcare.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("doctor_schedule")
public class DoctorSchedule {

    private Long id;

    private Long doctorId;

    private LocalDate workDate;

    private String period;

    private Integer totalQuota;

    private Integer bookedQuota;

    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
