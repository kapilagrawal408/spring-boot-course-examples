package com.example.dto;

public record MyUserRegistrationRequest(String email, String password, 
		String confirmPassword, String name) {}