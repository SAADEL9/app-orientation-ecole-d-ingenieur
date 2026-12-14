package com.micro.service.profileservice.controller;

import com.micro.service.profileservice.dto.ReleveNotesDto;
import com.micro.service.profileservice.dto.ReleveNotesRequest;
import com.micro.service.profileservice.dto.ResumeAcademiqueDto;
import com.micro.service.profileservice.security.IdentiteJwt;
import com.micro.service.profileservice.service.ReleveNotesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/profile/releves")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Relevés de notes", description = "Relevés de notes de l'étudiant connecté")
public class ReleveNotesController {

    private final ReleveNotesService releveService;

    @GetMapping
    @Operation(
            summary = "Lister ses relevés de notes",
            description = "Retourne les relevés de l'étudiant identifié par le JWT, "
                    + "avec la moyenne pondérée de chaque relevé."
    )
    @ApiResponse(responseCode = "200", description = "Relevés de l'étudiant connecté")
    @ApiResponse(
            responseCode = "401",
            description = "Jeton absent ou invalide",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class))
    )
    @ApiResponse(
            responseCode = "403",
            description = "Rôle STUDENT requis",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class))
    )
    public List<ReleveNotesDto> lister(@AuthenticationPrincipal Jwt jwt) {
        return releveService.lister(IdentiteJwt.utilisateurId(jwt));
    }

    @GetMapping("/resume")
    @Operation(summary = "Calculer le résumé académique de l'étudiant connecté")
    @ApiResponse(responseCode = "200", description = "Moyennes globales, par catégorie et progression")
    public ResumeAcademiqueDto resume(@AuthenticationPrincipal Jwt jwt) {
        return releveService.resume(IdentiteJwt.utilisateurId(jwt));
    }

    @PutMapping
    @Operation(
            summary = "Créer ou modifier un relevé",
            description = "Crée ou remplace le relevé de l'année indiquée. Les notes doivent être comprises "
                    + "entre 0 et 20, et les coefficients entre 1 et 10. La moyenne est calculée automatiquement."
    )
    @ApiResponse(responseCode = "200", description = "Relevé enregistré")
    @ApiResponse(
            responseCode = "400",
            description = "Note hors de l'intervalle 0–20, coefficient invalide, matière ou année vide",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class))
    )
    @ApiResponse(
            responseCode = "401",
            description = "Jeton absent ou invalide",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class))
    )
    @ApiResponse(
            responseCode = "403",
            description = "Rôle STUDENT requis",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class))
    )
    public ReleveNotesDto enregistrer(@AuthenticationPrincipal Jwt jwt,
                                      @Valid @RequestBody ReleveNotesRequest request) {
        return releveService.enregistrer(IdentiteJwt.utilisateurId(jwt), request);
    }

    @PatchMapping("/{releveId}/notes/{noteId}")
    @Operation(summary = "Modifier une note d'un relevé")
    public ReleveNotesDto modifierNote(@AuthenticationPrincipal Jwt jwt,
                                       @PathVariable UUID releveId,
                                       @PathVariable UUID noteId,
                                       @Valid @RequestBody com.micro.service.profileservice.dto.NoteMatiereRequest request) {
        return releveService.modifierNote(IdentiteJwt.utilisateurId(jwt), releveId, noteId, request);
    }

    @DeleteMapping("/{releveId}/notes/{noteId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une note d'un relevé")
    public void supprimerNote(@AuthenticationPrincipal Jwt jwt,
                              @PathVariable UUID releveId,
                              @PathVariable UUID noteId) {
        releveService.supprimerNote(IdentiteJwt.utilisateurId(jwt), releveId, noteId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un de ses relevés")
    @ApiResponse(responseCode = "204", description = "Relevé supprimé")
    @ApiResponse(
            responseCode = "404",
            description = "Relevé introuvable ou appartenant à un autre étudiant",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class))
    )
    @ApiResponse(
            responseCode = "401",
            description = "Jeton absent ou invalide",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class))
    )
    @ApiResponse(
            responseCode = "403",
            description = "Rôle STUDENT requis",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class))
    )
    public void supprimer(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        releveService.supprimer(IdentiteJwt.utilisateurId(jwt), id);
    }
}
