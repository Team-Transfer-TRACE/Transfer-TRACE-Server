package org.sopt.trace.global.exception;

import org.sopt.trace.global.code.ResultCode;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {
    private final ResultCode code;

    public BusinessException(ResultCode code) {
        super(code.getMessage());
        this.code = code;
    }

    public BusinessException(ResultCode code, Throwable cause) {
        super(code.getMessage(), cause);
        this.code = code;
    }
}
