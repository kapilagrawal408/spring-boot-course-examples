package com.example.handler;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import com.example.dto.LoginErrorResponse;
import com.example.exception.PendingApprovalException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.ObjectMapper;

/**
 * Custom AuthenticationFailureHandler that returns JSON instead of the
 * default 302 redirect to /login?error.
 *
 * <p><b>When this handler fires:</b> only during a POST /login submission
 * that fails authentication. This is distinct from:
 * <ul>
 *   <li>{@code AuthenticationEntryPoint} — fires when an ANONYMOUS request
 *       hits a protected URL. We are not customizing this in Part 1;
 *       it still issues the default 302 to /login.</li>
 *   <li>{@code AccessDeniedHandler} — fires when an AUTHENTICATED user
 *       lacks permission. See JsonAccessDeniedHandler.</li>
 * </ul>
 *
 * <p><b>Response shape:</b>
 * <ul>
 *   <li>PendingApprovalException → 403 with error=PENDING_APPROVAL.</li>
 *   <li>BadCredentialsException → 401 with error=BAD_CREDENTIALS.</li>
 *   <li>Any other AuthenticationException → 401 with error=AUTHENTICATION_FAILED.</li>
 * </ul>
 *
 * <p><b>Why UsernameNotFoundException isn't handled explicitly:</b>
 * AbstractUserDetailsAuthenticationProvider wraps it in
 * BadCredentialsException by default (hideUserNotFoundExceptions = true),
 * so the 401 branch covers it. This is deliberate — it prevents username
 * enumeration.
 */
@Component
public class JsonAuthenticationFailureHandler implements AuthenticationFailureHandler {

    private final ObjectMapper objectMapper;

    public JsonAuthenticationFailureHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
            AuthenticationException exception)
            throws IOException, ServletException {
        HttpStatus status;
        String errorCode;
        String message;

        if (exception instanceof PendingApprovalException) {
            status = HttpStatus.FORBIDDEN;
            errorCode = "PENDING_APPROVAL";
            message = exception.getMessage();
        } else if (exception instanceof BadCredentialsException) {
            status = HttpStatus.UNAUTHORIZED;
            errorCode = "BAD_CREDENTIALS";
            // Deliberately generic — do not distinguish wrong email from wrong password.
            message = "Invalid email or password";
        } else {
            status = HttpStatus.UNAUTHORIZED;
            errorCode = "AUTHENTICATION_FAILED";
            message = "Authentication failed";
        }

        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        LoginErrorResponse body = new LoginErrorResponse(errorCode, message);
        objectMapper.writeValue(response.getOutputStream(), body);
    }
}