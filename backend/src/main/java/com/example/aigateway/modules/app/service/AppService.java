package com.example.aigateway.modules.app.service;

import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.modules.app.dto.AppCreateRequest;
import com.example.aigateway.modules.app.dto.AppModelBindingUpdateRequest;
import com.example.aigateway.modules.app.dto.AppPageQuery;
import com.example.aigateway.modules.app.dto.AppUpdateRequest;
import com.example.aigateway.modules.app.entity.AppClient;
import com.example.aigateway.modules.app.entity.AppModelBinding;
import com.example.aigateway.modules.app.vo.AppDetailVO;
import com.example.aigateway.modules.app.vo.AppVO;
import java.util.List;

public interface AppService {

    PageResponse<AppVO> page(Long tenantId, AppPageQuery query);

    AppVO create(Long tenantId, Long operatorId, AppCreateRequest request);

    AppDetailVO detail(Long tenantId, Long appId);

    AppVO update(Long tenantId, Long operatorId, Long appId, AppUpdateRequest request);

    void updateBindings(Long tenantId, Long operatorId, Long appId, AppModelBindingUpdateRequest request);

    AppClient requireTenantApp(Long tenantId, Long appId);

    List<AppModelBinding> listEnabledBindings(Long appId, String modelCode);
}
