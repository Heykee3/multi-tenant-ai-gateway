package com.example.aigateway.modules.auth.vo;

import com.example.aigateway.modules.tenant.vo.TenantSimpleVO;
import java.util.List;
import lombok.Data;

@Data
public class ProfileVO {

    private CurrentUserVO userInfo;
    private List<MenuVO> menus;
    private List<String> permissions;
    private TenantSimpleVO currentTenant;
}
