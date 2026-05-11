package com.example.healthcare.service;

import com.example.healthcare.entity.OperationLog;
import java.util.List;

public interface AdminOperationLogService {

    List<OperationLog> list(Long operatorId, String operatorRole, String module, Integer limit);
}
