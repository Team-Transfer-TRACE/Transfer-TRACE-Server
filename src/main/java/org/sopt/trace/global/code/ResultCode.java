package org.sopt.trace.global.code;

import org.springframework.http.HttpStatus;

public interface ResultCode {
    HttpStatus getStatus();
    String getMessage();
}
