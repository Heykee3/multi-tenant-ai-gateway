package com.example.aigateway.modules.auth.service;

import com.example.aigateway.modules.auth.dto.LoginRequest;
import com.example.aigateway.modules.auth.vo.LoginResponseVO;
import com.example.aigateway.modules.auth.vo.ProfileVO;

public interface AuthService {

    LoginResponseVO login(LoginRequest request, String clientIp);

    ProfileVO profile();

    void logout();
}
