package com.example.handler;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import com.example.dto.LoginErrorResponse;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.ObjectMapper;

/**
 * Custom AccessDeniedHandler that returns JSON instead of the default
 * bare 403 body.
 *
 * <p><b>When this handler fires:</b> after a user has been successfully
 * authenticated, but lacks the authority required by the URL they are
 * trying to access. For example, a ROLE_PERM_USER hitting /admin/**.
 *
 * <p><b>When this handler does NOT fire:</b> if the user is ANONYMOUS and
 * hits a protected URL, the framework invokes the AuthenticationEntryPoint
 * instead — even though, at the authorization layer, both situations
 * technically raise AccessDeniedException. ExceptionTranslationFilter
 * inspects the Authentication and routes to the right component:
 * <ul>
 *   <li>Authentication is null or AnonymousAuthenticationToken
 *       → AuthenticationEntryPoint (default: 302 to /login).</li>
 *   <li>Authentication is a real authenticated principal
 *       → AccessDeniedHandler (this class).</li>
 * </ul>
 *
 * <p><b>Why the distinction matters:</b> it lets the app tell the user
 * "log in first" versus "you don't have permission". Blurring the two
 * into a single 403 would confuse both users and developers.
 *
 * <p><b>How to tell which one fired in Postman:</b> look at the JSON
 * error code. UNAUTHENTICATED (entry point) vs ACCESS_DENIED (this handler).
 * In Part 1, since we are not customizing the entry point, the anonymous
 * case shows up as a 302 redirect to /login with no body. That 302 is
 * itself the tell.
 */
@Component
public class JsonAccessDeniedHandler implements AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    public JsonAccessDeniedHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException)
            throws IOException, ServletException {

        LoginErrorResponse body = new LoginErrorResponse(
                "ACCESS_DENIED",
                "You do not have permission to access this resource"
        );

        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        
        //write the response to postman
        objectMapper.writeValue(response.getOutputStream(), body);
    }
}