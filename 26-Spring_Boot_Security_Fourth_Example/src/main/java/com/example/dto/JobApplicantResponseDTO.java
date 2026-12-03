package com.example.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class JobApplicantResponseDTO {
	private Integer id;
	private String name;
	private String email;
	private BigDecimal xPer;
	private BigDecimal xiiPer;
	private BigDecimal gradPer;
	private BigDecimal pgPer;
	private String address;
	private String phoneNo;
}
