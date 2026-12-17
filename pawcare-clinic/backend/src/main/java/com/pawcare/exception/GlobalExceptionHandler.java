package com.pawcare.exception;

import jakarta.validation.ConstraintViolationException;
import java.util.Map;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(ApiException.class)
  public ResponseEntity<Map<String,String>> api(ApiException ex){
    return ResponseEntity.status(ex.getStatus()).body(Map.of("error", ex.getMessage()));
  }
  @ExceptionHandler({IllegalArgumentException.class, MethodArgumentNotValidException.class, ConstraintViolationException.class})
  public ResponseEntity<Map<String,String>> badRequest(Exception ex){
    String message = ex instanceof MethodArgumentNotValidException manv
      ? manv.getBindingResult().getFieldErrors().stream().findFirst().map(f -> f.getDefaultMessage()).orElse("Invalid request")
      : ex.getMessage();
    return ResponseEntity.badRequest().body(Map.of("error", message == null ? "Invalid request" : message));
  }
  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<Map<String,String>> unreadable(HttpMessageNotReadableException ex){
    return ResponseEntity.badRequest().body(Map.of("error","Invalid JSON or field value"));
  }
  @ExceptionHandler(Exception.class)
  public ResponseEntity<Map<String,String>> unexpected(Exception ex){
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error","Unexpected system error"));
  }
}
