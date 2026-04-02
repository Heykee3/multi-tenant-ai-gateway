package com.example.aigateway.modules.apikey.vo;

import lombok.Data;

@Data
public class ApiKeySecretVO {

    private Long id;
    private String keyPrefix;
    private String secret;
    private String expiredAt;
}
