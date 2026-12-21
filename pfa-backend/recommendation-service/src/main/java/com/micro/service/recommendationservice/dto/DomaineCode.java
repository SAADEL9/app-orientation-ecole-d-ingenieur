package com.micro.service.recommendationservice.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

/**
 * Domaines d'ingénierie canoniques du questionnaire.
 *
 * <p>Mêmes codes que le catalogue ({@code DomaineFiliere}) : c'est le
 * vocabulaire partagé entre les deux services.</p>
 */
public enum DomaineCode {

    IA("ia"),
    DATA("data"),
    DEV("dev"),
    CYBER("cyber"),
    TELECOMS("telecoms"),
    GENIE_CIVIL("genie_civil"),
    MECANIQUE("mecanique"),
    ELECTRIQUE("electrique"),
    ENERGIE("energie"),
    INDUSTRIEL("industriel"),
    BIOMEDICAL("biomedical");

    private final String code;

    DomaineCode(String code) {
        this.code = code;
    }

    @JsonValue
    public String getCode() {
        return code;
    }

    @JsonCreator
    public static DomaineCode depuisCode(String valeur) {
        if (valeur == null) {
            return null;
        }
        String normalisee = valeur.trim().toLowerCase(Locale.ROOT);
        for (DomaineCode domaine : values()) {
            if (domaine.code.equals(normalisee)) {
                return domaine;
            }
        }
        throw new IllegalArgumentException("Domaine inconnu : " + valeur);
    }
}
