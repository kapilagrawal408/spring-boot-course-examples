package com.example.exception;
import org.springframework.security.access.AccessDeniedException;

public class ResourceAccessDeniedException extends AccessDeniedException {
	public ResourceAccessDeniedException(String message) {
        super(message);
    }
}
