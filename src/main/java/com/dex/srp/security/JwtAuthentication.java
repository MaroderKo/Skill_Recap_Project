package com.dex.srp.security;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

@EqualsAndHashCode(callSuper = true)
@Getter
public class JwtAuthentication extends AbstractAuthenticationToken {
    private final @Nullable AuthenticationUserDetails principal;
    private final @Nullable String credentials;

    /**
     * Constructor used for an authentication request. The
     * {@link org.springframework.security.core.Authentication#isAuthenticated()} will
     * return <code>false</code>.
     *
     * @param credentials User JWT token
     */
    public JwtAuthentication(@NonNull String credentials) {
        super((Collection<? extends GrantedAuthority>) null);
        principal = null;
        this.credentials = credentials;
        setAuthenticated(false);
    }

    /**
     * Constructor used for an authentication response.
     * Constructor used for an authentication response. The
     * {@link org.springframework.security.core.Authentication#isAuthenticated()} will
     * return <code>true</code>.
     *
     * @param principal authentication user details
     */
    public JwtAuthentication(@NonNull AuthenticationUserDetails principal, Collection<? extends GrantedAuthority> authorities) {
        super(authorities);
        this.principal = principal;
        credentials = null;
        setAuthenticated(true);
    }
}
