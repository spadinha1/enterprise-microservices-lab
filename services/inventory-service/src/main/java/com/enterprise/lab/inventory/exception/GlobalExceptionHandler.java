package com.enterprise.lab.inventory.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(DuplicateProductException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	public Map<String, String> handleDuplicateProduct(DuplicateProductException exception) {

		return Map.of("error", "PRODUCT_ALREADY_EXISTS", "message", exception.getMessage());
	}
	
	@ExceptionHandler(InsufficientStockException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	public Map<String, String> handleInsufficientStock(InsufficientStockException exception) {
		
		return Map.of("error", "INSUFFUCIENT_STOCK", "message", exception.getMessage());
	}
}