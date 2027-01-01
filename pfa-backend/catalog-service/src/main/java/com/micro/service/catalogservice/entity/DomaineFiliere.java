package com.micro.service.catalogservice.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

/**
 * Domaines d'ingénierie couverts par une filière. Une filière peut en couvrir
 * plusieurs (par exemple « Génie informatique » : IA, Data, Dev, Cybersécurité).
 *
 * <p>L'API expose des codes stables en minuscules (partagés avec le contrat du
 * questionnaire) ; la base stocke le nom de l'énumération en majuscules.</p>
 */
public enum DomaineFiliere {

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

    DomaineFiliere(String code) {
        this.code = code;
    }

    @JsonValue
    public String getCode() {
        return code;
    }

    @JsonCreator
    public static DomaineFiliere depuisCode(String valeur) {
        if (valeur == null) {
            return null;
        }
        String normalisee = valeur.trim().toLowerCase(Locale.ROOT);
        for (DomaineFiliere domaine : values()) {
            if (domaine.code.equals(normalisee) || domaine.name().equalsIgnoreCase(valeur.trim())) {
                return domaine;
            }
        }
        throw new IllegalArgumentException("Domaine inconnu : " + valeur);
    }
}
