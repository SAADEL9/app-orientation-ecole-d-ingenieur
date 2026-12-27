package com.micro.service.catalogservice.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ProblemDetail handleNotFound(RessourceIntrouvableException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
        problem.setTitle("Ressource introuvable");
        problem.setProperty("code", exception.getCode());
        return problem;
    }

    @ExceptionHandler(ConflitCatalogueException.class)
    public ProblemDetail handleConflit(ConflitCatalogueException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
        problem.setTitle("Conflit");
        problem.setProperty("code", exception.getCode());
        return problem;
    }

    @ExceptionHandler(DemandeInvalideException.class)
    public ProblemDetail handleDemandeInvalide(DemandeInvalideException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
        problem.setTitle("Demande invalide");
        problem.setProperty("code", exception.getCode());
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

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException exception) {
        Map<String, String> champs = new LinkedHashMap<>();
        for (FieldError erreur : exception.getBindingResult().getFieldErrors()) {
            champs.putIfAbsent(erreur.getField(),
                    erreur.getDefaultMessage() == null ? "Valeur invalide" : erreur.getDefaultMessage());
        }
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Un ou plusieurs champs sont invalides.");
        problem.setTitle("Demande invalide");
        problem.setProperty("code", "CORPS_INVALIDE");
        problem.setProperty("champs", champs);
        return problem;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleCorpsIllisible(HttpMessageNotReadableException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Le corps de la requête est invalide ou contient une valeur inconnue."
        );
        problem.setTitle("Demande invalide");
        problem.setProperty("code", "CORPS_INVALIDE");
        return problem;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleParametreMalType(MethodArgumentTypeMismatchException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Le paramètre « " + exception.getName() + " » est invalide."
        );
        problem.setTitle("Paramètre invalide");
        problem.setProperty("code", "PARAMETRE_INVALIDE");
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
