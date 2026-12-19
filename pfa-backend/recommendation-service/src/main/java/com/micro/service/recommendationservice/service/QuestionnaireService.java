package com.micro.service.recommendationservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.micro.service.recommendationservice.dto.DerniereSoumissionResponse;
import com.micro.service.recommendationservice.dto.QuestionnaireSubmissionResponse;
import com.micro.service.recommendationservice.dto.ReponsesQuestionnaire;
import com.micro.service.recommendationservice.entity.QuestionnaireSubmission;
import com.micro.service.recommendationservice.exception.QuestionnaireAbsentException;
import com.micro.service.recommendationservice.repository.QuestionnaireSubmissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QuestionnaireService {

    private final QuestionnaireSubmissionRepository repository;
    private final ObjectMapper objectMapper;

    @Transactional
    public QuestionnaireSubmissionResponse enregistrer(UUID userId, ReponsesQuestionnaire reponses) {
        QuestionnaireSubmission submission = new QuestionnaireSubmission();
        submission.setUserId(userId);
        submission.setAnswers(serialiser(reponses));
        submission.setVersion(ReponsesQuestionnaire.VERSION_CONTRAT);
        submission.setSubmittedAt(Instant.now());
        QuestionnaireSubmission saved = repository.save(submission);
        return new QuestionnaireSubmissionResponse(saved.getId(), saved.getUserId(), saved.getSubmittedAt());
    }

    @Transactional(readOnly = true)
    public DerniereSoumissionResponse derniere(UUID userId) {
        QuestionnaireSubmission submission = repository.findFirstByUserIdOrderBySubmittedAtDescIdDesc(userId)
                .orElseThrow(() -> new QuestionnaireAbsentException(
                        "Aucun questionnaire n'a été enregistré pour ce compte"));
        return new DerniereSoumissionResponse(
                submission.getId(),
                submission.getSubmittedAt(),
                submission.versionEffective()
        );
    }

    private String serialiser(ReponsesQuestionnaire reponses) {
        try {
            return objectMapper.writeValueAsString(reponses);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Impossible d'enregistrer le questionnaire", e);
        }
    }
}
