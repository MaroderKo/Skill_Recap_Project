package com.dex.srp.controller;

import com.dex.srp.service.SecurityService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.data.util.Pair;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
@RequiredArgsConstructor
@Profile("security & dev")
public class DevSecurityController {

    private final SecurityService securityService;

    @GetMapping("/login/{id}")
    public ResponseEntity<Void> login(@PathVariable Long id) {
        Pair<String, String> tokens = securityService.generateTokensByUserId(id);
        HttpHeaders headers = new HttpHeaders();
        headers.add("X-Authentication-Token", tokens.getFirst());
        headers.add("X-Refresh-Token", tokens.getSecond());
        return ResponseEntity.ok().headers(headers).build();
    }
}
