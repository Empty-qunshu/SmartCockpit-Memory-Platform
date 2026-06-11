package com.example.exception;

public class MemoryBizException extends RuntimeException {

    private final ErrorCode errorCode;

    public MemoryBizException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public MemoryBizException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public MemoryBizException(ErrorCode errorCode, Throwable cause) {
        super(errorCode.getMessage(), cause);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
