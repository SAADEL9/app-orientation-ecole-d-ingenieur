package com.micro.service.recommendationservice.dto;

import java.time.Instant;
import java.util.UUID;

public record QuestionnaireSubmissionResponse(UUID id, UUID userId, Instant submittedAt) {
}
