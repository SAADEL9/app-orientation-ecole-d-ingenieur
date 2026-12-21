package com.micro.service.catalogservice.dto;

public record FormationDto(
        Long id,
        String nom,
        String niveau,
        Integer duree,
        String description,
        CritereAdmissionDto critere,
        Boolean alternance
) {
}
