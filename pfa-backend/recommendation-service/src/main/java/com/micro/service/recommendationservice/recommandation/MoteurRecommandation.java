package com.micro.service.recommendationservice.recommandation;

import com.micro.service.recommendationservice.client.dto.FiliereReferenceDto;
import com.micro.service.recommendationservice.client.dto.FormationDto;
import com.micro.service.recommendationservice.client.dto.ProfilDto;
import com.micro.service.recommendationservice.client.dto.ResumeAcademiqueDto;
import com.micro.service.recommendationservice.dto.ReponsesQuestionnaire;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Moteur de score et de classement (US15), pur : sans Spring, sans réseau,
 * sans horloge et sans tirage aléatoire. Le résultat ne dépend que des
 * paramètres reçus.
 *
 * <p>Pour chaque filière, chaque formation est évaluée ; la formation retenue
 * est celle qui maximise le score (départage déterministe : sous-score
 * académique, admissibilité, identifiant puis nom de formation). Une filière
 * produit donc exactement une ligne.</p>
 *
 * <p>Score final : {@code round(Σ(poidsEffectif_i × sousScore_i) / 100)}, borné
 * à 0–100. Chaque critère expose sa contribution arrondie et une explication en
 * français. Le tri applique l'ordre §3.3 : admissibles d'abord, score
 * décroissant, sous-score académique décroissant, nom de filière, identifiant.
 * Le rang global est attribué après tri, avant toute pagination.</p>
 */
public final class MoteurRecommandation {

    private static final BigDecimal CENT = BigDecimal.valueOf(100);

    private static final Comparator<ScoreFiliere> COMPARATEUR_FORMATION = construireComparateurFormation();
    private static final Comparator<ScoreFiliere> COMPARATEUR_CLASSEMENT = construireComparateurClassement();

    private static final List<CritereNonEvaluable> CRITERES_NON_EVALUABLES = List.of(
            new CritereNonEvaluable("theoriePratique", "Aucune donnée équivalente au catalogue"),
            new CritereNonEvaluable("importanceStages", "Aucune donnée équivalente au catalogue"),
            new CritereNonEvaluable("apresDiplome", "Aucune donnée équivalente au catalogue"),
            new CritereNonEvaluable("international", "Aucune donnée équivalente au catalogue")
    );

    /**
     * Critère collecté dans le questionnaire mais non noté faute de données
     * équivalentes dans le catalogue (§1.2, §3.4).
     */
    public record CritereNonEvaluable(String cle, String raison) {
    }

    /**
     * Évalue toutes les filières et les retourne triées avec leur rang global.
     *
     * @param reponses réponses valides au questionnaire
     * @param profil profil académique s'il est disponible (vide si le service
     *               profil est indisponible)
     * @param resume résumé du relevé de notes s'il est disponible
     * @param filieres référentiel du catalogue
     * @param ponderation pondérations utilisateur (défauts si nulles ou de somme nulle)
     */
    public List<ScoreFiliere> calculer(
            ReponsesQuestionnaire reponses,
            Optional<ProfilDto> profil,
            Optional<ResumeAcademiqueDto> resume,
            List<FiliereReferenceDto> filieres,
            Ponderation ponderation
    ) {
        Objects.requireNonNull(reponses, "reponses");
        if (filieres == null || filieres.isEmpty()) {
            return List.of();
        }
        Ponderation appliquee = (ponderation == null ? Ponderation.DEFAUTS : ponderation).ouDefauts();
        Ponderation.PoidsEffectifs poids = appliquee.poidsEffectifs();

        Optional<ProfilDto> profilEffectif = profil == null ? Optional.empty() : profil;
        BigDecimal moyenne = profilEffectif
                .filter(MoteurRecommandation::profilExploitable)
                .map(ProfilDto::moyenne)
                .orElseGet(reponses::moyenne);
        Set<String> famillesFortes = SousScoreAcademique.famillesFortes(reponses.matieresFortes(), resume);

        List<ScoreFiliere> candidats = new ArrayList<>();
        for (FiliereReferenceDto filiere : filieres) {
            if (filiere == null) {
                continue;
            }
            candidats.add(evaluerFiliere(filiere, reponses, moyenne, famillesFortes, profilEffectif,
                    appliquee, poids));
        }
        candidats.sort(COMPARATEUR_CLASSEMENT);
        List<ScoreFiliere> resultats = new ArrayList<>(candidats.size());
        for (int i = 0; i < candidats.size(); i++) {
            resultats.add(candidats.get(i).avecRang(i + 1));
        }
        return List.copyOf(resultats);
    }

