package com.eric;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Disable CSRF pentru API REST
                .csrf(csrf -> csrf.disable())

                // Configurează CORS
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // Configurează autorizarea
                .authorizeHttpRequests(authz -> authz
                        // Permite toate endpoint-urile pentru moment (development)
                        .anyRequest().permitAll()
                )

                // Stateless session pentru API REST
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Permite toate originile pentru development - FOLOSEȘTE allowedOriginPatterns
        configuration.setAllowedOriginPatterns(Arrays.asList("*"));

        // Permite toate metodele HTTP
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "HEAD"));

        // Permite toate header-urile
        configuration.setAllowedHeaders(Arrays.asList("*"));

        // Permite credențiale
        configuration.setAllowCredentials(true);

        // Cache preflight pentru 1 oră
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}