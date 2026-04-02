package com.example.aigateway.modules.app.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.Data;

@Data
public class AppModelBindingUpdateRequest {

    @Valid
    @NotEmpty(message = "bindings不能为空")
    private List<AppModelBindingItemDTO> bindings;
}
