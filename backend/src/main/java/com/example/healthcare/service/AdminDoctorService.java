package com.example.healthcare.service;

import com.example.healthcare.controller.dto.AdminDoctorRequest;
import com.example.healthcare.controller.dto.AdminDoctorUpdateRequest;
import com.example.healthcare.entity.Doctor;
import java.util.List;

public interface AdminDoctorService {

    List<Doctor> list(Long departmentId, String keyword);

    Doctor create(AdminDoctorRequest request);

    Doctor update(Long doctorId, AdminDoctorUpdateRequest request);

    void delete(Long adminUserId, Long doctorId);
}
