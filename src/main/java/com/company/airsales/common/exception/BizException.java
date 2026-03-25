package com.company.airsales.common.exception;

public class BizException extends RuntimeException {

    private final String errorCode;

    public BizException(String message) {
        super(message);
        this.errorCode = "BIZ_ERROR";
    }

    public BizException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
