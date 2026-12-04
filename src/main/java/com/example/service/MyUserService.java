package com.example.service;

import java.util.List;

import org.springframework.security.core.userdetails.UserDetailsService;

import com.example.dto.MyUserRegistrationRequest;
import com.example.dto.MyUserResponse;

public interface MyUserService extends UserDetailsService {

    /**
     * Registers a new user with ROLE_TEMP_USER.
     * The role is a server-side decision — it is not accepted from the client.
     */
    MyUserResponse registerUser(MyUserRegistrationRequest request);

    /**
     * Promotes a pending user from ROLE_TEMP_USER to ROLE_PERM_USER.
     * Admin-only operation.
     */
    void approveUser(Long id);

    /**
     * Returns all users currently in ROLE_TEMP_USER (awaiting approval).
     */
    List<MyUserResponse> listPendingUsers();

    /**
     * Returns the profile of the authenticated user, identified by email.
     * The caller obtains the email from the principal in the SecurityContext.
     */
    MyUserResponse getProfileByEmail(String email);
}