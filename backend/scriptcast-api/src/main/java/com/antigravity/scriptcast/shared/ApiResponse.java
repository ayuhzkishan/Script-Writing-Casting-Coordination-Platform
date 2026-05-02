package com.antigravity.scriptcast.shared;

import java.util.List;

public record ApiResponse<T>(
        T data,
        ApiMeta meta,
        List<ApiError> errors
) {
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(data, null, List.of());
    }

    public static <T> ApiResponse<T> success(T data, ApiMeta meta) {
        return new ApiResponse<>(data, meta, List.of());
    }

    public static <T> ApiResponse<T> error(List<ApiError> errors) {
        return new ApiResponse<>(null, null, errors);
    }

    public static <T> ApiResponse<T> error(ApiError error) {
        return new ApiResponse<>(null, null, List.of(error));
    }
}
