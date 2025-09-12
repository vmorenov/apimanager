package com.security.apimanager.config;

import com.security.apimanager.filter.AutoLoginFilter;
import com.security.apimanager.properties.UserAuthProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    @Order(2)
    public SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http,
                                                          AutoLoginFilter autoLoginFilter) throws Exception {
        http
            .cors(Customizer.withDefaults())
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/.well-known/**").permitAll()
                .requestMatchers("/oauth2/jwks/**").permitAll()
                .anyRequest().authenticated()
            );

        http.addFilterAfter(autoLoginFilter, SecurityContextHolderFilter.class);
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4200")); // ajusta según frontend
        config.setAllowedMethods(List.of("GET", "POST", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept", "X-Requested-With"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Expone el AuthenticationManager que se usará en AutoLoginFilter.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * Define el AutoLoginFilter como bean para inyectarlo en el SecurityFilterChain.
     */
    @Bean
    public AutoLoginFilter autoLoginFilter(AuthenticationConfiguration authConfig,
                                           UserAuthProperties props) throws Exception {
        return new AutoLoginFilter(authConfig.getAuthenticationManager(), props);
    }

    /**
     * Registra el usuario técnico en memoria para el AutoLogin.
     */
    @Bean
    public UserDetailsService userDetailsService(UserAuthProperties props, PasswordEncoder encoder) {
        var user = User.withUsername(props.getName())
                .password(encoder.encode(props.getPassword()))
                .roles("USER", "OIDC_USER")
                .build();
        return new InMemoryUserDetailsManager(user);
    }
}
