package com.voice.common.api;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 统一返回。code 为 0 表示成功，其他值是业务错误码。
 *
 * @author scx
 */
@Schema(description = "统一返回")
public record ApiResponse<T>(
        @Schema(description = "业务码。0 表示成功", example = "0")
        int code,
        @Schema(description = "说明", example = "ok")
        String message,
        @Schema(description = "业务数据")
        T data,
        @Schema(description = "请求编号，便于对照日志", example = "req-1")
        String requestId
) {
    public static <T> ApiResponse<T> ok(T data, String requestId) {
        return new ApiResponse<>(0, "ok", data, requestId);
    }

    public static ApiResponse<Void> fail(int code, String message, String requestId) {
        return new ApiResponse<>(code, message, null, requestId);
    }
}
