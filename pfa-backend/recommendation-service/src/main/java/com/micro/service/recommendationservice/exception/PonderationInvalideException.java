package com.micro.service.recommendationservice.exception;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Pondérations absentes ou hors bornes (US17) → 400 avec le code métier
 * {@code PONDERATION_INVALIDE}.
 */
public class PonderationInvalideException extends RuntimeException {

    private final Map<String, String> champs;

    public PonderationInvalideException(String message, Map<String, String> champs) {
        super(message);
        this.champs = champs == null
                ? Map.of()
                : Collections.unmodifiableMap(new LinkedHashMap<>(champs));
    }

    public PonderationInvalideException(String message) {
        this(message, Map.of());
    }

    public Map<String, String> getChamps() {
        return champs;
    }
}
