package com.example.aigateway.modules.usage.service;

import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.modules.usage.dto.UsageLogQuery;
import com.example.aigateway.modules.usage.dto.UsageSummaryQuery;
import com.example.aigateway.modules.usage.entity.UsageEvent;
import com.example.aigateway.modules.usage.vo.DashboardSummaryVO;
import com.example.aigateway.modules.usage.vo.UsageDetailVO;
import com.example.aigateway.modules.usage.vo.UsageLogVO;
import com.example.aigateway.modules.usage.vo.UsageTrendVO;

public interface UsageService {

    DashboardSummaryVO dashboardSummary(Long tenantId);

    UsageTrendVO summary(Long tenantId, UsageSummaryQuery query);

    PageResponse<UsageLogVO> logs(Long tenantId, UsageLogQuery query);

    UsageDetailVO detail(Long tenantId, Long id);

    void saveUsageEvent(UsageEvent usageEvent);
}
