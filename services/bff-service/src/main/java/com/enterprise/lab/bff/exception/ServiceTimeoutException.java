package com.enterprise.lab.bff.exception;

public class ServiceTimeoutException extends RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public ServiceTimeoutException(String serviceName) {
		super("Timeout while communicating with " + serviceName);
	}
}