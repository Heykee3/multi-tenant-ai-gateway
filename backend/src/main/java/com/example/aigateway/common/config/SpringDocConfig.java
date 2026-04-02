package com.example.aigateway.common.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpringDocConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info().title("AI Gateway SaaS API").version("1.0.0"))
                .externalDocs(new ExternalDocumentation().description("Swagger UI"));
    }

    @Bean
    public GroupedOpenApi authGroup() {
        return GroupedOpenApi.builder().group("Auth").pathsToMatch("/api/auth/**").build();
    }

    @Bean
    public GroupedOpenApi platformTenantGroup() {
        return GroupedOpenApi.builder().group("Platform-Tenant").pathsToMatch("/api/platform/tenants/**").build();
    }

    @Bean
    public GroupedOpenApi platformProviderGroup() {
        return GroupedOpenApi.builder().group("Platform-Provider")
                .pathsToMatch("/api/platform/providers/**", "/api/platform/models/**")
                .build();
    }

    @Bean
    public GroupedOpenApi platformPricingGroup() {
        return GroupedOpenApi.builder().group("Platform-Pricing").pathsToMatch("/api/platform/pricing/**").build();
    }

    @Bean
    public GroupedOpenApi platformAuditGroup() {
        return GroupedOpenApi.builder().group("Platform-Audit").pathsToMatch("/api/platform/audits/**").build();
    }

    @Bean
    public GroupedOpenApi tenantAppGroup() {
        return GroupedOpenApi.builder().group("Tenant-App")
                .pathsToMatch("/api/tenant/dashboard/**", "/api/tenant/apps/**")
                .build();
    }

    @Bean
    public GroupedOpenApi tenantApiKeyGroup() {
        return GroupedOpenApi.builder().group("Tenant-ApiKey").pathsToMatch("/api/tenant/api-keys/**").build();
    }

    @Bean
    public GroupedOpenApi tenantUsageGroup() {
        return GroupedOpenApi.builder().group("Tenant-Usage").pathsToMatch("/api/tenant/usage/**").build();
    }

    @Bean
    public GroupedOpenApi tenantBillingGroup() {
        return GroupedOpenApi.builder().group("Tenant-Billing")
                .pathsToMatch("/api/tenant/bills/**", "/api/tenant/account/**", "/api/tenant/recharges/**")
                .build();
    }

    @Bean
    public GroupedOpenApi tenantFileGroup() {
        return GroupedOpenApi.builder().group("Tenant-File").pathsToMatch("/api/tenant/files/**").build();
    }

    @Bean
    public GroupedOpenApi tenantTaskGroup() {
        return GroupedOpenApi.builder().group("Tenant-Task").pathsToMatch("/api/tenant/tasks/**").build();
    }

    @Bean
    public GroupedOpenApi tenantUserGroup() {
        return GroupedOpenApi.builder().group("Tenant-User")
                .pathsToMatch("/api/tenant/users/**", "/api/tenant/roles/**")
                .build();
    }

    @Bean
    public GroupedOpenApi tenantAuditGroup() {
        return GroupedOpenApi.builder().group("Tenant-Audit").pathsToMatch("/api/tenant/audits/**").build();
    }

    @Bean
    public GroupedOpenApi openApiGroup() {
        return GroupedOpenApi.builder().group("OpenAPI").pathsToMatch("/openapi/v1/**").build();
    }
}
