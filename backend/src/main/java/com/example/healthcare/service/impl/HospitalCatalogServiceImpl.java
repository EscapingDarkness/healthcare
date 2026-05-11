package com.example.healthcare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.healthcare.entity.Department;
import com.example.healthcare.entity.Doctor;
import com.example.healthcare.entity.DoctorSchedule;
import com.example.healthcare.repository.mapper.DepartmentMapper;
import com.example.healthcare.repository.mapper.DoctorMapper;
import com.example.healthcare.repository.mapper.DoctorScheduleMapper;
import com.example.healthcare.service.HospitalCatalogService;
import com.example.healthcare.service.ScheduleExpireService;
import com.example.healthcare.service.vo.DoctorVO;
import com.example.healthcare.service.vo.ScheduleVO;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class HospitalCatalogServiceImpl implements HospitalCatalogService {

    private final DepartmentMapper departmentMapper;
    private final DoctorMapper doctorMapper;
    private final DoctorScheduleMapper doctorScheduleMapper;
    private final ScheduleExpireService scheduleExpireService;

    @Override
    public List<Department> listDepartments() {
        return departmentMapper.selectList(new LambdaQueryWrapper<Department>()
                .orderByAsc(Department::getSortOrder)
                .orderByAsc(Department::getId));
    }

    @Override
    public List<Department> searchDepartments(String keyword) {
        return departmentMapper.selectList(new LambdaQueryWrapper<Department>()
                .like(StringUtils.hasText(keyword), Department::getName, keyword)
                .orderByAsc(Department::getSortOrder)
                .orderByAsc(Department::getId));
    }

    @Override
    public List<DoctorVO> listDoctorsByDepartment(Long departmentId) {
        return doctorMapper.selectList(new LambdaQueryWrapper<Doctor>()
                        .eq(Doctor::getDepartmentId, departmentId)
                        .orderByAsc(Doctor::getId))
                .stream()
                .map(this::toDoctorVO)
                .toList();
    }

    @Override
    public List<DoctorVO> searchDoctors(String keyword) {
        return doctorMapper.selectList(new LambdaQueryWrapper<Doctor>()
                        .like(StringUtils.hasText(keyword), Doctor::getName, keyword)
                        .orderByAsc(Doctor::getDepartmentId)
                        .orderByAsc(Doctor::getId))
                .stream()
                .map(this::toDoctorVO)
                .toList();
    }

    @Override
    public List<ScheduleVO> listSchedulesByDoctor(Long doctorId) {
        LocalDate today = LocalDate.now();
        return doctorScheduleMapper.selectList(new LambdaQueryWrapper<DoctorSchedule>()
                        .eq(DoctorSchedule::getDoctorId, doctorId)
                        .between(DoctorSchedule::getWorkDate, today, today.plusDays(6))
                        .orderByAsc(DoctorSchedule::getWorkDate)
                        .orderByAsc(DoctorSchedule::getPeriod))
                .stream()
                .map(this::toScheduleVO)
                .toList();
    }

    private DoctorVO toDoctorVO(Doctor doctor) {
        DoctorVO vo = new DoctorVO();
        vo.setId(doctor.getId());
        vo.setDepartmentId(doctor.getDepartmentId());
        vo.setName(doctor.getName());
        vo.setTitle(doctor.getTitle());
        vo.setSpecialty(doctor.getSpecialty());
        vo.setIntroduction(doctor.getIntroduction());
        return vo;
    }

    private ScheduleVO toScheduleVO(DoctorSchedule schedule) {
        ScheduleVO vo = new ScheduleVO();
        vo.setId(schedule.getId());
        vo.setDoctorId(schedule.getDoctorId());
        vo.setWorkDate(schedule.getWorkDate());
        vo.setPeriod(schedule.getPeriod());
        vo.setTotalQuota(schedule.getTotalQuota());
        vo.setBookedQuota(schedule.getBookedQuota());
        vo.setAvailableQuota(schedule.getTotalQuota() - schedule.getBookedQuota());
        vo.setStatus(scheduleExpireService.resolveDisplayStatus(schedule));
        return vo;
    }
}
