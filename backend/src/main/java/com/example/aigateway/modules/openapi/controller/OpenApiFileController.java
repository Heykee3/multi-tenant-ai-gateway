package com.example.aigateway.modules.openapi.controller;

import com.example.aigateway.modules.openapi.service.OpenApiGatewayService;
import com.example.aigateway.modules.openapi.vo.OpenApiFileUploadResponseVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "OpenAPI")
@RestController
@RequestMapping("/openapi/v1")
@RequiredArgsConstructor
public class OpenApiFileController {

    private final OpenApiGatewayService openApiGatewayService;

    @PostMapping("/files")
    public OpenApiFileUploadResponseVO upload(@RequestParam(required = false) String purpose,
                                              @RequestPart("file") MultipartFile file) {
        return openApiGatewayService.uploadFile(purpose, file);
    }
}
