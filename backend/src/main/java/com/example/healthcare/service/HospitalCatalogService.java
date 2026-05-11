package com.example.healthcare.service;

import com.example.healthcare.entity.Department;
import com.example.healthcare.service.vo.DoctorVO;
import com.example.healthcare.service.vo.ScheduleVO;
import java.util.List;

public interface HospitalCatalogService {

    List<Department> listDepartments();

    List<Department> searchDepartments(String keyword);

    List<DoctorVO> listDoctorsByDepartment(Long departmentId);

    List<DoctorVO> searchDoctors(String keyword);

    List<ScheduleVO> listSchedulesByDoctor(Long doctorId);
}
