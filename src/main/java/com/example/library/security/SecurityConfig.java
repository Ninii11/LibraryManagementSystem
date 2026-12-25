package com.example.library.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            RestAuthenticationEntryPoint authenticationEntryPoint)
            throws Exception {

        http
                // Pure REST API: CSRF protection is disabled
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Swagger UI and OpenAPI docs are public
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/error").permitAll()
                        // H2 console stays available as before
                        .requestMatchers(PathPatternRequestMatcher.withDefaults()
                                .matcher("/h2-console/**")).permitAll()
                        // Read operations are public
                        .requestMatchers(HttpMethod.GET, "/**").permitAll()
                        // Write operations (POST, PUT, DELETE) need login
                        .anyRequest().authenticated())
                .headers(headers -> headers
                        .frameOptions(frame -> frame.sameOrigin()))
                .httpBasic(basic -> basic
                        .authenticationEntryPoint(authenticationEntryPoint))
                .logout(Customizer.withDefaults());

        return http.build();
    }
}
