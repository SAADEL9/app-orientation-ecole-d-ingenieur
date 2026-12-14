package com.micro.service.profileservice.dto;

import com.micro.service.profileservice.catalogue.CategorieMatiere;
import com.micro.service.profileservice.catalogue.TypeEvaluation;

import java.math.BigDecimal;

public record MatiereBacDto(
        String code,
        String nom,
        CategorieMatiere categorie,
        TypeEvaluation evaluation,
        BigDecimal coefficient
) {
}
