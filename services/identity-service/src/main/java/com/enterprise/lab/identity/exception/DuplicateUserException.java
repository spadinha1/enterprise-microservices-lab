package com.enterprise.lab.identity.exception;

public class DuplicateUserException extends RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public DuplicateUserException(String username) {
		super("User already exists with username: " + username);
	}
}