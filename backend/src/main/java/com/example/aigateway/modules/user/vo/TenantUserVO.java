package com.example.aigateway.modules.user.vo;

import java.util.List;
import lombok.Data;

@Data
public class TenantUserVO {

    private Long id;
    private String username;
    private String nickname;
    private String phone;
    private String email;
    private Integer status;
    private List<String> roleNames;
    private String createdAt;
}
