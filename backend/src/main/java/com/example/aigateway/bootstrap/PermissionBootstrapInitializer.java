package com.example.aigateway.bootstrap;

import com.example.aigateway.modules.role.service.RolePermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
@RequiredArgsConstructor
public class PermissionBootstrapInitializer implements ApplicationRunner {

    private final RolePermissionService rolePermissionService;

    @Override
    public void run(ApplicationArguments args) {
        rolePermissionService.initializePermissions();
    }
}
