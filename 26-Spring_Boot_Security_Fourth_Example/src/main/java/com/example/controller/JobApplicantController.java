package com.example.controller;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.dto.JobApplicantRequestDTO;
import com.example.dto.JobApplicantResponseDTO;
import com.example.dto.PasswordChangeDTO;
import com.example.exception.PasswordMismatchException;
import com.example.principal.JobApplicantPrincipal;
import com.example.service.JobApplicantService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;

@AllArgsConstructor
@RestController
@RequestMapping(value = "/job_applicant")
public class JobApplicantController {
	private JobApplicantService jobApplicantService;
	
	@PostMapping("/register")
	public ResponseEntity<JobApplicantResponseDTO> registerJobApplicant(@RequestBody JobApplicantRequestDTO jobApplicant){
		if (!jobApplicant.getPassword().equals(jobApplicant.getConfirmPassword())) {
		    throw new PasswordMismatchException("Mismatched Password and Confirm Password");
		}
		JobApplicantResponseDTO savedJobApplicant = jobApplicantService.registerJobApplicant(jobApplicant);
		ResponseEntity<JobApplicantResponseDTO> response = new ResponseEntity<>(savedJobApplicant, HttpStatus.CREATED);
		return response;
	}
	
	/*
	 * POST http://localhost:8080/api/v1/job_applicant/register
	 * {
	 * 	"name": "kapil",
	 *  "email": "kapil@example.com",
	 *  "password": "1234",
	 *  "confirmPassword": "1234",
	 *  "xPer": 75.25,
	 *  "xiiPer": 78.25,
	 *  "gradPer": 81.25,
	 *  "pgPer": 84.25,
	 *  "address": "Jaipur, Rajasthan",
	 *  "phoneNo": 9865321245
	 * }
	 * 
	 * Output
	 * status: 201
	 * {
	 * 	"name": "kapil",
	 *  "email": "kapil@example.com",
	 *  "xPer": 75.25,
	 *  "xiiPer": 78.25,
	 *  "gradPer": 81.25,
	 *  "pgPer": 84.25,
	 *  "address": "Jaipur, Rajasthan",
	 *  "phoneNo": 9865321245
	 * }
	 */
	
	@GetMapping("/view_profile")
	public ResponseEntity<JobApplicantResponseDTO> viewProfile(Authentication authentication){
		JobApplicantPrincipal principal = (JobApplicantPrincipal)authentication.getPrincipal();
		JobApplicantResponseDTO jobApplicantResponseDTO = jobApplicantService.getUserDetailsByEmail(principal.getEmail());
		return ResponseEntity.ok(jobApplicantResponseDTO);
	}
	
	/*
	 * GET http://localhost:8080/api/v1/job_applicant/view_profile
	 * Output
	 * status: 200
	 * {
	 *  "id": 1,
	 * 	"name": "kapil",
	 *  "email": "kapil@example.com",
	 *  "xPer": 75.25,
	 *  "xiiPer": 78.25,
	 *  "gradPer": 81.25,
	 *  "pgPer": 84.25,
	 *  "address": "Jaipur, Rajasthan",
	 *  "phoneNo": 9865321245
	 * }
	 */
	
	@PatchMapping("/change_password")
	public ResponseEntity<String> changePassword(@RequestBody PasswordChangeDTO newPassword, Authentication authentication, HttpServletRequest request, HttpServletResponse response){
		JobApplicantPrincipal jobApplicantPrincipal = (JobApplicantPrincipal)authentication.getPrincipal();
		jobApplicantService.changePassword(newPassword, jobApplicantPrincipal);
		
		//This is to logout after password change
		new SecurityContextLogoutHandler().logout(request, response, authentication);
		return ResponseEntity.ok("Password Change Successfully, please login again");
	}
	
	/*
	 * PATCH http://localhost:8080/api/v1/job_applicant/change_password 
	 * {
	 * 	"oldPassword": "1234", 
	 * 	"newPassword": "4321", 
	 * 	"confirmPassword": "4321" 
	 * }
	 */
}