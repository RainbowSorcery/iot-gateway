package com.lyra.edgegateway.common;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(this::formatFieldError)
                .collect(Collectors.joining("; "));
        return response(HttpStatus.BAD_REQUEST, ApiCode.BAD_REQUEST, message);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodValidationException(
            HandlerMethodValidationException exception
    ) {
        String message = exception.getAllErrors()
                .stream()
                .map(error -> Objects.requireNonNullElse(error.getDefaultMessage(), "参数校验失败"))
                .collect(Collectors.joining("; "));
        return response(HttpStatus.BAD_REQUEST, ApiCode.BAD_REQUEST, message);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleConstraintViolationException(
            ConstraintViolationException exception
    ) {
        String message = exception.getConstraintViolations()
                .stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining("; "));
        return response(HttpStatus.BAD_REQUEST, ApiCode.BAD_REQUEST, message);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthenticationException(AuthenticationException exception) {
        return response(HttpStatus.UNAUTHORIZED, ApiCode.UNAUTHORIZED, "用户名或密码错误");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDeniedException(AccessDeniedException exception) {
        return response(HttpStatus.FORBIDDEN, ApiCode.FORBIDDEN, ApiCode.FORBIDDEN.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArgumentException(IllegalArgumentException exception) {
        return response(HttpStatus.BAD_REQUEST, ApiCode.BAD_REQUEST, safeMessage(exception, ApiCode.BAD_REQUEST));
    }

    @ExceptionHandler({
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class,
            HttpMessageNotReadableException.class
    })
    public ResponseEntity<ApiResponse<Void>> handleBadRequestException(Exception exception) {
        return response(HttpStatus.BAD_REQUEST, ApiCode.BAD_REQUEST, ApiCode.BAD_REQUEST.getMessage());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNoResourceFoundException(NoResourceFoundException exception) {
        return response(HttpStatus.NOT_FOUND, ApiCode.NOT_FOUND, ApiCode.NOT_FOUND.getMessage());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodNotSupportedException(
            HttpRequestMethodNotSupportedException exception
    ) {
        return response(
                HttpStatus.METHOD_NOT_ALLOWED,
                ApiCode.METHOD_NOT_ALLOWED,
                ApiCode.METHOD_NOT_ALLOWED.getMessage()
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataIntegrityViolationException(
            DataIntegrityViolationException exception
    ) {
        log.warn("Data integrity violation", exception);
        return response(HttpStatus.CONFLICT, ApiCode.CONFLICT, ApiCode.CONFLICT.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleException(Exception exception) {
        log.error("Unhandled exception", exception);
        return response(HttpStatus.INTERNAL_SERVER_ERROR, ApiCode.INTERNAL_ERROR, ApiCode.INTERNAL_ERROR.getMessage());
    }

    private String formatFieldError(FieldError error) {
        String message = error.getDefaultMessage();
        return message == null || message.isBlank() ? "参数校验失败：" + error.getField() : message;
    }

    private String safeMessage(Exception exception, ApiCode fallback) {
        return exception.getMessage() == null || exception.getMessage().isBlank()
                ? fallback.getMessage()
                : exception.getMessage();
    }

    private ResponseEntity<ApiResponse<Void>> response(HttpStatus status, ApiCode code, String message) {
        return ResponseEntity.status(status).body(ApiResponse.fail(code, message));
    }
}