    /** Critères non évalués, documentés dans la réponse (§5.3). */
    public static List<CritereNonEvaluable> criteresNonEvaluables() {
        return CRITERES_NON_EVALUABLES;
    }

    /**
     * Indique si la moyenne du profil a été utilisée : le profil doit être
     * disponible, complet et porter une moyenne. Sinon le moteur retombe sur la
     * moyenne déclarée dans le questionnaire.
     */
    public static boolean profilUtilise(Optional<ProfilDto> profil) {
        return profil != null && profil.filter(MoteurRecommandation::profilExploitable).isPresent();
    }

    private static boolean profilExploitable(ProfilDto profil) {
        return profil != null && profil.complet() && profil.moyenne() != null;
    }

    private static ScoreFiliere evaluerFiliere(
            FiliereReferenceDto filiere,
            ReponsesQuestionnaire reponses,
            BigDecimal moyenne,
            Set<String> famillesFortes,
            Optional<ProfilDto> profil,
            Ponderation appliquee,
            Ponderation.PoidsEffectifs poids
    ) {
        SousScoreDomaine.Resultat domaine = SousScoreDomaine.calculer(filiere.domaines(), reponses);
        SousScoreContraintes.Resultat contraintes = SousScoreContraintes.calculer(filiere.ecole(), reponses);
        SousScoreObjectifs.Resultat objectifs = SousScoreObjectifs.calculer(filiere.domaines(), reponses);
        SousScoreAlternance.Resultat alternance = SousScoreAlternance.calculer(reponses.alternance(), filiere.formations());

        List<FormationDto> formations = filiere.formations() == null
                ? List.of()
                : filiere.formations().stream().filter(Objects::nonNull).toList();
        if (formations.isEmpty()) {
            SousScoreAcademique.Resultat academique = new SousScoreAcademique.Resultat(
                    60, false, GenerateurExplication.academiqueSansFormation());
            List<PointAttention> points = PointsAttentionEvaluator.evaluer(
                    filiere, null, reponses, moyenne, famillesFortes, profil);
            return construireScore(filiere, null, academique, domaine, contraintes, objectifs,
                    alternance, points, appliquee, poids);
        }

        ScoreFiliere meilleure = null;
        for (FormationDto formation : formations) {
            SousScoreAcademique.Resultat academique = SousScoreAcademique.calculer(
                    moyenne, formation.critere(), famillesFortes);
            List<PointAttention> points = PointsAttentionEvaluator.evaluer(
                    filiere, formation, reponses, moyenne, famillesFortes, profil);
            ScoreFiliere candidat = construireScore(filiere, formation, academique, domaine, contraintes,
                    objectifs, alternance, points, appliquee, poids);
            if (meilleure == null || COMPARATEUR_FORMATION.compare(candidat, meilleure) < 0) {
                meilleure = candidat;
            }
        }
        return meilleure;
    }

