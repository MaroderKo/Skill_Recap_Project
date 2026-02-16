package com.dex.srp.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
public class IdempotencyRecord {
    private volatile IdempotencyStatus state;
    private volatile Instant expiresAt;

    public enum IdempotencyStatus {
        IN_PROGRESS,
        COMPLETED
    }
}
