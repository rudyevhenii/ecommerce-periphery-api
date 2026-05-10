package com.github.rudyevhenii.ecommerce_stationery_api.config;

import com.github.rudyevhenii.ecommerce_stationery_api.auth.filter.JwtAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {
        return http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(registry ->
                        registry.requestMatchers(
                                        "/v3/api-docs/**",
                                        "/swagger-ui/**",
                                        "/swagger-ui.html",
                                        "/api/auth/**"
                                ).permitAll()
                                .requestMatchers(HttpMethod.GET,
                                        "/api/catalogs", "/api/catalogs/**",
                                        "/api/products", "/api/products/**"
                                ).permitAll()
                                .requestMatchers("/api/catalogs/**", "/api/products/**").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.GET, "/api/orders/all").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.PATCH, "/api/orders/**").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.POST, "/api/orders").authenticated()
                                .requestMatchers(HttpMethod.GET, "/api/orders", "/api/orders/**").authenticated()
                                .requestMatchers(HttpMethod.GET, "/api/promotions/active").permitAll()
                                .requestMatchers("/api/promotions/**").hasRole("ADMIN")
                                .requestMatchers("/api/users/**").authenticated()
                                .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) {
        return configuration.getAuthenticationManager();
    }

}
