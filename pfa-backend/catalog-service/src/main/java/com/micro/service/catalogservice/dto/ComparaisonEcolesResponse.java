package com.micro.service.catalogservice.dto;

import java.util.List;

public record ComparaisonEcolesResponse(
        List<EcoleDetail> ecoles
) {
}
