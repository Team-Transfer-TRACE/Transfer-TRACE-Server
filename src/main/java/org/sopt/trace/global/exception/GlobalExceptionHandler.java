package org.sopt.trace.global.exception;

import org.sopt.trace.global.code.CommonErrorCode;
import org.sopt.trace.global.code.ResultCode;
import org.sopt.trace.global.response.ApiResponse;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    protected ResponseEntity<ApiResponse<Void>> handleBaseException(BusinessException e) {
        if (e.getCause() != null) {
            log.warn("Business exception: code={}, message={}", e.getCode(), e.getMessage(), e.getCause());
        } else {
            log.warn("Business exception: code={}, message={}", e.getCode(), e.getMessage());
        }
        return buildErrorResponse(e.getCode());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    protected ResponseEntity<ApiResponse<Void>> handleIllegalArgumentException(IllegalArgumentException e) {
        log.warn("Invalid header: message={}", e.getMessage());
        return buildErrorResponse(CommonErrorCode.INVALID_HEADER);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    protected ResponseEntity<ApiResponse<Void>> handleMissingServletRequestParameter(MissingServletRequestParameterException e) {
        log.warn("Missing request parameter: message={}", e.getMessage());
        return buildErrorResponse(CommonErrorCode.MISSING_REQUEST_PARAMETER);
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    protected ResponseEntity<ApiResponse<Void>> handleMissingRequestHeader(MissingRequestHeaderException e) {
        log.warn("Missing request header: message={}", e.getMessage());
        return buildErrorResponse(CommonErrorCode.MISSING_REQUEST_HEADER);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    protected ResponseEntity<ApiResponse<Void>> handleHttpMessageNotReadable(HttpMessageNotReadableException e) {
        log.warn("Invalid request body: message={}", e.getMessage());
        return buildErrorResponse(CommonErrorCode.INVALID_REQUEST_BODY);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    protected ResponseEntity<ApiResponse<Void>> handleMethodArgumentTypeMismatch(MethodArgumentTypeMismatchException e) {
        log.warn("Invalid parameter type: message={}", e.getMessage());
        return buildErrorResponse(CommonErrorCode.INVALID_PARAMETER_TYPE);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    protected ResponseEntity<ApiResponse<Void>> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
            .findFirst()
            .map(DefaultMessageSourceResolvable::getDefaultMessage)
            .orElse(CommonErrorCode.INVALID_INPUT_VALUE.getMessage());
        log.warn("Invalid input value: message={}", message);
        return buildErrorResponse(CommonErrorCode.INVALID_INPUT_VALUE, message);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    protected ResponseEntity<ApiResponse<Void>> handleHandlerMethodValidation(HandlerMethodValidationException e) {
        String message = e.getParameterValidationResults().stream()
            .flatMap(result -> result.getResolvableErrors().stream())
            .findFirst()
            .map(MessageSourceResolvable::getDefaultMessage)
            .orElse(CommonErrorCode.INVALID_INPUT_VALUE.getMessage());
        log.warn("Invalid input value: message={}", message);
        return buildErrorResponse(CommonErrorCode.INVALID_INPUT_VALUE, message);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    protected ResponseEntity<ApiResponse<Void>> handleConstraintViolation(ConstraintViolationException e) {
        String message = e.getConstraintViolations().stream()
            .findFirst()
            .map(ConstraintViolation::getMessage)
            .orElse(CommonErrorCode.INVALID_INPUT_VALUE.getMessage());
        log.warn("Constraint violation: message={}", message);
        return buildErrorResponse(CommonErrorCode.INVALID_INPUT_VALUE, message);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    protected ResponseEntity<ApiResponse<Void>> handleNoResourceFound(NoResourceFoundException e) {
        log.warn("No resource found: message={}", e.getMessage());
        return buildErrorResponse(CommonErrorCode.NOT_FOUND);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    protected ResponseEntity<ApiResponse<Void>> handleHttpRequestMethodNotSupported(HttpRequestMethodNotSupportedException e) {
        log.warn("Method not supported: message={}", e.getMessage());
        return ResponseEntity.status(e.getStatusCode())
            .headers(e.getHeaders())
            .body(ApiResponse.failure(CommonErrorCode.METHOD_NOT_ALLOWED));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    protected ResponseEntity<ApiResponse<Void>> handleHttpMediaTypeNotSupported(HttpMediaTypeNotSupportedException e) {
        log.warn("Media type not supported: message={}", e.getMessage());
        return buildErrorResponse(CommonErrorCode.UNSUPPORTED_MEDIA_TYPE);
    }

    @ExceptionHandler(Exception.class)
    protected ResponseEntity<ApiResponse<Void>> handleException(Exception e) {
        log.error("Unexpected server exception", e);
        return buildErrorResponse(CommonErrorCode.INTERNAL_SERVER_ERROR);
    }

    private ResponseEntity<ApiResponse<Void>> buildErrorResponse(ResultCode code) {
        return ResponseEntity.status(code.getStatus())
            .body(ApiResponse.failure(code));
    }

    private ResponseEntity<ApiResponse<Void>> buildErrorResponse(ResultCode code, String message) {
        return ResponseEntity.status(code.getStatus())
            .body(ApiResponse.failure(code, message));
    }
}
