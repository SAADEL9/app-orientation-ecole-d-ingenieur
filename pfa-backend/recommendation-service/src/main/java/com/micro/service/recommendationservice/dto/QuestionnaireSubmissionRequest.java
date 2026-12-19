package com.micro.service.recommendationservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * Corps de {@code POST /recommendation/questionnaire}.
 */
public record QuestionnaireSubmissionRequest(
        @NotNull(message = "Les réponses au questionnaire sont obligatoires")
        @Valid
        ReponsesQuestionnaire answers
) {
}
