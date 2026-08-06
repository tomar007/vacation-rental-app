package com.airbnbclone.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * @RestControllerAdvice lets you handle exceptions thrown by ANY controller in one place, instead
 * of wrapping every method in try/catch. This is the idiomatic Spring way to do error handling.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<Map<String, Object>> handleNotFound(ResourceNotFoundException ex) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(getErrorBody(ex.getMessage()));
  }

  @ExceptionHandler(BookingConflictException.class)
  public ResponseEntity<Map<String, Object>> handleBookingConflict(BookingConflictException ex) {
    return ResponseEntity.status(HttpStatus.CONFLICT).body(getErrorBody(ex.getMessage()));
  }

  /**
   * Thrown when the @Version check on Property fails - i.e. someone else booked this property in
   * the tiny window between our overlap check and our save. This IS the double-booking prevention
   * working as intended, not a bug. The client should just retry.
   */
  @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
  public ResponseEntity<Map<String, Object>> handleOptimisticLock(
      ObjectOptimisticLockingFailureException ex) {
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(
            getErrorBody(
                "This property was just booked by someone else for overlapping dates. Please try again."));
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(getErrorBody(ex.getMessage()));
  }

  @ExceptionHandler(NullPointerException.class)
  public ResponseEntity<Map<String, Object>> handleNullPointer(NullPointerException ex) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(getErrorBody(ex.getMessage()));
  }

  @ExceptionHandler(IllegalStateException.class)
  public ResponseEntity<Map<String, Object>> handleIllegalState(IllegalStateException ex) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(getErrorBody(ex.getMessage()));
  }

  /** Triggered automatically when @Valid fails on a request body. */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
    Map<String, String> fieldErrors = new HashMap<>();
    ex.getBindingResult()
        .getFieldErrors()
        .forEach(fe -> fieldErrors.put(fe.getField(), fe.getDefaultMessage()));

    Map<String, Object> body = getErrorBody("Validation failed");
    body.put("fieldErrors", fieldErrors);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
  }

  @ExceptionHandler(GuestCapacityExceededException.class)
  public ResponseEntity<Map<String, Object>> handleGuestCapacityExceeded(
      GuestCapacityExceededException ex) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(getErrorBody(ex.getMessage()));
  }

  @ExceptionHandler(UnauthenticatedException.class)
  public ResponseEntity<Map<String, Object>> handleUnauthenticated(UnauthenticatedException ex) {
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(getErrorBody(ex.getMessage()));
  }

  @ExceptionHandler(UnauthorizedActionException.class)
  public ResponseEntity<Map<String, Object>> handleUnauthorizedAction(
      UnauthorizedActionException ex) {
    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(getErrorBody(ex.getMessage()));
  }

  private Map<String, Object> getErrorBody(String message) {
    Map<String, Object> body = new HashMap<>();
    body.put("timestamp", LocalDateTime.now());
    body.put("message", message);
    return body;
  }
}
