package com.example.dto;

/**
 * Uniform error payload returned by both custom security handlers:
 * The error field carries a stable machine-readable code
 * (e.g., BAD_CREDENTIALS, PENDING_APPROVAL, ACCESS_DENIED)
 * so clients can branch on it without parsing prose.
 */
public record LoginErrorResponse(String error, String message) {
}