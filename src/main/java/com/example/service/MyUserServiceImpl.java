package com.example.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.stereotype.Service;

import com.example.dto.PasswordChangeDTO;
import com.example.exception.PasswordMismatchException;

import lombok.AllArgsConstructor;

@AllArgsConstructor
@Service
public class MyUserServiceImpl implements MyUserService {
	PasswordEncoder passwordEncoder;
	UserDetailsManager userDetailsManager;
	
	@Override
	public String getWelcomeMessage(String username) {
		return "Hi! " + username + ", Glad to see you here";
	}

	@Override
	public void changePassword(PasswordChangeDTO passwordChangeDTO, UserDetails userDetails) {
		//Get the existing old password (Hashed) from the UserDetailsService as the userDetails does not contains password
		//because erased by the CredentialContainer
		String existingOldpassword = userDetailsManager.loadUserByUsername(userDetails.getUsername()).getPassword();
		
		if(passwordEncoder.matches(passwordChangeDTO.getOldPassword(), existingOldpassword)) {
			//You are here means old password and confirm password matched
			if(passwordChangeDTO.getNewPassword().equals(passwordChangeDTO.getConfirmPassword())) {
				//You are here means new password and confirm password matched
				//its time to update password
				userDetailsManager.changePassword(passwordChangeDTO.getOldPassword(), passwordEncoder.encode(passwordChangeDTO.getNewPassword()));
			}else {
				throw new PasswordMismatchException("Mismatched New Password and Confirm Password");
			}
		}else {
			throw new PasswordMismatchException("Invalid old password");
		}
	}
}
