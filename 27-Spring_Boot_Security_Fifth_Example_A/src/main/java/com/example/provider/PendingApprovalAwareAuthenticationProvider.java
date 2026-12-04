package com.example.provider;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.exception.PendingApprovalException;

/**
 * Custom AuthenticationProvider that extends DaoAuthenticationProvider and
 * adds one rule: a user with ROLE_TEMP_USER cannot complete authentication.
 */
public class PendingApprovalAwareAuthenticationProvider extends DaoAuthenticationProvider {

    private static final String ROLE_TEMP_USER = "ROLE_TEMP_USER";

    /*
     * In Spring Security 6.2+ (including 7.x) the constructor takes only
     * the UserDetailsService. The PasswordEncoder is supplied via the
     * setter, mirroring how the framework wires the default provider.
     */
    public PendingApprovalAwareAuthenticationProvider(UserDetailsService userDetailsService,
                                                     PasswordEncoder passwordEncoder) {
        super(userDetailsService);
        setPasswordEncoder(passwordEncoder);
    }

    @Override
    protected void additionalAuthenticationChecks(UserDetails userDetails,
                                                  UsernamePasswordAuthenticationToken authentication)
            throws AuthenticationException {

        // 1. Run the standard password check first.
        super.additionalAuthenticationChecks(userDetails, authentication);

        // 2. Add our custom rule.
        boolean isPending = userDetails.getAuthorities().stream()
                .anyMatch(authority -> ROLE_TEMP_USER.equals(authority.getAuthority()));

        if (isPending) {
            throw new PendingApprovalException("Your account is awaiting admin approval");
        }
    }
}