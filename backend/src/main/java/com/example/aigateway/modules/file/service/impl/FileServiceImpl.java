package com.example.aigateway.modules.file.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.aigateway.common.enums.ErrorCodeEnum;
import com.example.aigateway.common.exception.BusinessException;
import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.common.util.CodeGenerator;
import com.example.aigateway.common.util.DateTimeUtils;
import com.example.aigateway.infrastructure.minio.MinioStorageService;
import com.example.aigateway.modules.app.service.AppService;
import com.example.aigateway.modules.audit.service.AuditService;
import com.example.aigateway.modules.file.dto.FileQuery;
import com.example.aigateway.modules.file.entity.FileObject;
import com.example.aigateway.modules.file.mapper.FileObjectMapper;
import com.example.aigateway.modules.file.service.FileService;
import com.example.aigateway.modules.file.vo.FileUploadVO;
import com.example.aigateway.modules.file.vo.FileVO;
import com.example.aigateway.modules.openapi.vo.OpenApiFileUploadResponseVO;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final FileObjectMapper fileObjectMapper;
    private final MinioStorageService minioStorageService;
    private final AppService appService;
    private final AuditService auditService;

    @Value("${app.minio.bucket}")
    private String bucket;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FileUploadVO upload(Long tenantId, Long operatorId, Long appId, MultipartFile file) {
        appService.requireTenantApp(tenantId, appId);
        FileObject entity = persistFile(tenantId, operatorId, appId, file);
        FileUploadVO vo = new FileUploadVO();
        vo.setFileId(entity.getId());
        vo.setFileName(entity.getFileName());
        vo.setUploadStatus(entity.getUploadStatus());
        auditService.record(tenantId, operatorId, null, "FILE", "UPLOAD", "file", String.valueOf(entity.getId()), true, null, null, vo);
        return vo;
    }

    @Override
    public PageResponse<FileVO> page(Long tenantId, FileQuery query) {
        Page<FileObject> page = fileObjectMapper.selectPage(query.toPage(), new LambdaQueryWrapper<FileObject>()
                .eq(FileObject::getTenantId, tenantId)
                .eq(query.getAppId() != null, FileObject::getAppId, query.getAppId())
                .eq(query.getUploadStatus() != null, FileObject::getUploadStatus, query.getUploadStatus())
                .orderByDesc(FileObject::getCreatedAt));
        List<FileVO> records = page.getRecords().stream().map(this::toVO).toList();
        return PageResponse.<FileVO>builder()
                .records(records)
                .total(page.getTotal())
                .current(page.getCurrent())
                .size(page.getSize())
                .build();
    }

    @Override
    public FileObject requireTenantFile(Long tenantId, Long fileId) {
        FileObject file = fileObjectMapper.selectById(fileId);
        if (file == null || !tenantId.equals(file.getTenantId())) {
            throw new BusinessException(ErrorCodeEnum.PARAM_INVALID, "文件不存在");
        }
        return file;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OpenApiFileUploadResponseVO openApiUpload(Long tenantId, Long appId, MultipartFile file) {
        FileObject entity = persistFile(tenantId, null, appId, file);
        OpenApiFileUploadResponseVO vo = new OpenApiFileUploadResponseVO();
        vo.setId(String.valueOf(entity.getId()));
        vo.setFilename(entity.getFileName());
        vo.setBytes(entity.getFileSize());
        vo.setCreatedAt(DateTimeUtils.toEpochSecond(entity.getCreatedAt()));
        return vo;
    }

    private FileObject persistFile(Long tenantId, Long operatorId, Long appId, MultipartFile file) {
        try {
            byte[] bytes = file.getBytes();
            String objectKey = CodeGenerator.generateObjectKey(file.getOriginalFilename());
            minioStorageService.putObject(objectKey, new ByteArrayInputStream(bytes), bytes.length, file.getContentType());
            FileObject entity = new FileObject();
            entity.setTenantId(tenantId);
            entity.setAppId(appId);
            entity.setBucketName(bucket);
            entity.setObjectKey(objectKey);
            entity.setFileName(file.getOriginalFilename());
            entity.setContentType(file.getContentType());
            entity.setFileSize(file.getSize());
            entity.setMd5(DigestUtils.md5DigestAsHex(bytes));
            entity.setUploadStatus(1);
            entity.setStorageProvider("MINIO");
            entity.setCreatedBy(operatorId);
            fileObjectMapper.insert(entity);
            return entity;
        } catch (IOException exception) {
            throw new BusinessException(ErrorCodeEnum.SYSTEM_ERROR, "文件处理失败");
        }
    }

    private FileVO toVO(FileObject entity) {
        FileVO vo = new FileVO();
        vo.setId(entity.getId());
        vo.setAppId(entity.getAppId());
        vo.setFileName(entity.getFileName());
        vo.setContentType(entity.getContentType());
        vo.setFileSize(entity.getFileSize());
        vo.setUploadStatus(entity.getUploadStatus());
        vo.setCreatedAt(DateTimeUtils.format(entity.getCreatedAt()));
        return vo;
    }
}
