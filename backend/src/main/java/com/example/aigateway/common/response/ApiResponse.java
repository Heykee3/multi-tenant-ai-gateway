package com.example.aigateway.common.response;

import com.example.aigateway.common.context.RequestContextHolder;
import com.example.aigateway.common.enums.ErrorCodeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {

    private Integer code;
    private String message;
    private T data;
    private String requestId;

    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .code(ErrorCodeEnum.SUCCESS.getCode())
                .message(ErrorCodeEnum.SUCCESS.getMessage())
                .data(data)
                .requestId(RequestContextHolder.getRequestId())
                .build();
    }

    public static <T> ApiResponse<T> success() {
        return success(null);
    }

    public static <T> ApiResponse<T> failure(ErrorCodeEnum errorCode) {
        return failure(errorCode.getCode(), errorCode.getMessage());
    }

    public static <T> ApiResponse<T> failure(Integer code, String message) {
        return ApiResponse.<T>builder()
                .code(code)
                .message(message)
                .requestId(RequestContextHolder.getRequestId())
                .build();
    }
}
