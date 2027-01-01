package com.micro.service.recommendationservice.recommandation;

import com.micro.service.recommendationservice.dto.DomaineCode;
import com.micro.service.recommendationservice.dto.MetierCode;
import com.micro.service.recommendationservice.dto.ReponsesQuestionnaire;

import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Sous-score d'objectif professionnel (0–100).
 *
 * <p>Le métier visé cible un ou plusieurs domaines ; {@code inconnu} donne un
 * score neutre de 60. Sinon : intersection avec les domaines de la filière → 100 ;
 * partage d'un domaine avec {@code domainesPreferes} → 60 ; sinon 25.</p>
 */
public final class SousScoreObjectifs {

    private SousScoreObjectifs() {
    }

    public record Resultat(int score, String explication) {
    }

    public static Resultat calculer(List<DomaineCode> domainesFiliere, ReponsesQuestionnaire reponses) {
        MetierCode metier = reponses.metierVise();
        if (metier == null || metier == MetierCode.INCONNU) {
            return new Resultat(60, GenerateurExplication.objectifNeutre());
        }
        Set<DomaineCode> domaines = EnumSet.noneOf(DomaineCode.class);
        if (domainesFiliere != null) {
            domainesFiliere.stream().filter(Objects::nonNull).forEach(domaines::add);
        }
        if (domaines.isEmpty()) {
            return new Resultat(25, GenerateurExplication.objectifAucuneCorrespondance());
        }

        Set<DomaineCode> cibles = domainesCibles(metier);
        Set<DomaineCode> correspondancesMetier = intersecter(domainesFiliere, cibles);
        if (!correspondancesMetier.isEmpty()) {
            return new Resultat(100, GenerateurExplication.objectifCorrespond(
                    libelles(correspondancesMetier)));
        }

        Set<DomaineCode> preferes = EnumSet.noneOf(DomaineCode.class);
        if (reponses.domainesPreferes() != null) {
            reponses.domainesPreferes().stream().filter(Objects::nonNull).forEach(preferes::add);
        }
        Set<DomaineCode> correspondancesPreference = intersecter(domainesFiliere, preferes);
        if (!correspondancesPreference.isEmpty()) {
            return new Resultat(60, GenerateurExplication.objectifViaPreference(
                    libelles(correspondancesPreference)));
        }
        return new Resultat(25, GenerateurExplication.objectifAucuneCorrespondance());
    }

    private static Set<DomaineCode> domainesCibles(MetierCode metier) {
        return switch (metier) {
            case DEVELOPPEUR -> EnumSet.of(DomaineCode.DEV);
            case DATA_SCIENTIST -> EnumSet.of(DomaineCode.DATA, DomaineCode.IA);
            case CYBER -> EnumSet.of(DomaineCode.CYBER);
            case RESEAUX -> EnumSet.of(DomaineCode.TELECOMS);
            case CIVIL -> EnumSet.of(DomaineCode.GENIE_CIVIL);
            case MECANIQUE -> EnumSet.of(DomaineCode.MECANIQUE);
            case INDUSTRIEL -> EnumSet.of(DomaineCode.INDUSTRIEL);
            case ENERGIE -> EnumSet.of(DomaineCode.ENERGIE);
            case INCONNU -> EnumSet.noneOf(DomaineCode.class);
        };
    }

    /** Intersection en conservant l'ordre des domaines de la filière. */
    private static Set<DomaineCode> intersecter(List<DomaineCode> domainesFiliere, Set<DomaineCode> cibles) {
        Set<DomaineCode> intersection = new LinkedHashSet<>();
        if (domainesFiliere != null) {
            domainesFiliere.stream()
                    .filter(Objects::nonNull)
                    .filter(cibles::contains)
                    .forEach(intersection::add);
        }
        return intersection;
    }

    private static String libelles(Set<DomaineCode> domaines) {
        return domaines.stream()
                .map(GenerateurExplication::libelle)
                .collect(Collectors.joining(", "));
    }
}
