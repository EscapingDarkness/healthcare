package com.example.healthcare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.healthcare.common.BusinessException;
import com.example.healthcare.common.IdCardValidator;
import com.example.healthcare.common.MaskUtils;
import com.example.healthcare.common.OperationAction;
import com.example.healthcare.common.UserRole;
import com.example.healthcare.controller.dto.PatientProfileRequest;
import com.example.healthcare.entity.PatientProfile;
import com.example.healthcare.entity.UserAccount;
import com.example.healthcare.repository.mapper.PatientProfileMapper;
import com.example.healthcare.repository.mapper.UserAccountMapper;
import com.example.healthcare.service.OperationLogService;
import com.example.healthcare.service.PatientProfileService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PatientProfileServiceImpl implements PatientProfileService {

    private static final String PHONE_PATTERN = "^1[3-9]\\d{9}$";

    private final PatientProfileMapper patientProfileMapper;
    private final UserAccountMapper userAccountMapper;
    private final OperationLogService operationLogService;

    @Override
    public List<PatientProfile> listByUserId(Long userId) {
        return patientProfileMapper.selectList(new LambdaQueryWrapper<PatientProfile>()
                        .eq(PatientProfile::getUserId, userId)
                        .orderByDesc(PatientProfile::getUpdatedAt))
                .stream()
                .peek(this::maskPatient)
                .toList();
    }

    @Override
    public PatientProfile create(PatientProfileRequest request) {
        UserAccount user = userAccountMapper.selectById(request.getUserId());
        if (user == null) {
            throw new BusinessException("账号不存在");
        }
        validatePatient(request);

        PatientProfile patient = new PatientProfile();
        patient.setUserId(request.getUserId());
        patient.setName(request.getName());
        patient.setIdCard(request.getIdCard().toUpperCase());
        patient.setPhone(request.getPhone());
        patientProfileMapper.insert(patient);

        operationLogService.record(
                request.getUserId(),
                UserRole.PATIENT,
                "PATIENT_PROFILE",
                OperationAction.CREATE_PATIENT,
                patient.getId(),
                "新增就诊人：" + patient.getName());

        maskPatient(patient);
        return patient;
    }

    @Override
    public void delete(Long userId, Long patientId) {
        int deleted = patientProfileMapper.delete(new LambdaQueryWrapper<PatientProfile>()
                .eq(PatientProfile::getId, patientId)
                .eq(PatientProfile::getUserId, userId));
        if (deleted == 0) {
            throw new BusinessException("就诊人不存在");
        }
        operationLogService.record(
                userId,
                UserRole.PATIENT,
                "PATIENT_PROFILE",
                OperationAction.DELETE_PATIENT,
                patientId,
                "删除就诊人");
    }

    private void validatePatient(PatientProfileRequest request) {
        if (!request.getPhone().matches(PHONE_PATTERN)) {
            throw new BusinessException("就诊人手机号格式不正确");
        }
        if (!IdCardValidator.isValid(request.getIdCard())) {
            throw new BusinessException("就诊人身份证号格式不正确");
        }
    }

    private void maskPatient(PatientProfile patient) {
        patient.setPhone(MaskUtils.maskPhone(patient.getPhone()));
        patient.setIdCard(MaskUtils.maskIdCard(patient.getIdCard()));
    }
}
