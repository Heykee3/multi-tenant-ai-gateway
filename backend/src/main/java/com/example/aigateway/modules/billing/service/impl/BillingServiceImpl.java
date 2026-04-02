package com.example.aigateway.modules.billing.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.aigateway.common.enums.ErrorCodeEnum;
import com.example.aigateway.common.exception.BusinessException;
import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.common.util.CodeGenerator;
import com.example.aigateway.common.util.DateTimeUtils;
import com.example.aigateway.modules.billing.dto.BillingRecordQuery;
import com.example.aigateway.modules.billing.dto.MonthlyBillQuery;
import com.example.aigateway.modules.billing.entity.AccountBalance;
import com.example.aigateway.modules.billing.entity.BillingRecord;
import com.example.aigateway.modules.billing.entity.MonthlyBill;
import com.example.aigateway.modules.billing.entity.RechargeRecord;
import com.example.aigateway.modules.billing.mapper.AccountBalanceMapper;
import com.example.aigateway.modules.billing.mapper.BillingRecordMapper;
import com.example.aigateway.modules.billing.mapper.MonthlyBillMapper;
import com.example.aigateway.modules.billing.mapper.RechargeRecordMapper;
import com.example.aigateway.modules.billing.service.BillingService;
import com.example.aigateway.modules.billing.vo.BalanceVO;
import com.example.aigateway.modules.billing.vo.BillingRecordVO;
import com.example.aigateway.modules.billing.vo.MonthlyBillVO;
import com.example.aigateway.modules.billing.vo.RechargeRecordVO;
import com.example.aigateway.modules.usage.entity.UsageEvent;
import com.example.aigateway.modules.usage.entity.UsageSummaryDay;
import com.example.aigateway.modules.usage.entity.UsageSummaryHour;
import com.example.aigateway.modules.usage.mapper.UsageEventMapper;
import com.example.aigateway.modules.usage.mapper.UsageSummaryDayMapper;
import com.example.aigateway.modules.usage.mapper.UsageSummaryHourMapper;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BillingServiceImpl implements BillingService {

    private final MonthlyBillMapper monthlyBillMapper;
    private final AccountBalanceMapper accountBalanceMapper;
    private final BillingRecordMapper billingRecordMapper;
    private final RechargeRecordMapper rechargeRecordMapper;
    private final UsageSummaryHourMapper usageSummaryHourMapper;
    private final UsageSummaryDayMapper usageSummaryDayMapper;
    private final UsageEventMapper usageEventMapper;

    @Override
    public PageResponse<MonthlyBillVO> bills(Long tenantId, MonthlyBillQuery query) {
        LambdaQueryWrapper<MonthlyBill> wrapper = new LambdaQueryWrapper<MonthlyBill>()
                .eq(MonthlyBill::getTenantId, tenantId)
                .eq(query.getStatus() != null, MonthlyBill::getStatus, query.getStatus())
                .eq(query.getBillMonth() != null && !query.getBillMonth().isBlank(), MonthlyBill::getBillMonth, query.getBillMonth())
                .orderByDesc(MonthlyBill::getBillMonth);
        Page<MonthlyBill> page = monthlyBillMapper.selectPage(query.toPage(), wrapper);
        return PageResponse.<MonthlyBillVO>builder()
                .records(page.getRecords().stream().map(this::toBillVO).toList())
                .total(page.getTotal())
                .current(page.getCurrent())
                .size(page.getSize())
                .build();
    }

    @Override
    public MonthlyBillVO billDetail(Long tenantId, Long id) {
        MonthlyBill bill = monthlyBillMapper.selectById(id);
        if (bill == null || !tenantId.equals(bill.getTenantId())) {
            throw new BusinessException(ErrorCodeEnum.PARAM_INVALID, "账单不存在");
        }
        return toBillVO(bill);
    }

    @Override
    public BalanceVO balance(Long tenantId) {
        return toBalanceVO(requireBalance(tenantId));
    }

    @Override
    public PageResponse<BillingRecordVO> billingRecords(Long tenantId, BillingRecordQuery query) {
        Page<BillingRecord> page = billingRecordMapper.selectPage(query.toPage(), new LambdaQueryWrapper<BillingRecord>()
                .eq(BillingRecord::getTenantId, tenantId)
                .eq(query.getBizType() != null, BillingRecord::getBizType, query.getBizType())
                .orderByDesc(BillingRecord::getCreatedAt));
        return PageResponse.<BillingRecordVO>builder()
                .records(page.getRecords().stream().map(this::toBillingRecordVO).toList())
                .total(page.getTotal())
                .current(page.getCurrent())
                .size(page.getSize())
                .build();
    }

    @Override
    public PageResponse<RechargeRecordVO> rechargeRecords(Long tenantId, long current, long size) {
        Page<RechargeRecord> page = rechargeRecordMapper.selectPage(Page.of(current, size), new LambdaQueryWrapper<RechargeRecord>()
                .eq(RechargeRecord::getTenantId, tenantId)
                .orderByDesc(RechargeRecord::getCreatedAt));
        return PageResponse.<RechargeRecordVO>builder()
                .records(page.getRecords().stream().map(this::toRechargeVO).toList())
                .total(page.getTotal())
                .current(page.getCurrent())
                .size(page.getSize())
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void settleUsageEvent(UsageEvent usageEvent) {
        if (usageEvent.getBillingStatus() != null && usageEvent.getBillingStatus() == 1) {
            return;
        }
        upsertHourlySummary(usageEvent);
        upsertDailySummary(usageEvent);
        if (usageEvent.getTotalAmount() != null && usageEvent.getTotalAmount().compareTo(BigDecimal.ZERO) > 0) {
            AccountBalance balance = requireBalance(usageEvent.getTenantId());
            BigDecimal before = balance.getAvailableAmount();
            BigDecimal after = before.subtract(usageEvent.getTotalAmount());
            balance.setAvailableAmount(after);
            balance.setTotalConsumed(balance.getTotalConsumed().add(usageEvent.getTotalAmount()));
            balance.setStatus(after.compareTo(balance.getWarningThreshold()) <= 0 ? 2 : 1);
            accountBalanceMapper.updateById(balance);

            BillingRecord record = new BillingRecord();
            record.setTenantId(usageEvent.getTenantId());
            record.setBillNo(CodeGenerator.generateBillNo("BR"));
            record.setBizType(1);
            record.setBizId(String.valueOf(usageEvent.getId()));
            record.setChangeAmount(usageEvent.getTotalAmount().negate());
            record.setBalanceBefore(before);
            record.setBalanceAfter(after);
            record.setCurrency("CNY");
            record.setStatus(1);
            record.setRemark("模型调用扣费");
            billingRecordMapper.insert(record);
        }
        upsertMonthlyBill(usageEvent);
        usageEvent.setBillingStatus(1);
        usageEventMapper.updateById(usageEvent);
    }

    @Override
    public AccountBalance requireBalance(Long tenantId) {
        AccountBalance balance = accountBalanceMapper.selectOne(new LambdaQueryWrapper<AccountBalance>()
                .eq(AccountBalance::getTenantId, tenantId)
                .last("LIMIT 1"));
        if (balance == null) {
            balance = new AccountBalance();
            balance.setTenantId(tenantId);
            balance.setCurrency("CNY");
            balance.setAvailableAmount(BigDecimal.ZERO);
            balance.setFrozenAmount(BigDecimal.ZERO);
            balance.setTotalRecharged(BigDecimal.ZERO);
            balance.setTotalConsumed(BigDecimal.ZERO);
            balance.setWarningThreshold(BigDecimal.ZERO);
            balance.setStatus(1);
            balance.setVersion(0);
            accountBalanceMapper.insert(balance);
        }
        return balance;
    }

    private void upsertHourlySummary(UsageEvent event) {
        LocalDateTime occurredAt = event.getOccurredAt();
        UsageSummaryHour summary = usageSummaryHourMapper.selectOne(new LambdaQueryWrapper<UsageSummaryHour>()
                .eq(UsageSummaryHour::getTenantId, event.getTenantId())
                .eq(UsageSummaryHour::getAppId, event.getAppId())
                .eq(UsageSummaryHour::getModelCode, event.getModelCode())
                .eq(UsageSummaryHour::getStatDate, occurredAt.toLocalDate())
                .eq(UsageSummaryHour::getStatHour, occurredAt.getHour())
                .last("LIMIT 1"));
        if (summary == null) {
            summary = new UsageSummaryHour();
            summary.setTenantId(event.getTenantId());
            summary.setAppId(event.getAppId());
            summary.setProviderId(event.getProviderId());
            summary.setModelCode(event.getModelCode());
            summary.setStatDate(occurredAt.toLocalDate());
            summary.setStatHour(occurredAt.getHour());
            summary.setRequestCount(0L);
            summary.setSuccessCount(0L);
            summary.setFailedCount(0L);
            summary.setInputTokens(0L);
            summary.setOutputTokens(0L);
            summary.setTotalTokens(0L);
            summary.setTotalAmount(BigDecimal.ZERO);
            summary.setAvgLatencyMs(0);
            usageSummaryHourMapper.insert(summary);
        }
        long beforeCount = summary.getRequestCount();
        summary.setRequestCount(beforeCount + 1);
        summary.setSuccessCount(summary.getSuccessCount() + (event.getRequestStatus() == 1 ? 1 : 0));
        summary.setFailedCount(summary.getFailedCount() + (event.getRequestStatus() == 1 ? 0 : 1));
        summary.setInputTokens(summary.getInputTokens() + event.getInputTokens());
        summary.setOutputTokens(summary.getOutputTokens() + event.getOutputTokens());
        summary.setTotalTokens(summary.getTotalTokens() + event.getTotalTokens());
        summary.setTotalAmount(summary.getTotalAmount().add(event.getTotalAmount()));
        summary.setAvgLatencyMs((int) ((summary.getAvgLatencyMs() * beforeCount + event.getLatencyMs()) / summary.getRequestCount()));
        usageSummaryHourMapper.updateById(summary);
    }

    private void upsertDailySummary(UsageEvent event) {
        LocalDate statDate = event.getOccurredAt().toLocalDate();
        UsageSummaryDay summary = usageSummaryDayMapper.selectOne(new LambdaQueryWrapper<UsageSummaryDay>()
                .eq(UsageSummaryDay::getTenantId, event.getTenantId())
                .eq(UsageSummaryDay::getAppId, event.getAppId())
                .eq(UsageSummaryDay::getModelCode, event.getModelCode())
                .eq(UsageSummaryDay::getStatDate, statDate)
                .last("LIMIT 1"));
        if (summary == null) {
            summary = new UsageSummaryDay();
            summary.setTenantId(event.getTenantId());
            summary.setAppId(event.getAppId());
            summary.setProviderId(event.getProviderId());
            summary.setModelCode(event.getModelCode());
            summary.setStatDate(statDate);
            summary.setRequestCount(0L);
            summary.setSuccessCount(0L);
            summary.setFailedCount(0L);
            summary.setInputTokens(0L);
            summary.setOutputTokens(0L);
            summary.setTotalTokens(0L);
            summary.setTotalAmount(BigDecimal.ZERO);
            summary.setAvgLatencyMs(0);
            usageSummaryDayMapper.insert(summary);
        }
        long beforeCount = summary.getRequestCount();
        summary.setRequestCount(beforeCount + 1);
        summary.setSuccessCount(summary.getSuccessCount() + (event.getRequestStatus() == 1 ? 1 : 0));
        summary.setFailedCount(summary.getFailedCount() + (event.getRequestStatus() == 1 ? 0 : 1));
        summary.setInputTokens(summary.getInputTokens() + event.getInputTokens());
        summary.setOutputTokens(summary.getOutputTokens() + event.getOutputTokens());
        summary.setTotalTokens(summary.getTotalTokens() + event.getTotalTokens());
        summary.setTotalAmount(summary.getTotalAmount().add(event.getTotalAmount()));
        summary.setAvgLatencyMs((int) ((summary.getAvgLatencyMs() * beforeCount + event.getLatencyMs()) / summary.getRequestCount()));
        usageSummaryDayMapper.updateById(summary);
    }

    private void upsertMonthlyBill(UsageEvent event) {
        String month = event.getOccurredAt().toLocalDate().toString().substring(0, 7);
        MonthlyBill bill = monthlyBillMapper.selectOne(new LambdaQueryWrapper<MonthlyBill>()
                .eq(MonthlyBill::getTenantId, event.getTenantId())
                .eq(MonthlyBill::getBillMonth, month)
                .last("LIMIT 1"));
        if (bill == null) {
            bill = new MonthlyBill();
            bill.setTenantId(event.getTenantId());
            bill.setBillMonth(month);
            bill.setRequestCount(0L);
            bill.setInputTokens(0L);
            bill.setOutputTokens(0L);
            bill.setTotalTokens(0L);
            bill.setTotalAmount(BigDecimal.ZERO);
            bill.setDiscountAmount(BigDecimal.ZERO);
            bill.setPayableAmount(BigDecimal.ZERO);
            bill.setPaidAmount(BigDecimal.ZERO);
            bill.setStatus(1);
            bill.setGeneratedAt(LocalDateTime.now());
            monthlyBillMapper.insert(bill);
        }
        bill.setRequestCount(bill.getRequestCount() + 1);
        bill.setInputTokens(bill.getInputTokens() + event.getInputTokens());
        bill.setOutputTokens(bill.getOutputTokens() + event.getOutputTokens());
        bill.setTotalTokens(bill.getTotalTokens() + event.getTotalTokens());
        bill.setTotalAmount(bill.getTotalAmount().add(event.getTotalAmount()));
        bill.setPayableAmount(bill.getTotalAmount().subtract(bill.getDiscountAmount()));
        monthlyBillMapper.updateById(bill);
    }

    private MonthlyBillVO toBillVO(MonthlyBill bill) {
        MonthlyBillVO vo = new MonthlyBillVO();
        vo.setId(bill.getId());
        vo.setBillMonth(bill.getBillMonth());
        vo.setRequestCount(bill.getRequestCount());
        vo.setTotalTokens(bill.getTotalTokens());
        vo.setTotalAmount(bill.getTotalAmount());
        vo.setDiscountAmount(bill.getDiscountAmount());
        vo.setPayableAmount(bill.getPayableAmount());
        vo.setPaidAmount(bill.getPaidAmount());
        vo.setStatus(bill.getStatus());
        vo.setGeneratedAt(DateTimeUtils.format(bill.getGeneratedAt()));
        return vo;
    }

    private BalanceVO toBalanceVO(AccountBalance balance) {
        BalanceVO vo = new BalanceVO();
        vo.setAvailableAmount(balance.getAvailableAmount());
        vo.setFrozenAmount(balance.getFrozenAmount());
        vo.setWarningThreshold(balance.getWarningThreshold());
        vo.setStatus(balance.getStatus());
        return vo;
    }

    private BillingRecordVO toBillingRecordVO(BillingRecord record) {
        BillingRecordVO vo = new BillingRecordVO();
        vo.setId(record.getId());
        vo.setBillNo(record.getBillNo());
        vo.setBizType(record.getBizType());
        vo.setChangeAmount(record.getChangeAmount());
        vo.setBalanceBefore(record.getBalanceBefore());
        vo.setBalanceAfter(record.getBalanceAfter());
        vo.setStatus(record.getStatus());
        vo.setCreatedAt(DateTimeUtils.format(record.getCreatedAt()));
        return vo;
    }

    private RechargeRecordVO toRechargeVO(RechargeRecord record) {
        RechargeRecordVO vo = new RechargeRecordVO();
        vo.setId(record.getId());
        vo.setRechargeNo(record.getRechargeNo());
        vo.setAmount(record.getAmount());
        vo.setCurrency(record.getCurrency());
        vo.setChannel(record.getChannel());
        vo.setStatus(record.getStatus());
        vo.setCreatedAt(DateTimeUtils.format(record.getCreatedAt()));
        return vo;
    }
}
