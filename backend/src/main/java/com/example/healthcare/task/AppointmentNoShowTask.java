package com.example.healthcare.task;

import com.example.healthcare.service.AppointmentNoShowService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AppointmentNoShowTask {

    private final AppointmentNoShowService appointmentNoShowService;

    @Scheduled(cron = "0 */5 * * * ?")
    public void markNoShowAppointments() {
        appointmentNoShowService.markNoShowAppointments();
    }
}
