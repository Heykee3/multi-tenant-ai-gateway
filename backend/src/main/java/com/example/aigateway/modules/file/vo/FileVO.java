package com.example.aigateway.modules.file.vo;

import lombok.Data;

@Data
public class FileVO {

    private Long id;
    private Long appId;
    private String fileName;
    private String contentType;
    private Long fileSize;
    private Integer uploadStatus;
    private String createdAt;
}
