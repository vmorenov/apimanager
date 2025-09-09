package com.security.apimanager.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configurers.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.SecurityContextHolderFilter;

@Configuration
public class AuthorizationServerSecurityConfig {

    private final UserAuthProperties userAuthProperties;

    public AuthorizationServerSecurityConfig(UserAuthProperties userAuthProperties) {
        this.userAuthProperties = userAuthProperties;
    }

    @Bean
    @Order(1)
    public SecurityFilterChain authorizationServerSecurityFilterChain(
            HttpSecurity http,
            AuthenticationConfiguration authConfig) throws Exception {

        OAuth2AuthorizationServerConfigurer authorizationServerConfigurer =
                new OAuth2AuthorizationServerConfigurer();
        authorizationServerConfigurer.oidc(Customizer.withDefaults());

        http
            .securityMatcher(authorizationServerConfigurer.getEndpointsMatcher())
            .with(authorizationServerConfigurer, Customizer.withDefaults())
            .csrf(csrf -> csrf.ignoringRequestMatchers(
                    authorizationServerConfigurer.getEndpointsMatcher()
            ));

        AuthenticationManager authenticationManager = authConfig.getAuthenticationManager();

        http.addFilterAfter(
                new AutoLoginFilter(
                        authenticationManager,
                        userAuthProperties.getName(),
                        userAuthProperties.getPassword()
                ),
                SecurityContextHolderFilter.class
        );

        return http.build();
    }
}
