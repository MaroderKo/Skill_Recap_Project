package com.dex.srp.security;

import java.io.Serializable;
import java.security.Principal;

public record AuthenticationUserDetails(
        Long id,
        String email,
        String username
) implements Serializable, Principal {
    @Override
    public String getName() {
        return username != null ? username : email;
    }
}
