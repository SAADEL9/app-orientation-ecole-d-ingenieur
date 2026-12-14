package com.micro.service.recommendationservice.controller;

import com.micro.service.recommendationservice.config.SecurityConfig;
import com.micro.service.recommendationservice.dto.QuestionnaireSubmissionResponse;
import com.micro.service.recommendationservice.service.QuestionnaireService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(QuestionnaireController.class)
@Import(SecurityConfig.class)
class QuestionnaireControllerTest {

    private static final UUID ETUDIANT = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID SOUMISSION = UUID.fromString("22222222-2222-2222-2222-222222222222");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private QuestionnaireService questionnaireService;

    @Test
    void soumettre_sansJeton_renvoie401() throws Exception {
        mockMvc.perform(post("/recommendation/questionnaire")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"answers":{"profil":{"niveau":"Bachelier"}}}
                                """))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(questionnaireService);
    }

    @Test
    void soumettre_avecJeton_relieLaSoumissionAlUtilisateur() throws Exception {
        when(questionnaireService.enregistrer(eq(ETUDIANT), anyMap()))
                .thenReturn(new QuestionnaireSubmissionResponse(SOUMISSION, ETUDIANT, Instant.parse("2026-12-14T10:00:00Z")));

        mockMvc.perform(post("/recommendation/questionnaire")
                        .with(jwt().jwt(jeton -> jeton.subject(ETUDIANT.toString())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"answers":{"profil":{"niveau":"Bachelier"}}}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(ETUDIANT.toString()));

        verify(questionnaireService).enregistrer(eq(ETUDIANT), anyMap());
    }

    @Test
    void soumettre_sansReponses_renvoie400() throws Exception {
        mockMvc.perform(post("/recommendation/questionnaire")
                        .with(jwt().jwt(jeton -> jeton.subject(ETUDIANT.toString())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"answers":{}}
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(questionnaireService);
    }
}
