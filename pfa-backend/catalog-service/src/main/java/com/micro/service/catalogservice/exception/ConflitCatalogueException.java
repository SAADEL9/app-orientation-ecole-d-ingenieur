package com.micro.service.catalogservice.exception;

public class ConflitCatalogueException extends RuntimeException {

    private final String code;

    public ConflitCatalogueException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
