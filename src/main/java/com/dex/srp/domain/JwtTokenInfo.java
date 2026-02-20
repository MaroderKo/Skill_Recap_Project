package com.dex.srp.domain;

import java.util.Date;
import java.util.List;

public record JwtTokenInfo(
        String tokenId,
        Long userId,
        String username,
        String email,
        List<String> roles,
        Date expirationDate,
        boolean isRefresh
) {
}
