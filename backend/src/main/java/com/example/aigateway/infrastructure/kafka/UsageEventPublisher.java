package com.example.aigateway.infrastructure.kafka;

public interface UsageEventPublisher {

    void publish(UsageEventMessage message);
}
