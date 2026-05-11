package com.example.healthcare.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("appointment")
public class Appointment {

    private Long id;

    private String appointmentNo;

    private Long userId;

    private Long patientId;

    private Long departmentId;

    private Long doctorId;

    private Long scheduleId;

    private LocalDate visitDate;

    private String period;

    private String status;

    private LocalDateTime cancelDeadline;

    private LocalDateTime cancelledAt;

    private Boolean notificationSent;

    private LocalDateTime notificationSentAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
