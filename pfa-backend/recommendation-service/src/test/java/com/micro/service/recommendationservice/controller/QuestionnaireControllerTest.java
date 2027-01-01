package com.micro.service.recommendationservice.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.micro.service.recommendationservice.config.SecurityConfig;
import com.micro.service.recommendationservice.dto.ActiviteCode;
import com.micro.service.recommendationservice.dto.AlternanceCode;
import com.micro.service.recommendationservice.dto.ApresDiplomeCode;
import com.micro.service.recommendationservice.dto.BudgetCode;
import com.micro.service.recommendationservice.dto.DerniereSoumissionResponse;
import com.micro.service.recommendationservice.dto.DomaineCode;
import com.micro.service.recommendationservice.dto.MatiereCode;
import com.micro.service.recommendationservice.dto.MetierCode;
import com.micro.service.recommendationservice.dto.NiveauCode;
import com.micro.service.recommendationservice.dto.QuestionnaireSubmissionResponse;
import com.micro.service.recommendationservice.dto.ReponsesQuestionnaire;
import com.micro.service.recommendationservice.dto.TypeBacCode;
import com.micro.service.recommendationservice.dto.TypeEcoleCode;
import com.micro.service.recommendationservice.dto.VilleCode;
import com.micro.service.recommendationservice.exception.QuestionnaireAbsentException;
import com.micro.service.recommendationservice.service.QuestionnaireService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(QuestionnaireController.class)
@Import(SecurityConfig.class)
class QuestionnaireControllerTest {

    private static final UUID ETUDIANT = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID SOUMISSION = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final Instant DATE_SOUMISSION = Instant.parse("2026-12-19T10:00:00Z");
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private QuestionnaireService questionnaireService;

