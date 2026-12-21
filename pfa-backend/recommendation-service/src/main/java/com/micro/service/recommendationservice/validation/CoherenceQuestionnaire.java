package com.micro.service.recommendationservice.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Contraintes croisées du questionnaire :
 * <ul>
 *   <li>{@code budget} obligatoire si {@code typeEcole} vaut {@code prive} ou
 *       {@code les_deux} ;</li>
 *   <li>{@code partout} exclusif parmi les villes acceptées.</li>
 * </ul>
 */
@Documented
@Constraint(validatedBy = CoherenceQuestionnaireValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface CoherenceQuestionnaire {

    String message() default "Les réponses du questionnaire sont incohérentes";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
