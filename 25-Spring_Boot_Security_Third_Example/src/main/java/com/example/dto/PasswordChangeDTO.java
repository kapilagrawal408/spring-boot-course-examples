package com.example.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class PasswordChangeDTO {
	private String oldPassword;
	private String newPassword;
	private String confirmPassword;
}
