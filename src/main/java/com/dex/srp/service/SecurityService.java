package com.dex.srp.service;

import com.dex.srp.domain.User;
import com.dex.srp.security.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;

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
}
