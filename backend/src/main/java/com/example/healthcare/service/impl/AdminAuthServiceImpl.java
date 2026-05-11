package com.example.healthcare.service.impl;

import com.example.healthcare.common.BusinessException;
import com.example.healthcare.common.UserRole;
import com.example.healthcare.entity.UserAccount;
import com.example.healthcare.repository.mapper.UserAccountMapper;
import com.example.healthcare.service.AdminAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminAuthServiceImpl implements AdminAuthService {

    private final UserAccountMapper userAccountMapper;

    @Override
    public void requireAdmin(Long userId) {
        UserAccount user = userAccountMapper.selectById(userId);
        if (user == null || !UserRole.ADMIN.equals(user.getRole())) {
            throw new BusinessException("无管理员权限");
        }
    }
}
