package com.micro.service.recommendationservice.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

/** Tranche de budget annuel maximal déclarée par l'étudiant. */
public enum BudgetCode {

    MOINS_30K("moins_30k"),
    DE_30K_A_60K("30_60k"),
    DE_60K_A_90K("60_90k"),
    PLUS_90K("plus_90k");

    private final String code;

    BudgetCode(String code) {
        this.code = code;
    }

    @JsonValue
    public String getCode() {
        return code;
    }

    @JsonCreator
    public static BudgetCode depuisCode(String valeur) {
        if (valeur == null) {
            return null;
        }
        String normalisee = valeur.trim().toLowerCase(Locale.ROOT);
        for (BudgetCode budget : values()) {
            if (budget.code.equals(normalisee)) {
                return budget;
            }
        }
        throw new IllegalArgumentException("Budget inconnu : " + valeur);
    }
}
