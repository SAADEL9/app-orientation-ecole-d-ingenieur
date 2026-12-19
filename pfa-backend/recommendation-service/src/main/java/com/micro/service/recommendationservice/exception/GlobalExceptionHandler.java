package com.micro.service.recommendationservice.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tools.jackson.core.JacksonException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Erreurs du service au format {@code ProblemDetail} (RFC 9457), avec un code
 * métier dans la propriété d'extension {@code code}.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    public static final String CODE_QUESTIONNAIRE_INVALIDE = "QUESTIONNAIRE_INVALIDE";
    public static final String CODE_QUESTIONNAIRE_ABSENT = "QUESTIONNAIRE_ABSENT";
    public static final String CODE_CATALOGUE_INDISPONIBLE = "CATALOGUE_INDISPONIBLE";

    @ExceptionHandler(QuestionnaireAbsentException.class)
    public ProblemDetail handleQuestionnaireAbsent(QuestionnaireAbsentException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
        problem.setTitle("Questionnaire absent");
        problem.setProperty("code", CODE_QUESTIONNAIRE_ABSENT);
        return problem;
    }

    @ExceptionHandler(CatalogueIndisponibleException.class)
    public ProblemDetail handleCatalogueIndisponible(CatalogueIndisponibleException exception) {
        String detail = exception.getMessage() != null
                ? exception.getMessage()
                : CatalogueIndisponibleException.MESSAGE_PAR_DEFAUT;
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, detail);
        problem.setTitle("Catalogue indisponible");
        problem.setProperty("code", CODE_CATALOGUE_INDISPONIBLE);
        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException exception) {
        Map<String, String> champs = new LinkedHashMap<>();
        for (FieldError erreur : exception.getBindingResult().getFieldErrors()) {
            String message = erreur.getDefaultMessage() != null ? erreur.getDefaultMessage() : "Valeur invalide";
            champs.putIfAbsent(erreur.getField(), message);
        }
        return questionnaireInvalide(champs, "Un ou plusieurs champs sont invalides");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadable(HttpMessageNotReadableException exception) {
        Map<String, String> champs = new LinkedHashMap<>();
        Throwable cause = exception.getCause();
        while (cause != null && !(cause instanceof JacksonException)) {
            cause = cause.getCause();
        }
        if (cause instanceof JacksonException jackson && jackson.getPath() != null && !jackson.getPath().isEmpty()) {
            String champ = jackson.getPath().stream()
                    .map(JacksonException.Reference::getPropertyName)
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining("."));
            if (!champ.isEmpty()) {
                champs.put(champ, "Valeur invalide");
            }
        }
        return questionnaireInvalide(champs, "Le corps de la requête est illisible ou contient une valeur invalide");
    }

    private ProblemDetail questionnaireInvalide(Map<String, String> champs, String message) {
        String detail = champs.isEmpty()
                ? message
                : message + " : " + String.join(", ", champs.keySet());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
        problem.setTitle("Questionnaire invalide");
        problem.setProperty("code", CODE_QUESTIONNAIRE_INVALIDE);
        if (!champs.isEmpty()) {
            problem.setProperty("champs", champs);
        }
        return problem;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception exception) {
        // Préserve le ProblemDetail des exceptions Spring (401 jeton invalide, etc.)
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
