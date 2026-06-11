package com.example.exception;

import com.example.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MemoryBizException.class)
    public ApiResponse<Void> handleMemoryBizException(MemoryBizException exception) {
        ErrorCode errorCode = exception.getErrorCode();
        return ApiResponse.fail(errorCode.getCode(), exception.getMessage());
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ApiResponse<Void> handleMissingParameter(MissingServletRequestParameterException exception) {
        return ApiResponse.fail("PARAM_001", "Missing required parameter: " + exception.getParameterName());
    }

    @ExceptionHandler(Exception.class)
    public ApiResponse<Void> handleException(Exception exception) {
        log.error("Unhandled server error", exception);
        return ApiResponse.fail("SYS_001", "Internal server error");
    }
}
