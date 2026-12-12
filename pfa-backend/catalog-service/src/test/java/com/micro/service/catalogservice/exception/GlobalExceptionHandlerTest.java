package com.micro.service.catalogservice.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleNotFound_ressourceAbsente_retourneProblemDetail404() {
        ProblemDetail problem = handler.handleNotFound(
                new RessourceIntrouvableException("École 99 introuvable")
        );

        assertThat(problem.getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
        assertThat(problem.getTitle()).isEqualTo("Ressource introuvable");
        assertThat(problem.getDetail()).isEqualTo("École 99 introuvable");
    }

    @Test
    void handleInvalidComparison_idsInvalides_retourneProblemDetail400() {
        ProblemDetail problem = handler.handleInvalidComparison(
                new ComparaisonInvalideException("La comparaison exige 2 ou 3 identifiants distincts")
        );

        assertThat(problem.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(problem.getTitle()).isEqualTo("Comparaison invalide");
        assertThat(problem.getDetail()).isEqualTo("La comparaison exige 2 ou 3 identifiants distincts");
    }

    @Test
    void handleInvalidParameter_parametreInvalide_retourneProblemDetail400() {
        ProblemDetail problem = handler.handleInvalidParameter(
                new ParametreInvalideException("Le tri par 'statut' n'est pas autorisé")
        );

        assertThat(problem.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(problem.getTitle()).isEqualTo("Paramètre invalide");
        assertThat(problem.getDetail()).isEqualTo("Le tri par 'statut' n'est pas autorisé");
    }

    @Test
    void handleUnexpected_exceptionSpringAvecStatut_conserveLeStatut() {
        ProblemDetail problem = handler.handleUnexpected(
                new ResponseStatusException(HttpStatus.BAD_REQUEST, "Paramètre invalide")
        );

        assertThat(problem.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }
}
