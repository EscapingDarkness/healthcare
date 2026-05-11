package com.example.healthcare.service.vo;

import java.time.LocalDate;
import lombok.Data;

@Data
public class ScheduleVO {

    private Long id;

    private Long doctorId;

    private LocalDate workDate;

    private String period;

    private Integer totalQuota;

    private Integer bookedQuota;

    private Integer availableQuota;

    private String status;
}
