package com.micro.service.catalogservice.dto;

import java.util.List;

public record CritereAdmissionDto(
        Double moyenneMin,
        List<String> matieresCle
) {
}
