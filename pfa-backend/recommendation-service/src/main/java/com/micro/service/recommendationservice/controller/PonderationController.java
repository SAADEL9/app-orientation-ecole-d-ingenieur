package com.micro.service.recommendationservice.controller;

import com.micro.service.recommendationservice.dto.PonderationDto;
import com.micro.service.recommendationservice.dto.PonderationRequest;
import com.micro.service.recommendationservice.service.PonderationService;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/recommendation/ponderation")
@RequiredArgsConstructor
@Tag(name = "Pondérations", description = "Pondérations personnelles des cinq axes du score (US17)")
public class PonderationController {

    private final PonderationService ponderationService;

    @GetMapping
    @Operation(summary = "Lire les pondérations du compte connecté",
            description = "Retourne les cinq poids stockés (ou les défauts 30/25/20/15/10 sans ligne), "
                    + "leurs poids effectifs normalisés et l'indicateur personnalisee.")
    @ApiResponse(responseCode = "200", description = "Pondérations courantes du compte")
    public PonderationDto lire(@AuthenticationPrincipal Jwt jwt) {
        return ponderationService.lire(utilisateurId(jwt));
    }

    @PutMapping
    @Operation(summary = "Enregistrer les pondérations du compte connecté",
            description = "Cinq entiers 0–100. L'opération est idempotente et met à jour updated_at. "
                    + "L'identité du compte vient du jeton, jamais du corps. Une valeur hors bornes ou "
                    + "absente renvoie 400 avec le code PONDERATION_INVALIDE.")
    @ApiResponse(responseCode = "200", description = "Pondérations enregistrées")
    @ApiResponse(responseCode = "400", description = "Pondération invalide (valeur absente, < 0 ou > 100)",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public PonderationDto enregistrer(@AuthenticationPrincipal Jwt jwt,
                                      @Valid @RequestBody PonderationRequest requete) {
        return ponderationService.enregistrer(utilisateurId(jwt), requete);
    }

    private UUID utilisateurId(Jwt jwt) {
        try {
            return UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Jeton invalide");
        }
    }
}
