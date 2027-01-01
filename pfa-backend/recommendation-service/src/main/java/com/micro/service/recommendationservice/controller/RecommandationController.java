package com.micro.service.recommendationservice.controller;

import com.micro.service.recommendationservice.dto.PonderationRequest;
import com.micro.service.recommendationservice.dto.RecommandationResponse;
import com.micro.service.recommendationservice.service.RecommandationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/recommendation/recommandations")
@RequiredArgsConstructor
@Tag(name = "Recommandations", description = "Classement personnalisé des filières (US14 à US16)")
public class RecommandationController {

    private final RecommandationService recommandationService;

    @GetMapping
    @Operation(summary = "Classer les filières pour le compte connecté",
            description = "Évalue toutes les filières du catalogue avec les réponses au dernier questionnaire "
                    + "et les pondérations enregistrées du compte (défauts 30/25/20/15/10 sans personnalisation). "
                    + "Une filière produit une seule ligne, sur la formation qui maximise le score. Les rangs sont "
                    + "globaux, attribués avant pagination. Sans questionnaire : 404 QUESTIONNAIRE_ABSENT. "
                    + "Catalogue indisponible : 503 CATALOGUE_INDISPONIBLE. Profil indisponible : score calculé "
                    + "avec la moyenne déclarée, profilUtilise=false.")
    @ApiResponse(responseCode = "200", description = "Page de filières classées")
    @ApiResponse(responseCode = "400", description = "Pagination invalide (page < 0 ou size hors 1–50)",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Aucun questionnaire enregistré pour le compte",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "503", description = "Référentiel du catalogue indisponible",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public RecommandationResponse classer(
            @AuthenticationPrincipal Jwt jwt,
            @Parameter(description = "Numéro de page, à partir de 0", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Taille de la page (1 à 50)", example = "20")
            @RequestParam(defaultValue = "20") int size) {
        return recommandationService.recommander(utilisateurId(jwt), page, size);
    }

    @PostMapping("/apercu")
    @Operation(summary = "Prévisualiser le classement avec des pondérations personnalisées",
            description = "Mêmes calculs et mêmes règles de pagination que GET, avec les cinq pondérations "
                    + "fournies dans le corps (bornes 0–100). Aucune écriture n'est effectuée. Une pondération "
                    + "invalide renvoie 400 PONDERATION_INVALIDE.")
    @ApiResponse(responseCode = "200", description = "Page de filières classées avec les pondérations de l'aperçu")
    @ApiResponse(responseCode = "400", description = "Pondération ou pagination invalide",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Aucun questionnaire enregistré pour le compte",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "503", description = "Référentiel du catalogue indisponible",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public RecommandationResponse apercu(
            @AuthenticationPrincipal Jwt jwt,
            @Parameter(description = "Numéro de page, à partir de 0", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Taille de la page (1 à 50)", example = "20")
            @RequestParam(defaultValue = "20") int size,
            @Valid @RequestBody PonderationRequest requete) {
        return recommandationService.apercu(utilisateurId(jwt), page, size, requete);
    }

    private UUID utilisateurId(Jwt jwt) {
        try {
            return UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Jeton invalide");
        }
    }
}
