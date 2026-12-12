package com.micro.service.catalogservice.dto;

public record FiliereResume(
        Long id,
        String nom,
        EcoleResume ecole
) {
}
