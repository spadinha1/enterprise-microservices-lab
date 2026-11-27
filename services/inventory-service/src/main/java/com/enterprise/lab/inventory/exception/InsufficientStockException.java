package com.enterprise.lab.inventory.exception;

public class InsufficientStockException extends RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public InsufficientStockException(String sku) {
		super("Product with Insufficient Stock: " + sku);
	}

}
