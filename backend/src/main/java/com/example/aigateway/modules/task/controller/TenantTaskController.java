package com.example.aigateway.modules.task.controller;

import com.example.aigateway.common.response.ApiResponse;
import com.example.aigateway.common.response.PageResponse;
import com.example.aigateway.common.security.SecurityUtils;
import com.example.aigateway.modules.task.dto.TaskCreateRequest;
import com.example.aigateway.modules.task.dto.TaskQuery;
import com.example.aigateway.modules.task.service.TaskService;
import com.example.aigateway.modules.task.vo.TaskVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Tenant-Task")
@RestController
@RequestMapping("/api/tenant/tasks")
@RequiredArgsConstructor
public class TenantTaskController {

    private final TaskService taskService;

    @PostMapping
    @PreAuthorize("@permissionChecker.hasPermission('tenant:task:create')")
    public ApiResponse<TaskVO> create(@Valid @RequestBody TaskCreateRequest request) {
        return ApiResponse.success(taskService.create(SecurityUtils.currentUser().getTenantId(),
                SecurityUtils.currentUser().getUserId(), request));
    }

    @GetMapping
    @PreAuthorize("@permissionChecker.hasPermission('tenant:task:list')")
    public ApiResponse<PageResponse<TaskVO>> page(TaskQuery query) {
        return ApiResponse.success(taskService.page(SecurityUtils.currentUser().getTenantId(), query));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@permissionChecker.hasPermission('tenant:task:view')")
    public ApiResponse<TaskVO> detail(@PathVariable Long id) {
        return ApiResponse.success(taskService.detail(SecurityUtils.currentUser().getTenantId(), id));
    }

    @PostMapping("/{id}/retry")
    @PreAuthorize("@permissionChecker.hasPermission('tenant:task:retry')")
    public ApiResponse<Void> retry(@PathVariable Long id) {
        taskService.retry(SecurityUtils.currentUser().getTenantId(), SecurityUtils.currentUser().getUserId(), id);
        return ApiResponse.success();
    }
}
