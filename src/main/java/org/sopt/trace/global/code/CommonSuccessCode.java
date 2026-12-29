package org.sopt.trace.global.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum CommonSuccessCode implements ResultCode {
    SUCCESS(HttpStatus.OK, "요청이 성공했습니다.");

    private final HttpStatus status;
    private final String message;
}
