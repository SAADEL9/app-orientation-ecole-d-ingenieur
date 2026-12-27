package com.saad.authservice.controller;

import com.saad.authservice.dto.StatistiquesUtilisateursDto;
import com.saad.authservice.service.StatistiquesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth/statistiques")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Statistiques utilisateurs", description = "Agrégats des comptes pour l'administration (US34)")
public class StatistiquesController {

    private final StatistiquesService statistiquesService;

    @GetMapping
    @Operation(summary = "Compter les utilisateurs par rôle, statut et ancienneté")
    public StatistiquesUtilisateursDto statistiques() {
        return statistiquesService.statistiques();
    }
}
