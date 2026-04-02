package com.example.aigateway.modules.file.controller;

import com.example.aigateway.common.response.ApiResponse;
import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.common.security.SecurityUtils;
import com.example.aigateway.modules.file.dto.FileQuery;
import com.example.aigateway.modules.file.service.FileService;
import com.example.aigateway.modules.file.vo.FileUploadVO;
import com.example.aigateway.modules.file.vo.FileVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "Tenant-File")
@RestController
@RequestMapping("/api/tenant/files")
@RequiredArgsConstructor
public class TenantFileController {

    private final FileService fileService;

    @PostMapping("/upload")
    @PreAuthorize("@permissionChecker.hasPermission('tenant:file:upload')")
    public ApiResponse<FileUploadVO> upload(@RequestParam Long appId, @RequestPart("file") MultipartFile file) {
        return ApiResponse.success(fileService.upload(SecurityUtils.currentUser().getTenantId(),
                SecurityUtils.currentUser().getUserId(), appId, file));
    }

    @GetMapping
    @PreAuthorize("@permissionChecker.hasPermission('tenant:file:list')")
    public ApiResponse<PageResponse<FileVO>> page(FileQuery query) {
        return ApiResponse.success(fileService.page(SecurityUtils.currentUser().getTenantId(), query));
    }
}
