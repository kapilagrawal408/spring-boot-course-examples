package com.example.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.model.JobApplicant;

public interface JobApplicantRepository extends JpaRepository<JobApplicant, Integer> {
	public Optional<JobApplicant> findByEmail(String email);
}
