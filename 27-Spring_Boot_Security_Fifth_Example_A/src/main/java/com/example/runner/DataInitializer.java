package com.example.runner;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.model.MyUser;
import com.example.repository.MyUserRepository;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Seeds a single admin user on application startup, if one does not
 * already exist.
 */
@Component
@AllArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {
	private static final String ADMIN_EMAIL = "admin@example.com";
	private static final String ADMIN_PASSWORD = "admin123";
	private static final String ADMIN_NAME = "Administrator";
	private static final String ROLE_ADMIN = "ROLE_ADMIN";
	
	private final MyUserRepository repository;
	private final PasswordEncoder passwordEncoder;
	
	@Override
	@Transactional
	public void run(String... args) {
	    if (!repository.existsByEmail(ADMIN_EMAIL)) {
	        MyUser admin = new MyUser(
	                ADMIN_EMAIL,
	                passwordEncoder.encode(ADMIN_PASSWORD),
	                ADMIN_NAME,
	                ROLE_ADMIN
	        );
	        repository.save(admin);
	    }
	}
}