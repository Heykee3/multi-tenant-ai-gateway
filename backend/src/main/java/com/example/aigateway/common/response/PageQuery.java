package com.example.aigateway.common.response;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;

@Data
public class PageQuery {

    private Long current = 1L;
    private Long size = 20L;

    public <T> Page<T> toPage() {
        return Page.of(current == null ? 1L : current, size == null ? 20L : size);
    }
}
