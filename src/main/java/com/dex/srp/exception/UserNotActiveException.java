package com.dex.srp.exception;

import com.dex.srp.domain.ErrorCode;

import java.util.Map;

public class UserNotActiveException extends ApiException {

    public UserNotActiveException(Map<String, String> details) {
        super(ErrorCode.USER_NOT_ACTIVE, details);
    }
}
