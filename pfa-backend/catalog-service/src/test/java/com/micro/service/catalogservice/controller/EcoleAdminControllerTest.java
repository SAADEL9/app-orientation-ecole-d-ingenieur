package com.micro.service.catalogservice.controller;

import com.micro.service.catalogservice.config.SecurityConfig;
import com.micro.service.catalogservice.dto.EcoleAdminRequest;
import com.micro.service.catalogservice.dto.EcoleDetail;
import com.micro.service.catalogservice.entity.StatutEcole;
import com.micro.service.catalogservice.exception.ConflitCatalogueException;
import com.micro.service.catalogservice.exception.RessourceIntrouvableException;
import com.micro.service.catalogservice.service.EcoleAdminService;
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

@WebMvcTest(EcoleAdminController.class)
@Import(SecurityConfig.class)
class EcoleAdminControllerTest {

    private static final String CORPS_VALIDE = """
            {
              "nom": "ENSIAS",
              "statut": "PUBLIC",
              "ville": "Rabat",
              "typeConcours": "Concours",
              "fraisScolaire": 12000
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EcoleAdminService ecoleAdminService;

    @Test
    void creer_sansJeton_renvoie401() throws Exception {
        mockMvc.perform(post("/catalog/admin/ecoles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPS_VALIDE))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(ecoleAdminService);
    }

    @Test
    void creer_avecRoleEtudiant_renvoie403() throws Exception {
        mockMvc.perform(post("/catalog/admin/ecoles")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_STUDENT")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPS_VALIDE))
                .andExpect(status().isForbidden());

        verifyNoInteractions(ecoleAdminService);
    }

    @Test
    void creer_avecAdmin_renvoie201EtLeDetail() throws Exception {
        EcoleDetail detail = new EcoleDetail(10L, "ENSIAS", StatutEcole.PUBLIC, "Rabat",
                "Concours", 12000, List.of());
        when(ecoleAdminService.creer(any(EcoleAdminRequest.class), eq("admin-1"))).thenReturn(detail);

        mockMvc.perform(post("/catalog/admin/ecoles")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPS_VALIDE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.nom").value("ENSIAS"))
                .andExpect(jsonPath("$.statut").value("PUBLIC"));

        verify(ecoleAdminService).creer(any(EcoleAdminRequest.class), eq("admin-1"));
    }

    @Test
    void creer_nomVide_renvoie400() throws Exception {
        String corps = """
                {"nom": "   ", "statut": "PUBLIC", "ville": "Rabat"}
                """;

        mockMvc.perform(post("/catalog/admin/ecoles")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(ecoleAdminService);
    }

    @Test
    void creer_statutInconnu_renvoie400() throws Exception {
        String corps = """
                {"nom": "ENSIAS", "statut": "BIDON", "ville": "Rabat"}
                """;

        mockMvc.perform(post("/catalog/admin/ecoles")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(ecoleAdminService);
    }

    @Test
    void creer_fraisNegatifs_renvoie400() throws Exception {
        String corps = """
                {"nom": "ENSIAS", "statut": "PUBLIC", "ville": "Rabat", "fraisScolaire": -1}
                """;

        mockMvc.perform(post("/catalog/admin/ecoles")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(ecoleAdminService);
    }

    @Test
    void modifier_ecoleExistante_renvoie200() throws Exception {
        EcoleDetail detail = new EcoleDetail(4L, "ENSIAS", StatutEcole.PUBLIC, "Rabat",
                "Concours", 0, List.of());
        when(ecoleAdminService.modifier(eq(4L), any(EcoleAdminRequest.class), eq("admin-1"))).thenReturn(detail);

        mockMvc.perform(put("/catalog/admin/ecoles/4")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPS_VALIDE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.ville").value("Rabat"));
    }

    @Test
    void modifier_ecoleInconnue_renvoie404AvecCode() throws Exception {
        when(ecoleAdminService.modifier(eq(99L), any(EcoleAdminRequest.class), eq("admin-1")))
                .thenThrow(new RessourceIntrouvableException("École 99 introuvable"));

        mockMvc.perform(put("/catalog/admin/ecoles/99")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPS_VALIDE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESSOURCE_INTROUVABLE"));
    }

    @Test
    void supprimer_identifiantNonNumerique_renvoie400() throws Exception {
        mockMvc.perform(delete("/catalog/admin/ecoles/abc").with(admin()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PARAMETRE_INVALIDE"));

        verifyNoInteractions(ecoleAdminService);
    }

    @Test
    void supprimer_ecoleSansFiliere_renvoie204() throws Exception {
        mockMvc.perform(delete("/catalog/admin/ecoles/6").with(admin()))
                .andExpect(status().isNoContent());

        verify(ecoleAdminService).supprimer(6L, "admin-1");
    }

    @Test
    void supprimer_ecoleAvecFilieres_renvoie409AvecCode() throws Exception {
        org.mockito.Mockito.doThrow(new ConflitCatalogueException(
                        "ECOLE_NON_VIDE", "Impossible de supprimer l'école 5 : elle contient 2 filière(s)."))
                .when(ecoleAdminService).supprimer(5L, "admin-1");

        mockMvc.perform(delete("/catalog/admin/ecoles/5").with(admin()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ECOLE_NON_VIDE"));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor admin() {
        return jwt()
                .jwt(jeton -> jeton.subject("admin-1"))
                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }
}
