package com.dex.srp.security;

import java.io.Serializable;

public record AuthenticationUserDetails(
        Long id,
        String email,
        String username
) implements Serializable {
}
