package com.dex.srp.exception;

import com.dex.srp.domain.ErrorCode;

import java.util.Map;

public class EntityCollisionException extends ApiException {
    public EntityCollisionException() {
        super(ErrorCode.CONCURRENT_COLLISION, Map.of());
    }
}
