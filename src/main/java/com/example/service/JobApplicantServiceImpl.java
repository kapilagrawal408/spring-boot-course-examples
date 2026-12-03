package com.example.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.dto.JobApplicantRequestDTO;
import com.example.dto.JobApplicantResponseDTO;
import com.example.dto.PasswordChangeDTO;
import com.example.exception.PasswordMismatchException;
import com.example.exception.UserAlreadyExistsException;
import com.example.mapper.JobApplicantEntityToJobApplicantDTOMapper;
import com.example.model.JobApplicant;
import com.example.principal.JobApplicantPrincipal;
import com.example.repository.JobApplicantRepository;

import lombok.AllArgsConstructor;

@AllArgsConstructor
@Service
@Transactional(readOnly = true)
public class JobApplicantServiceImpl implements JobApplicantService {

	private JobApplicantRepository jobApplicantRepository;
	private JobApplicantEntityToJobApplicantDTOMapper mapper;
	private PasswordEncoder passwordEncoder;
	
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		JobApplicant jobApplicant = jobApplicantRepository.findByEmail(username).orElseThrow(() -> new UsernameNotFoundException("Not Userw for email " + username));
		
		//get the Principal object from the jobApplicant entity object
		JobApplicantPrincipal principal = new JobApplicantPrincipal(jobApplicant.getId(), jobApplicant.getName(), jobApplicant.getEmail(), jobApplicant.getPassword());
		
		return principal;
	}
	
	@Override
	public JobApplicantResponseDTO getUserDetailsByEmail(String email) throws UsernameNotFoundException {
		JobApplicant jobApplicant = jobApplicantRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("Not Userw for email " + email));
		
		//Convert the Entity to ResponseDTO
		JobApplicantResponseDTO jobApplicantResponseDTO = mapper.toDTO(jobApplicant);
		return jobApplicantResponseDTO;
	}
	
	@Override
	@Transactional
	public JobApplicantResponseDTO registerJobApplicant(JobApplicantRequestDTO jobApplicant) throws UserAlreadyExistsException{
	    if (jobApplicantRepository.findByEmail(jobApplicant.getEmail()).isPresent()) {
	        throw new UserAlreadyExistsException(jobApplicant.getEmail());
	    }
		//Encode the password
		jobApplicant.setPassword(passwordEncoder.encode(jobApplicant.getPassword()));
		
		//Get JobApplicant Entity from JobApplicantRequestDTO
		JobApplicant entity = mapper.toEntity(jobApplicant);
		return mapper.toDTO(jobApplicantRepository.save(entity));
	}	
	
	@Override
	@Transactional
	public void changePassword(PasswordChangeDTO passwordChangeDTO, JobApplicantPrincipal jobApplicantPrincipal) {
		JobApplicant jobApplicant = jobApplicantRepository.findByEmail(jobApplicantPrincipal.getEmail()).orElseThrow(() -> new UsernameNotFoundException("Not User for email " + jobApplicantPrincipal.getEmail()));
		
		boolean isOldPasswordVerified = passwordEncoder.matches(passwordChangeDTO.getOldPassword(), jobApplicant.getPassword());
		
		if(isOldPasswordVerified) {
			//You are here means old password and confirm password matched
			if(passwordChangeDTO.getNewPassword().equals(passwordChangeDTO.getConfirmPassword())) {
				//You are here means new password and confirm password matched
				//its time to update password
				jobApplicant.setPassword(passwordEncoder.encode(passwordChangeDTO.getNewPassword()));
				//jobApplicant is a managed entity hence password will be change by JPA
			}else {
				throw new PasswordMismatchException("Mismatched New Password and Confirm Password");
			}
		}else {
			throw new PasswordMismatchException("Invalid old Password");
		}
	}
}