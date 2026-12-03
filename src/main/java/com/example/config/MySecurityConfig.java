package com.example.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.example.service.JobApplicantService;

@Configuration
public class MySecurityConfig {
	@Bean
	SecurityFilterChain getSecurityConfig(HttpSecurity http) {
		http.csrf(csrf -> csrf.disable())
		.formLogin(Customizer.withDefaults())
		.logout(Customizer.withDefaults())
		.authorizeHttpRequests(
				auth -> auth.requestMatchers("/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**", "/job_applicant/register")
				.permitAll().anyRequest().authenticated());
		return http.build();
	}
	
	@Bean
	PasswordEncoder getPasswordEncoder() {
		return new BCryptPasswordEncoder();
	}
	
	/*
	 * For Spring Boot 4.1 :: Spring Security auto-configures a
	 * DaoAuthenticationProvider. If your application exposes both a
	 * UserDetailsService and a PasswordEncoder, you no longer need to manually
	 * create the provider bean. The auto-configuration creates the
	 * DaoAuthenticationProvider with your UserDetailsService and calls
	 * setPasswordEncoder with your PasswordEncoder bean.
	 */
	
	/*
	 * For older version (Check the Spring Security Documentation for DaoAuthenticatonProvide class
	 * as constructor and setter may vary a lot)
	 * 
	 * Here is manual configuration
	 * @Bean
	 * DaoAuthenticationProvider authenticationProvider( JobApplicantService jobApplicantService, 
	 * 		PasswordEncoder passwordEncoder) {
	 * 	DaoAuthenticationProvider provider = new DaoAuthenticationProvider(jobApplicantService);
	 * 	provider.setPasswordEncoder(passwordEncoder); return provider; 
	 * }
	 */
}