package com.micro.service.recommendationservice.exception;

/**
 * Pagination invalide d'une requête de classement : {@code page < 0} ou
 * {@code size} hors de 1–50.
 */
public class PaginationInvalideException extends RuntimeException {

    public PaginationInvalideException(String message) {
        super(message);
    }
}
