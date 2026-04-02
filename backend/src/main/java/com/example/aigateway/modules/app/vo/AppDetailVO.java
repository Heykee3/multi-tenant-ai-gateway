package com.example.aigateway.modules.app.vo;

import java.util.List;
import lombok.Data;

@Data
public class AppDetailVO {

    private AppVO appInfo;
    private List<AppModelBindingVO> bindings;
}
