package com.micro.service.recommendationservice.controller;

import com.micro.service.recommendationservice.dto.StatistiquesRecommandationDto;
import com.micro.service.recommendationservice.service.StatistiquesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/recommendation/admin/statistiques")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Administration recommandation", description = "Statistiques agrégées de l'activité questionnaire (US34)")
public class StatistiquesController {

    private final StatistiquesService statistiquesService;

    @GetMapping
    @Operation(summary = "Compter les soumissions, l'activité récente et les pondérations personnalisées")
    public StatistiquesRecommandationDto statistiques() {
        return statistiquesService.statistiques();
    }
}
