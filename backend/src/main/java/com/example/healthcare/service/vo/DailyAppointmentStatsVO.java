package com.example.healthcare.service.vo;

import java.time.LocalDate;
import lombok.Data;

@Data
public class DailyAppointmentStatsVO {

    private LocalDate visitDate;

    private Long appointmentCount;
}
