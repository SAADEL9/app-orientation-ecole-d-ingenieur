package com.micro.service.recommendationservice.recommandation;

import com.micro.service.recommendationservice.client.dto.StatutEcoleCode;
import com.micro.service.recommendationservice.dto.DomaineCode;
import com.micro.service.recommendationservice.dto.TypeEcoleCode;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * Fabrique les phrases françaises expliquant chaque sous-score et chaque point
 * d'attention. Aucun accès au contexte, aucune horloge : les messages ne
 * dépendent que des valeurs transmises.
 */
public final class GenerateurExplication {

    private GenerateurExplication() {
    }

    public static String formaterDecimal(BigDecimal valeur) {
        if (valeur == null) {
            return "0,00";
        }
        return valeur.setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',');
    }

    public static String formaterMontant(int montant) {
        return String.format(Locale.US, "%,d", montant).replace(',', ' ') + " DH";
    }

    public static String libelle(DomaineCode domaine) {
        if (domaine == null) {
            return "domaine inconnu";
        }
        return switch (domaine) {
            case IA -> "Intelligence artificielle";
            case DATA -> "Data";
            case DEV -> "Développement";
            case CYBER -> "Cybersécurité";
            case TELECOMS -> "Télécoms";
            case GENIE_CIVIL -> "Génie civil";
            case MECANIQUE -> "Mécanique";
            case ELECTRIQUE -> "Électrique";
            case ENERGIE -> "Énergie";
            case INDUSTRIEL -> "Industriel";
            case BIOMEDICAL -> "Biomédical";
        };
    }

    // --- Points d'attention (US16) ------------------------------------------

    public static String pointMoyenneSousSeuil(BigDecimal seuil) {
        return "Moyenne inférieure au seuil de " + formaterDecimal(seuil) + "/20.";
    }

    public static String pointMatiereCleNonMiseEnAvant(String matiere) {
        return "Matière clé non mise en avant : " + matiere + ".";
    }

    public static String pointAdmissionSurConcours() {
        return "Admission sur concours.";
    }

    public static String pointAlternanceNonDisponible() {
        return "Pas d'alternance proposée.";
    }

    public static String pointProfilAcademiqueIncomplet() {
        return "Score basé sur ta moyenne déclarée.";
    }

    public static String pointProfilIndisponible() {
        return "Profil momentanément indisponible.";
    }

    // --- Axe académique -----------------------------------------------------

    public static String academiqueSansSeuil() {
        return "Aucun seuil d'admission n'est renseigné : score académique neutre (60/100).";
    }

    public static String academiqueSansFormation() {
        return "Aucune formation n'est proposée pour cette filière : score académique neutre (60/100).";
    }

    public static String academique(BigDecimal moyenne, BigDecimal seuil, int couvertes, int totalCles) {
        String comparaison;
        int comparaisonSeuil = moyenne.compareTo(seuil);
        if (comparaisonSeuil > 0) {
            comparaison = "Ta moyenne de " + formaterDecimal(moyenne)
                    + " dépasse le seuil de " + formaterDecimal(seuil) + ".";
        } else if (comparaisonSeuil == 0) {
            comparaison = "Ta moyenne de " + formaterDecimal(moyenne)
                    + " atteint tout juste le seuil de " + formaterDecimal(seuil) + ".";
        } else {
            comparaison = "Ta moyenne de " + formaterDecimal(moyenne)
                    + " est inférieure au seuil de " + formaterDecimal(seuil) + ".";
        }
        String couverture;
        if (totalCles <= 0) {
            couverture = "Aucune matière clé n'est exigée.";
        } else if (couvertes >= totalCles) {
            couverture = "Toutes les matières clés sont couvertes (" + couvertes + "/" + totalCles + ").";
        } else {
            couverture = "Matières clés couvertes : " + couvertes + "/" + totalCles + ".";
        }
        return comparaison + " " + couverture;
    }

    // --- Axe domaine --------------------------------------------------------

    public static String domaineMatch(DomaineCode domaine, int rang) {
        return "Domaine « " + libelle(domaine) + " » correspond à ta préférence n°" + rang + ".";
    }

    public static String domaineMatchAvecConflit(DomaineCode prefere, int rang, DomaineCode evite) {
        String debut = "Domaine « " + libelle(prefere) + " » correspond à ta préférence n°" + rang;
        if (evite == null || evite == prefere) {
            return debut + ", mais il figure aussi dans les domaines que tu souhaites éviter.";
        }
        return debut + ", bien que la filière comporte aussi le domaine « " + libelle(evite)
                + " » que tu souhaites éviter.";
    }

    public static String domaineEvite(DomaineCode evite) {
        return "Filière dans un domaine que tu voulais éviter : « " + libelle(evite) + " ».";
    }

    public static String domaineAucunMatch() {
        return "Aucun domaine de cette filière ne correspond à tes préférences.";
    }

    public static String pointDomaineEvite(DomaineCode evite) {
        return "Filière dans un domaine que tu voulais éviter : " + libelle(evite) + ".";
    }

    public static String pointConflitDomaine(DomaineCode prefere, DomaineCode evite) {
        if (evite == null || evite == prefere) {
            return "Le domaine « " + libelle(prefere)
                    + " » figure à la fois dans tes préférences et dans les domaines que tu souhaites éviter.";
        }
        return "La filière comporte le domaine « " + libelle(evite)
                + " » que tu souhaites éviter, mais elle correspond aussi à ta préférence « "
                + libelle(prefere) + " ».";
    }

    // --- Axe contraintes ----------------------------------------------------

    public static String villePartout(String villeEcole) {
        if (villeEcole == null || villeEcole.isBlank()) {
            return "Tu acceptes toutes les villes.";
        }
        return "Tu acceptes toutes les villes (école à " + villeEcole + ").";
    }

    public static String villeAcceptee(String villeEcole) {
        return "École située à " + villeEcole + ", une ville que tu acceptes.";
    }

    public static String villeRefusee(String villeEcole) {
        if (villeEcole == null || villeEcole.isBlank()) {
            return "Ville de l'école non renseignée.";
        }
        return "École située à " + villeEcole + ", hors de tes villes acceptées.";
    }

    public static String budgetNonApplicable() {
        return "Aucun budget maximal n'est précisé : contrainte budgétaire neutre.";
    }

    public static String budgetSansPlafond(Integer frais) {
        if (frais == null) {
            return "Ton budget de plus de 90 000 DH n'impose pas de plafond.";
        }
        return "Frais annuels de " + formaterMontant(frais)
                + " couverts par ton budget de plus de 90 000 DH.";
    }

    public static String budgetFraisInconnus() {
        return "Frais scolaires non renseignés : contrainte budgétaire neutre.";
    }

    public static String budgetRespecte(int frais, int plafond) {
        return "Frais annuels de " + formaterMontant(frais)
                + " dans ton budget maximal de " + formaterMontant(plafond) + ".";
    }

    public static String budgetDepasse(int frais, int plafond) {
        return "Frais annuels de " + formaterMontant(frais)
                + " supérieurs à ton budget maximal de " + formaterMontant(plafond) + ".";
    }

    public static String typeNonPrecise() {
        return "Type d'école non précisé.";
    }

    public static String typeLesDeux() {
        return "Tu acceptes aussi bien les écoles publiques que privées.";
    }

    public static String typeConforme(TypeEcoleCode souhait) {
        String libelle = souhait == TypeEcoleCode.PUBLIC ? "publique" : "privée";
        return "Type d'école conforme : " + libelle + ".";
    }

    public static String typeDifferent(TypeEcoleCode souhait, StatutEcoleCode statut) {
        if (statut == null) {
            return "Statut de l'école non renseigné.";
        }
        String ecole = statut == StatutEcoleCode.PUBLIC ? "publique" : "privée";
        String vise = souhait == TypeEcoleCode.PUBLIC ? "public" : "privé";
        return "École " + ecole + " alors que tu vises le " + vise + ".";
    }

    // --- Axe objectifs ------------------------------------------------------

    public static String objectifNeutre() {
        return "Métier visé non précisé : score objectif neutre (60/100).";
    }

    public static String objectifCorrespond(String domaines) {
        return "Ton métier visé correspond aux domaines de la filière : " + domaines + ".";
    }

    public static String objectifViaPreference(String domaines) {
        return "Ton métier visé ne correspond pas directement, mais la filière rejoint tes domaines préférés : "
                + domaines + ".";
    }

    public static String objectifAucuneCorrespondance() {
        return "Ni ton métier visé ni tes domaines préférés ne correspondent à cette filière.";
    }

    // --- Axe alternance -----------------------------------------------------

    public static String alternanceNeutre() {
        return "Souhait d'alternance non précisé : score neutre (60/100).";
    }

    public static String alternanceOuiDisponible() {
        return "Une formation de cette filière est proposée en alternance.";
    }

    public static String alternanceOuiIndisponible() {
        return "Aucune formation de cette filière n'est proposée en alternance alors que tu la souhaites.";
    }

    public static String alternanceNonRespectee() {
        return "Aucune formation de cette filière n'est en alternance, conformément à ton souhait.";
    }

    public static String alternanceNonMaisDisponible() {
        return "Cette filière propose de l'alternance, mais tu préfères une formation classique.";
    }

    public static String alternancePeuImporte() {
        return "L'alternance n'est pas un critère prioritaire pour toi.";
    }
}
