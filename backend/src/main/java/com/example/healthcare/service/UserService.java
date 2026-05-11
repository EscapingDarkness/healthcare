package com.example.healthcare.service;

import com.example.healthcare.controller.dto.LoginRequest;
import com.example.healthcare.controller.dto.RegisterRequest;
import com.example.healthcare.entity.UserAccount;
import com.example.healthcare.service.vo.LoginVO;

public interface UserService {

    UserAccount register(RegisterRequest request);

    LoginVO login(LoginRequest request);
}
