package com.example.aigateway.modules.auth.vo;

import java.util.List;
import lombok.Data;

@Data
public class MenuVO {

    private Long id;
    private Long parentId;
    private String name;
    private String path;
    private String component;
    private String icon;
    private Integer sortOrder;
    private List<MenuVO> children;
}
