package com.dex.srp.exception;

import com.dex.srp.domain.ErrorCode;

import java.util.Map;

public class JwtTokenIsInvalidException extends ApiException {
    public JwtTokenIsInvalidException(String message, Map<String, String> details) {
        super(message, ErrorCode.AUTHENTICATION_FAILED, details);
    }
}
