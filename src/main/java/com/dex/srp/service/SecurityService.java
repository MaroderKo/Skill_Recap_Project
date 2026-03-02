package com.dex.srp.service;

import com.dex.srp.domain.JwtTokenInfo;
import com.dex.srp.domain.User;
import com.dex.srp.exception.JwtTokenIsInvalidException;
import com.dex.srp.security.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Profile("security")
public class SecurityService {
    private final UserService userService;
    private final JwtProvider jwtProvider;

    public Pair<String, String> generateTokensByUserId(Long userId) {
        User user = userService.findById(userId);
        return jwtProvider.generateTokens(user);
    }

    public Pair<String, String> refreshTokens(String mainToken, String refreshToken) {
        JwtTokenInfo mainTokenInfo = jwtProvider.parseToken(mainToken);
        if (jwtProvider.isTokenValid(mainTokenInfo)) {
            JwtTokenInfo refreshTokenInfo = jwtProvider.parseToken(refreshToken);
            if (jwtProvider.isTokenValid(refreshTokenInfo) && jwtProvider.isTokenActive(refreshTokenInfo)) {
                return jwtProvider.tryRefreshTokens(refreshTokenInfo);

            } else {
                throw new JwtTokenIsInvalidException("Invalid refresh token", Map.of());
            }
        } else {
            throw new JwtTokenIsInvalidException("Invalid main token", Map.of());
        }
    }
}
