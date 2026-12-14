package com.micro.service.profileservice.controller;

import com.micro.service.profileservice.config.SecurityConfig;
import com.micro.service.profileservice.dto.StudentProfileDto;
import com.micro.service.profileservice.dto.StudentProfileRequest;
import com.micro.service.profileservice.service.StudentProfileService;
import org.junit.jupiter.api.Test;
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
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProfileController.class)
@Import(SecurityConfig.class)
class ProfileControllerTest {

    private static final UUID ETUDIANT = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentProfileService profilService;

    @Test
    void consulter_sansJeton_renvoie401() throws Exception {
        mockMvc.perform(get("/profile"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(profilService);
    }

    @Test
    void consulter_avecUnRoleAdmin_renvoie403() throws Exception {
        mockMvc.perform(get("/profile").with(jeton("ROLE_ADMIN")))
                .andExpect(status().isForbidden());

        verifyNoInteractions(profilService);
    }

    @Test
    void consulter_avecUnSujetInvalide_renvoie401() throws Exception {
        mockMvc.perform(get("/profile").with(jwt().jwt(jeton -> jeton.subject("pas-un-uuid"))
                        .authorities(new SimpleGrantedAuthority("ROLE_STUDENT"))))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(profilService);
    }

    @Test
    void consulter_renvoieLeProfilDeLUtilisateurDuJeton() throws Exception {
        when(profilService.obtenir(ETUDIANT)).thenReturn(StudentProfileDto.vide());

        mockMvc.perform(get("/profile").with(jetonEtudiant()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.complet").value(false))
                .andExpect(jsonPath("$.niveauEtudes").value("Bac"));

        verify(profilService).obtenir(ETUDIANT);
    }

    @Test
    void enregistrer_avecDesValeursValides_renvoieLeProfilEnregistre() throws Exception {
        StudentProfileDto enregistre = new StudentProfileDto(
                "Bac", "Bac sciences maths", 2024, "Très bien",
                new BigDecimal("16.50"), new BigDecimal("15.75"), new BigDecimal("17.25"),
                new BigDecimal("15.50"), "Rabat", true,
                Instant.parse("2026-12-13T10:00:00Z")
        );
        when(profilService.enregistrer(eq(ETUDIANT), any(StudentProfileRequest.class))).thenReturn(enregistre);

        mockMvc.perform(put("/profile")
                        .with(jetonEtudiant())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "niveauEtudes": "Bac+2",
                                  "typeBacOuDiplome": "Bac sciences maths",
                                  "ville": "Rabat",
                                  "anneeBac": 2024,
                                  "mentionBac": "Très bien",
                                  "moyenneBac": 16.50,
                                  "moyenneExamenRegional": 15.75,
                                  "moyenneExamenNational": 17.25
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.complet").value(true))
                .andExpect(jsonPath("$.niveauEtudes").value("Bac"))
                .andExpect(jsonPath("$.moyenne").value(15.50))
                .andExpect(jsonPath("$.anneeBac").value(2024))
                .andExpect(jsonPath("$.mentionBac").value("Très bien"))
                .andExpect(jsonPath("$.moyenneBac").value(16.50))
                .andExpect(jsonPath("$.moyenneExamenRegional").value(15.75))
                .andExpect(jsonPath("$.moyenneExamenNational").value(17.25))
                .andExpect(jsonPath("$.ville").value("Rabat"));

        ArgumentCaptor<StudentProfileRequest> captor = ArgumentCaptor.forClass(StudentProfileRequest.class);
        verify(profilService).enregistrer(eq(ETUDIANT), captor.capture());
        assertThat(captor.getValue().niveauEtudes()).isEqualTo("Bac+2");
        assertThat(captor.getValue().anneeBac()).isEqualTo(2024);
        assertThat(captor.getValue().moyenneBac()).isEqualByComparingTo("16.50");
    }

    @Test
    void enregistrer_avecUneMoyenneHorsBornes_renvoie400() throws Exception {
        mockMvc.perform(put("/profile")
                        .with(jetonEtudiant())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "niveauEtudes": "Bac",
                                  "typeBacOuDiplome": "SVT",
                                  "ville": "Rabat",
                                  "moyenneBac": 25
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(profilService);
    }

    @Test
    void enregistrer_avecUnChampObligatoireVide_renvoie400() throws Exception {
        mockMvc.perform(put("/profile")
                        .with(jetonEtudiant())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "typeBacOuDiplome": "   ",
                                  "ville": "Rabat"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(profilService);
    }

    private org.springframework.test.web.servlet.request.RequestPostProcessor jetonEtudiant() {
        return jeton("ROLE_STUDENT");
    }

    private org.springframework.test.web.servlet.request.RequestPostProcessor jeton(String role) {
        return jwt().jwt(jeton -> jeton.subject(ETUDIANT.toString()))
                .authorities(new SimpleGrantedAuthority(role));
    }
}
