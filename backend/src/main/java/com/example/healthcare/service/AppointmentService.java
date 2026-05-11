package com.example.healthcare.service;

import com.example.healthcare.controller.dto.CreateAppointmentRequest;
import com.example.healthcare.service.vo.AppointmentDetailVO;
import java.util.List;

public interface AppointmentService {

    AppointmentDetailVO create(CreateAppointmentRequest request);

    List<AppointmentDetailVO> listByUserId(Long userId);

    void cancel(Long userId, Long appointmentId);
}
