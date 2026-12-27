package com.micro.service.catalogservice.controller;

import com.micro.service.catalogservice.config.SecurityConfig;
import com.micro.service.catalogservice.dto.CritereAdmissionDto;
import com.micro.service.catalogservice.dto.CritereAdmissionRequest;
import com.micro.service.catalogservice.dto.FormationAdminRequest;
import com.micro.service.catalogservice.dto.FormationDto;
import com.micro.service.catalogservice.exception.RessourceIntrouvableException;
import com.micro.service.catalogservice.service.FormationAdminService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FormationAdminController.class)
@Import(SecurityConfig.class)
class FormationAdminControllerTest {

    private static final String CORPS_FORMATION = """
            {
              "nom": "Cycle ingénieur",
              "niveau": "Bac+2 à Bac+5",
              "duree": 3,
              "description": "Formation d'ingénieur",
              "alternance": false
            }
            """;

    private static final String CORPS_CRITERE = """
            {
              "moyenneMin": 13.0,
              "matieresCle": ["Mathématiques", "Physique", "Informatique"]
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FormationAdminService formationAdminService;

    @Test
    void creer_sansJeton_renvoie401() throws Exception {
        mockMvc.perform(post("/catalog/admin/filieres/3/formations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPS_FORMATION))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(formationAdminService);
    }

    @Test
    void creer_avecRoleEtudiant_renvoie403() throws Exception {
        mockMvc.perform(post("/catalog/admin/filieres/3/formations")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_STUDENT")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPS_FORMATION))
                .andExpect(status().isForbidden());

        verifyNoInteractions(formationAdminService);
    }

    @Test
    void creer_avecAdmin_renvoie201() throws Exception {
        FormationDto dto = new FormationDto(
                11L, "Cycle ingénieur", "Bac+2 à Bac+5", 3, "Formation d'ingénieur", null, false);
        when(formationAdminService.creer(eq(3L), any(FormationAdminRequest.class), eq("admin-1")))
                .thenReturn(dto);

        mockMvc.perform(post("/catalog/admin/filieres/3/formations")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPS_FORMATION))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(11))
                .andExpect(jsonPath("$.nom").value("Cycle ingénieur"))
                .andExpect(jsonPath("$.duree").value(3))
                .andExpect(jsonPath("$.alternance").value(false))
                .andExpect(jsonPath("$.critere").doesNotExist());

        verify(formationAdminService).creer(eq(3L), any(FormationAdminRequest.class), eq("admin-1"));
    }

    @Test
    void creer_dureeNulle_renvoie400() throws Exception {
        String corps = """
                {"nom": "Cycle ingénieur", "duree": 0}
                """;

        mockMvc.perform(post("/catalog/admin/filieres/3/formations")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(formationAdminService);
    }

    @Test
    void creer_filiereInconnue_renvoie404AvecCode() throws Exception {
        when(formationAdminService.creer(eq(99L), any(FormationAdminRequest.class), eq("admin-1")))
                .thenThrow(new RessourceIntrouvableException("Filière 99 introuvable"));

        mockMvc.perform(post("/catalog/admin/filieres/99/formations")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPS_FORMATION))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESSOURCE_INTROUVABLE"));
    }

    @Test
    void modifier_formationExistante_renvoie200() throws Exception {
        FormationDto dto = new FormationDto(
                11L, "Cycle préparatoire", "Bac+2", 2, "Tronc commun", null, true);
        when(formationAdminService.modifier(eq(11L), any(FormationAdminRequest.class), eq("admin-1")))
                .thenReturn(dto);

        mockMvc.perform(put("/catalog/admin/formations/11")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPS_FORMATION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(11))
                .andExpect(jsonPath("$.nom").value("Cycle préparatoire"))
                .andExpect(jsonPath("$.alternance").value(true));
    }

    @Test
    void supprimer_formationExistante_renvoie204() throws Exception {
        mockMvc.perform(delete("/catalog/admin/formations/11").with(admin()))
                .andExpect(status().isNoContent());

        verify(formationAdminService).supprimer(11L, "admin-1");
    }

    @Test
    void supprimer_formationInconnue_renvoie404() throws Exception {
        org.mockito.Mockito.doThrow(new RessourceIntrouvableException("Formation 404 introuvable"))
                .when(formationAdminService).supprimer(404L, "admin-1");

        mockMvc.perform(delete("/catalog/admin/formations/404").with(admin()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESSOURCE_INTROUVABLE"));
    }

    @Test
    void enregistrerCritere_renvoie200AvecLeCritere() throws Exception {
        CritereAdmissionDto dto = new CritereAdmissionDto(
                13.0, List.of("Mathématiques", "Physique", "Informatique"));
        when(formationAdminService.enregistrerCritere(
                eq(11L), any(CritereAdmissionRequest.class), eq("admin-1")))
                .thenReturn(dto);

        mockMvc.perform(put("/catalog/admin/formations/11/critere-admission")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPS_CRITERE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.moyenneMin").value(13.0))
                .andExpect(jsonPath("$.matieresCle[0]").value("Mathématiques"))
                .andExpect(jsonPath("$.matieresCle", org.hamcrest.Matchers.hasSize(3)));
    }

    @Test
    void enregistrerCritere_moyenneHorsBornes_renvoie400() throws Exception {
        String corps = """
                {"moyenneMin": 21.0, "matieresCle": ["Physique"]}
                """;

        mockMvc.perform(put("/catalog/admin/formations/11/critere-admission")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(formationAdminService);
    }

    @Test
    void enregistrerCritere_formationInconnue_renvoie404() throws Exception {
        when(formationAdminService.enregistrerCritere(
                eq(99L), any(CritereAdmissionRequest.class), eq("admin-1")))
                .thenThrow(new RessourceIntrouvableException("Formation 99 introuvable"));

        mockMvc.perform(put("/catalog/admin/formations/99/critere-admission")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPS_CRITERE))
                .andExpect(status().isNotFound());
    }

    @Test
    void supprimerCritere_critereAbsent_renvoie404AvecCode() throws Exception {
        org.mockito.Mockito.doThrow(new RessourceIntrouvableException(
                        "CRITERE_INTROUVABLE", "Aucun critère d'admission pour la formation 11"))
                .when(formationAdminService).supprimerCritere(11L, "admin-1");

        mockMvc.perform(delete("/catalog/admin/formations/11/critere-admission").with(admin()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CRITERE_INTROUVABLE"));
    }

    @Test
    void supprimerCritere_critereExistant_renvoie204() throws Exception {
        mockMvc.perform(delete("/catalog/admin/formations/11/critere-admission").with(admin()))
                .andExpect(status().isNoContent());

        verify(formationAdminService).supprimerCritere(11L, "admin-1");
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor admin() {
        return jwt()
                .jwt(jeton -> jeton.subject("admin-1"))
                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }
}
