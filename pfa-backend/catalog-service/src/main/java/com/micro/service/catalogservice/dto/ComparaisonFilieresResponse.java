package com.micro.service.catalogservice.dto;

import java.util.List;

public record ComparaisonFilieresResponse(
        List<FiliereDetail> filieres
) {
}
