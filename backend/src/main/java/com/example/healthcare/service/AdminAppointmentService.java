package com.example.healthcare.service;

import com.example.healthcare.service.vo.AdminAppointmentVO;
import java.util.List;

public interface AdminAppointmentService {

    List<AdminAppointmentVO> list();

    void sendNotification(Long adminUserId, Long appointmentId);

    void checkIn(Long adminUserId, Long appointmentId);

    void complete(Long adminUserId, Long appointmentId);
}
