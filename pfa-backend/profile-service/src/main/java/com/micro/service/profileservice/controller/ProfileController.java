package com.micro.service.profileservice.controller;

import com.micro.service.profileservice.dto.StudentProfileDto;
import com.micro.service.profileservice.dto.StudentProfileRequest;
import com.micro.service.profileservice.security.IdentiteJwt;
import com.micro.service.profileservice.service.StudentProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/profile")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Profil étudiant", description = "Consultation et modification du profil de l'étudiant connecté")
public class ProfileController {

    private final StudentProfileService profilService;

    @GetMapping
    @Operation(
            summary = "Consulter son profil",
            description = "Retourne le profil de l'étudiant identifié par le JWT. "
                    + "La moyenne est calculée à partir de ses relevés de notes. "
                    + "Si aucun profil n'existe encore, les champs sont nuls et complet vaut false."
    )
    @ApiResponse(responseCode = "200", description = "Profil de l'étudiant connecté")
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
    public StudentProfileDto obtenir(@AuthenticationPrincipal Jwt jwt) {
        return profilService.obtenir(IdentiteJwt.utilisateurId(jwt));
    }

    @PutMapping
    @Operation(
            summary = "Modifier son profil",
            description = "Crée ou met à jour le profil de l'étudiant connecté. "
                    + "La moyenne calculée n'est pas saisie ici : elle est calculée à partir des relevés de notes. "
                    + "Les moyennes du bac (générale, examen régional, examen national) sont saisies entre 0 et 20."
    )
    @ApiResponse(responseCode = "200", description = "Profil enregistré")
    @ApiResponse(
            responseCode = "400",
            description = "Champ obligatoire manquant, trop long ou note hors de l'intervalle 0–20",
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
    public StudentProfileDto enregistrer(@AuthenticationPrincipal Jwt jwt,
                                         @Valid @RequestBody StudentProfileRequest request) {
        return profilService.enregistrer(IdentiteJwt.utilisateurId(jwt), request);
    }
}
