package com.dex.srp.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor
public enum ErrorCode {
    ENTITY_NOT_FOUND(HttpStatus.NOT_FOUND, "Entity not found"),
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "Validation failed"),
    RESOURCE_ALREADY_EXISTS(HttpStatus.CONFLICT, "Resource already exists"),
    CONCURRENT_COLLISION(HttpStatus.CONFLICT, "Entity was already changed by another user"),
    BAD_REQUEST(HttpStatus.BAD_REQUEST, "Request is invalid"),
    DUPLICATE_REQUEST(HttpStatus.CONFLICT, "Request was already accepted"),
    PRECONDITION_FAILED(HttpStatus.PRECONDITION_FAILED, "Precondition Failed"),
    AUTHENTICATION_FAILED(HttpStatus.UNAUTHORIZED, "Authentication Failed"),
    ACTION_FORBIDDEN(HttpStatus.FORBIDDEN, "You can't perform this action"),
    USER_NOT_ACTIVE(HttpStatus.FORBIDDEN, "User is not active"),
    ;

    @Getter
    private final HttpStatus httpStatus;

    @Getter
    private final String defaultMessage;

}
