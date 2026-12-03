package com.example.exception;

public class UserAlreadyExistsException extends RuntimeException {
	public UserAlreadyExistsException(String email) {
		super("User already registed with email: " + email);
	}
}