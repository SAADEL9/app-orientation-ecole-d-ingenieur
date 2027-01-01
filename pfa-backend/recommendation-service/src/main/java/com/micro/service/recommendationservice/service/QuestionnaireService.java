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

    /** Message commun lorsque le compte n'a encore soumis aucun questionnaire. */
    public static final String MESSAGE_QUESTIONNAIRE_ABSENT =
            "Aucun questionnaire n'a été enregistré pour ce compte";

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
        QuestionnaireSubmission submission = derniereSoumission(userId);
        return new DerniereSoumissionResponse(
                submission.getId(),
                submission.getSubmittedAt(),
                submission.versionEffective()
        );
    }

    /**
     * Réponses typées de la dernière soumission du compte, relues depuis le
     * JSON brut stocké pour l'audit.
     *
     * @throws QuestionnaireAbsentException si le compte n'a aucune soumission
     */
    @Transactional(readOnly = true)
    public ReponsesQuestionnaire derniereReponses(UUID userId) {
        QuestionnaireSubmission submission = derniereSoumission(userId);
        try {
            return objectMapper.readValue(submission.getAnswers(), ReponsesQuestionnaire.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Le questionnaire enregistré est illisible", e);
        }
    }

    private QuestionnaireSubmission derniereSoumission(UUID userId) {
        return repository.findFirstByUserIdOrderBySubmittedAtDescIdDesc(userId)
                .orElseThrow(() -> new QuestionnaireAbsentException(MESSAGE_QUESTIONNAIRE_ABSENT));
    }

    private String serialiser(ReponsesQuestionnaire reponses) {
        try {
            return objectMapper.writeValueAsString(reponses);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Impossible d'enregistrer le questionnaire", e);
        }
    }
}
