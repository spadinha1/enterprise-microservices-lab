package com.enterprise.lab.order.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(OrderNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public Map<String, String> handleOrderNotFound(OrderNotFoundException exception) {

		return Map.of("error", "ORDER_NOT_FOUND", "message", exception.getMessage());
	}

	@ExceptionHandler(IdempotencyKeyConflictException.class)
	public ResponseEntity<Map<String, String>> handleIdempotencyConflict(IdempotencyKeyConflictException ex) {

		return ResponseEntity.status(HttpStatus.CONFLICT)
				.body(Map.of("error", "IDEMPOTENCY_KEY_CONFLICT", "message", ex.getMessage()));
	}
}