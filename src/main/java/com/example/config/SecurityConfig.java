package com.example.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

import com.example.provider.PendingApprovalAwareAuthenticationProvider;
import com.example.service.MyUserService;

@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    PendingApprovalAwareAuthenticationProvider pendingApprovalAwareAuthenticationProvider(
            MyUserService myUserService, PasswordEncoder passwordEncoder) {
        return new PendingApprovalAwareAuthenticationProvider(myUserService, passwordEncoder);
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, 
    		PendingApprovalAwareAuthenticationProvider authenticationProvider,
    		 AuthenticationFailureHandler failureHandler,
    		 AccessDeniedHandler accessDeniedHandler) throws Exception {

        http.authenticationProvider(authenticationProvider)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/register").permitAll()
                .requestMatchers("/profile").hasAnyRole("PERM_USER", "ADMIN")
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form.failureHandler(failureHandler))
            .logout(Customizer.withDefaults())
            .csrf(csrf -> csrf.disable())
            .exceptionHandling(ex -> ex
                    .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                    .accessDeniedHandler(accessDeniedHandler));

        return http.build();
    }
}