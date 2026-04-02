package com.example.aigateway.modules.usage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.aigateway.common.enums.ErrorCodeEnum;
import com.example.aigateway.common.exception.BusinessException;
import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.common.util.DateTimeUtils;
import com.example.aigateway.modules.app.entity.AppClient;
import com.example.aigateway.modules.app.mapper.AppClientMapper;
import com.example.aigateway.modules.billing.entity.AccountBalance;
import com.example.aigateway.modules.billing.mapper.AccountBalanceMapper;
import com.example.aigateway.modules.provider.entity.ModelProvider;
import com.example.aigateway.modules.provider.mapper.ModelProviderMapper;
import com.example.aigateway.modules.usage.dto.UsageLogQuery;
import com.example.aigateway.modules.usage.dto.UsageSummaryQuery;
import com.example.aigateway.modules.usage.entity.UsageEvent;
import com.example.aigateway.modules.usage.entity.UsageSummaryDay;
import com.example.aigateway.modules.usage.entity.UsageSummaryHour;
import com.example.aigateway.modules.usage.mapper.UsageEventMapper;
import com.example.aigateway.modules.usage.mapper.UsageSummaryDayMapper;
import com.example.aigateway.modules.usage.mapper.UsageSummaryHourMapper;
import com.example.aigateway.modules.usage.service.UsageService;
import com.example.aigateway.modules.usage.vo.DashboardSummaryVO;
import com.example.aigateway.modules.usage.vo.UsageDetailVO;
import com.example.aigateway.modules.usage.vo.UsageLogVO;
import com.example.aigateway.modules.usage.vo.UsageTrendVO;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsageServiceImpl implements UsageService {

    private final UsageEventMapper usageEventMapper;
    private final UsageSummaryHourMapper usageSummaryHourMapper;
    private final UsageSummaryDayMapper usageSummaryDayMapper;
    private final AppClientMapper appClientMapper;
    private final ModelProviderMapper modelProviderMapper;
    private final AccountBalanceMapper accountBalanceMapper;

    @Override
    public DashboardSummaryVO dashboardSummary(Long tenantId) {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        List<UsageEvent> todayEvents = usageEventMapper.selectList(new LambdaQueryWrapper<UsageEvent>()
                .eq(UsageEvent::getTenantId, tenantId)
                .ge(UsageEvent::getOccurredAt, startOfDay));
        List<UsageEvent> monthEvents = usageEventMapper.selectList(new LambdaQueryWrapper<UsageEvent>()
                .eq(UsageEvent::getTenantId, tenantId)
                .ge(UsageEvent::getOccurredAt, today.withDayOfMonth(1).atStartOfDay()));
        AccountBalance balance = accountBalanceMapper.selectOne(new LambdaQueryWrapper<AccountBalance>()
                .eq(AccountBalance::getTenantId, tenantId)
                .last("LIMIT 1"));
        long todayCount = todayEvents.size();
        long todaySuccess = todayEvents.stream().filter(item -> item.getRequestStatus() == 1).count();
        DashboardSummaryVO vo = new DashboardSummaryVO();
        vo.setTodayRequestCount(todayCount);
        vo.setTodaySuccessRate(todayCount == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf(todaySuccess).divide(BigDecimal.valueOf(todayCount), 4, RoundingMode.HALF_UP));
        vo.setMonthAmount(monthEvents.stream().map(UsageEvent::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
        vo.setAvailableBalance(balance == null ? BigDecimal.ZERO : balance.getAvailableAmount());
        vo.setWarningStatus(balance == null ? 0 : balance.getStatus());
        vo.setAvgLatencyMs(todayEvents.isEmpty() ? 0 : (int) todayEvents.stream().mapToInt(UsageEvent::getLatencyMs).average().orElse(0));
        return vo;
    }

    @Override
    public UsageTrendVO summary(Long tenantId, UsageSummaryQuery query) {
        boolean hourDimension = "hour".equalsIgnoreCase(query.getDimension());
        LocalDate start = DateTimeUtils.parseDate(query.getStartDate());
        LocalDate end = DateTimeUtils.parseDate(query.getEndDate());
        Map<String, TrendAccumulator> map = new LinkedHashMap<>();
        if (hourDimension) {
            for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
                for (int hour = 0; hour < 24; hour++) {
                    map.put(date + " " + String.format("%02d:00", hour), new TrendAccumulator());
                }
            }
            usageSummaryHourMapper.selectList(new LambdaQueryWrapper<UsageSummaryHour>()
                            .eq(UsageSummaryHour::getTenantId, tenantId)
                            .eq(query.getAppId() != null, UsageSummaryHour::getAppId, query.getAppId())
                            .eq(StringUtils.isNotBlank(query.getModelCode()), UsageSummaryHour::getModelCode, query.getModelCode())
                            .between(UsageSummaryHour::getStatDate, start, end))
                    .forEach(item -> map.get(item.getStatDate() + " " + String.format("%02d:00", item.getStatHour()))
                            .merge(item.getRequestCount(), item.getSuccessCount(), item.getTotalTokens(), item.getTotalAmount()));
        } else {
            for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
                map.put(date.toString(), new TrendAccumulator());
            }
            usageSummaryDayMapper.selectList(new LambdaQueryWrapper<UsageSummaryDay>()
                            .eq(UsageSummaryDay::getTenantId, tenantId)
                            .eq(query.getAppId() != null, UsageSummaryDay::getAppId, query.getAppId())
                            .eq(StringUtils.isNotBlank(query.getModelCode()), UsageSummaryDay::getModelCode, query.getModelCode())
                            .between(UsageSummaryDay::getStatDate, start, end))
                    .forEach(item -> map.get(item.getStatDate().toString())
                            .merge(item.getRequestCount(), item.getSuccessCount(), item.getTotalTokens(), item.getTotalAmount()));
        }
        UsageTrendVO vo = new UsageTrendVO();
        vo.setXAxis(new ArrayList<>(map.keySet()));
        vo.setRequestCountSeries(map.values().stream().map(TrendAccumulator::requestCount).toList());
        vo.setTokenSeries(map.values().stream().map(TrendAccumulator::totalTokens).toList());
        vo.setAmountSeries(map.values().stream().map(TrendAccumulator::totalAmount).toList());
        vo.setSuccessRateSeries(map.values().stream().map(TrendAccumulator::successRate).toList());
        return vo;
    }

    @Override
    public PageResponse<UsageLogVO> logs(Long tenantId, UsageLogQuery query) {
        LambdaQueryWrapper<UsageEvent> wrapper = new LambdaQueryWrapper<UsageEvent>()
                .eq(UsageEvent::getTenantId, tenantId)
                .eq(query.getAppId() != null, UsageEvent::getAppId, query.getAppId())
                .eq(StringUtils.isNotBlank(query.getModelCode()), UsageEvent::getModelCode, query.getModelCode())
                .eq(query.getRequestStatus() != null, UsageEvent::getRequestStatus, query.getRequestStatus())
                .ge(StringUtils.isNotBlank(query.getStartTime()), UsageEvent::getOccurredAt, DateTimeUtils.parseDateTime(query.getStartTime()))
                .le(StringUtils.isNotBlank(query.getEndTime()), UsageEvent::getOccurredAt, DateTimeUtils.parseDateTime(query.getEndTime()))
                .orderByDesc(UsageEvent::getOccurredAt);
        Page<UsageEvent> page = usageEventMapper.selectPage(query.toPage(), wrapper);
        Map<Long, String> appNames = appClientMapper.selectBatchIds(page.getRecords().stream().map(UsageEvent::getAppId).distinct().toList())
                .stream()
                .collect(Collectors.toMap(AppClient::getId, AppClient::getAppName, (a, b) -> a));
        return PageResponse.<UsageLogVO>builder()
                .records(page.getRecords().stream().map(item -> toLogVO(item, appNames.get(item.getAppId()))).toList())
                .total(page.getTotal())
                .current(page.getCurrent())
                .size(page.getSize())
                .build();
    }

    @Override
    public UsageDetailVO detail(Long tenantId, Long id) {
        UsageEvent event = usageEventMapper.selectById(id);
        if (event == null || !tenantId.equals(event.getTenantId())) {
            throw new BusinessException(ErrorCodeEnum.PARAM_INVALID, "调用记录不存在");
        }
        AppClient app = appClientMapper.selectById(event.getAppId());
        ModelProvider provider = modelProviderMapper.selectById(event.getProviderId());
        UsageDetailVO vo = new UsageDetailVO();
        vo.setId(event.getId());
        vo.setRequestId(event.getRequestId());
        vo.setTraceId(event.getTraceId());
        vo.setAppName(app == null ? null : app.getAppName());
        vo.setProviderName(provider == null ? null : provider.getProviderName());
        vo.setModelCode(event.getModelCode());
        vo.setRequestStatus(event.getRequestStatus());
        vo.setErrorCode(event.getErrorCode());
        vo.setErrorMessage(event.getErrorMessage());
        vo.setInputTokens(event.getInputTokens());
        vo.setOutputTokens(event.getOutputTokens());
        vo.setTotalTokens(event.getTotalTokens());
        vo.setLatencyMs(event.getLatencyMs());
        vo.setTotalAmount(event.getTotalAmount());
        vo.setOccurredAt(DateTimeUtils.format(event.getOccurredAt()));
        return vo;
    }

    @Override
    public void saveUsageEvent(UsageEvent usageEvent) {
        usageEventMapper.insert(usageEvent);
    }

    private UsageLogVO toLogVO(UsageEvent entity, String appName) {
        UsageLogVO vo = new UsageLogVO();
        vo.setId(entity.getId());
        vo.setRequestId(entity.getRequestId());
        vo.setAppName(appName);
        vo.setModelCode(entity.getModelCode());
        vo.setRequestStatus(entity.getRequestStatus());
        vo.setInputTokens(entity.getInputTokens());
        vo.setOutputTokens(entity.getOutputTokens());
        vo.setTotalTokens(entity.getTotalTokens());
        vo.setLatencyMs(entity.getLatencyMs());
        vo.setTotalAmount(entity.getTotalAmount());
        vo.setOccurredAt(DateTimeUtils.format(entity.getOccurredAt()));
        return vo;
    }

    private static class TrendAccumulator {
        private long requestCount;
        private long successCount;
        private long totalTokens;
        private BigDecimal totalAmount = BigDecimal.ZERO;

        void merge(Long requestCount, Long successCount, Long totalTokens, BigDecimal totalAmount) {
            this.requestCount += requestCount == null ? 0 : requestCount;
            this.successCount += successCount == null ? 0 : successCount;
            this.totalTokens += totalTokens == null ? 0 : totalTokens;
            this.totalAmount = this.totalAmount.add(totalAmount == null ? BigDecimal.ZERO : totalAmount);
        }

        long requestCount() {
            return requestCount;
        }

        long totalTokens() {
            return totalTokens;
        }

        BigDecimal totalAmount() {
            return totalAmount;
        }

        BigDecimal successRate() {
            return requestCount == 0 ? BigDecimal.ZERO
                    : BigDecimal.valueOf(successCount).divide(BigDecimal.valueOf(requestCount), 4, RoundingMode.HALF_UP);
        }
    }
}
