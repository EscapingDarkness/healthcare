package com.example.healthcare.service.vo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class AppointmentDetailVO {

    private Long id;

    private String appointmentNo;

    private String status;

    private LocalDate visitDate;

    private String period;

    private LocalDateTime cancelDeadline;

    private Boolean notificationSent;

    private LocalDateTime notificationSentAt;

    private String patientName;

    private String patientIdCard;

    private String patientPhone;

    private String departmentName;

    private String doctorName;

    private String doctorTitle;
}
