package com.saad.authservice.exception;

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

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestControllerAdvice
public class AuthExceptionHandler {

    @ExceptionHandler(ErreurMetierException.class)
    public ProblemDetail handleErreurMetier(ErreurMetierException exception) {
        HttpStatus status = exception.getStatus();
        String titre = switch (status) {
            case BAD_REQUEST -> "Demande invalide";
            case NOT_FOUND -> "Ressource introuvable";
            case FORBIDDEN -> "Accès refusé";
            default -> "Erreur";
        };
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, exception.getMessage());
        problem.setTitle(titre);
        problem.setProperty("code", exception.getCode());
        return problem;
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccesRefuse(AccessDeniedException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.FORBIDDEN, "Accès refusé : vous n'avez pas les droits nécessaires.");
        problem.setTitle("Accès refusé");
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
                "Le corps de la requête est invalide ou contient une valeur inconnue.");
        problem.setTitle("Demande invalide");
        problem.setProperty("code", "CORPS_INVALIDE");
        return problem;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleParametreMalType(MethodArgumentTypeMismatchException exception) {
        boolean identifiant = UUID.class.equals(exception.getRequiredType()) || "id".equals(exception.getName());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                identifiant
                        ? "L'identifiant fourni est invalide."
                        : "Le paramètre « " + exception.getName() + " » est invalide.");
        problem.setTitle("Demande invalide");
        problem.setProperty("code", identifiant ? "IDENTIFIANT_INVALIDE" : "PARAMETRE_INVALIDE");
        return problem;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception exception) {
        if (exception instanceof ErrorResponse errorResponse) {
            return errorResponse.getBody();
        }
        log.error("Erreur interne non gérée", exception);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Une erreur interne est survenue. Veuillez réessayer plus tard.");
        problem.setTitle("Erreur interne");
        return problem;
    }
}
