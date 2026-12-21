package com.micro.service.recommendationservice.dto;

import com.micro.service.recommendationservice.validation.CoherenceQuestionnaire;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

/**
 * Réponses au questionnaire d'orientation — contrat canonique version 2.
 *
 * <p>Tous les champs textuels sont des codes stables (minuscules pour les
 * domaines, noms exacts des villes du catalogue ou {@code partout}), jamais des
 * libellés accentués. Les bornes et tailles sont validées ici, ainsi que la
 * cohérence {@code budget}/{@code typeEcole} et l'exclusivité de
 * {@code partout} via {@link CoherenceQuestionnaire}.</p>
 */
@CoherenceQuestionnaire
public record ReponsesQuestionnaire(

        @NotNull(message = "Le niveau actuel est obligatoire")
        NiveauCode niveau,

        @NotNull(message = "Le type de bac est obligatoire")
        TypeBacCode typeBac,

        @NotNull(message = "La moyenne est obligatoire")
        @DecimalMin(value = "0.0", message = "La moyenne doit être comprise entre 0 et 20")
        @DecimalMax(value = "20.0", message = "La moyenne doit être comprise entre 0 et 20")
        @Digits(integer = 2, fraction = 2, message = "La moyenne accepte au maximum 2 décimales")
        BigDecimal moyenne,

        @NotNull(message = "Les matières fortes sont obligatoires")
        @Size(min = 1, max = 3, message = "Choisis de 1 à 3 matières fortes")
        List<@NotNull(message = "Une matière forte est obligatoire") MatiereCode> matieresFortes,

        @NotNull(message = "Le niveau en mathématiques est obligatoire")
        @Min(value = 1, message = "Le niveau en mathématiques doit être compris entre 1 et 5")
        @Max(value = 5, message = "Le niveau en mathématiques doit être compris entre 1 et 5")
        Integer niveauMaths,

        @NotNull(message = "Le niveau en sciences est obligatoire")
        @Min(value = 1, message = "Le niveau en sciences doit être compris entre 1 et 5")
        @Max(value = 5, message = "Le niveau en sciences doit être compris entre 1 et 5")
        Integer niveauSciences,

        @NotNull(message = "Les domaines préférés sont obligatoires")
        @Size(min = 1, max = 3, message = "Choisis de 1 à 3 domaines préférés")
        List<@NotNull(message = "Un domaine préféré est obligatoire") DomaineCode> domainesPreferes,

        @NotNull(message = "Les activités préférées sont obligatoires")
        @Size(min = 1, message = "Choisis au moins une activité")
        List<@NotNull(message = "Une activité est obligatoire") ActiviteCode> activites,

        @Size(max = 3, message = "Choisis au maximum 3 domaines à éviter")
        List<@NotNull(message = "Un domaine à éviter est obligatoire") DomaineCode> domainesEviter,

        @NotNull(message = "Le type d'école souhaité est obligatoire")
        TypeEcoleCode typeEcole,

        BudgetCode budget,

        @NotNull(message = "Les villes acceptées sont obligatoires")
        @Size(min = 1, message = "Choisis au moins une ville ou « partout »")
        List<@NotNull(message = "Une ville est obligatoire") VilleCode> villes,

        @NotNull(message = "Le métier visé est obligatoire")
        MetierCode metierVise,

        @NotNull(message = "Le choix après le diplôme est obligatoire")
        ApresDiplomeCode apresDiplome,

        @NotNull(message = "L'intérêt pour l'international est obligatoire")
        @Min(value = 1, message = "L'intérêt pour l'international doit être compris entre 1 et 5")
        @Max(value = 5, message = "L'intérêt pour l'international doit être compris entre 1 et 5")
        Integer international,

        @NotNull(message = "La préférence théorie/pratique est obligatoire")
        @Min(value = 1, message = "La préférence théorie/pratique doit être comprise entre 1 et 5")
        @Max(value = 5, message = "La préférence théorie/pratique doit être comprise entre 1 et 5")
        Integer theoriePratique,

        @NotNull(message = "L'importance des stages est obligatoire")
        @Min(value = 1, message = "L'importance des stages doit être comprise entre 1 et 5")
        @Max(value = 5, message = "L'importance des stages doit être comprise entre 1 et 5")
        Integer importanceStages,

        @NotNull(message = "Le souhait d'alternance est obligatoire")
        AlternanceCode alternance
) {

    /** Version du contrat portée par les nouvelles soumissions. */
    public static final int VERSION_CONTRAT = 2;

    public ReponsesQuestionnaire {
        if (domainesEviter == null) {
            domainesEviter = List.of();
        }
    }
}
