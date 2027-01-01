package com.micro.service.recommendationservice.client.dto;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Locale;

/** Statut de l'école exposé par le catalogue ({@code PUBLIC} ou {@code PRIVE}). */
public enum StatutEcoleCode {

    PUBLIC,
    PRIVE;

    @JsonCreator
    public static StatutEcoleCode depuisCode(String valeur) {
        if (valeur == null) {
            return null;
        }
        String normalisee = valeur.trim().toUpperCase(Locale.ROOT);
        for (StatutEcoleCode statut : values()) {
            if (statut.name().equals(normalisee)) {
                return statut;
            }
        }
        throw new IllegalArgumentException("Statut d'école inconnu : " + valeur);
    }
}
