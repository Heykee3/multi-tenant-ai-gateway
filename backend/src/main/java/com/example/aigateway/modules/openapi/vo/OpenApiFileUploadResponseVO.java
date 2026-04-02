package com.example.aigateway.modules.openapi.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class OpenApiFileUploadResponseVO {

    private String id;
    private String filename;
    private Long bytes;
    @JsonProperty("created_at")
    private Long createdAt;
}
