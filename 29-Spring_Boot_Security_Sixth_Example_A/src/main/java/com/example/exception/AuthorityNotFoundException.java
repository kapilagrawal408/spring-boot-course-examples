package com.example.exception;

//Useful when we the authority provide by the Admin/Employee does not exists
//as checking for valid authority needs a database operation
//hence can't be checked using spring Validation
public class AuthorityNotFoundException extends RuntimeException {
    public AuthorityNotFoundException(String name) {
        super("Authority not found: " + name);
    }
}