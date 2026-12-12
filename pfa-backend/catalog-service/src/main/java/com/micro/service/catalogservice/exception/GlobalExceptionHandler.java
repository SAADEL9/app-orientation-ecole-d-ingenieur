package com.micro.service.catalogservice.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ProblemDetail handleNotFound(RessourceIntrouvableException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
        problem.setTitle("Ressource introuvable");
        return problem;
    }

    @ExceptionHandler(ParametreInvalideException.class)
    public ProblemDetail handleInvalidParameter(ParametreInvalideException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
        problem.setTitle("Paramètre invalide");
        return problem;
    }

    @ExceptionHandler(ComparaisonInvalideException.class)
    public ProblemDetail handleInvalidComparison(ComparaisonInvalideException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
        problem.setTitle("Comparaison invalide");
        return problem;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception exception) {
        // Préserve le ProblemDetail des exceptions Spring (validation, 404 par défaut, etc.)
        if (exception instanceof ErrorResponse errorResponse) {
            return errorResponse.getBody();
        }
        log.error("Erreur interne non gérée", exception);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Une erreur interne est survenue. Veuillez réessayer plus tard."
        );
        problem.setTitle("Erreur interne");
        return problem;
    }
}
