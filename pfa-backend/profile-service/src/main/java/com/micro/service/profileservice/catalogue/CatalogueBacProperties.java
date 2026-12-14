package com.micro.service.profileservice.catalogue;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.util.List;

@ConfigurationProperties(prefix = "catalogue-bac")
public record CatalogueBacProperties(List<FiliereProperties> filieres) {

    public record FiliereProperties(
            String code,
            String nom,
            NiveauBac niveau,
            List<MatiereProperties> matieres
    ) {
    }

    public record MatiereProperties(
            String code,
            String nom,
            CategorieMatiere categorie,
            TypeEvaluation evaluation,
            BigDecimal coefficient
    ) {
    }
}
