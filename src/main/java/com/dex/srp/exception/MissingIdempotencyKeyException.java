package com.dex.srp.exception;

import com.dex.srp.domain.ErrorCode;

import java.util.Map;

public class MissingIdempotencyKeyException extends ApiException {
    public MissingIdempotencyKeyException() {
        super(ErrorCode.PRECONDITION_FAILED, Map.of("idempotency_key", "Idempotency key is missing"));
    }
}
