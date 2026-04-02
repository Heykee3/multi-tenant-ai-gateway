package com.example.aigateway.modules.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.Data;

@Data
public class TenantUserCreateRequest {

    @NotBlank(message = "username不能为空")
    private String username;
    @NotBlank(message = "password不能为空")
    private String password;
    @NotBlank(message = "nickname不能为空")
    private String nickname;
    private String phone;
    private String email;
    @NotEmpty(message = "roleIds不能为空")
    private List<Long> roleIds;
}
