package com.example.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "job_applicant")
public class JobApplicant {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@Column(nullable = false, length = 50)
	private String name;
	
	@Column(nullable = false, length = 256, unique = true, updatable = false)
	private String email;
	
	@Column(nullable = false, length = 255)
	private String password;
	
	@Column(nullable = false, precision = 5, scale = 2)
	private BigDecimal xPer;
	
	@Column(nullable = false, precision = 5, scale = 2)
	private BigDecimal xiiPer;
	
	@Column(nullable = false, precision = 5, scale = 2)
	private BigDecimal gradPer;
	
	@Column(nullable = false, precision = 5, scale = 2)
	private BigDecimal pgPer;
	
	@Column(nullable = false, length = 100)
	private String address;
	
	@Column(nullable = false, length = 15)
	private String phoneNo;
}
