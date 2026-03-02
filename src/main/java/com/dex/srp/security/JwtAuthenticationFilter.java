package com.dex.srp.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final AuthenticationManager authenticationManager;
    private final AuthenticationEntryPoint authenticationEntryPoint;

    @Override
    protected void doFilterInternal(HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain) throws ServletException, IOException {
        String mainToken = request.getHeader("Authorization");
        if (mainToken == null) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            JwtAuthentication preAuthentication = new JwtAuthentication(mainToken);

            var postAuthentication = authenticationManager.authenticate(preAuthentication);

            SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
            securityContext.setAuthentication(postAuthentication);
            SecurityContextHolder.setContext(securityContext);

            if (SecurityContextHolder.getContext().getAuthentication() != null) {
                logger.debug("Authentication Success");
                logger.debug("Authorities in context: " + SecurityContextHolder.getContext().getAuthentication().getAuthorities());
            }
            filterChain.doFilter(request, response);
        } catch (AuthenticationException ex) {
            SecurityContextHolder.clearContext();
            authenticationEntryPoint.commence(request, response, ex);
        }

    }
}
