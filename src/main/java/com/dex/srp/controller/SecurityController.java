package com.dex.srp.controller;

import com.dex.srp.service.SecurityService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.data.util.Pair;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@Controller
@RequiredArgsConstructor
@Profile("security")
public class SecurityController {

    private final SecurityService securityService;

    @PostMapping("/login/refresh")
    public ResponseEntity<Void> refresh(@RequestHeader(HttpHeaders.AUTHORIZATION) String mainToken, @RequestHeader("X-Refresh-Token") String refreshToken) {
        Pair<String, String> newTokens = securityService.refreshTokens(mainToken, refreshToken);
        HttpHeaders headers = new HttpHeaders();
        headers.add("X-Authentication-Token", newTokens.getFirst());
        headers.add("X-Refresh-Token", newTokens.getSecond());
        return ResponseEntity.ok().headers(headers).build();
    }
}
