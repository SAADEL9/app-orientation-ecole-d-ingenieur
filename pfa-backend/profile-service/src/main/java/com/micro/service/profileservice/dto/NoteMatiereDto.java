package com.micro.service.profileservice.dto;

import com.micro.service.profileservice.catalogue.CategorieMatiere;
import com.micro.service.profileservice.catalogue.TypeEvaluation;

import java.math.BigDecimal;
import java.util.UUID;

public record NoteMatiereDto(
        UUID id,
        String matiereCode,
        String matiere,
        BigDecimal note,
        BigDecimal noteMax,
        Integer coefficient,
        TypeEvaluation typeEvaluation,
        CategorieMatiere categorie
) {
    public NoteMatiereDto(String matiere, BigDecimal note, Integer coefficient) {
        this(null, null, matiere, note, BigDecimal.valueOf(20), coefficient, null, null);
    }
}
