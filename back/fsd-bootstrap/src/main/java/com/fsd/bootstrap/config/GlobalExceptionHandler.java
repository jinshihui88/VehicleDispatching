package com.fsd.bootstrap.config;

import com.fsd.common.exception.BusinessException;
import com.fsd.common.model.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 全局异常处理器。
 *
 * <p>统一把 Controller/Service 抛出的异常转换为 {@link ApiResponse} 格式的 JSON 响应：
 * 业务异常按错误码映射 HTTP 状态（401/403/400），参数校验、缺参、类型不匹配、404 返回 400/404，
 * 未捕获异常只记录服务端日志并返回固定的 500 文案，不泄露堆栈或内部细节。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理业务异常（{@link BusinessException}），按错误码映射 HTTP 状态并返回业务错误信息。
     *
     * @param ex 业务异常，携带错误码与提示消息
     * @return ResponseEntity<ApiResponse<Void>> 包含错误码与业务消息的响应实体
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(BusinessException ex) {
        HttpStatus status = mapBusinessCode(ex.getCode());
        return ResponseEntity.status(status).body(ApiResponse.failure(ex.getCode(), ex.getMessage()));
    }

    /**
     * 处理 {@code @Valid} 请求体校验失败异常，取第一条字段错误拼成提示信息。
     *
     * @param ex 请求体参数校验异常
     * @return 400 响应，错误码 VALIDATION_ERROR
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getField() + " " + error.getDefaultMessage())
                .orElse("Request validation failed");
        return ResponseEntity.badRequest().body(ApiResponse.failure("VALIDATION_ERROR", message));
    }

    /**
     * 处理缺少必填请求参数异常。
     *
     * @param ex 缺少请求参数异常，提供缺失的参数名
     * @return 400 响应，错误码 MISSING_PARAMETER
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<Void>> handleMissingParam(MissingServletRequestParameterException ex) {
        return ResponseEntity.badRequest().body(ApiResponse.failure("MISSING_PARAMETER", ex.getParameterName() + " is required"));
    }

    /**
     * 处理请求参数类型不匹配异常（例如路径变量或查询参数类型转换失败）。
     *
     * @param ex 参数类型不匹配异常
     * @return 400 响应，错误码 INVALID_PARAMETER
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return ResponseEntity.badRequest().body(ApiResponse.failure("INVALID_PARAMETER", ex.getName() + " has invalid value"));
    }

    /**
     * 处理静态资源或未匹配路由的 404 异常。
     *
     * @param ex 资源未找到异常
     * @return 404 响应，错误码 NOT_FOUND
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNoResourceFound(NoResourceFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.failure("NOT_FOUND", "接口不存在"));
    }

    /**
     * 兜底处理所有未被其他方法捕获的异常：记录错误日志，对外只返回固定文案，避免泄露内部细节。
     *
     * @param ex 未捕获的异常
     * @return 500 响应，错误码 INTERNAL_ERROR
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleException(Exception ex) {
        log.error("Unhandled exception", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.failure("INTERNAL_ERROR", "服务器内部错误，请稍后重试"));
    }

    /**
     * 把业务错误码映射为 HTTP 状态码。
     *
     * <p>管理端认证/SSE ticket 相关错误码映射为 401，ADMIN_FORBIDDEN 映射为 403，
     * 其余（包括 null）统一映射为 400。
     *
     * @param code 业务错误码，可为 null
     * @return 对应的 HTTP 状态码
     */
    private HttpStatus mapBusinessCode(String code) {
        if (code == null) {
            return HttpStatus.BAD_REQUEST;
        }
        return switch (code) {
            case "ADMIN_AUTH_REQUIRED", "ADMIN_AUTH_FAILED",
                 "ADMIN_SSE_TICKET_REQUIRED", "ADMIN_SSE_TICKET_INVALID" -> HttpStatus.UNAUTHORIZED;
            case "ADMIN_FORBIDDEN" -> HttpStatus.FORBIDDEN;
            default -> HttpStatus.BAD_REQUEST;
        };
    }
}
