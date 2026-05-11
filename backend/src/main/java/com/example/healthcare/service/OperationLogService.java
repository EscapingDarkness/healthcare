package com.example.healthcare.service;

public interface OperationLogService {

    void record(Long operatorId, String operatorRole, String module, String action, Long targetId, String detail);
}
