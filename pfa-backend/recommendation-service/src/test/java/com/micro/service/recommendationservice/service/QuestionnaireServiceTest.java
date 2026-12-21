package com.micro.service.recommendationservice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.micro.service.recommendationservice.dto.DerniereSoumissionResponse;
import com.micro.service.recommendationservice.dto.QuestionnaireSubmissionResponse;
import com.micro.service.recommendationservice.dto.ReponsesQuestionnaire;
import com.micro.service.recommendationservice.entity.QuestionnaireSubmission;
import com.micro.service.recommendationservice.exception.QuestionnaireAbsentException;
import com.micro.service.recommendationservice.repository.QuestionnaireSubmissionRepository;
import com.micro.service.recommendationservice.support.QuestionnaireTestData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuestionnaireServiceTest {

    private static final UUID ETUDIANT = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID SOUMISSION = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final Instant DATE_SOUMISSION = Instant.parse("2026-12-19T10:00:00Z");

    @Mock
    private QuestionnaireSubmissionRepository repository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void enregistrer_versionneLaSoumission_serialiseLesCodesEtRelieLUtilisateur() throws Exception {
        QuestionnaireService service = new QuestionnaireService(repository, objectMapper);
        when(repository.save(any(QuestionnaireSubmission.class))).thenAnswer(invocation -> {
            QuestionnaireSubmission submission = invocation.getArgument(0);
            submission.setId(SOUMISSION);
            return submission;
        });

        QuestionnaireSubmissionResponse response = service.enregistrer(ETUDIANT, QuestionnaireTestData.reponsesValides());

        assertThat(response.id()).isEqualTo(SOUMISSION);
        assertThat(response.userId()).isEqualTo(ETUDIANT);
        assertThat(response.submittedAt()).isNotNull();

        ArgumentCaptor<QuestionnaireSubmission> captor = ArgumentCaptor.forClass(QuestionnaireSubmission.class);
        verify(repository).save(captor.capture());
        QuestionnaireSubmission soumission = captor.getValue();
        assertThat(soumission.getUserId()).isEqualTo(ETUDIANT);
        assertThat(soumission.getVersion()).isEqualTo(2);
        assertThat(soumission.getSubmittedAt()).isNotNull();

        JsonNode answers = objectMapper.readTree(soumission.getAnswers());
        assertThat(answers.get("niveau").asText()).isEqualTo("bachelier");
        assertThat(answers.get("typeBac").asText()).isEqualTo("sm_a");
        assertThat(answers.get("moyenne").decimalValue()).isEqualByComparingTo("14.20");
        assertThat(textes(answers.get("matieresFortes"))).containsExactly("maths", "physique");
        assertThat(textes(answers.get("domainesPreferes"))).containsExactly("dev", "data");
        assertThat(textes(answers.get("domainesEviter"))).containsExactly("genie_civil");
        assertThat(answers.get("budget").asText()).isEqualTo("30_60k");
        assertThat(textes(answers.get("villes"))).containsExactly("Casablanca", "Rabat");
        assertThat(answers.get("metierVise").asText()).isEqualTo("developpeur");
        assertThat(answers.get("apresDiplome").asText()).isEqualTo("emploi");
        assertThat(answers.get("alternance").asText()).isEqualTo("oui");
    }

    @Test
    void derniere_retourneLaDerniereSoumissionAvecSaVersion() {
        QuestionnaireService service = new QuestionnaireService(repository, objectMapper);
        when(repository.findFirstByUserIdOrderBySubmittedAtDescIdDesc(ETUDIANT))
                .thenReturn(Optional.of(soumission(2)));

        DerniereSoumissionResponse response = service.derniere(ETUDIANT);

        assertThat(response.id()).isEqualTo(SOUMISSION);
        assertThat(response.submittedAt()).isEqualTo(DATE_SOUMISSION);
        assertThat(response.version()).isEqualTo(2);
    }

    @Test
    void derniere_soumissionSansVersion_estLueEnVersion1() {
        QuestionnaireService service = new QuestionnaireService(repository, objectMapper);
        when(repository.findFirstByUserIdOrderBySubmittedAtDescIdDesc(ETUDIANT))
                .thenReturn(Optional.of(soumission(null)));

        DerniereSoumissionResponse response = service.derniere(ETUDIANT);

        assertThat(response.version()).isEqualTo(1);
    }

    @Test
    void derniere_aucuneSoumission_leveQuestionnaireAbsentException() {
        QuestionnaireService service = new QuestionnaireService(repository, objectMapper);
        when(repository.findFirstByUserIdOrderBySubmittedAtDescIdDesc(ETUDIANT)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.derniere(ETUDIANT))
                .isInstanceOf(QuestionnaireAbsentException.class)
                .hasMessage("Aucun questionnaire n'a été enregistré pour ce compte");
    }

    @Test
    void derniereReponses_relitLeJsonStockeEnObjetType() throws Exception {
        QuestionnaireService service = new QuestionnaireService(repository, objectMapper);
        QuestionnaireSubmission submission = soumission(2);
        submission.setAnswers(objectMapper.writeValueAsString(QuestionnaireTestData.reponsesValides()));
        when(repository.findFirstByUserIdOrderBySubmittedAtDescIdDesc(ETUDIANT))
                .thenReturn(Optional.of(submission));

        ReponsesQuestionnaire reponses = service.derniereReponses(ETUDIANT);

        assertThat(reponses).isEqualTo(QuestionnaireTestData.reponsesValides());
    }

    @Test
    void derniereReponses_sansSoumission_leveQuestionnaireAbsentException() {
        QuestionnaireService service = new QuestionnaireService(repository, objectMapper);
        when(repository.findFirstByUserIdOrderBySubmittedAtDescIdDesc(ETUDIANT)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.derniereReponses(ETUDIANT))
                .isInstanceOf(QuestionnaireAbsentException.class)
                .hasMessage("Aucun questionnaire n'a été enregistré pour ce compte");
    }

    @Test
    void derniereReponses_jsonIllisible_leveIllegalStateException() {
        QuestionnaireService service = new QuestionnaireService(repository, objectMapper);
        QuestionnaireSubmission submission = soumission(2);
        submission.setAnswers("{\"moyenne\":");
        when(repository.findFirstByUserIdOrderBySubmittedAtDescIdDesc(ETUDIANT))
                .thenReturn(Optional.of(submission));

        assertThatThrownBy(() -> service.derniereReponses(ETUDIANT))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Le questionnaire enregistré est illisible");
    }

    private QuestionnaireSubmission soumission(Integer version) {
        QuestionnaireSubmission submission = new QuestionnaireSubmission();
        submission.setId(SOUMISSION);
        submission.setUserId(ETUDIANT);
        submission.setAnswers("{}");
        submission.setVersion(version);
        submission.setSubmittedAt(DATE_SOUMISSION);
        return submission;
    }

    private static List<String> textes(JsonNode tableau) {
        List<String> valeurs = new ArrayList<>();
        tableau.forEach(element -> valeurs.add(element.asText()));
        return valeurs;
    }
}
