package com.example.aigateway.modules.file.service;

import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.modules.file.dto.FileQuery;
import com.example.aigateway.modules.file.entity.FileObject;
import com.example.aigateway.modules.file.vo.FileUploadVO;
import com.example.aigateway.modules.file.vo.FileVO;
import com.example.aigateway.modules.openapi.vo.OpenApiFileUploadResponseVO;
import org.springframework.web.multipart.MultipartFile;

public interface FileService {

    FileUploadVO upload(Long tenantId, Long operatorId, Long appId, MultipartFile file);

    PageResponse<FileVO> page(Long tenantId, FileQuery query);

    FileObject requireTenantFile(Long tenantId, Long fileId);

    OpenApiFileUploadResponseVO openApiUpload(Long tenantId, Long appId, MultipartFile file);
}
