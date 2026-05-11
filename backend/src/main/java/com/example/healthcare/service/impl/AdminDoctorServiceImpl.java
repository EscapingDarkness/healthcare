package com.example.healthcare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.healthcare.common.BusinessException;
import com.example.healthcare.common.OperationAction;
import com.example.healthcare.common.UserRole;
import com.example.healthcare.controller.dto.AdminDoctorRequest;
import com.example.healthcare.controller.dto.AdminDoctorUpdateRequest;
import com.example.healthcare.entity.Appointment;
import com.example.healthcare.entity.Department;
import com.example.healthcare.entity.Doctor;
import com.example.healthcare.entity.DoctorSchedule;
import com.example.healthcare.repository.mapper.AppointmentMapper;
import com.example.healthcare.repository.mapper.DepartmentMapper;
import com.example.healthcare.repository.mapper.DoctorMapper;
import com.example.healthcare.repository.mapper.DoctorScheduleMapper;
import com.example.healthcare.service.AdminDoctorService;
import com.example.healthcare.service.OperationLogService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class AdminDoctorServiceImpl implements AdminDoctorService {

    private final DepartmentMapper departmentMapper;
    private final DoctorMapper doctorMapper;
    private final DoctorScheduleMapper doctorScheduleMapper;
    private final AppointmentMapper appointmentMapper;
    private final OperationLogService operationLogService;

    @Override
    public List<Doctor> list(Long departmentId, String keyword) {
        return doctorMapper.selectList(new LambdaQueryWrapper<Doctor>()
                .eq(departmentId != null, Doctor::getDepartmentId, departmentId)
                .like(StringUtils.hasText(keyword), Doctor::getName, keyword)
                .orderByAsc(Doctor::getDepartmentId)
                .orderByAsc(Doctor::getId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Doctor create(AdminDoctorRequest request) {
        validateDepartment(request.getDepartmentId());
        Doctor doctor = new Doctor();
        doctor.setDepartmentId(request.getDepartmentId());
        doctor.setName(request.getName());
        doctor.setTitle(request.getTitle());
        doctor.setSpecialty(request.getSpecialty());
        doctor.setIntroduction(request.getIntroduction());
        doctorMapper.insert(doctor);

        operationLogService.record(
                request.getAdminUserId(),
                UserRole.ADMIN,
                "DOCTOR",
                OperationAction.CREATE_DOCTOR,
                doctor.getId(),
                "新增医生：" + doctor.getName());
        return doctor;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Doctor update(Long doctorId, AdminDoctorUpdateRequest request) {
        validateDepartment(request.getDepartmentId());
        Doctor doctor = doctorMapper.selectById(doctorId);
        if (doctor == null) {
            throw new BusinessException("医生不存在");
        }
        doctor.setDepartmentId(request.getDepartmentId());
        doctor.setName(request.getName());
        doctor.setTitle(request.getTitle());
        doctor.setSpecialty(request.getSpecialty());
        doctor.setIntroduction(request.getIntroduction());
        doctorMapper.updateById(doctor);

        operationLogService.record(
                request.getAdminUserId(),
                UserRole.ADMIN,
                "DOCTOR",
                OperationAction.UPDATE_DOCTOR,
                doctor.getId(),
                "修改医生资料：" + doctor.getName());
        return doctor;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long adminUserId, Long doctorId) {
        Doctor doctor = doctorMapper.selectById(doctorId);
        if (doctor == null) {
            throw new BusinessException("医生不存在");
        }
        long scheduleCount = doctorScheduleMapper.selectCount(new LambdaQueryWrapper<DoctorSchedule>()
                .eq(DoctorSchedule::getDoctorId, doctorId));
        if (scheduleCount > 0) {
            throw new BusinessException("该医生已有排班，不能删除");
        }
        long appointmentCount = appointmentMapper.selectCount(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getDoctorId, doctorId));
        if (appointmentCount > 0) {
            throw new BusinessException("该医生已有预约记录，不能删除");
        }

        doctorMapper.deleteById(doctorId);
        operationLogService.record(
                adminUserId,
                UserRole.ADMIN,
                "DOCTOR",
                OperationAction.DELETE_DOCTOR,
                doctorId,
                "删除医生：" + doctor.getName());
    }

    private void validateDepartment(Long departmentId) {
        Department department = departmentMapper.selectById(departmentId);
        if (department == null) {
            throw new BusinessException("科室不存在");
        }
    }
}
