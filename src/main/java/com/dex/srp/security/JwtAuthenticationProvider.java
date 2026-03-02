package com.dex.srp.security;

import com.dex.srp.domain.JwtTokenInfo;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Profile("security")
public class JwtAuthenticationProvider implements AuthenticationProvider {

    private final JwtProvider jwtProvider;

    @Override
    public @Nullable Authentication authenticate(@NonNull Authentication authentication) throws AuthenticationException {
        if (authentication instanceof JwtAuthentication jwtAuth) {
            // validate token
            JwtTokenInfo mainTokenInfo = jwtProvider.parseToken(jwtAuth.getCredentials());
            if (mainTokenInfo != null && jwtProvider.isTokenActive(mainTokenInfo)) {

                var userDetails = new AuthenticationUserDetails(mainTokenInfo.userId(), mainTokenInfo.email(), mainTokenInfo.username());
                var authorities = mainTokenInfo.roles().stream().map(SimpleGrantedAuthority::new).collect(Collectors.toUnmodifiableSet());
                return new JwtAuthentication(userDetails, authorities);
            } else {
                throw new BadCredentialsException("Invalid access token");
            }
        }
        return null;
    }

    @Override
    public boolean supports(@NonNull Class<?> type) {
        return JwtAuthentication.class.isAssignableFrom(type);
    }
}
