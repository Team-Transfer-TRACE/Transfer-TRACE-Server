package org.sopt.trace.global.response;

import org.sopt.trace.global.code.ResultCode;

public record ApiResponse<T>(int status, String code, String message, T data) {
    public static <T> ApiResponse<T> success(ResultCode code, T data) {
        return new ApiResponse<>(
            code.getStatus().value(),
            code.toString(),
            code.getMessage(),
            data
        );
    }

    public static ApiResponse<Void> success(ResultCode code) {
        return success(code, null);
    }

    public static ApiResponse<Void> failure(ResultCode code) {
        return new ApiResponse<>(
            code.getStatus().value(),
            code.toString(),
            code.getMessage(),
            null
        );
    }

    public static ApiResponse<Void> failure(ResultCode code, String message) {
        return new ApiResponse<>(
            code.getStatus().value(),
            code.toString(),
            message,
            null
        );
    }
}