    private static ScoreFiliere construireScore(
            FiliereReferenceDto filiere,
            FormationDto formation,
            SousScoreAcademique.Resultat academique,
            SousScoreDomaine.Resultat domaine,
            SousScoreContraintes.Resultat contraintes,
            SousScoreObjectifs.Resultat objectifs,
            SousScoreAlternance.Resultat alternance,
            List<PointAttention> points,
            Ponderation appliquee,
            Ponderation.PoidsEffectifs poids
    ) {
        List<CritereScore> criteres = List.of(
                critere("academique", "Adéquation académique", appliquee.academique(),
                        poids.academique(), academique.score(), academique.explication()),
                critere("domaine", "Affinité de domaine", appliquee.domaine(),
                        poids.domaine(), domaine.score(), domaine.explication()),
                critere("contraintes", "Contraintes", appliquee.contraintes(),
                        poids.contraintes(), contraintes.score(), contraintes.explication()),
                critere("objectifs", "Objectif professionnel", appliquee.objectifs(),
                        poids.objectifs(), objectifs.score(), objectifs.explication()),
                critere("alternance", "Alternance", appliquee.alternance(),
                        poids.alternance(), alternance.score(), alternance.explication())
        );
        BigDecimal total = BigDecimal.ZERO;
        for (CritereScore critere : criteres) {
            total = total.add(critere.poidsEffectif().multiply(BigDecimal.valueOf(critere.sousScore())));
        }
        int score = total.movePointLeft(2).setScale(0, RoundingMode.HALF_UP).intValue();
        score = Math.max(0, Math.min(100, score));
        return new ScoreFiliere(0, filiere, formation, score, academique.admissible(),
                academique.score(), criteres, points);
    }

    private static CritereScore critere(
            String cle,
            String libelle,
            int poids,
            BigDecimal poidsEffectif,
            int sousScore,
            String explication
    ) {
        int contribution = poidsEffectif.multiply(BigDecimal.valueOf(sousScore))
                .movePointLeft(2)
                .setScale(0, RoundingMode.HALF_UP)
                .intValue();
        return new CritereScore(cle, libelle, poids, poidsEffectif, sousScore, contribution, explication);
    }

    private static Comparator<ScoreFiliere> construireComparateurFormation() {
        // La formation retenue maximise le score ; le reste assure un départage
        // total et reproductible.
        Comparator<ScoreFiliere> parScore = Comparator.<ScoreFiliere>comparingInt(ScoreFiliere::score).reversed();
        Comparator<ScoreFiliere> parAcademique = Comparator
                .<ScoreFiliere>comparingInt(ScoreFiliere::sousScoreAcademique).reversed();
        Comparator<ScoreFiliere> parAdmissibilite = Comparator
                .<ScoreFiliere, Boolean>comparing(ScoreFiliere::admissible, Comparator.reverseOrder());
        Comparator<ScoreFiliere> parIdFormation = Comparator.comparing(
                s -> s.formation() == null ? null : s.formation().id(),
                Comparator.nullsLast(Long::compareTo));
        Comparator<ScoreFiliere> parNomFormation = Comparator.comparing(
                s -> s.formation() == null ? null : s.formation().nom(),
                Comparator.nullsLast(String::compareTo));
        return parScore.thenComparing(parAcademique).thenComparing(parAdmissibilite)
                .thenComparing(parIdFormation).thenComparing(parNomFormation);
    }

    private static Comparator<ScoreFiliere> construireComparateurClassement() {
        Comparator<ScoreFiliere> parAdmissibilite = Comparator
                .<ScoreFiliere, Boolean>comparing(ScoreFiliere::admissible, Comparator.reverseOrder());
        Comparator<ScoreFiliere> parScore = Comparator.<ScoreFiliere>comparingInt(ScoreFiliere::score).reversed();
        Comparator<ScoreFiliere> parAcademique = Comparator
                .<ScoreFiliere>comparingInt(ScoreFiliere::sousScoreAcademique).reversed();
        Comparator<ScoreFiliere> parNomFiliere = Comparator.comparing(
                s -> s.filiere().nom(),
                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
        Comparator<ScoreFiliere> parIdFiliere = Comparator.comparing(
                s -> s.filiere().id(),
                Comparator.nullsLast(Long::compareTo));
        return parAdmissibilite.thenComparing(parScore).thenComparing(parAcademique)
                .thenComparing(parNomFiliere).thenComparing(parIdFiliere);
    }
}
