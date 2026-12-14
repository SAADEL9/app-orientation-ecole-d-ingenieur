package com.micro.service.recommendationservice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.micro.service.recommendationservice.dto.QuestionnaireSubmissionResponse;
import com.micro.service.recommendationservice.entity.QuestionnaireSubmission;
import com.micro.service.recommendationservice.repository.QuestionnaireSubmissionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuestionnaireServiceTest {

    private static final UUID ETUDIANT = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID SOUMISSION = UUID.fromString("22222222-2222-2222-2222-222222222222");

    @Mock
    private QuestionnaireSubmissionRepository repository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void enregistrer_serialiseLesReponsesEtRelieLUtilisateur() throws Exception {
        QuestionnaireService service = new QuestionnaireService(repository, objectMapper);
        when(repository.save(any(QuestionnaireSubmission.class))).thenAnswer(invocation -> {
            QuestionnaireSubmission submission = invocation.getArgument(0);
            submission.setId(SOUMISSION);
            return submission;
        });

        QuestionnaireSubmissionResponse response = service.enregistrer(ETUDIANT, Map.of("niveau", "Bachelier"));

        assertThat(response.id()).isEqualTo(SOUMISSION);
        assertThat(response.userId()).isEqualTo(ETUDIANT);
        assertThat(response.submittedAt()).isNotNull();

        ArgumentCaptor<QuestionnaireSubmission> captor = ArgumentCaptor.forClass(QuestionnaireSubmission.class);
        verify(repository).save(captor.capture());
        JsonNode answers = objectMapper.readTree(captor.getValue().getAnswers());
        assertThat(answers.get("niveau").asText()).isEqualTo("Bachelier");
    }
}
