package com.example.aigateway.modules.provider.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("model_provider")
public class ModelProvider {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String providerCode;
    private String providerName;
    private Integer providerType;
    private String baseUrl;
    private String apiKeyEncrypted;
    private Integer enabled;
    private Integer healthStatus;
    private Integer timeoutMs;
    private String remark;
    private Long createdBy;
    private Long updatedBy;
    private Integer deleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
