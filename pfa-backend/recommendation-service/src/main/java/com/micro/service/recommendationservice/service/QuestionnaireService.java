package com.micro.service.recommendationservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.micro.service.recommendationservice.dto.QuestionnaireSubmissionResponse;
import com.micro.service.recommendationservice.entity.QuestionnaireSubmission;
import com.micro.service.recommendationservice.repository.QuestionnaireSubmissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QuestionnaireService {

    private final QuestionnaireSubmissionRepository repository;
    private final ObjectMapper objectMapper;

    public QuestionnaireSubmissionResponse enregistrer(UUID userId, Map<String, Object> answers) {
        QuestionnaireSubmission submission = new QuestionnaireSubmission();
        submission.setUserId(userId);
        submission.setAnswers(serialiser(answers));
        submission.setSubmittedAt(Instant.now());
        QuestionnaireSubmission saved = repository.save(submission);
        return new QuestionnaireSubmissionResponse(saved.getId(), saved.getUserId(), saved.getSubmittedAt());
    }

    private String serialiser(Map<String, Object> answers) {
        try {
            return objectMapper.writeValueAsString(answers);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Impossible d'enregistrer le questionnaire", e);
        }
    }
}
