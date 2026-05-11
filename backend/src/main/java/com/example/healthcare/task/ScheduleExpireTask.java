package com.example.healthcare.task;

import com.example.healthcare.service.ScheduleExpireService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ScheduleExpireTask {

    private final ScheduleExpireService scheduleExpireService;

    @Scheduled(cron = "0 */5 * * * ?")
    public void expireSchedules() {
        scheduleExpireService.expireAvailableSchedules();
    }
}
