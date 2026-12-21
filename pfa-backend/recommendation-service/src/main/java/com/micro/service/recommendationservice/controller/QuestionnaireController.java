package com.micro.service.recommendationservice.controller;

import com.micro.service.recommendationservice.dto.DerniereSoumissionResponse;
import com.micro.service.recommendationservice.dto.QuestionnaireSubmissionRequest;
import com.micro.service.recommendationservice.dto.QuestionnaireSubmissionResponse;
import com.micro.service.recommendationservice.service.QuestionnaireService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/recommendation/questionnaire")
@RequiredArgsConstructor
@Tag(name = "Questionnaire d'orientation", description = "Enregistrement et consultation des réponses du questionnaire")
public class QuestionnaireController {

    private final QuestionnaireService questionnaireService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Enregistrer les réponses du questionnaire",
            description = "Accessible uniquement aux utilisateurs authentifiés. La soumission est reliée au compte du porteur du jeton. "
                    + "Les réponses suivent le contrat canonique version 2 ; une soumission invalide renvoie 400 avec le code QUESTIONNAIRE_INVALIDE.")
    @ApiResponse(responseCode = "201", description = "Soumission enregistrée")
    @ApiResponse(responseCode = "400", description = "Réponses invalides (champ manquant, hors bornes ou code inconnu)",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public QuestionnaireSubmissionResponse soumettre(@AuthenticationPrincipal Jwt jwt,
                                                     @Valid @RequestBody QuestionnaireSubmissionRequest request) {
        return questionnaireService.enregistrer(utilisateurId(jwt), request.answers());
    }

    @GetMapping("/derniere")
    @Operation(summary = "Consulter la dernière soumission du questionnaire",
            description = "Retourne l'identifiant, la date et la version du contrat de la dernière soumission du compte connecté. "
                    + "Une soumission antérieure au versionnage est lue en version 1.")
    @ApiResponse(responseCode = "200", description = "Dernière soumission du compte")
    @ApiResponse(responseCode = "404", description = "Aucun questionnaire enregistré pour ce compte",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public DerniereSoumissionResponse derniere(@AuthenticationPrincipal Jwt jwt) {
        return questionnaireService.derniere(utilisateurId(jwt));
    }

    private UUID utilisateurId(Jwt jwt) {
        try {
            return UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Jeton invalide");
        }
    }
}
