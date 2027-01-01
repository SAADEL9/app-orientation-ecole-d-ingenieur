package com.micro.service.catalogservice.controller;

import com.micro.service.catalogservice.config.SecurityConfig;
import com.micro.service.catalogservice.dto.EcoleResume;
import com.micro.service.catalogservice.dto.FiliereAdminRequest;
import com.micro.service.catalogservice.dto.FiliereDetail;
import com.micro.service.catalogservice.entity.DomaineFiliere;
import com.micro.service.catalogservice.entity.StatutEcole;
import com.micro.service.catalogservice.exception.ConflitCatalogueException;
import com.micro.service.catalogservice.exception.DemandeInvalideException;
import com.micro.service.catalogservice.exception.RessourceIntrouvableException;
import com.micro.service.catalogservice.service.FiliereAdminService;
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

@WebMvcTest(FiliereAdminController.class)
@Import(SecurityConfig.class)
class FiliereAdminControllerTest {

    private static final String CORPS_VALIDE = """
            {
              "nom": "Génie informatique",
              "ecoleId": 1,
              "domaines": ["ia", "data", "dev", "cyber"]
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FiliereAdminService filiereAdminService;

    @Test
    void creer_sansJeton_renvoie401() throws Exception {
        mockMvc.perform(post("/catalog/admin/filieres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPS_VALIDE))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(filiereAdminService);
    }

    @Test
    void creer_avecRoleEtudiant_renvoie403() throws Exception {
        mockMvc.perform(post("/catalog/admin/filieres")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_STUDENT")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPS_VALIDE))
                .andExpect(status().isForbidden());

        verifyNoInteractions(filiereAdminService);
    }

    @Test
    void creer_avecAdmin_renvoie201EtLeDetail() throws Exception {
        FiliereDetail detail = new FiliereDetail(
                20L,
                "Génie informatique",
                new EcoleResume(1L, "ENSIAS", StatutEcole.PUBLIC, "Rabat", "Concours", 12000),
                List.of(DomaineFiliere.IA, DomaineFiliere.DATA, DomaineFiliere.DEV, DomaineFiliere.CYBER),
                List.of()
        );
        when(filiereAdminService.creer(any(FiliereAdminRequest.class), eq("admin-1"))).thenReturn(detail);

        mockMvc.perform(post("/catalog/admin/filieres")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPS_VALIDE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(20))
                .andExpect(jsonPath("$.nom").value("Génie informatique"))
                .andExpect(jsonPath("$.ecole.id").value(1))
                .andExpect(jsonPath("$.domaines[0]").value("ia"))
                .andExpect(jsonPath("$.domaines[3]").value("cyber"));

        verify(filiereAdminService).creer(any(FiliereAdminRequest.class), eq("admin-1"));
    }

    @Test
    void creer_domainesVides_renvoie400() throws Exception {
        String corps = """
                {"nom": "Génie informatique", "ecoleId": 1, "domaines": []}
                """;

        mockMvc.perform(post("/catalog/admin/filieres")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("CORPS_INVALIDE"))
                .andExpect(jsonPath("$.champs.domaines").exists());

        verifyNoInteractions(filiereAdminService);
    }

    @Test
    void creer_ecoleIdAbsent_renvoie400() throws Exception {
        String corps = """
                {"nom": "Génie informatique", "domaines": ["ia"]}
                """;

        mockMvc.perform(post("/catalog/admin/filieres")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("CORPS_INVALIDE"))
                .andExpect(jsonPath("$.champs.ecoleId").exists());

        verifyNoInteractions(filiereAdminService);
    }

    @Test
    void creer_domaineInconnu_renvoie400AvecCode() throws Exception {
        when(filiereAdminService.creer(any(FiliereAdminRequest.class), eq("admin-1")))
                .thenThrow(new DemandeInvalideException("DOMAINE_INVALIDE", "Domaine inconnu : quantique"));

        mockMvc.perform(post("/catalog/admin/filieres")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPS_VALIDE))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("DOMAINE_INVALIDE"));
    }

    @Test
    void creer_ecoleInconnue_renvoie404AvecCode() throws Exception {
        when(filiereAdminService.creer(any(FiliereAdminRequest.class), eq("admin-1")))
                .thenThrow(new RessourceIntrouvableException("École 1 introuvable"));

        mockMvc.perform(post("/catalog/admin/filieres")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPS_VALIDE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESSOURCE_INTROUVABLE"));
    }

    @Test
    void modifier_filiereExistante_renvoie200() throws Exception {
        FiliereDetail detail = new FiliereDetail(
                2L,
                "Génie civil",
                new EcoleResume(1L, "EHTP", StatutEcole.PUBLIC, "Casablanca", "Concours", 0),
                List.of(DomaineFiliere.GENIE_CIVIL),
                List.of()
        );
        when(filiereAdminService.modifier(eq(2L), any(FiliereAdminRequest.class), eq("admin-1")))
                .thenReturn(detail);

        mockMvc.perform(put("/catalog/admin/filieres/2")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPS_VALIDE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.nom").value("Génie civil"))
                .andExpect(jsonPath("$.domaines[0]").value("genie_civil"));
    }

    @Test
    void modifier_filiereInconnue_renvoie404AvecCode() throws Exception {
        when(filiereAdminService.modifier(eq(99L), any(FiliereAdminRequest.class), eq("admin-1")))
                .thenThrow(new RessourceIntrouvableException("Filière 99 introuvable"));

        mockMvc.perform(put("/catalog/admin/filieres/99")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPS_VALIDE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESSOURCE_INTROUVABLE"));
    }

    @Test
    void modifier_identifiantNonNumerique_renvoie400AvecCode() throws Exception {
        mockMvc.perform(put("/catalog/admin/filieres/abc")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPS_VALIDE))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PARAMETRE_INVALIDE"));

        verifyNoInteractions(filiereAdminService);
    }

    @Test
    void supprimer_filiereSansFormation_renvoie204() throws Exception {
        mockMvc.perform(delete("/catalog/admin/filieres/6").with(admin()))
                .andExpect(status().isNoContent());

        verify(filiereAdminService).supprimer(6L, "admin-1");
    }

    @Test
    void supprimer_filiereAvecFormations_renvoie409AvecCode() throws Exception {
        org.mockito.Mockito.doThrow(new ConflitCatalogueException(
                        "FILIERE_NON_VIDE", "Impossible de supprimer la filière 5 : elle contient 2 formation(s)."))
                .when(filiereAdminService).supprimer(5L, "admin-1");

        mockMvc.perform(delete("/catalog/admin/filieres/5").with(admin()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("FILIERE_NON_VIDE"));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor admin() {
        return jwt()
                .jwt(jeton -> jeton.subject("admin-1"))
                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }
}
