package com.dex.srp.security;

import com.dex.srp.domain.JwtTokenInfo;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.context.annotation.Profile;
import org.springframework.data.util.Pair;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
@Profile("security")
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtProvider jwtProvider;

    @Override
    protected void doFilterInternal(HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain) throws ServletException, IOException {
        String mainToken = request.getHeader("Authorization");
        String refreshToken = request.getHeader("X-Refresh-Token");

        if (mainToken == null && refreshToken == null) {
            filterChain.doFilter(request, response);
            return;
        }

        // validate token
        JwtTokenInfo mainTokenInfo = jwtProvider.parseToken(mainToken);
        if (jwtProvider.isTokenValid(mainTokenInfo) && jwtProvider.isTokenExpired(mainTokenInfo)) {
            JwtTokenInfo refreshTokenInfo = jwtProvider.parseToken(refreshToken);
            if (jwtProvider.isTokenValid(refreshTokenInfo) && !jwtProvider.isTokenExpired(refreshTokenInfo)) {
                Pair<String, String> newTokens = jwtProvider.tryRefreshTokens(refreshTokenInfo);
                if (newTokens != null) {
                    response.addHeader("X-Authentication-Token", newTokens.getFirst());
                    response.addHeader("X-Refresh-Token", newTokens.getSecond());
                    mainTokenInfo = jwtProvider.parseToken(newTokens.getFirst());
                }
            }
        }
        if (mainTokenInfo != null) {
            SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
            securityContext.setAuthentication(createAuthentication(mainTokenInfo));
            SecurityContextHolder.setContext(securityContext);
            logger.debug("Authentication Success");
            logger.debug("Authorities in context: " + SecurityContextHolder.getContext().getAuthentication().getAuthorities());
        }
        filterChain.doFilter(request, response);


    }

    private Authentication createAuthentication(JwtTokenInfo tokenInfo) {
        List<SimpleGrantedAuthority> grantedAuthorities = tokenInfo.roles().stream().map(SimpleGrantedAuthority::new).toList();
        return UsernamePasswordAuthenticationToken.authenticated(
                tokenInfo.username(), tokenInfo, grantedAuthorities);
    }
}
