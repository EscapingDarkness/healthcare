package com.example.healthcare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.healthcare.entity.OperationLog;
import com.example.healthcare.repository.mapper.OperationLogMapper;
import com.example.healthcare.service.AdminOperationLogService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class AdminOperationLogServiceImpl implements AdminOperationLogService {

    private static final int DEFAULT_LIMIT = 100;
    private static final int MAX_LIMIT = 500;

    private final OperationLogMapper operationLogMapper;

    @Override
    public List<OperationLog> list(Long operatorId, String operatorRole, String module, Integer limit) {
        int queryLimit = normalizeLimit(limit);
        LambdaQueryWrapper<OperationLog> query = new LambdaQueryWrapper<OperationLog>()
                .orderByDesc(OperationLog::getCreatedAt)
                .last("LIMIT " + queryLimit);
        if (operatorId != null) {
            query.eq(OperationLog::getOperatorId, operatorId);
        }
        if (StringUtils.hasText(operatorRole)) {
            query.eq(OperationLog::getOperatorRole, operatorRole);
        }
        if (StringUtils.hasText(module)) {
            query.eq(OperationLog::getModule, module);
        }
        return operationLogMapper.selectList(query);
    }

    private int normalizeLimit(Integer limit) {
        if (limit == null || limit <= 0) {
            return DEFAULT_LIMIT;
        }
        return Math.min(limit, MAX_LIMIT);
    }
}
