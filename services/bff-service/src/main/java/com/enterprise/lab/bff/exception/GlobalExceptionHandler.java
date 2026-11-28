package com.enterprise.lab.bff.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(ServiceTimeoutException.class)
	ResponseEntity<Map<String, String>> handleServiceTimeout(ServiceTimeoutException ex) {

		return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT)
				.body(Map.of("error", "SERVICE_TIMEOUT", "message", ex.getMessage()));
	}

	@ExceptionHandler(ServiceUnavailableException.class)
	@ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
	public Map<String, String> handleServiceUnavailable(ServiceUnavailableException exception) {

		return Map.of("error", "SERVICE_UNAVAILABLE", "message", exception.getMessage());
	}
}