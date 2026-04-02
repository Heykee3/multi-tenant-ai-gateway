package com.example.aigateway.common.response;

import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Collections;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> {

    private List<T> records;
    private Long total;
    private Long current;
    private Long size;

    public static <T> PageResponse<T> of(IPage<T> page) {
        return PageResponse.<T>builder()
                .records(page.getRecords())
                .total(page.getTotal())
                .current(page.getCurrent())
                .size(page.getSize())
                .build();
    }

    public static <T> PageResponse<T> empty(long current, long size) {
        return PageResponse.<T>builder()
                .records(Collections.emptyList())
                .total(0L)
                .current(current)
                .size(size)
                .build();
    }
}
