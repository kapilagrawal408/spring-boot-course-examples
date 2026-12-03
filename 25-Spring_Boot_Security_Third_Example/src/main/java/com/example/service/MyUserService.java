package com.example.service;

import org.springframework.security.core.userdetails.UserDetails;

import com.example.dto.PasswordChangeDTO;

public interface MyUserService {
	public String getWelcomeMessage(String username);
	public void changePassword(PasswordChangeDTO newPassword, UserDetails userDetails);
}