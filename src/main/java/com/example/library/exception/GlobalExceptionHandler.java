package com.example.library.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

// Applies only to @RestController classes, so the existing Thymeleaf
// controllers keep their old behaviour.
@RestControllerAdvice(annotations = RestController.class)
public class GlobalExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final MessageSource messageSource;

    public GlobalExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(
            ResourceNotFoundException ex, HttpServletRequest request) {
        log.warn("Not found on {} {}: {}", request.getMethod(),
                request.getRequestURI(), english(ex.getCode(), ex.getArgs()));
        return build(HttpStatus.NOT_FOUND, msg(ex.getCode(), ex.getArgs()),
                request, List.of());
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiError> handleConflict(
            ConflictException ex, HttpServletRequest request) {
        log.warn("Conflict on {} {}: {}", request.getMethod(),
                request.getRequestURI(), english(ex.getCode(), ex.getArgs()));
        return build(HttpStatus.CONFLICT, msg(ex.getCode(), ex.getArgs()),
                request, List.of());
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiError> handleBadRequest(
            BadRequestException ex, HttpServletRequest request) {
        log.warn("Bad request on {} {}: {}", request.getMethod(),
                request.getRequestURI(), english(ex.getCode(), ex.getArgs()));
        return build(HttpStatus.BAD_REQUEST, msg(ex.getCode(), ex.getArgs()),
                request, List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        // Messages are already localized by the validator (see I18nConfig)
        List<String> details = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();

        // Log only the field names, never the submitted values
        List<String> fields = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField())
                .toList();
        log.warn("Validation failed on {} {}: invalid fields {}",
                request.getMethod(), request.getRequestURI(), fields);

        return build(HttpStatus.BAD_REQUEST, msg("error.validation.failed"),
                request, details);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(
            IllegalArgumentException ex, HttpServletRequest request) {
        log.warn("Illegal argument on {} {}: {}", request.getMethod(),
                request.getRequestURI(), ex.getMessage());
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request, List.of());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadable(
            HttpMessageNotReadableException ex, HttpServletRequest request) {
        log.warn("Malformed JSON on {} {}", request.getMethod(),
                request.getRequestURI());
        return build(HttpStatus.BAD_REQUEST, msg("error.json.malformed"),
                request, List.of());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        log.warn("Invalid parameter '{}' on {} {}", ex.getName(),
                request.getMethod(), request.getRequestURI());
        return build(HttpStatus.BAD_REQUEST,
                msg("error.param.invalid", ex.getName()), request, List.of());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        log.warn("Method {} not supported on {}", request.getMethod(),
                request.getRequestURI());
        return build(HttpStatus.METHOD_NOT_ALLOWED,
                msg("error.method.notSupported", ex.getMethod()),
                request, List.of());
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiError> handleMediaType(
            HttpMediaTypeNotSupportedException ex, HttpServletRequest request) {
        log.warn("Unsupported media type on {} {}", request.getMethod(),
                request.getRequestURI());
        return build(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                msg("error.mediaType.unsupported"), request, List.of());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> handleNoResource(
            NoResourceFoundException ex, HttpServletRequest request) {
        log.warn("No resource for {} {}", request.getMethod(),
                request.getRequestURI());
        return build(HttpStatus.NOT_FOUND, msg("error.resource.notFound"),
                request, List.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleOther(
            Exception ex, HttpServletRequest request) {
        log.error("Unexpected error on {} {}", request.getMethod(),
                request.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, msg("error.server"),
                request, List.of());
    }

    // Message in the language of the current request
    private String msg(String code, Object... args) {
        return messageSource.getMessage(code, asText(args), code,
                LocaleContextHolder.getLocale());
    }

    // Message in English, used for log files
    private String english(String code, Object... args) {
        return messageSource.getMessage(code, asText(args), code, Locale.ENGLISH);
    }

    // Arguments as text, so ids are not formatted as numbers (1000 -> 1,000)
    private Object[] asText(Object[] args) {
        return Arrays.stream(args).map(String::valueOf).toArray();
    }

    private ResponseEntity<ApiError> build(
            HttpStatus status, String message,
            HttpServletRequest request, List<String> details) {

        ApiError body = new ApiError(
                LocalDateTime.now(),
                status.value(),
                msg("error.http." + status.value()),
                message,
                request.getRequestURI(),
                details
        );
        return ResponseEntity.status(status).body(body);
    }
}
