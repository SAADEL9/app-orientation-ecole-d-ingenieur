package com.micro.service.profileservice.dto;

import com.micro.service.profileservice.catalogue.CategorieMatiere;

import java.math.BigDecimal;

public record MatiereForteDto(
        String matiereCode,
        String matiere,
        CategorieMatiere categorie,
        BigDecimal note
) {
}
