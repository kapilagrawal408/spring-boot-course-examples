package com.example.service;

import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.example.dto.JobApplicantRequestDTO;
import com.example.dto.JobApplicantResponseDTO;
import com.example.dto.PasswordChangeDTO;
import com.example.exception.UserAlreadyExistsException;
import com.example.principal.JobApplicantPrincipal;

public interface JobApplicantService extends UserDetailsService {
	public JobApplicantResponseDTO registerJobApplicant(JobApplicantRequestDTO jobApplicant) throws UserAlreadyExistsException;
	public JobApplicantResponseDTO getUserDetailsByEmail(String email) throws UsernameNotFoundException;
	public void changePassword(PasswordChangeDTO passwordChangeDTO, JobApplicantPrincipal jobApplicantPrincipal);
}