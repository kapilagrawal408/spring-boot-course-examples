package com.example.config;

import static com.example.constants.AuthorityNames.EXPIRE_ACCOUNT;
import static com.example.constants.AuthorityNames.GRANT_REVOKE_AUTHORITY;
import static com.example.constants.AuthorityNames.SUSPEND_RESTORE_ACCOUNT;
import static com.example.constants.AuthorityNames.VERIFY_KYC;
import static com.example.constants.AuthorityNames.VIEW_EMPLOYEES;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

import com.example.handler.JsonAccessDeniedHandler;
import com.example.handler.JsonAuthenticationEntryPoint;
import com.example.handler.JsonAuthenticationFailureHandler;
import com.example.handler.JsonAuthenticationSuccessHandler;
import com.example.handler.JsonLogoutSuccessHandler;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfiguration {

    private final JsonAuthenticationSuccessHandler successHandler;
    private final JsonAuthenticationFailureHandler failureHandler;
    private final JsonAuthenticationEntryPoint entryPoint;
    private final JsonAccessDeniedHandler accessDeniedHandler;
    private final JsonLogoutSuccessHandler logoutSuccessHandler;

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.POST, "/admin/employees/*/grant/*")
                    .hasAuthority(GRANT_REVOKE_AUTHORITY)

                .requestMatchers(HttpMethod.POST, "/admin/employees/*/revoke/*")
                    .hasAuthority(GRANT_REVOKE_AUTHORITY)

                .requestMatchers(HttpMethod.PATCH, "/admin/employees/*/expire")
                    .hasAuthority(EXPIRE_ACCOUNT)

                .requestMatchers(HttpMethod.PATCH, "/admin/employees/*/change_account_status/*")
                    .hasAuthority(SUSPEND_RESTORE_ACCOUNT)

                .requestMatchers(HttpMethod.GET, "/employees", "/employees/*")
                    .hasAuthority(VIEW_EMPLOYEES)

                .requestMatchers(HttpMethod.PUT, "/customers/*/kyc")
                    .hasAuthority(VERIFY_KYC)

                .requestMatchers(HttpMethod.GET, "/me", "/customers", "/customers/*")
                    .authenticated()

                .anyRequest().authenticated()
            )

            .formLogin(form -> form
                .successHandler(successHandler)
                .failureHandler(failureHandler)
                //.permitAll()	 use it iff you have customized the login page in spring
            )

            .logout(logout -> logout
                .deleteCookies("JSESSIONID")
                .logoutSuccessHandler(logoutSuccessHandler)
                //.permitAll()	use it iff you have customized the login page in spring
            )

            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(entryPoint)
                .accessDeniedHandler(accessDeniedHandler)
            );

        return http.build();
    }
}