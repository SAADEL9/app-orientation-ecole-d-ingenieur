package com.micro.service.recommendationservice.recommandation;

import com.micro.service.recommendationservice.client.dto.CritereDto;
import com.micro.service.recommendationservice.client.dto.EcoleDto;
import com.micro.service.recommendationservice.client.dto.FiliereReferenceDto;
import com.micro.service.recommendationservice.client.dto.FormationDto;
import com.micro.service.recommendationservice.client.dto.ProfilDto;
import com.micro.service.recommendationservice.client.dto.StatutEcoleCode;
import com.micro.service.recommendationservice.dto.AlternanceCode;
import com.micro.service.recommendationservice.dto.BudgetCode;
import com.micro.service.recommendationservice.dto.ReponsesQuestionnaire;
import com.micro.service.recommendationservice.dto.TypeEcoleCode;
import com.micro.service.recommendationservice.dto.VilleCode;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Évalue les points d'attention d'une filière (US16, tableau §4 du plan).
 *
 * <p>Pur et déterministe : aucun accès Spring, réseau, horloge ou aléatoire.
 * Chaque point est dédupliqué par cause (code + message) puis trié par gravité
 * stable : {@code BLOQUANT} &gt; {@code ATTENTION} &gt; {@code INFO}.</p>
 */
public final class PointsAttentionEvaluator {

    public static final String CODE_MOYENNE_SOUS_SEUIL = "MOYENNE_SOUS_SEUIL";
    public static final String CODE_MATIERE_CLE_NON_MISE_EN_AVANT = "MATIERE_CLE_NON_MISE_EN_AVANT";
    public static final String CODE_BUDGET_DEPASSE = "BUDGET_DEPASSE";
    public static final String CODE_VILLE_NON_SOUHAITEE = "VILLE_NON_SOUHAITEE";
    public static final String CODE_TYPE_ECOLE_DIFFERENT = "TYPE_ECOLE_DIFFERENT";
    public static final String CODE_DOMAINE_A_EVITER = SousScoreDomaine.CODE_DOMAINE_A_EVITER;
    public static final String CODE_ADMISSION_SUR_CONCOURS = "ADMISSION_SUR_CONCOURS";
    public static final String CODE_ALTERNANCE_NON_DISPONIBLE = "ALTERNANCE_NON_DISPONIBLE";
    public static final String CODE_PROFIL_ACADEMIQUE_INCOMPLET = "PROFIL_ACADEMIQUE_INCOMPLET";
    public static final String CODE_PROFIL_INDISPONIBLE = "PROFIL_INDISPONIBLE";

    private PointsAttentionEvaluator() {
    }

    /**
     * Points d'attention de la filière pour la formation retenue.
     *
     * @param filiere filière évaluée (école, domaines, formations)
     * @param formationRetenue formation retenue par le moteur, nulle si la
     *                           filière ne propose aucune formation
     * @param reponses réponses valides au questionnaire
     * @param moyenne moyenne effective utilisée par l'axe académique
     * @param famillesFortes familles de matières fortes de l'étudiant
     * @param profil profil académique, vide si le service profil a échoué
     * @return points d'attention dédupliqués, triés par gravité décroissante
     *         puis dans l'ordre d'évaluation
     */
    public static List<PointAttention> evaluer(
            FiliereReferenceDto filiere,
            FormationDto formationRetenue,
            ReponsesQuestionnaire reponses,
            BigDecimal moyenne,
            Set<String> famillesFortes,
            Optional<ProfilDto> profil
    ) {
        Objects.requireNonNull(filiere, "filiere");
        Objects.requireNonNull(reponses, "reponses");
        EcoleDto ecole = filiere.ecole();
        Set<PointAttention> points = new LinkedHashSet<>();

        evaluerAcademique(points, formationRetenue, moyenne, famillesFortes);
        evaluerDomaine(points, filiere, reponses);
        evaluerContraintes(points, ecole, reponses);
        evaluerConcoursEtAlternance(points, ecole, filiere, reponses);
        evaluerProfil(points, profil);

        List<PointAttention> tries = new ArrayList<>(points);
        tries.sort(Comparator.comparingInt(point -> point.gravite().ordinal()));
        return List.copyOf(tries);
    }

