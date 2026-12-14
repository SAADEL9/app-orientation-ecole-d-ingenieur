package com.micro.service.profileservice.controller;

import com.micro.service.profileservice.config.SecurityConfig;
import com.micro.service.profileservice.dto.NoteMatiereDto;
import com.micro.service.profileservice.dto.ReleveNotesDto;
import com.micro.service.profileservice.dto.ReleveNotesRequest;
import com.micro.service.profileservice.service.ReleveNotesService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReleveNotesController.class)
@Import(SecurityConfig.class)
class ReleveNotesControllerTest {

    private static final UUID ETUDIANT = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReleveNotesService releveService;

    @Test
    void lister_sansJeton_renvoie401() throws Exception {
        mockMvc.perform(get("/profile/releves"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(releveService);
    }

    @Test
    void lister_avecUnRoleAdmin_renvoie403() throws Exception {
        mockMvc.perform(get("/profile/releves").with(jeton("ROLE_ADMIN")))
                .andExpect(status().isForbidden());

        verifyNoInteractions(releveService);
    }

    @Test
    void lister_renvoieLesRelevesDeLUtilisateurDuJeton() throws Exception {
        when(releveService.lister(ETUDIANT)).thenReturn(List.of(
                new ReleveNotesDto(UUID.randomUUID(), "1ère année Bac", new BigDecimal("16.67"),
                        List.of(new NoteMatiereDto("Maths", new BigDecimal("18.00"), 2)))
        ));

        mockMvc.perform(get("/profile/releves").with(jetonEtudiant()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].anneeScolaire").value("1ère année Bac"))
                .andExpect(jsonPath("$[0].moyenne").value(16.67))
                .andExpect(jsonPath("$[0].notes[0].matiere").value("Maths"));

        verify(releveService).lister(ETUDIANT);
    }

    @Test
    void enregistrer_avecDesNotesValides_renvoieLeReleve() throws Exception {
        when(releveService.enregistrer(eq(ETUDIANT), any(ReleveNotesRequest.class))).thenReturn(
                new ReleveNotesDto(UUID.randomUUID(), "1ère année Bac", new BigDecimal("16.67"),
                        List.of(new NoteMatiereDto("Maths", new BigDecimal("18.00"), 2)))
        );

        mockMvc.perform(put("/profile/releves")
                        .with(jetonEtudiant())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "anneeScolaire": "1ère année Bac",
                                  "notes": [
                                    { "matiere": "Maths", "note": 18.00, "coefficient": 2 }
                                  ]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.moyenne").value(16.67));

        ArgumentCaptor<ReleveNotesRequest> captor = ArgumentCaptor.forClass(ReleveNotesRequest.class);
        verify(releveService).enregistrer(eq(ETUDIANT), captor.capture());
        assertThat(captor.getValue().notes().getFirst().note()).isEqualByComparingTo("18.00");
    }

    @Test
    void enregistrer_avecUneNoteSuperieureA20_renvoie400() throws Exception {
        mockMvc.perform(put("/profile/releves")
                        .with(jetonEtudiant())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "anneeScolaire": "1ère année Bac",
                                  "notes": [
                                    { "matiere": "Maths", "note": 20.01, "coefficient": 2 }
                                  ]
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(releveService);
    }

    @Test
    void enregistrer_avecUneMatiereVide_renvoie400() throws Exception {
        mockMvc.perform(put("/profile/releves")
                        .with(jetonEtudiant())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "anneeScolaire": "1ère année Bac",
                                  "notes": [
                                    { "matiere": "  ", "note": 12, "coefficient": 1 }
                                  ]
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(releveService);
    }

    @Test
    void enregistrer_sansNote_renvoie400() throws Exception {
        mockMvc.perform(put("/profile/releves")
                        .with(jetonEtudiant())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "anneeScolaire": "1ère année Bac", "notes": [] }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(releveService);
    }

    @Test
    void supprimer_renvoie204() throws Exception {
        UUID releveId = UUID.randomUUID();

        mockMvc.perform(delete("/profile/releves/{id}", releveId).with(jetonEtudiant()))
                .andExpect(status().isNoContent());

        verify(releveService).supprimer(ETUDIANT, releveId);
    }

    @Test
    void supprimer_unReleveInconnu_renvoie404() throws Exception {
        UUID releveId = UUID.randomUUID();
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Relevé de notes introuvable"))
                .when(releveService).supprimer(ETUDIANT, releveId);

        mockMvc.perform(delete("/profile/releves/{id}", releveId).with(jetonEtudiant()))
                .andExpect(status().isNotFound());
    }

    private org.springframework.test.web.servlet.request.RequestPostProcessor jetonEtudiant() {
        return jeton("ROLE_STUDENT");
    }

    private org.springframework.test.web.servlet.request.RequestPostProcessor jeton(String role) {
        return jwt().jwt(jeton -> jeton.subject(ETUDIANT.toString()))
                .authorities(new SimpleGrantedAuthority(role));
    }
}
