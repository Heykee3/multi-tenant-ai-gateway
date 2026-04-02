package com.example.aigateway.infrastructure.kafka;

import com.example.aigateway.modules.usage.service.impl.UsageEventConsumer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DefaultUsageEventPublisher implements UsageEventPublisher {

    private final KafkaTemplate<String, UsageEventMessage> kafkaTemplate;
    private final UsageEventConsumer usageEventConsumer;

    @Value("${app.usage.async-enabled:false}")
    private boolean asyncEnabled;

    @Value("${app.usage.topic}")
    private String topic;

    @Override
    public void publish(UsageEventMessage message) {
        if (!asyncEnabled) {
            usageEventConsumer.consume(message);
            return;
        }
        try {
            kafkaTemplate.send(topic, String.valueOf(message.getUsageEventId()), message);
        } catch (Exception exception) {
            log.warn("Publish usage event to kafka failed, fallback to sync: {}", exception.getMessage());
            usageEventConsumer.consume(message);
        }
    }
}
