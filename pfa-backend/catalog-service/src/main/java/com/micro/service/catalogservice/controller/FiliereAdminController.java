package com.micro.service.catalogservice.controller;

import com.micro.service.catalogservice.dto.FiliereAdminRequest;
import com.micro.service.catalogservice.dto.FiliereDetail;
import com.micro.service.catalogservice.service.FiliereAdminService;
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
@RequestMapping("/catalog/admin/filieres")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Administration catalogue", description = "Création, modification et suppression des filières")
public class FiliereAdminController {

    private final FiliereAdminService filiereAdminService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer une filière")
    public FiliereDetail creer(@Valid @RequestBody FiliereAdminRequest requete,
                               @AuthenticationPrincipal Jwt jwt) {
        return filiereAdminService.creer(requete, jwt.getSubject());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une filière")
    public FiliereDetail modifier(@PathVariable Long id,
                                  @Valid @RequestBody FiliereAdminRequest requete,
                                  @AuthenticationPrincipal Jwt jwt) {
        return filiereAdminService.modifier(id, requete, jwt.getSubject());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une filière sans formation")
    public void supprimer(@PathVariable Long id,
                          @AuthenticationPrincipal Jwt jwt) {
        filiereAdminService.supprimer(id, jwt.getSubject());
    }
}
