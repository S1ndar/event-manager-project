package dev.event_manager.handler;

import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class LocationErrorHandler {
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorMessageResponse> handlerException(Exception e) {
        log.error("Unexpected server error", e);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", "Internal server error");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorMessageResponse> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        log.warn("Malformed request body: {}", ex.getMessage());
        return error(HttpStatus.BAD_REQUEST, "Malformed JSON request", ex.getMessage());
    }


    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorMessageResponse> handlerNotFoundException(EntityNotFoundException e) {
        log.warn("Entity not found: {}", e.getMessage(), e);
        return error(HttpStatus.NOT_FOUND, "Entity not found", e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorMessageResponse> handleMethodArgumentNotValid(
            MethodArgumentNotValidException e) {
        log.warn("Validation failed: {}", e.getMessage());
        return error(
                HttpStatus.BAD_REQUEST,
                "Validation error",
                constructMethodArgumentNotValidMessage(e)
        );
    }

    @ExceptionHandler(EntityExistsException.class)
    public ResponseEntity<ErrorMessageResponse> handleConflict(EntityExistsException ex) {
        return error(HttpStatus.BAD_REQUEST, "Conflict", ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorMessageResponse> handleMethodArgumentTypeMismatch(
            MethodArgumentTypeMismatchException e
    ){
        log.warn("Argument type mismatch: {}", e.getMessage());
        return error(HttpStatus.BAD_REQUEST, "Type mismatch", e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorMessageResponse> handleDataIntegrityViolation(
            DataIntegrityViolationException e
    ) {
        log.warn("Data integrity violation: {}", e.getMostSpecificCause().getMessage());
        return error(
                HttpStatus.BAD_REQUEST,
                "Conflict",
                "Location with this name already exists"
        );
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorMessageResponse> handleNoResourceFound(NoResourceFoundException e) {
        return error(HttpStatus.NOT_FOUND, "Resource not found", e.getMessage());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorMessageResponse> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException e
    ) {
        return error(HttpStatus.METHOD_NOT_ALLOWED, "Method not allowed", e.getMessage());
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorMessageResponse> handleMediaTypeNotSupported(
            HttpMediaTypeNotSupportedException e
    ) {
        return error(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Unsupported media type", e.getMessage());
    }

    private static ResponseEntity<ErrorMessageResponse> error(
            HttpStatus status,
            String message,
            String detailedMessage
    ) {
        return ResponseEntity
                .status(status)
                .body(new ErrorMessageResponse(message, detailedMessage, LocalDateTime.now()));
    }

    private static String constructMethodArgumentNotValidMessage(
            MethodArgumentNotValidException e
    ) {
        return e.getBindingResult()
                .getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));
    }
}
