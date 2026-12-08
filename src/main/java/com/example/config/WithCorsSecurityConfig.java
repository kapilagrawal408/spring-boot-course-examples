package com.example.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@Profile("with_cors_configuration") // <-- Activates only for this profile
public class WithCorsSecurityConfig {

	@Bean
    public CorsConfigurationSource apiCorsConfig() {
        CorsConfiguration config = new CorsConfiguration();

        // Exact origin of the frontend — do NOT use "*" (that would
        // force us into a different, more restrictive code path).
        config.setAllowedOrigins(List.of("http://127.0.0.1:5500"));

        // Only GET and POST — no PATCH yet. That comes in Phase 2.
        config.setAllowedMethods(List.of("GET", "POST"));
        
        /*
         * +-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
         * + The Spring Security gotcha  +
         * +-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
         * CORS specification says that the GET, POST and HEAD are allowed as simple request but Spring 
         * Security put a restriction that until applyPermitDefaultValues() is called on the CorsConfiguration
         * object the allowed methods are GET and HEAD only.
         * */

        // Only these two request headers are permitted.
        // For a simple request, the browser auto-sets Content-Type,
        // but listing it explicitly costs nothing and clarifies intent.
        config.setAllowedHeaders(List.of("Content-Type"));

        // 0 = do not cache the preflight. For simple requests this is
        // irrelevant (no preflight happens), but set it now so Phase 2
        // students see the OPTIONS request every time.
        config.setMaxAge(0L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
	
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http,
    		@Qualifier("apiCorsConfig") CorsConfigurationSource corsSource) throws Exception {
        http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
            .csrf(c -> c.disable())
            .cors(cors -> cors.configurationSource(corsSource));
        return http.build();
    }
}
