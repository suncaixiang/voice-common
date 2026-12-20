package com.voice.infrastructure.web;

import com.voice.common.api.ApiResponse;
import com.voice.common.error.BizException;
import com.voice.common.error.NumericHintException;
import java.util.Map;
import com.voice.common.error.ErrorCode;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.redisson.client.RedisException;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 把异常转成统一的失败响应。
 *
 * @author scx
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 只返回业务明确公开的数字提示，禁止缓存用户状态。 */
    @ExceptionHandler(NumericHintException.class)
    public ResponseEntity<ApiResponse<Map<String, Integer>>> hint(NumericHintException ex) {
        ErrorCode code = ex.errorCode();
        return ResponseEntity.status(code.httpStatus()).cacheControl(CacheControl.noStore())
                .body(new ApiResponse<>(code.code(), code.message(), ex.hint(), RequestIds.current()));
    }

    @ExceptionHandler(BizException.class)
    public ResponseEntity<ApiResponse<Void>> biz(BizException ex) {
        return fail(ex.errorCode(), ex.getMessage());
    }

    @ExceptionHandler(RedisException.class)
    public ResponseEntity<ApiResponse<Void>> redis(RuntimeException ex) {
        log.error("Redis 操作失败，异常类型 {}", ex.getClass().getSimpleName());
        return fail(ErrorCode.DEPENDENCY_UNAVAILABLE, ErrorCode.DEPENDENCY_UNAVAILABLE.message());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> invalid(MethodArgumentNotValidException ex) {
        FieldError field = ex.getBindingResult().getFieldError();
        // 带上字段名，客户端才知道哪一项不对；没有字段错误用通用文案。
        String message = field == null ? ErrorCode.BAD_REQUEST.message() : field.getField() + " " + field.getDefaultMessage();
        return fail(ErrorCode.BAD_REQUEST, message);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, ConstraintViolationException.class})
    public ResponseEntity<ApiResponse<Void>> unreadable(Exception ex) {
        return fail(ErrorCode.BAD_REQUEST, ErrorCode.BAD_REQUEST.message());
    }

    /** 容器拒绝超大文件或整份表单时返回统一参数错误。 */
    @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse<Void>> tooLarge() {
        return fail(ErrorCode.BAD_REQUEST, "上传文件或请求过大");
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<ApiResponse<Void>> duplicate(DuplicateKeyException ex) {
        log.error("duplicate key", ex);
        return fail(ErrorCode.CONFLICT, ErrorCode.CONFLICT.message());
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ApiResponse<Void>> data(DataAccessException ex) {
        log.error("data access failed", ex);
        return fail(ErrorCode.INTERNAL, ErrorCode.INTERNAL.message());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> missing(NoResourceFoundException ex) {
        return fail(ErrorCode.NOT_FOUND, ErrorCode.NOT_FOUND.message());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> unknown(Exception ex) {
        log.error("unhandled error", ex);
        return fail(ErrorCode.INTERNAL, ErrorCode.INTERNAL.message());
    }

    private static boolean noStore(ErrorCode code) {
        int status = code.httpStatus().value();
        return status == 401 || status == 429 || status == 503;
    }

    private static ResponseEntity<ApiResponse<Void>> fail(ErrorCode code, String message) {
        ResponseEntity.BodyBuilder response = ResponseEntity.status(code.httpStatus());
        // 未登录、限流、依赖不可用的失败不能被缓存。
        if (noStore(code)) {
            response.cacheControl(CacheControl.noStore());
        }
        return response.body(ApiResponse.fail(code.code(), message, RequestIds.current()));
    }
}
