package com.example.exception;

//If expired account is tried to be set suspended or active
//or an already expired is set for expired again
//User hit wring end-point to expire the account or user hit a type like expirred instead of EXPIRED
//FTy to set the existing account status
public class InvalidAccountStatusTransitionException extends RuntimeException {
    public InvalidAccountStatusTransitionException(String message) {
        super(message);
    }
}