package com.micro.service.catalogservice.exception;

public class DemandeInvalideException extends RuntimeException {

    private final String code;

    public DemandeInvalideException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
