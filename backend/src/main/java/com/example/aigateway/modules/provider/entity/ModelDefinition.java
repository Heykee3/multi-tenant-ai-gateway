package com.example.aigateway.modules.provider.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("model_definition")
public class ModelDefinition {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long providerId;
    private String modelCode;
    private String modelName;
    private Integer modelType;
    private Integer contextWindow;
    private Integer maxOutputTokens;
    private Integer enabled;
    private String remark;
    private Long createdBy;
    private Long updatedBy;
    private Integer deleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
