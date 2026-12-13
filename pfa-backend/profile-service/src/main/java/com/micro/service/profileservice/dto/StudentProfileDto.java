package com.micro.service.profileservice.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record StudentProfileDto(
        String niveauEtudes,
        String typeBacOuDiplome,
        BigDecimal moyenne,
        String ville,
        boolean complet,
        Instant modifieLe
) {
    public static StudentProfileDto vide() {
        return new StudentProfileDto(null, null, null, null, false, null);
    }
}
