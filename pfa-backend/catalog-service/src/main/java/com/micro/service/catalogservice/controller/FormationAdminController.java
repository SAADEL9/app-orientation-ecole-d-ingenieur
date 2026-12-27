package com.micro.service.catalogservice.controller;

import com.micro.service.catalogservice.dto.CritereAdmissionDto;
import com.micro.service.catalogservice.dto.CritereAdmissionRequest;
import com.micro.service.catalogservice.dto.FormationAdminRequest;
import com.micro.service.catalogservice.dto.FormationDto;
import com.micro.service.catalogservice.service.FormationAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/catalog/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Administration catalogue", description = "Formations et critères d'admission")
public class FormationAdminController {

    private final FormationAdminService formationAdminService;

    @PostMapping("/filieres/{filiereId}/formations")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer une formation dans une filière")
    public FormationDto creer(@PathVariable Long filiereId,
                              @Valid @RequestBody FormationAdminRequest requete,
                              @AuthenticationPrincipal Jwt jwt) {
        return formationAdminService.creer(filiereId, requete, jwt.getSubject());
    }

    @PutMapping("/formations/{id}")
    @Operation(summary = "Modifier une formation")
    public FormationDto modifier(@PathVariable Long id,
                                 @Valid @RequestBody FormationAdminRequest requete,
                                 @AuthenticationPrincipal Jwt jwt) {
        return formationAdminService.modifier(id, requete, jwt.getSubject());
    }

    @DeleteMapping("/formations/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une formation et son critère d'admission")
    public void supprimer(@PathVariable Long id,
                          @AuthenticationPrincipal Jwt jwt) {
        formationAdminService.supprimer(id, jwt.getSubject());
    }

    @PutMapping("/formations/{id}/critere-admission")
    @Operation(summary = "Créer ou mettre à jour le critère d'admission d'une formation")
    public CritereAdmissionDto enregistrerCritere(@PathVariable Long id,
                                                  @Valid @RequestBody CritereAdmissionRequest requete,
                                                  @AuthenticationPrincipal Jwt jwt) {
        return formationAdminService.enregistrerCritere(id, requete, jwt.getSubject());
    }

    @DeleteMapping("/formations/{id}/critere-admission")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer le critère d'admission d'une formation")
    public void supprimerCritere(@PathVariable Long id,
                                 @AuthenticationPrincipal Jwt jwt) {
        formationAdminService.supprimerCritere(id, jwt.getSubject());
    }
}
