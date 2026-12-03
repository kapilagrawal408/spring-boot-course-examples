package com.example.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class JobApplicantRequestDTO {
	private String name;
	private String email;
	private String password;
	private String confirmPassword;
	private BigDecimal xPer;
	private BigDecimal xiiPer;
	private BigDecimal gradPer;
	private BigDecimal pgPer;
	private String address;
	private String phoneNo;
}
