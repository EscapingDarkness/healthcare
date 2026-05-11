package com.example.healthcare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.healthcare.common.BusinessException;
import com.example.healthcare.common.UserRole;
import com.example.healthcare.controller.dto.LoginRequest;
import com.example.healthcare.controller.dto.RegisterRequest;
import com.example.healthcare.entity.UserAccount;
import com.example.healthcare.repository.mapper.UserAccountMapper;
import com.example.healthcare.service.UserService;
import com.example.healthcare.service.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserAccountMapper userAccountMapper;

    @Override
    public UserAccount register(RegisterRequest request) {
        if (!StringUtils.hasText(request.getPhone()) && !StringUtils.hasText(request.getEmail())) {
            throw new BusinessException("手机号和邮箱至少填写一个");
        }

        if (StringUtils.hasText(request.getPhone()) && existsByPhone(request.getPhone())) {
            throw new BusinessException("手机号已注册");
        }
        if (StringUtils.hasText(request.getEmail()) && existsByEmail(request.getEmail())) {
            throw new BusinessException("邮箱已注册");
        }

        UserAccount user = new UserAccount();
        user.setPhone(StringUtils.hasText(request.getPhone()) ? request.getPhone() : null);
        user.setEmail(StringUtils.hasText(request.getEmail()) ? request.getEmail() : null);
        user.setPassword(request.getPassword());
        user.setRole(UserRole.PATIENT);
        userAccountMapper.insert(user);
        user.setPassword(null);
        return user;
    }

    @Override
    public LoginVO login(LoginRequest request) {
        UserAccount user = findByAccount(request.getAccount());
        if (user == null || !request.getPassword().equals(user.getPassword())) {
            throw new BusinessException("账号或密码错误");
        }

        LoginVO vo = new LoginVO();
        vo.setUserId(user.getId());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setRole(user.getRole());
        return vo;
    }

    private UserAccount findByAccount(String account) {
        if (!StringUtils.hasText(account)) {
            return null;
        }
        LambdaQueryWrapper<UserAccount> query = new LambdaQueryWrapper<UserAccount>()
                .eq(UserAccount::getPhone, account)
                .or()
                .eq(UserAccount::getEmail, account)
                .last("LIMIT 1");
        return userAccountMapper.selectOne(query);
    }

    private boolean existsByPhone(String phone) {
        return userAccountMapper.selectCount(new LambdaQueryWrapper<UserAccount>()
                .eq(UserAccount::getPhone, phone)) > 0;
    }

    private boolean existsByEmail(String email) {
        return userAccountMapper.selectCount(new LambdaQueryWrapper<UserAccount>()
                .eq(UserAccount::getEmail, email)) > 0;
    }
}
