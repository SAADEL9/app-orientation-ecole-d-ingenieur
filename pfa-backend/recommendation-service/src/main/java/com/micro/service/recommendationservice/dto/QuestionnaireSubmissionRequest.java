package com.micro.service.recommendationservice.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.Map;

public record QuestionnaireSubmissionRequest(@NotEmpty Map<String, Object> answers) {
}
