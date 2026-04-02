package com.example.aigateway.modules.billing.service;

import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.modules.billing.dto.BillingRecordQuery;
import com.example.aigateway.modules.billing.dto.MonthlyBillQuery;
import com.example.aigateway.modules.billing.entity.AccountBalance;
import com.example.aigateway.modules.billing.vo.BalanceVO;
import com.example.aigateway.modules.billing.vo.BillingRecordVO;
import com.example.aigateway.modules.billing.vo.MonthlyBillVO;
import com.example.aigateway.modules.billing.vo.RechargeRecordVO;
import com.example.aigateway.modules.usage.entity.UsageEvent;

public interface BillingService {

    PageResponse<MonthlyBillVO> bills(Long tenantId, MonthlyBillQuery query);

    MonthlyBillVO billDetail(Long tenantId, Long id);

    BalanceVO balance(Long tenantId);

    PageResponse<BillingRecordVO> billingRecords(Long tenantId, BillingRecordQuery query);

    PageResponse<RechargeRecordVO> rechargeRecords(Long tenantId, long current, long size);

    void settleUsageEvent(UsageEvent usageEvent);

    AccountBalance requireBalance(Long tenantId);
}
