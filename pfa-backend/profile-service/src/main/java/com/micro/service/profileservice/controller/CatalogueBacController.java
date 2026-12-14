package com.micro.service.profileservice.controller;

import com.micro.service.profileservice.catalogue.CatalogueBacService;
import com.micro.service.profileservice.catalogue.NiveauBac;
import com.micro.service.profileservice.dto.FiliereBacDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/profile/catalogue")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Catalogue du Bac", description = "Filières et matières du Bac marocain")
public class CatalogueBacController {

    private final CatalogueBacService catalogueService;

    @GetMapping("/filieres")
    @Operation(
            summary = "Lister les filières du Bac",
            description = "Retourne les filières avec leurs matières et coefficients par défaut. "
                    + "Le paramètre niveau permet de ne garder que la première ou la deuxième année Bac."
    )
    @ApiResponse(responseCode = "200", description = "Filières du catalogue")
    @ApiResponse(responseCode = "401", description = "Jeton absent ou invalide")
    @ApiResponse(responseCode = "403", description = "Rôle STUDENT requis")
    public List<FiliereBacDto> filieres(@RequestParam(required = false) NiveauBac niveau) {
        return catalogueService.filieres(niveau);
    }
}
