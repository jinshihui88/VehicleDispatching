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

/** 全局异常处理器：统一转为 {@link ApiResponse}；业务异常按码映射 401/403/400，兜底 500 且不泄露堆栈。 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 处理 {@link BusinessException}，按错误码映射 HTTP 状态。 */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(BusinessException ex) {
        HttpStatus status = mapBusinessCode(ex.getCode());
        return ResponseEntity.status(status).body(ApiResponse.failure(ex.getCode(), ex.getMessage()));
    }

    /** 处理 {@code @Valid} 校验失败，取首条字段错误返回 400（VALIDATION_ERROR）。 */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getField() + " " + error.getDefaultMessage())
                .orElse("Request validation failed");
        return ResponseEntity.badRequest().body(ApiResponse.failure("VALIDATION_ERROR", message));
    }

    /** 处理缺少必填参数，返回 400（MISSING_PARAMETER）。 */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<Void>> handleMissingParam(MissingServletRequestParameterException ex) {
        return ResponseEntity.badRequest().body(ApiResponse.failure("MISSING_PARAMETER", ex.getParameterName() + " is required"));
    }

    /** 处理参数类型转换失败，返回 400（INVALID_PARAMETER）。 */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return ResponseEntity.badRequest().body(ApiResponse.failure("INVALID_PARAMETER", ex.getName() + " has invalid value"));
    }

    /** 处理静态资源或未匹配路由，返回 404（NOT_FOUND）。 */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNoResourceFound(NoResourceFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.failure("NOT_FOUND", "接口不存在"));
    }

    /** 兜底异常处理：记录日志，对外只返回固定 500 文案（INTERNAL_ERROR），不泄露内部细节。 */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleException(Exception ex) {
        log.error("Unhandled exception", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.failure("INTERNAL_ERROR", "服务器内部错误，请稍后重试"));
    }

    /** 业务错误码映射：认证/SSE ticket 类 → 401，ADMIN_FORBIDDEN → 403，其余（含 null）→ 400。 */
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
