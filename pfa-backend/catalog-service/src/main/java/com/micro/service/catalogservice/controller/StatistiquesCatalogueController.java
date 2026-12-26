package com.micro.service.catalogservice.controller;

import com.micro.service.catalogservice.dto.StatistiquesCatalogueDto;
import com.micro.service.catalogservice.service.StatistiquesCatalogueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/catalog/admin/statistiques")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Administration catalogue", description = "Statistiques agrégées du catalogue (US34)")
public class StatistiquesCatalogueController {

    private final StatistiquesCatalogueService statistiquesCatalogueService;

    @GetMapping
    @Operation(summary = "Compter les écoles, filières et formations du catalogue")
    public StatistiquesCatalogueDto statistiques() {
        return statistiquesCatalogueService.statistiques();
    }
}
