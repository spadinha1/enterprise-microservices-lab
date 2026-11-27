package com.enterprise.lab.inventory.exception;

public class DuplicateProductException extends RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public DuplicateProductException(String sku) {
		super("Product already exists with SKU: " + sku);
	}
}