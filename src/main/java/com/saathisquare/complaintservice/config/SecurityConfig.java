package com.saathisquare.complaintservice.config;

import com.saathisquare.complaintservice.filter.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final CorrelationIdFilter correlationIdFilter;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(CorrelationIdFilter correlationIdFilter, JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.correlationIdFilter = correlationIdFilter;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Public health check endpoints
                .requestMatchers("/actuator/**", "/health").permitAll()
                
                // Complaint endpoints - requires authentication
                .requestMatchers("/api/complaints").hasAnyRole("ADMIN", "USER", "MANAGER", "RWA")
                .requestMatchers("/api/complaints/**").hasAnyRole("ADMIN", "USER", "MANAGER", "RWA")
                
                // Admin/Manager-only endpoints
                .requestMatchers("/api/complaints/**/assign").hasAnyRole("ADMIN", "RWA", "MANAGER")
                .requestMatchers("/api/complaints/**/resolve").hasAnyRole("ADMIN", "RWA", "MANAGER")
                
                // All other requests require authentication
                .anyRequest().authenticated()
            )
            .addFilterBefore(correlationIdFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}

