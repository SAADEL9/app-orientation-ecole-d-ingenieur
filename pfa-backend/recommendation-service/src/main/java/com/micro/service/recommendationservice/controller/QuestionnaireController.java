package com.micro.service.recommendationservice.controller;

import com.micro.service.recommendationservice.dto.QuestionnaireSubmissionRequest;
import com.micro.service.recommendationservice.dto.QuestionnaireSubmissionResponse;
import com.micro.service.recommendationservice.service.QuestionnaireService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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
@Tag(name = "Questionnaire d'orientation", description = "Enregistrement des réponses du questionnaire")
public class QuestionnaireController {

    private final QuestionnaireService questionnaireService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Enregistrer les réponses du questionnaire",
            description = "Accessible uniquement aux utilisateurs authentifiés. La soumission est reliée au compte du porteur du jeton.")
    public QuestionnaireSubmissionResponse soumettre(@AuthenticationPrincipal Jwt jwt,
                                                     @Valid @RequestBody QuestionnaireSubmissionRequest request) {
        return questionnaireService.enregistrer(utilisateurId(jwt), request.answers());
    }

    private UUID utilisateurId(Jwt jwt) {
        try {
            return UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Jeton invalide");
        }
    }
}
