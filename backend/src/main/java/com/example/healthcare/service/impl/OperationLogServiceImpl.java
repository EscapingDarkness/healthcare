package com.example.healthcare.service.impl;

import com.example.healthcare.entity.OperationLog;
import com.example.healthcare.repository.mapper.OperationLogMapper;
import com.example.healthcare.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OperationLogServiceImpl implements OperationLogService {

    private final OperationLogMapper operationLogMapper;

    @Override
    public void record(Long operatorId, String operatorRole, String module, String action, Long targetId, String detail) {
        OperationLog log = new OperationLog();
        log.setOperatorId(operatorId);
        log.setOperatorRole(operatorRole);
        log.setModule(module);
        log.setAction(action);
        log.setTargetId(targetId);
        log.setDetail(detail);
        operationLogMapper.insert(log);
    }
}
