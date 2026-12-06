package com.example.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // --------------------------------------------------------------
    // 404 — resource not found
    // --------------------------------------------------------------

    @ExceptionHandler(EmployeeNotFoundException.class)
    public ProblemDetail handleEmployeeNotFound(EmployeeNotFoundException ex) {
	    	ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());    
	    	problemDetail.setTitle("Employee not found");
	    	return problemDetail;
    }

    @ExceptionHandler(CustomerNotFoundException.class)
    public ProblemDetail handleCustomerNotFound(CustomerNotFoundException ex) {
	    	ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());    
	    	problemDetail.setTitle("Customer not found");
	    	return problemDetail;
    }

    @ExceptionHandler(AuthorityNotFoundException.class)
    public ProblemDetail handleAuthorityNotFound(AuthorityNotFoundException ex) {
	    	ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());    
	    	problemDetail.setTitle("Authority not found");
	    	return problemDetail;
    }

    // --------------------------------------------------------------
    // 409 — state conflicts
    // --------------------------------------------------------------

    @ExceptionHandler(InvalidAccountStatusTransitionException.class)
    public ProblemDetail handleInvalidStatusTransition(InvalidAccountStatusTransitionException ex) {
	    	ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());    
	    	problemDetail.setTitle("Account status cannot be changed");
	    	return problemDetail;
    }

    @ExceptionHandler(InvalidAuthorityOperationException.class)
    public ProblemDetail handleInvalidAuthorityOperation(InvalidAuthorityOperationException ex) {
        HttpStatus status = switch (ex.getReason()) {
            case ROLE_NOT_GRANTABLE -> HttpStatus.BAD_REQUEST;
            case ALREADY_HAS, DOES_NOT_HAVE -> HttpStatus.CONFLICT;
        };

        String title = switch (ex.getReason()) {
            case ROLE_NOT_GRANTABLE -> "Authority cannot be granted or revoked here";
            case ALREADY_HAS -> "Authority already granted";
            case DOES_NOT_HAVE -> "Authority not granted";
        };

	    	ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, ex.getMessage());    
	    	problemDetail.setTitle(title);
	    	return problemDetail;
    }
    
//    @ExceptionHandler(EmailAlreadyInUseException.class)
//    public ProblemDetail handleEmailAlreadyInUse(EmailAlreadyInUseException ex,
//                                                 HttpServletRequest request) {
//	    	ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());    
//	    	problemDetail.setTitle("Email already in use");
//	    	return problemDetail;
//    }

    // --------------------------------------------------------------
    // 400 — invalid input that Spring MVC could not reject on its own
    // --------------------------------------------------------------

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgument(IllegalArgumentException ex) {
	    	ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());    
	    	problemDetail.setTitle("Invalid request");
	    	return problemDetail;
    }

    // --------------------------------------------------------------
    // 403 — method-level security only
    // --------------------------------------------------------------
    // URL-based security is handled by Spring Security's ExceptionTranslationFilter
    // before the request reaches the DispatcherServlet.

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(AccessDeniedException ex) {
	    	ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "You do not have permission to perform this action.");    
	    	problemDetail.setTitle("Access denied");
	    	return problemDetail;
    }

    // --------------------------------------------------------------
    // 500 — last resort
    // --------------------------------------------------------------

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex, HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong while processing the request. Please try again or contact support if the problem continues.");
        pd.setTitle("Internal server error");
        return pd;
    }
}