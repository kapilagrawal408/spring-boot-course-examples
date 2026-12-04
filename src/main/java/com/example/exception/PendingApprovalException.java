package com.example.exception;

import org.springframework.security.authentication.AccountStatusException;

/**
 * Thrown by PendingApprovalAwareAuthenticationProvider when a user with
 * ROLE_TEMP_USER attempts to log in.
 *
 * This exception is NOT thrown by the framework's default pre-checks
 * (DefaultPreAuthenticationChecks) — those only fire when isEnabled(),
 * isAccountNonLocked(), etc. return false, and MyUserPrincipal returns
 * true for all of them. This exception is thrown exclusively by our
 * custom provider, from additionalAuthenticationChecks().
 */
public class PendingApprovalException extends AccountStatusException {
    public PendingApprovalException(String msg) {
        super(msg);
    }
}