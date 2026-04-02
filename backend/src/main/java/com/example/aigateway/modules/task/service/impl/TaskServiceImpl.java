package com.example.aigateway.modules.task.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.aigateway.common.enums.ErrorCodeEnum;
import com.example.aigateway.common.exception.BusinessException;
import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.common.util.DateTimeUtils;
import com.example.aigateway.modules.audit.service.AuditService;
import com.example.aigateway.modules.file.entity.FileObject;
import com.example.aigateway.modules.file.mapper.FileObjectMapper;
import com.example.aigateway.modules.file.service.FileService;
import com.example.aigateway.modules.task.dto.TaskCreateRequest;
import com.example.aigateway.modules.task.dto.TaskQuery;
import com.example.aigateway.modules.task.entity.IngestTask;
import com.example.aigateway.modules.task.mapper.IngestTaskMapper;
import com.example.aigateway.modules.task.service.TaskService;
import com.example.aigateway.modules.task.vo.TaskVO;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final IngestTaskMapper ingestTaskMapper;
    private final FileObjectMapper fileObjectMapper;
    private final FileService fileService;
    private final AuditService auditService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TaskVO create(Long tenantId, Long operatorId, TaskCreateRequest request) {
        FileObject file = fileService.requireTenantFile(tenantId, request.getFileId());
        IngestTask task = new IngestTask();
        task.setTenantId(tenantId);
        task.setAppId(file.getAppId());
        task.setFileId(file.getId());
        task.setTaskType(request.getTaskType());
        task.setStatus(1);
        task.setRetryCount(0);
        task.setMaxRetryCount(3);
        task.setCreatedBy(operatorId);
        ingestTaskMapper.insert(task);
        processTask(task, file);
        TaskVO vo = toVO(task, file.getFileName());
        auditService.record(tenantId, operatorId, null, "TASK", "CREATE", "task", String.valueOf(task.getId()), true, null, request, vo);
        return vo;
    }

    @Override
    public PageResponse<TaskVO> page(Long tenantId, TaskQuery query) {
        Page<IngestTask> page = ingestTaskMapper.selectPage(query.toPage(), new LambdaQueryWrapper<IngestTask>()
                .eq(IngestTask::getTenantId, tenantId)
                .eq(query.getAppId() != null, IngestTask::getAppId, query.getAppId())
                .eq(query.getStatus() != null, IngestTask::getStatus, query.getStatus())
                .orderByDesc(IngestTask::getCreatedAt));
        Map<Long, String> fileNames = fileObjectMapper.selectBatchIds(page.getRecords().stream().map(IngestTask::getFileId).distinct().toList())
                .stream()
                .collect(Collectors.toMap(FileObject::getId, FileObject::getFileName, (a, b) -> a));
        List<TaskVO> records = page.getRecords().stream().map(item -> toVO(item, fileNames.get(item.getFileId()))).toList();
        return PageResponse.<TaskVO>builder()
                .records(records)
                .total(page.getTotal())
                .current(page.getCurrent())
                .size(page.getSize())
                .build();
    }

    @Override
    public TaskVO detail(Long tenantId, Long id) {
        IngestTask task = requireTask(tenantId, id);
        FileObject file = fileObjectMapper.selectById(task.getFileId());
        return toVO(task, file == null ? null : file.getFileName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void retry(Long tenantId, Long operatorId, Long id) {
        IngestTask task = requireTask(tenantId, id);
        FileObject file = fileObjectMapper.selectById(task.getFileId());
        if (file == null) {
            throw new BusinessException(ErrorCodeEnum.PARAM_INVALID, "文件不存在");
        }
        if (task.getStatus() == null || task.getStatus() != 4) {
            throw new BusinessException(ErrorCodeEnum.PARAM_INVALID, "仅失败任务允许重试");
        }
        if (task.getRetryCount() != null && task.getMaxRetryCount() != null
                && task.getRetryCount() >= task.getMaxRetryCount()) {
            throw new BusinessException(ErrorCodeEnum.PARAM_INVALID, "任务重试次数已达上限");
        }
        task.setRetryCount(task.getRetryCount() + 1);
        task.setStatus(1);
        task.setErrorMessage(null);
        task.setStartedAt(null);
        task.setFinishedAt(null);
        ingestTaskMapper.updateById(task);
        processTask(task, file);
        auditService.record(tenantId, operatorId, null, "TASK", "RETRY", "task", String.valueOf(task.getId()), true, null, null, null);
    }

    private IngestTask requireTask(Long tenantId, Long id) {
        IngestTask task = ingestTaskMapper.selectById(id);
        if (task == null || !tenantId.equals(task.getTenantId())) {
            throw new BusinessException(ErrorCodeEnum.PARAM_INVALID, "任务不存在");
        }
        return task;
    }

    private void processTask(IngestTask task, FileObject file) {
        try {
            task.setStatus(2);
            task.setStartedAt(LocalDateTime.now());
            ingestTaskMapper.updateById(task);
            file.setUploadStatus(2);
            fileObjectMapper.updateById(file);

            task.setStatus(3);
            task.setFinishedAt(LocalDateTime.now());
            task.setResultSummary("Mock 解析完成");
            ingestTaskMapper.updateById(task);
            file.setUploadStatus(3);
            fileObjectMapper.updateById(file);
        } catch (Exception exception) {
            task.setStatus(4);
            task.setErrorMessage(exception.getMessage());
            task.setFinishedAt(LocalDateTime.now());
            ingestTaskMapper.updateById(task);
            file.setUploadStatus(4);
            fileObjectMapper.updateById(file);
        }
    }

    private TaskVO toVO(IngestTask task, String fileName) {
        TaskVO vo = new TaskVO();
        vo.setId(task.getId());
        vo.setFileId(task.getFileId());
        vo.setFileName(fileName);
        vo.setTaskType(task.getTaskType());
        vo.setStatus(task.getStatus());
        vo.setRetryCount(task.getRetryCount());
        vo.setErrorMessage(task.getErrorMessage());
        vo.setResultSummary(task.getResultSummary());
        vo.setStartedAt(DateTimeUtils.format(task.getStartedAt()));
        vo.setFinishedAt(DateTimeUtils.format(task.getFinishedAt()));
        vo.setCreatedAt(DateTimeUtils.format(task.getCreatedAt()));
        return vo;
    }
}
