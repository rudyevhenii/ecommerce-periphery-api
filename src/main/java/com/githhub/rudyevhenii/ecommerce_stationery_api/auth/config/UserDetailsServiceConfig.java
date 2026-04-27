package com.githhub.rudyevhenii.ecommerce_stationery_api.auth.config;

import com.githhub.rudyevhenii.ecommerce_stationery_api.exception.ResourceNotFoundException;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.UserDetailsService;

@Configuration
@RequiredArgsConstructor
public class UserDetailsServiceConfig {

    private final UserRepository userRepository;

    @Bean
    public UserDetailsService loadUserByUsername() {
        return email -> userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User does not exist with email: %s"
                        .formatted(email)));
    }
}
