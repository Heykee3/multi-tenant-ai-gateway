package com.example.aigateway.modules.usage.service.impl;

import com.example.aigateway.common.enums.ErrorCodeEnum;
import com.example.aigateway.infrastructure.kafka.UsageEventMessage;
import com.example.aigateway.modules.billing.service.BillingService;
import com.example.aigateway.modules.usage.entity.UsageEvent;
import com.example.aigateway.modules.usage.mapper.UsageEventMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UsageEventConsumer {

    private final UsageEventMapper usageEventMapper;
    private final BillingService billingService;

    @KafkaListener(topics = "${app.usage.topic}", autoStartup = "${APP_KAFKA_CONSUMER_ENABLED:false}")
    @Transactional(rollbackFor = Exception.class)
    public void listen(UsageEventMessage message) {
        consume(message);
    }

    @Transactional(rollbackFor = Exception.class)
    public void consume(UsageEventMessage message) {
        UsageEvent usageEvent = usageEventMapper.selectById(message.getUsageEventId());
        if (usageEvent == null || (usageEvent.getBillingStatus() != null && usageEvent.getBillingStatus() == 1)) {
            return;
        }
        try {
            billingService.settleUsageEvent(usageEvent);
        } catch (Exception exception) {
            log.error("Settle usage event failed, eventId={}", message.getUsageEventId(), exception);
            usageEvent.setBillingStatus(2);
            usageEvent.setErrorCode(String.valueOf(ErrorCodeEnum.ASYNC_TASK_FAILED.getCode()));
            usageEvent.setErrorMessage(exception.getMessage());
            usageEventMapper.updateById(usageEvent);
        }
    }
}
