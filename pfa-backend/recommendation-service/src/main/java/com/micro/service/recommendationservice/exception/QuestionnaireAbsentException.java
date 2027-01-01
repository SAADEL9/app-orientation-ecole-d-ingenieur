package com.micro.service.recommendationservice.exception;

/**
 * Aucun questionnaire n'a été enregistré pour le compte connecté.
 */
public class QuestionnaireAbsentException extends RuntimeException {

    public QuestionnaireAbsentException(String message) {
        super(message);
    }
}
