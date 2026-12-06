package com.example.exception;


//Useful when
//Authority name starts with ROLE_ as this application does not allowed role change 400 Bad Request
//Employee already has the authority, State conflict. Client could re-check and retry. 409 Conflict
//Employee does not have the authority (revoke). Client could re-check and retry. 409 Conflict
public class InvalidAuthorityOperationException extends RuntimeException {
	public enum Reason {
		ROLE_NOT_GRANTABLE,   // 400 — role authorities cannot be granted/revoked here
		ALREADY_HAS,          // 409 — employee already has the authority
		DOES_NOT_HAVE         // 409 — employee does not have the authority (revoke)
	}
	
    private final Reason reason;
	
    public InvalidAuthorityOperationException(Reason reason, String message) {
        super(message);
        this.reason = reason;
    }
    
    public Reason getReason() {
        return reason;
    }
}
