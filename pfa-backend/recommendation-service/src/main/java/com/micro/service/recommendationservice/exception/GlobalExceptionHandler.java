package com.micro.service.recommendationservice.exception;

import com.micro.service.recommendationservice.dto.PonderationRequest;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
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
    public static final String CODE_PONDERATION_INVALIDE = "PONDERATION_INVALIDE";
    public static final String CODE_PAGINATION_INVALIDE = "PAGINATION_INVALIDE";
    public static final String CODE_PARAMETRE_INVALIDE = "PARAMETRE_INVALIDE";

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

    @ExceptionHandler(PonderationInvalideException.class)
    public ProblemDetail handlePonderationInvalide(PonderationInvalideException exception) {
        return ponderationInvalide(exception.getChamps(),
                exception.getMessage() != null ? exception.getMessage() : "Un ou plusieurs poids sont invalides");
    }

    @ExceptionHandler(PaginationInvalideException.class)
    public ProblemDetail handlePaginationInvalide(PaginationInvalideException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
        problem.setTitle("Pagination invalide");
        problem.setProperty("code", CODE_PAGINATION_INVALIDE);
        return problem;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException exception) {
        String parametre = exception.getName();
        boolean pagination = "page".equals(parametre) || "size".equals(parametre);
        String detail = pagination
                ? "Le paramètre " + parametre + " doit être un entier"
                : "Le paramètre " + parametre + " est invalide";
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
        if (pagination) {
            problem.setTitle("Pagination invalide");
            problem.setProperty("code", CODE_PAGINATION_INVALIDE);
        } else {
            problem.setTitle("Paramètre invalide");
            problem.setProperty("code", CODE_PARAMETRE_INVALIDE);
        }
        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException exception) {
        Map<String, String> champs = new LinkedHashMap<>();
        for (FieldError erreur : exception.getBindingResult().getFieldErrors()) {
            String message = erreur.getDefaultMessage() != null ? erreur.getDefaultMessage() : "Valeur invalide";
            champs.putIfAbsent(erreur.getField(), message);
        }
        if (exception.getBindingResult().getTarget() instanceof PonderationRequest) {
            return ponderationInvalide(champs, "Un ou plusieurs poids sont invalides");
        }
        return questionnaireInvalide(champs, "Un ou plusieurs champs sont invalides");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadable(HttpMessageNotReadableException exception, HttpServletRequest request) {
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
        if (requetePonderation(request)) {
            return ponderationInvalide(champs,
                    "Le corps de la requête est illisible ou contient une valeur invalide");
        }
        return questionnaireInvalide(champs, "Le corps de la requête est illisible ou contient une valeur invalide");
    }

    private boolean requetePonderation(HttpServletRequest request) {
        String uri = request == null ? null : request.getRequestURI();
        return uri != null && (uri.equals("/recommendation/ponderation")
                || uri.startsWith("/recommendation/ponderation/")
                || uri.equals("/recommendation/recommandations/apercu")
                || uri.startsWith("/recommendation/recommandations/apercu/"));
    }

    private ProblemDetail ponderationInvalide(Map<String, String> champs, String message) {
        String detail = champs.isEmpty()
                ? message
                : message + " : " + String.join(", ", champs.keySet());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
        problem.setTitle("Pondération invalide");
        problem.setProperty("code", CODE_PONDERATION_INVALIDE);
        if (!champs.isEmpty()) {
            problem.setProperty("champs", champs);
        }
        return problem;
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

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccesRefuse(AccessDeniedException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.FORBIDDEN, "Accès refusé : vous n'avez pas les droits nécessaires.");
        problem.setTitle("Accès refusé");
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
