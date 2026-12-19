package com.micro.service.recommendationservice.validation;

import com.micro.service.recommendationservice.dto.ReponsesQuestionnaire;
import com.micro.service.recommendationservice.dto.TypeEcoleCode;
import com.micro.service.recommendationservice.dto.VilleCode;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Implémente {@link CoherenceQuestionnaire}. Chaque incohérence est rattachée
 * au champ fautif ({@code budget} ou {@code villes}) pour que l'API expose le
 * champ concerné dans les erreurs de validation.
 */
public class CoherenceQuestionnaireValidator
        implements ConstraintValidator<CoherenceQuestionnaire, ReponsesQuestionnaire> {

    @Override
    public boolean isValid(ReponsesQuestionnaire reponses, ConstraintValidatorContext context) {
        if (reponses == null) {
            return true;
        }
        context.disableDefaultConstraintViolation();
        boolean valide = true;

        if (reponses.typeEcole() != null
                && reponses.typeEcole() != TypeEcoleCode.PUBLIC
                && reponses.budget() == null) {
            context.buildConstraintViolationWithTemplate(
                            "Le budget est obligatoire pour une école privée ou « les deux »")
                    .addPropertyNode("budget")
                    .addConstraintViolation();
            valide = false;
        }

        if (reponses.villes() != null
                && reponses.villes().contains(VilleCode.PARTOUT)
                && reponses.villes().size() > 1) {
            context.buildConstraintViolationWithTemplate(
                            "« partout » ne peut pas être combiné avec d'autres villes")
                    .addPropertyNode("villes")
                    .addConstraintViolation();
            valide = false;
        }

        return valide;
    }
}
