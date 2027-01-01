package com.micro.service.recommendationservice.recommandation;

import com.micro.service.recommendationservice.dto.DomaineCode;
import com.micro.service.recommendationservice.dto.ReponsesQuestionnaire;

import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Sous-score d'affinité de domaine (0–100).
 *
 * <p>Les domaines préférés sont ordonnés : un match au rang 1 vaut 100, au rang
 * 2 vaut 75, au rang 3 vaut 50 ; on garde le meilleur. Sans match préféré, un
 * domaine à éviter donne 0, sinon le sous-score neutre est 20. Un domaine à la
 * fois préféré et à éviter conserve le score du match, avec un point d'attention
 * {@code INFO} (§3.2).</p>
 */
public final class SousScoreDomaine {

    public static final String CODE_DOMAINE_A_EVITER = "DOMAINE_A_EVITER";

    private SousScoreDomaine() {
    }

    public record Resultat(int score, String explication, PointAttention pointAttention) {
    }

    public static Resultat calculer(List<DomaineCode> domainesFiliere, ReponsesQuestionnaire reponses) {
        Set<DomaineCode> domaines = EnumSet.noneOf(DomaineCode.class);
        if (domainesFiliere != null) {
            domainesFiliere.stream().filter(Objects::nonNull).forEach(domaines::add);
        }
        List<DomaineCode> preferes = reponses.domainesPreferes() == null
                ? List.of()
                : reponses.domainesPreferes().stream().filter(Objects::nonNull).toList();
        List<DomaineCode> eviter = reponses.domainesEviter() == null
                ? List.of()
                : reponses.domainesEviter().stream().filter(Objects::nonNull).toList();

        DomaineCode prefere = null;
        int rang = 0;
        for (int i = 0; i < preferes.size(); i++) {
            if (domaines.contains(preferes.get(i))) {
                prefere = preferes.get(i);
                rang = i + 1;
                break;
            }
        }
        List<DomaineCode> evitesPresents = eviter.stream()
                .filter(domaines::contains)
                .distinct()
                .toList();

        if (prefere != null) {
            int score = scoreSelonRang(rang);
            if (!evitesPresents.isEmpty()) {
                DomaineCode evite = evitesPresents.contains(prefere) ? prefere : evitesPresents.get(0);
                PointAttention point = new PointAttention(
                        CODE_DOMAINE_A_EVITER,
                        PointAttention.Gravite.INFO,
                        GenerateurExplication.pointConflitDomaine(prefere, evite));
                return new Resultat(score,
                        GenerateurExplication.domaineMatchAvecConflit(prefere, rang, evite),
                        point);
            }
            return new Resultat(score, GenerateurExplication.domaineMatch(prefere, rang), null);
        }

        if (!evitesPresents.isEmpty()) {
            DomaineCode evite = evitesPresents.get(0);
            PointAttention point = new PointAttention(
                    CODE_DOMAINE_A_EVITER,
                    PointAttention.Gravite.ATTENTION,
                    GenerateurExplication.pointDomaineEvite(evite));
            return new Resultat(0, GenerateurExplication.domaineEvite(evite), point);
        }

        return new Resultat(20, GenerateurExplication.domaineAucunMatch(), null);
    }

    private static int scoreSelonRang(int rang) {
        return switch (rang) {
            case 1 -> 100;
            case 2 -> 75;
            case 3 -> 50;
            default -> 50;
        };
    }
}
