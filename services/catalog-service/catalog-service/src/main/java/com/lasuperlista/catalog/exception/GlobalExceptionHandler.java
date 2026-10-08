package com.lasuperlista.catalog.exception;

import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler (ResourceNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex, HttpServletRequest req) {
    return build(HttpStatus.NOT_FOUND, ex.getMessage(), req);
  }

  @ExceptionHandler (DuplicateResourceException.class)
  public ResponseEntity<ErrorResponse> handleDuplicate(DuplicateResourceException ex, HttpServletRequest req) {
    return build(HttpStatus.CONFLICT, ex.getMessage(), req);
  }

  @ExceptionHandler (ResourceInUseException.class)
  public ResponseEntity<ErrorResponse> handleInUse(ResourceInUseException ex, HttpServletRequest req) {
    return build(HttpStatus.CONFLICT, ex.getMessage(), req);
  }

  @ExceptionHandler (MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
    String message = ex.getBindingResult().getFieldErrors().stream().findFirst().map(fe -> fe.getDefaultMessage()).orElse("Datos invalidos");
    return build(HttpStatus.BAD_REQUEST, message, req);
  }

  private ResponseEntity<ErrorResponse> build(HttpStatus status, String message, HttpServletRequest req) {
    ErrorResponse body = new ErrorResponse(
      Instant.now(),
      status.value(),
      status.getReasonPhrase(),
      message,
      req.getRequestURI()
    );
    return ResponseEntity.status(status).body(body);
  }
}
