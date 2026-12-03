package com.example.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.dto.PasswordChangeDTO;
import com.example.service.MyUserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;

@AllArgsConstructor
@RestController
@RequestMapping("/my_user")
public class MyUserController {
	private MyUserService myUserService;
	
	//Controller Knows about HTTP, Authentication, ResponseEntity, request/response.
	@GetMapping("/welcome")
	public ResponseEntity<String> postLogin(@AuthenticationPrincipal UserDetails user){
		String username = user.getUsername();
		String message = myUserService.getWelcomeMessage(username);
		return ResponseEntity.ok(message);
	}
	
	//GET http://localhost:8080/api/v1/my_user/welcome
	
	@PatchMapping("/change_password")
	public ResponseEntity<String> changePassword(@RequestBody PasswordChangeDTO newPassword, Authentication authentication, HttpServletRequest request, HttpServletResponse response){
		UserDetails userDetails = (UserDetails)authentication.getPrincipal();
		myUserService.changePassword(newPassword, userDetails);
		
		//This is to logout after password change
		new SecurityContextLogoutHandler().logout(request, response, authentication);
		
		return ResponseEntity.ok("Password Change Successfully, please login again");
	}
	
	/*
	 * PATCH http://localhost:8080/api/v1/my_user/change_password
	 * {
	 *   "oldPassword": "1234",
	 *   "newPassword": "4321",
	 *   "confirmPassword": "4321"
	 * }
	 */
	
	@GetMapping("/public")
	public ResponseEntity<String> getHiMessage(){
		return ResponseEntity.ok("Hello! Everybody is welcomed here");
	}
	
	//GET http://localhost:8080/api/v1/my_user/public
}
