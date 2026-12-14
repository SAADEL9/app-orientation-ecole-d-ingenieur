package com.micro.service.profileservice.catalogue;

import java.text.Normalizer;
import java.util.Locale;

public enum NiveauBac {
    PREMIERE_BAC,
    DEUXIEME_BAC;

    /** Convertit "1ère année Bac" / "2ème année Bac" en niveau, null si inconnu. */
    public static NiveauBac depuisAnneeScolaire(String anneeScolaire) {
        if (anneeScolaire == null) {
            return null;
        }
        String normalise = Normalizer.normalize(anneeScolaire, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .trim();
        if (normalise.startsWith("1")) {
            return PREMIERE_BAC;
        }
        if (normalise.startsWith("2")) {
            return DEUXIEME_BAC;
        }
        return null;
    }
}
