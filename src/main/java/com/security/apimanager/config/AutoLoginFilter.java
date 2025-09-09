package com.security.apimanager.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class AutoLoginFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(AutoLoginFilter.class);

    private final AuthenticationManager authenticationManager;
    private final String username;
    private final String password;

    public AutoLoginFilter(AuthenticationManager authenticationManager, String username, String password) {
        this.authenticationManager = authenticationManager;
        this.username = username;
        this.password = password;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        String path = request.getRequestURI();

        if (path.startsWith("/oauth2/authorize")
                && SecurityContextHolder.getContext().getAuthentication() == null) {

            log.info("⚡ AutoLoginFilter activado para {}", path);

            UsernamePasswordAuthenticationToken authRequest =
                    new UsernamePasswordAuthenticationToken(username, password);

            Authentication authentication = authenticationManager.authenticate(authRequest);

            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);

            HttpSession session = request.getSession(true);
            session.setAttribute(
                    HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                    context);

            log.info("✅ Usuario '{}' autenticado y guardado en sesión", authentication.getName());
        }

        filterChain.doFilter(request, response);
    }
}
