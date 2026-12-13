package com.micro.service.profileservice.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record StudentProfileRequest(
        @NotBlank @Size(max = 100) String niveauEtudes,
        @NotBlank @Size(max = 150) String typeBacOuDiplome,
        @NotNull @DecimalMin("0.00") @DecimalMax("20.00") @Digits(integer = 2, fraction = 2) BigDecimal moyenne,
        @NotBlank @Size(max = 100) String ville
) {
}
