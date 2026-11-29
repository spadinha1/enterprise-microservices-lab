package com.enterprise.lab.order.exception;

public class IdempotencyKeyConflictException extends RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public IdempotencyKeyConflictException() {
		super("Idempotency key already used with a different request");
	}
}