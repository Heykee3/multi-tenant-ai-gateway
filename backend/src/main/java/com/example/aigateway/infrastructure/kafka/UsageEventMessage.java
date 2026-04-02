package com.example.aigateway.infrastructure.kafka;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsageEventMessage implements Serializable {

    private Long usageEventId;
}
