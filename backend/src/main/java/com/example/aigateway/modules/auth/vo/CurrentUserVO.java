package com.example.aigateway.modules.auth.vo;

import java.util.List;
import lombok.Data;

@Data
public class CurrentUserVO {

    private Long id;
    private String username;
    private String nickname;
    private Long tenantId;
    private String tenantName;
    private List<String> roles;
    private List<String> permissions;
}
