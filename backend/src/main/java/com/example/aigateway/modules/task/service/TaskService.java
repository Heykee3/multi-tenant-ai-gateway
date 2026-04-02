package com.example.aigateway.modules.task.service;

import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.modules.task.dto.TaskCreateRequest;
import com.example.aigateway.modules.task.dto.TaskQuery;
import com.example.aigateway.modules.task.vo.TaskVO;

public interface TaskService {

    TaskVO create(Long tenantId, Long operatorId, TaskCreateRequest request);

    PageResponse<TaskVO> page(Long tenantId, TaskQuery query);

    TaskVO detail(Long tenantId, Long id);

    void retry(Long tenantId, Long operatorId, Long id);
}
