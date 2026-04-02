package com.example.aigateway.modules.file.vo;

import lombok.Data;

@Data
public class FileUploadVO {

    private Long fileId;
    private String fileName;
    private Integer uploadStatus;
}
