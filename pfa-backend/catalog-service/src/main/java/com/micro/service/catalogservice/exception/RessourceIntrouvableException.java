package com.micro.service.catalogservice.exception;

public class RessourceIntrouvableException extends RuntimeException {

    private final String code;

    public RessourceIntrouvableException(String message) {
        this("RESSOURCE_INTROUVABLE", message);
    }

    public RessourceIntrouvableException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
