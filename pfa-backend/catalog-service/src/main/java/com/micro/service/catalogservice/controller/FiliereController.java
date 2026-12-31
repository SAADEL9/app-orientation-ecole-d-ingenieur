package com.micro.service.catalogservice.controller;

import com.micro.service.catalogservice.dto.CatalogueFilter;
import com.micro.service.catalogservice.dto.ComparaisonFilieresResponse;
import com.micro.service.catalogservice.dto.FiliereDetail;
import com.micro.service.catalogservice.dto.FiliereResume;
import com.micro.service.catalogservice.service.ComparaisonService;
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

import java.util.List;

@RestController
@RequestMapping("/catalog/filieres")
@RequiredArgsConstructor
@Tag(name = "Filières", description = "Consultation des filières et de leurs formations")
public class FiliereController {

    private final FiliereService filiereService;
    private final ComparaisonService comparaisonService;

    @GetMapping
    @Operation(
            summary = "Lister les filières",
            description = "Retourne une page de filières filtrées (combinaison en ET), triées par nom, avec leur école."
    )
    @ApiResponse(responseCode = "200", description = "Page de filières")
    @ApiResponse(
            responseCode = "400",
            description = "Paramètre de filtre, de pagination ou de tri invalide",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class))
    )
    public Page<FiliereResume> lister(
            @Parameter(description = "Statut de l'école de la filière : PUBLIC ou PRIVE", example = "PUBLIC")
            @RequestParam(required = false) String statut,
            @Parameter(description = "Ville de l'école de la filière (insensible à la casse)", example = "Rabat")
            @RequestParam(required = false) String ville,
            @Parameter(description = "Nom de filière contenant le texte (insensible à la casse)", example = "informatique")
            @RequestParam(required = false) String nom,
            @Parameter(description = "Nom de filière contenant le texte (insensible à la casse)", example = "informatique")
            @RequestParam(required = false) String filiere,
            @Parameter(description = "Frais de scolarité maximum de l'école, entier positif ou nul", example = "45000")
            @RequestParam(required = false) Integer fraisMax,
            @Parameter(description = "Niveau de formation (insensible à la casse)", example = "Cycle ingénieur")
            @RequestParam(required = false) String niveau,
            @Parameter(description = "Numéro de page, à partir de 0", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Taille de la page (1 à 100)", example = "20")
            @RequestParam(defaultValue = "20") int size,
            @Parameter(
                    description = "Tri au format champ,asc|desc ; seul le champ nom est autorisé",
                    example = "nom,asc"
            )
            @RequestParam(defaultValue = "nom,asc") String sort) {
        CatalogueFilter filtre = CatalogueFilter.depuis(statut, ville, nom, filiere, fraisMax, niveau);
        Pageable pageable = PageableFactory.creer(page, size, sort, FiliereService.CHAMPS_TRIABLES);
        return filiereService.lister(filtre, pageable);
    }

    @GetMapping("/comparaison")
    @Operation(
            summary = "Comparer des filières",
            description = "Compare de 2 à 3 filières : identifiants distincts, ordre de la réponse identique à celui des identifiants reçus."
    )
    @ApiResponse(responseCode = "200", description = "Comparaison des filières demandées")
    @ApiResponse(
            responseCode = "400",
            description = "Identifiants invalides : 2 ou 3 identifiants distincts attendus",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Au moins une filière est introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class))
    )
    public ComparaisonFilieresResponse comparer(
            @Parameter(
                    description = "Identifiants de 2 ou 3 filières distinctes, séparés par des virgules",
                    example = "1,2"
            )
            @RequestParam List<Long> ids) {
        return comparaisonService.comparerFilieres(ids);
    }

    @GetMapping("/reference")
    @Operation(
            summary = "Référentiel complet des filières",
            description = "Retourne toutes les filières triées par identifiant, avec leur école, "
                    + "leurs domaines, leurs formations et leurs critères d'admission. "
                    + "Lecture seule, non paginée : destinée au moteur de recommandation."
    )
    @ApiResponse(responseCode = "200", description = "Référentiel complet des filières")
    public List<FiliereDetail> reference() {
        return filiereService.listerReference();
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
