package com.example.healthcare.service;

import com.example.healthcare.controller.dto.PatientProfileRequest;
import com.example.healthcare.entity.PatientProfile;
import java.util.List;

public interface PatientProfileService {

    List<PatientProfile> listByUserId(Long userId);

    PatientProfile create(PatientProfileRequest request);

    void delete(Long userId, Long patientId);
}