    @Test
    void soumettre_sansJeton_renvoie401() throws Exception {
        mockMvc.perform(post("/recommendation/questionnaire")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps(reponsesValides())))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(questionnaireService);
    }

    @Test
    void soumettre_avecAdmin_renvoie403() throws Exception {
        mockMvc.perform(post("/recommendation/questionnaire")
                        .with(jetonAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps(reponsesValides())))
                .andExpect(status().isForbidden());

        verifyNoInteractions(questionnaireService);
    }

    @Test
    void derniere_avecAdmin_renvoie403() throws Exception {
        mockMvc.perform(get("/recommendation/questionnaire/derniere").with(jetonAdmin()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(questionnaireService);
    }

    @Test
    void soumettre_reponsesValides_renvoie201EtTransmetLesReponsesTypees() throws Exception {
        when(questionnaireService.enregistrer(eq(ETUDIANT), any(ReponsesQuestionnaire.class)))
                .thenReturn(new QuestionnaireSubmissionResponse(SOUMISSION, ETUDIANT, DATE_SOUMISSION));

        mockMvc.perform(post("/recommendation/questionnaire")
                        .with(jetonEtudiant())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps(reponsesValides())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(SOUMISSION.toString()))
                .andExpect(jsonPath("$.userId").value(ETUDIANT.toString()))
                .andExpect(jsonPath("$.submittedAt").value("2026-12-19T10:00:00Z"));

        ArgumentCaptor<ReponsesQuestionnaire> captor = ArgumentCaptor.forClass(ReponsesQuestionnaire.class);
        verify(questionnaireService).enregistrer(eq(ETUDIANT), captor.capture());
        ReponsesQuestionnaire reponses = captor.getValue();
        assertThat(reponses.niveau()).isEqualTo(NiveauCode.BACHELIER);
        assertThat(reponses.typeBac()).isEqualTo(TypeBacCode.SM_A);
        assertThat(reponses.moyenne()).isEqualByComparingTo("14.20");
        assertThat(reponses.matieresFortes()).containsExactly(MatiereCode.MATHS, MatiereCode.PHYSIQUE);
        assertThat(reponses.niveauMaths()).isEqualTo(4);
        assertThat(reponses.niveauSciences()).isEqualTo(4);
        assertThat(reponses.domainesPreferes()).containsExactly(DomaineCode.DEV, DomaineCode.DATA);
        assertThat(reponses.activites()).containsExactly(ActiviteCode.PROGRAMMER, ActiviteCode.ANALYSER);
        assertThat(reponses.domainesEviter()).containsExactly(DomaineCode.GENIE_CIVIL);
        assertThat(reponses.typeEcole()).isEqualTo(TypeEcoleCode.PRIVE);
        assertThat(reponses.budget()).isEqualTo(BudgetCode.DE_30K_A_60K);
        assertThat(reponses.villes()).containsExactly(VilleCode.CASABLANCA, VilleCode.RABAT);
        assertThat(reponses.metierVise()).isEqualTo(MetierCode.DEVELOPPEUR);
        assertThat(reponses.apresDiplome()).isEqualTo(ApresDiplomeCode.EMPLOI);
        assertThat(reponses.international()).isEqualTo(3);
        assertThat(reponses.theoriePratique()).isEqualTo(2);
        assertThat(reponses.importanceStages()).isEqualTo(5);
        assertThat(reponses.alternance()).isEqualTo(AlternanceCode.OUI);
    }

    @Test
    void soumettre_typeEcolePubliqueSansBudget_estAccepte() throws Exception {
        Map<String, Object> answers = reponsesValides();
        answers.put("typeEcole", "public");
        answers.remove("budget");
        when(questionnaireService.enregistrer(eq(ETUDIANT), any(ReponsesQuestionnaire.class)))
                .thenReturn(new QuestionnaireSubmissionResponse(SOUMISSION, ETUDIANT, DATE_SOUMISSION));

        mockMvc.perform(post("/recommendation/questionnaire")
                        .with(jetonEtudiant())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps(answers)))
                .andExpect(status().isCreated());

        ArgumentCaptor<ReponsesQuestionnaire> captor = ArgumentCaptor.forClass(ReponsesQuestionnaire.class);
        verify(questionnaireService).enregistrer(eq(ETUDIANT), captor.capture());
        assertThat(captor.getValue().typeEcole()).isEqualTo(TypeEcoleCode.PUBLIC);
        assertThat(captor.getValue().budget()).isNull();
    }

    @Test
    void soumettre_reponsesAbsentesOuNulles_renvoie400QuestionnaireInvalide() throws Exception {
        mockMvc.perform(post("/recommendation/questionnaire")
                        .with(jetonEtudiant())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("QUESTIONNAIRE_INVALIDE"))
                .andExpect(jsonPath("$.title").value("Questionnaire invalide"))
                .andExpect(jsonPath("$.champs.answers").value("Les réponses au questionnaire sont obligatoires"));

        mockMvc.perform(post("/recommendation/questionnaire")
                        .with(jetonEtudiant())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"answers":null}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("QUESTIONNAIRE_INVALIDE"))
                .andExpect(jsonPath("$.champs.answers").exists());

        verifyNoInteractions(questionnaireService);
    }

    @ParameterizedTest(name = "{0} -> 400 sur {2}")
    @MethodSource("champsInvalides")
    void soumettre_champInvalide_renvoie400QuestionnaireInvalideAvecLeChampFautif(
            String libelle, Consumer<Map<String, Object>> mutation, String champ) throws Exception {
        Map<String, Object> answers = reponsesValides();
        mutation.accept(answers);

        mockMvc.perform(post("/recommendation/questionnaire")
                        .with(jetonEtudiant())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps(answers)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("QUESTIONNAIRE_INVALIDE"))
                .andExpect(jsonPath("$.champs['" + champ + "']").exists());

        verifyNoInteractions(questionnaireService);
    }

    static Stream<Arguments> champsInvalides() {
        return Stream.of(
                cas("moyenne au-dessus de 20", a -> a.put("moyenne", 25), "answers.moyenne"),
                cas("moyenne négative", a -> a.put("moyenne", -1), "answers.moyenne"),
                cas("moyenne avec 3 décimales", a -> a.put("moyenne", new BigDecimal("14.123")), "answers.moyenne"),
                cas("moyenne absente", a -> a.put("moyenne", null), "answers.moyenne"),
                cas("niveau maths à 0", a -> a.put("niveauMaths", 0), "answers.niveauMaths"),
                cas("niveau maths au-dessus de 5", a -> a.put("niveauMaths", 6), "answers.niveauMaths"),
                cas("niveau sciences au-dessus de 5", a -> a.put("niveauSciences", 6), "answers.niveauSciences"),
                cas("aucune matière forte", a -> a.put("matieresFortes", List.of()), "answers.matieresFortes"),
                cas("quatre matières fortes", a -> a.put("matieresFortes",
                        List.of("maths", "physique", "chimie", "svt")), "answers.matieresFortes"),
                cas("aucun domaine préféré", a -> a.put("domainesPreferes", List.of()), "answers.domainesPreferes"),
                cas("quatre domaines préférés", a -> a.put("domainesPreferes",
                        List.of("dev", "data", "ia", "cyber")), "answers.domainesPreferes"),
                cas("aucune activité", a -> a.put("activites", List.of()), "answers.activites"),
                cas("quatre domaines à éviter", a -> a.put("domainesEviter",
                        List.of("dev", "data", "ia", "cyber")), "answers.domainesEviter"),
                cas("école privée sans budget", a -> {
                    a.put("typeEcole", "prive");
                    a.remove("budget");
                }, "answers.budget"),
                cas("les deux types d'école sans budget", a -> {
                    a.put("typeEcole", "les_deux");
                    a.remove("budget");
                }, "answers.budget"),
                cas("aucune ville", a -> a.put("villes", List.of()), "answers.villes"),
                cas("partout combiné à une ville", a -> a.put("villes", List.of("partout", "Rabat")), "answers.villes"),
                cas("métier absent", a -> a.put("metierVise", null), "answers.metierVise"),
                cas("intérêt international au-dessus de 5", a -> a.put("international", 6), "answers.international"),
                cas("préférence théorie/pratique à 0", a -> a.put("theoriePratique", 0), "answers.theoriePratique"),
                cas("importance des stages au-dessus de 5", a -> a.put("importanceStages", 6), "answers.importanceStages"),
                cas("alternance absente", a -> a.remove("alternance"), "answers.alternance"),
                cas("niveau absent", a -> a.remove("niveau"), "answers.niveau")
        );
    }

    @Test
    void soumettre_codeCanoniqueInconnu_renvoie400QuestionnaireInvalide() throws Exception {
        Map<String, Object> answers = reponsesValides();
        answers.put("typeBac", "SM A");

        mockMvc.perform(post("/recommendation/questionnaire")
                        .with(jetonEtudiant())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps(answers)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("QUESTIONNAIRE_INVALIDE"))
                .andExpect(jsonPath("$.champs['answers.typeBac']").exists());

        verifyNoInteractions(questionnaireService);
    }

    @Test
    void soumettre_valeurDeMauvaisType_renvoie400QuestionnaireInvalide() throws Exception {
        Map<String, Object> answers = reponsesValides();
        answers.put("moyenne", "quatorze");

        mockMvc.perform(post("/recommendation/questionnaire")
                        .with(jetonEtudiant())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps(answers)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("QUESTIONNAIRE_INVALIDE"))
                .andExpect(jsonPath("$.champs['answers.moyenne']").exists());

        verifyNoInteractions(questionnaireService);
    }

    @Test
    void soumettre_jsonMalforme_renvoie400QuestionnaireInvalide() throws Exception {
        mockMvc.perform(post("/recommendation/questionnaire")
                        .with(jetonEtudiant())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"answers": {
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("QUESTIONNAIRE_INVALIDE"))
                .andExpect(jsonPath("$.title").value("Questionnaire invalide"));

        verifyNoInteractions(questionnaireService);
    }

    @Test
    void derniere_sansJeton_renvoie401() throws Exception {
        mockMvc.perform(get("/recommendation/questionnaire/derniere"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(questionnaireService);
    }

    @Test
    void derniere_renvoieLaDerniereSoumission() throws Exception {
        when(questionnaireService.derniere(ETUDIANT))
                .thenReturn(new DerniereSoumissionResponse(SOUMISSION, DATE_SOUMISSION, 2));

        mockMvc.perform(get("/recommendation/questionnaire/derniere").with(jetonEtudiant()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(SOUMISSION.toString()))
                .andExpect(jsonPath("$.submittedAt").value("2026-12-19T10:00:00Z"))
                .andExpect(jsonPath("$.version").value(2));
    }

    @Test
    void derniere_absente_renvoie404QuestionnaireAbsent() throws Exception {
        when(questionnaireService.derniere(ETUDIANT))
                .thenThrow(new QuestionnaireAbsentException("Aucun questionnaire n'a été enregistré pour ce compte"));

        mockMvc.perform(get("/recommendation/questionnaire/derniere").with(jetonEtudiant()))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("QUESTIONNAIRE_ABSENT"))
                .andExpect(jsonPath("$.title").value("Questionnaire absent"))
                .andExpect(jsonPath("$.detail").value("Aucun questionnaire n'a été enregistré pour ce compte"));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor jetonEtudiant() {
        return jwt()
                .jwt(jeton -> jeton.subject(ETUDIANT.toString()))
                .authorities(new SimpleGrantedAuthority("ROLE_STUDENT"));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor jetonAdmin() {
        return jwt()
                .jwt(jeton -> jeton.subject("99999999-9999-9999-9999-999999999999"))
                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }

    private static Map<String, Object> reponsesValides() {
        Map<String, Object> answers = new LinkedHashMap<>();
        answers.put("niveau", "bachelier");
        answers.put("typeBac", "sm_a");
        answers.put("moyenne", new BigDecimal("14.20"));
        answers.put("matieresFortes", List.of("maths", "physique"));
        answers.put("niveauMaths", 4);
        answers.put("niveauSciences", 4);
        answers.put("domainesPreferes", List.of("dev", "data"));
        answers.put("activites", List.of("programmer", "analyser"));
        answers.put("domainesEviter", List.of("genie_civil"));
        answers.put("typeEcole", "prive");
        answers.put("budget", "30_60k");
        answers.put("villes", List.of("Casablanca", "Rabat"));
        answers.put("metierVise", "developpeur");
        answers.put("apresDiplome", "emploi");
        answers.put("international", 3);
        answers.put("theoriePratique", 2);
        answers.put("importanceStages", 5);
        answers.put("alternance", "oui");
        return answers;
    }

    private static String corps(Map<String, Object> answers) throws JsonProcessingException {
        return OBJECT_MAPPER.writeValueAsString(Map.of("answers", answers));
    }

    private static Arguments cas(String libelle, Consumer<Map<String, Object>> mutation, String champ) {
        return Arguments.of(libelle, mutation, champ);
    }
}
