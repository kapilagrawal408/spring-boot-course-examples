package com.example.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity(debug = true)
public class MyConfig {
	@Bean
	SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
	    http
	        // 1. Disable CSRF so Postman can POST without a token
	        .csrf(csrf -> csrf.disable())

	        // 2. Enable Spring's built-in form login
	        //    - GET  /login  -> default HTML login page
	        //    - POST /login  -> authentication, creates a session
	        //    These URLs are handled by Spring's filters before authorization runs.
	        .formLogin(Customizer.withDefaults())

	        // 3. Enable Spring's built-in logout
	        //    - POST /logout -> invalidates session, clears SecurityContext,
	        //      redirects to /login?logout
	        .logout(Customizer.withDefaults())

	        // 4. URL rules (patterns are relative to the context path)
	        //    - /hello/hi  -> public
	        //    - everything else -> must be authenticated
	        .authorizeHttpRequests(auth -> auth
	            .requestMatchers("/hello/hi").permitAll()
	            .anyRequest().authenticated()
	        );

	    return http.build();
	}
}
