package com.example.healthcare.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("operation_log")
public class OperationLog {

    private Long id;

    private Long operatorId;

    private String operatorRole;

    private String module;

    private String action;

    private Long targetId;

    private String detail;

    private LocalDateTime createdAt;
}
