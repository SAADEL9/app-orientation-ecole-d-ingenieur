package com.micro.service.catalogservice.controller;

import com.micro.service.catalogservice.dto.EcoleAdminRequest;
import com.micro.service.catalogservice.dto.EcoleDetail;
import com.micro.service.catalogservice.service.EcoleAdminService;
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
@RequestMapping("/catalog/admin/ecoles")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Administration catalogue", description = "Création, modification et suppression des écoles")
public class EcoleAdminController {

    private final EcoleAdminService ecoleAdminService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer une école")
    public EcoleDetail creer(@Valid @RequestBody EcoleAdminRequest requete,
                             @AuthenticationPrincipal Jwt jwt) {
        return ecoleAdminService.creer(requete, jwt.getSubject());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une école")
    public EcoleDetail modifier(@PathVariable Long id,
                                @Valid @RequestBody EcoleAdminRequest requete,
                                @AuthenticationPrincipal Jwt jwt) {
        return ecoleAdminService.modifier(id, requete, jwt.getSubject());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une école sans filière")
    public void supprimer(@PathVariable Long id,
                          @AuthenticationPrincipal Jwt jwt) {
        ecoleAdminService.supprimer(id, jwt.getSubject());
    }
}
