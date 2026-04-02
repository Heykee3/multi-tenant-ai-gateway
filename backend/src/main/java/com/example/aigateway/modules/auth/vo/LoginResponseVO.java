package com.example.aigateway.modules.auth.vo;

import lombok.Data;

@Data
public class LoginResponseVO {

    private String accessToken;
    private String refreshToken;
    private Long expiresIn;
    private CurrentUserVO userInfo;
}
