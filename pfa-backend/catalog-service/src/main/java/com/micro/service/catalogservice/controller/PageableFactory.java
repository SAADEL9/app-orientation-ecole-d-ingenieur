package com.micro.service.catalogservice.controller;

import com.micro.service.catalogservice.exception.ParametreInvalideException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Locale;
import java.util.Set;

/**
 * Construit un {@link Pageable} à partir des paramètres HTTP en appliquant
 * la liste blanche des champs triables.
 */
public final class PageableFactory {

    public static final int TAILLE_MAX = 100;

    private static final String SEPARATEUR = ",";

    private PageableFactory() {
    }

    public static Pageable creer(int page, int size, String tri, Set<String> champsTriables) {
        if (page < 0) {
            throw new ParametreInvalideException("Le numéro de page doit être supérieur ou égal à 0");
        }
        if (size < 1 || size > TAILLE_MAX) {
            throw new ParametreInvalideException(
                    "La taille de page doit être comprise entre 1 et " + TAILLE_MAX
            );
        }
        return PageRequest.of(page, size, parserTri(tri, champsTriables));
    }

    private static Sort parserTri(String tri, Set<String> champsTriables) {
        if (tri == null || tri.isBlank()) {
            throw new ParametreInvalideException("Le paramètre de tri ne peut pas être vide");
        }

        String[] morceaux = tri.split(SEPARATEUR, -1);
        if (morceaux.length > 2) {
            throw new ParametreInvalideException("Format de tri invalide : attendu champ,asc ou champ,desc");
        }

        String champ = morceaux[0].trim();
        if (!champsTriables.contains(champ)) {
            throw new ParametreInvalideException("Le tri par '" + champ + "' n'est pas autorisé");
        }

        Sort.Direction direction = morceaux.length == 2
                ? parserDirection(morceaux[1].trim())
                : Sort.Direction.ASC;

        return Sort.by(direction, champ);
    }

    private static Sort.Direction parserDirection(String sens) {
        return switch (sens.toLowerCase(Locale.ROOT)) {
            case "asc" -> Sort.Direction.ASC;
            case "desc" -> Sort.Direction.DESC;
            default -> throw new ParametreInvalideException("Sens de tri invalide : attendu asc ou desc");
        };
    }
}
