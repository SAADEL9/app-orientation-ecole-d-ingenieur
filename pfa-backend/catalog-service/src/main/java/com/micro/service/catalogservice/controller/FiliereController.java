package com.micro.service.catalogservice.controller;

import com.micro.service.catalogservice.dto.FiliereDetail;
import com.micro.service.catalogservice.dto.FiliereResume;
import com.micro.service.catalogservice.service.FiliereService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/catalog/filieres")
@RequiredArgsConstructor
@Tag(name = "Filières", description = "Consultation des filières et de leurs formations")
public class FiliereController {

    private final FiliereService filiereService;

    @GetMapping
    @Operation(
            summary = "Lister les filières",
            description = "Retourne une page de filières triées par nom, avec leur école."
    )
    @ApiResponse(responseCode = "200", description = "Page de filières")
    @ApiResponse(
            responseCode = "400",
            description = "Paramètre de pagination ou de tri invalide",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class))
    )
    public Page<FiliereResume> lister(
            @Parameter(description = "Numéro de page, à partir de 0", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Taille de la page (1 à 100)", example = "20")
            @RequestParam(defaultValue = "20") int size,
            @Parameter(
                    description = "Tri au format champ,asc|desc ; seul le champ nom est autorisé",
                    example = "nom,asc"
            )
            @RequestParam(defaultValue = "nom,asc") String sort) {
        Pageable pageable = PageableFactory.creer(page, size, sort, FiliereService.CHAMPS_TRIABLES);
        return filiereService.lister(pageable);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Consulter une filière",
            description = "Retourne la fiche détaillée d'une filière avec son école et ses formations."
    )
    @ApiResponse(responseCode = "200", description = "Fiche détaillée de la filière")
    @ApiResponse(
            responseCode = "404",
            description = "Filière introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class))
    )
    public FiliereDetail obtenir(
            @Parameter(description = "Identifiant de la filière", example = "1")
            @PathVariable Long id) {
        return filiereService.obtenir(id);
    }
}
