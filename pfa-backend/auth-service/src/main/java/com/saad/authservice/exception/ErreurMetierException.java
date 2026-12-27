package com.saad.authservice.exception;

import org.springframework.http.HttpStatus;

/** Erreur métier portant un code stable exposé dans ProblemDetail.properties.code. */
public class ErreurMetierException extends RuntimeException {

    private final HttpStatus status;
    private final String code;

    public ErreurMetierException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }
}
