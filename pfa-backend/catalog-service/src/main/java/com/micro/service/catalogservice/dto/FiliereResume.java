package com.micro.service.catalogservice.dto;

import com.micro.service.catalogservice.entity.DomaineFiliere;

import java.util.List;

public record FiliereResume(
        Long id,
        String nom,
        EcoleResume ecole,
        List<DomaineFiliere> domaines
) {
}
