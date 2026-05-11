package com.example.healthcare.controller;

import com.example.healthcare.common.ApiResponse;
import com.example.healthcare.entity.Department;
import com.example.healthcare.service.HospitalCatalogService;
import com.example.healthcare.service.vo.DoctorVO;
import com.example.healthcare.service.vo.ScheduleVO;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/hospital")
public class HospitalCatalogController {

    private final HospitalCatalogService hospitalCatalogService;

    @GetMapping("/departments")
    public ApiResponse<List<Department>> departments() {
        return ApiResponse.success(hospitalCatalogService.listDepartments());
    }

    @GetMapping("/departments/search")
    public ApiResponse<List<Department>> searchDepartments(@RequestParam(value = "keyword", required = false) String keyword) {
        return ApiResponse.success(hospitalCatalogService.searchDepartments(keyword));
    }

    @GetMapping("/departments/{departmentId}/doctors")
    public ApiResponse<List<DoctorVO>> doctors(@PathVariable("departmentId") Long departmentId) {
        return ApiResponse.success(hospitalCatalogService.listDoctorsByDepartment(departmentId));
    }

    @GetMapping("/doctors/search")
    public ApiResponse<List<DoctorVO>> searchDoctors(@RequestParam(value = "keyword", required = false) String keyword) {
        return ApiResponse.success(hospitalCatalogService.searchDoctors(keyword));
    }

    @GetMapping("/doctors/{doctorId}/schedules")
    public ApiResponse<List<ScheduleVO>> schedules(@PathVariable("doctorId") Long doctorId) {
        return ApiResponse.success(hospitalCatalogService.listSchedulesByDoctor(doctorId));
    }
}
