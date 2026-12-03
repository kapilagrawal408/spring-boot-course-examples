package com.example.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class MyConfig {
	@Bean
	SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
	    http.csrf(csrf -> csrf.disable())
	        .formLogin(Customizer.withDefaults())
	        .logout(Customizer.withDefaults())
	        .authorizeHttpRequests(auth -> auth
	            .requestMatchers("/my_user/public").permitAll()
	            .anyRequest().authenticated()
	        );
	    return http.build();
	}
	
	@Bean
	PasswordEncoder getPasswordEncoder() {
		return new BCryptPasswordEncoder();
	}
	
	@Bean
	UserDetailsManager userDetailsService(PasswordEncoder passwordEncoder) {
	    UserDetails alice = User.builder()
	            .username("alice")
	            .password(passwordEncoder.encode("1234"))
	            .build();

	    UserDetails bob = User.builder()
	            .username("bob")
	            .password(passwordEncoder.encode("4321"))
	            .build();

	    InMemoryUserDetailsManager manager = new InMemoryUserDetailsManager(alice, bob);
	    return manager;
	}
}