    private static void evaluerAcademique(
            Set<PointAttention> points,
            FormationDto formation,
            BigDecimal moyenne,
            Set<String> famillesFortes
    ) {
        if (formation == null || formation.critere() == null) {
            return;
        }
        CritereDto critere = formation.critere();
        if (critere.moyenneMin() != null && moyenne != null) {
            BigDecimal seuil = BigDecimal.valueOf(critere.moyenneMin());
            if (moyenne.compareTo(seuil) < 0) {
                points.add(new PointAttention(
                        CODE_MOYENNE_SOUS_SEUIL,
                        PointAttention.Gravite.BLOQUANT,
                        GenerateurExplication.pointMoyenneSousSeuil(seuil)));
            }
        }
        Set<String> fortes = famillesFortes == null ? Set.of() : famillesFortes;
        for (String cle : SousScoreAcademique.clesDistinctes(critere.matieresCle()).values()) {
            boolean couverte = SousScoreAcademique.famillesDepuisTexte(cle).stream()
                    .anyMatch(fortes::contains);
            if (!couverte) {
                points.add(new PointAttention(
                        CODE_MATIERE_CLE_NON_MISE_EN_AVANT,
                        PointAttention.Gravite.ATTENTION,
                        GenerateurExplication.pointMatiereCleNonMiseEnAvant(cle)));
            }
        }
    }

    private static void evaluerDomaine(
            Set<PointAttention> points,
            FiliereReferenceDto filiere,
            ReponsesQuestionnaire reponses
    ) {
        PointAttention domaine = SousScoreDomaine.calculer(filiere.domaines(), reponses).pointAttention();
        if (domaine != null) {
            points.add(domaine);
        }
    }

    private static void evaluerContraintes(
            Set<PointAttention> points,
            EcoleDto ecole,
            ReponsesQuestionnaire reponses
    ) {
        List<VilleCode> villes = reponses.villes() == null ? List.of() : reponses.villes();
        String villeEcole = ecole == null ? null : ecole.ville();
        if (!villes.contains(VilleCode.PARTOUT)
                && !SousScoreContraintes.villeAcceptee(villeEcole, villes)) {
            points.add(new PointAttention(
                    CODE_VILLE_NON_SOUHAITEE,
                    PointAttention.Gravite.ATTENTION,
                    GenerateurExplication.villeRefusee(villeEcole)));
        }

        BudgetCode budget = reponses.budget();
        Integer frais = ecole == null ? null : ecole.fraisScolaire();
        if (budget != null && frais != null) {
            int plafond = SousScoreContraintes.plafond(budget);
            if (frais > plafond) {
                points.add(new PointAttention(
                        CODE_BUDGET_DEPASSE,
                        PointAttention.Gravite.ATTENTION,
                        GenerateurExplication.budgetDepasse(frais, plafond)));
            }
        }

        TypeEcoleCode souhait = reponses.typeEcole();
        StatutEcoleCode statut = ecole == null ? null : ecole.statut();
        if (souhait != null && souhait != TypeEcoleCode.LES_DEUX
                && !SousScoreContraintes.typeCorrespond(souhait, statut)) {
            points.add(new PointAttention(
                    CODE_TYPE_ECOLE_DIFFERENT,
                    PointAttention.Gravite.INFO,
                    GenerateurExplication.typeDifferent(souhait, statut)));
        }
    }

    private static void evaluerConcoursEtAlternance(
            Set<PointAttention> points,
            EcoleDto ecole,
            FiliereReferenceDto filiere,
            ReponsesQuestionnaire reponses
    ) {
        String typeConcours = ecole == null ? null : ecole.typeConcours();
        if (typeConcours != null && "concours".equalsIgnoreCase(typeConcours.trim())) {
            points.add(new PointAttention(
                    CODE_ADMISSION_SUR_CONCOURS,
                    PointAttention.Gravite.INFO,
                    GenerateurExplication.pointAdmissionSurConcours()));
        }

        boolean alternanceProposee = filiere.formations() != null
                && filiere.formations().stream()
                        .filter(Objects::nonNull)
                        .anyMatch(formation -> Boolean.TRUE.equals(formation.alternance()));
        if (reponses.alternance() == AlternanceCode.OUI && !alternanceProposee) {
            points.add(new PointAttention(
                    CODE_ALTERNANCE_NON_DISPONIBLE,
                    PointAttention.Gravite.INFO,
                    GenerateurExplication.pointAlternanceNonDisponible()));
        }
    }

    private static void evaluerProfil(Set<PointAttention> points, Optional<ProfilDto> profil) {
        Optional<ProfilDto> profilEffectif = profil == null ? Optional.empty() : profil;
        if (profilEffectif.isEmpty()) {
            points.add(new PointAttention(
                    CODE_PROFIL_INDISPONIBLE,
                    PointAttention.Gravite.INFO,
                    GenerateurExplication.pointProfilIndisponible()));
        } else if (!MoteurRecommandation.profilUtilise(profilEffectif)) {
            points.add(new PointAttention(
                    CODE_PROFIL_ACADEMIQUE_INCOMPLET,
                    PointAttention.Gravite.INFO,
                    GenerateurExplication.pointProfilAcademiqueIncomplet()));
        }
    }
}
