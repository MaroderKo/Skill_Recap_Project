package com.dex.srp.exception;

import com.dex.srp.domain.ErrorCode;

import java.util.Map;

public class DuplicateRequestException extends ApiException {
    public DuplicateRequestException(String message) {
        super(message, ErrorCode.DUPLICATE_REQUEST, Map.of());
    }
}
