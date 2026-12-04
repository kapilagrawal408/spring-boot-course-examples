package com.example.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.dto.MyUserRegistrationRequest;
import com.example.dto.MyUserResponse;
import com.example.principal.MyUserPrincipal;
import com.example.service.MyUserService;

import lombok.AllArgsConstructor;

@RestController
@AllArgsConstructor
public class AuthController {

    private final MyUserService myUserService;

    /**
     * Creates a user with ROLE_TEMP_USER.
     */
    @PostMapping("/register")
    public ResponseEntity<MyUserResponse> register(
            @RequestBody MyUserRegistrationRequest request) {
        MyUserResponse response = myUserService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
	/*
	 * POST http://localhost:8080/api/v1/register
	 * {
	 * 	"email": "kapil@example.com",
	 * 	"password": "1234",
	 * 	"confirmPassword": "1234",
	 * 	"name": "kapil"
	 * }
	 * 
	 * Output
	 * {
	 * 	"id": 2,
	 * 	"email": "kapil@example.com",
	 * 	"name": "kapil",
	 * 	"role": "ROLE_TEMP_USER"
	 * }
	 */

    @GetMapping("/profile")
    public ResponseEntity<MyUserResponse> getProfile(@AuthenticationPrincipal MyUserPrincipal principal) {
        MyUserResponse response = myUserService.getProfileByEmail(principal.getEmail());
        return ResponseEntity.ok(response);
    }
    //GET http://localhost:8080/api/v1/profile
    //

    @GetMapping("/admin/pending-users")
    public ResponseEntity<List<MyUserResponse>> listPendingUsers() {
        return ResponseEntity.ok(myUserService.listPendingUsers());
    }
    //GET http://localhost:8080/api/v1/admin/pending-users

    /**
     * POST /admin/users/{id}/approve — requires ROLE_ADMIN.
     * This is a state change operation hence must not be GET only POST
     */
    @PostMapping("/admin/users/{id}/approve")
    public ResponseEntity<Void> approveUser(@PathVariable Long id) {
        myUserService.approveUser(id);
        return ResponseEntity.noContent().build();
    }
    
    //POST http://localhost:8080/api/v1/admin/users/2/approve
}