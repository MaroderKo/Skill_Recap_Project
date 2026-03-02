package com.dex.srp.security;

import com.dex.srp.domain.EntityStatus;
import com.dex.srp.domain.JwtTokenInfo;
import com.dex.srp.domain.User;
import com.dex.srp.exception.JwtTokenIsInvalidException;
import com.dex.srp.exception.UserNotActiveException;
import com.dex.srp.service.UserService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
@Profile("security")
public class JwtProvider {

    private final UserService userService;
    @Value("${jwt.secret}")
    private String jwtSecret;
    @Value("${jwt.ttl.main:5}")
    private int jwtTtlMain;
    @Value("${jwt.ttl.refresh:60}")
    private int jwtTtlRefresh;
    @Value("${jwt.prefix:'Bearer '}")
    private String tokenPrefix;

    public Pair<String, String> generateTokens(User user) {
        return Pair.of(generateToken(user, false), generateToken(user, true));
    }

    public boolean isTokenValid(JwtTokenInfo tokenInfo) {
        return tokenInfo != null;
    }

    public boolean isTokenActive(JwtTokenInfo tokenInfo) {
        return tokenInfo.expirationDate().after(Date.from(Instant.now()));
    }

    public Pair<String, String> tryRefreshTokens(JwtTokenInfo refreshToken) {
        if (refreshToken.isRefresh()) {
            User user = userService.findById(refreshToken.userId());
            if (user.getStatus() == EntityStatus.ACTIVE) {
                String newMainToken = generateToken(user, false);
                String newRefreshToken = generateToken(user, true);
                return Pair.of(newMainToken, newRefreshToken);
            } else {
                throw new UserNotActiveException(Map.of());
            }
        }
        throw new JwtTokenIsInvalidException("Invalid refresh token", Map.of());
    }

    public JwtTokenInfo parseToken(String token) {
        if (token == null || !token.startsWith(tokenPrefix))
        {
            return null;
        }
        try {
            String cleanToken = removePrefix(token);
            Jws<Claims> jws = Jwts.parser().verifyWith(Keys.hmacShaKeyFor(jwtSecret.getBytes()))
                    .build()
                    .parseSignedClaims(cleanToken);
            Claims claims = jws.getPayload();
            return new JwtTokenInfo(
                    claims.getId(),
                    claims.get("user_id", Long.class),
                    claims.get("username", String.class),
                    claims.get("email", String.class),
//                    ((List<String>) claims.get("roles")).stream().map(UserRole::valueOf).collect(Collectors.toUnmodifiableSet()),
                    ((List<String>) claims.get("roles")),
                    claims.getExpiration(),
                    claims.get("refresh", Boolean.class)
            );
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    private String generateToken(User user, boolean isRefresh) {
        Instant now = Instant.now();
        Duration jwtTTLDuration = Duration.ofMinutes(isRefresh ? jwtTtlRefresh : jwtTtlMain);
        String token = Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(user.getUsername())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(jwtTTLDuration)))
                .claim("user_id", user.getId())
                .claim("username", user.getUsername())
                .claim("email", user.getEmail())
                .claim("roles", List.of(user.getRole().name()))
                .claim("refresh", isRefresh)
                .signWith(Keys.hmacShaKeyFor(jwtSecret.getBytes()))
                .compact();
        token = addPrefix(token);
        log.debug("created token for user {}", user.getUsername());
        return token;
    }

    private String addPrefix(String token) {
        return tokenPrefix.concat(token);
    }

    private String removePrefix(String token)
    {
        return token.replace(tokenPrefix, "");
    }
}
