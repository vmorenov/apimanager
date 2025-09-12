package com.security.apimanager.filter;

import com.security.apimanager.properties.UserAuthProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.lang.NonNull;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtro que fuerza login automático con un usuario técnico,
 * evitando que el Authorization Server muestre un formulario de login.
 */
public class AutoLoginFilter extends OncePerRequestFilter {

    private final AuthenticationManager authenticationManager;
    private final String username;
    private final String password;

    public AutoLoginFilter(AuthenticationManager authenticationManager, UserAuthProperties props) {
        this.authenticationManager = authenticationManager;
        this.username = props.getName();
        this.password = props.getPassword();
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {

        // Solo si no hay autenticación activa
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            UsernamePasswordAuthenticationToken authRequest =
                    new UsernamePasswordAuthenticationToken(username, password);

            Authentication authResult = authenticationManager.authenticate(authRequest);

            if (authResult.isAuthenticated()) {
                SecurityContextHolder.getContext().setAuthentication(authResult);
            }
        }

        filterChain.doFilter(request, response);
    }
}
