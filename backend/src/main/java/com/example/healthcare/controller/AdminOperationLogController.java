package com.example.healthcare.controller;

import com.example.healthcare.common.ApiResponse;
import com.example.healthcare.entity.OperationLog;
import com.example.healthcare.service.AdminAuthService;
import com.example.healthcare.service.AdminOperationLogService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/operation-logs")
public class AdminOperationLogController {

    private final AdminAuthService adminAuthService;
    private final AdminOperationLogService adminOperationLogService;

    @GetMapping
    public ApiResponse<List<OperationLog>> list(
            @RequestParam("adminUserId") Long adminUserId,
            @RequestParam(value = "operatorId", required = false) Long operatorId,
            @RequestParam(value = "operatorRole", required = false) String operatorRole,
            @RequestParam(value = "module", required = false) String module,
            @RequestParam(value = "limit", required = false) Integer limit) {
        adminAuthService.requireAdmin(adminUserId);
        return ApiResponse.success(adminOperationLogService.list(operatorId, operatorRole, module, limit));
    }
}
