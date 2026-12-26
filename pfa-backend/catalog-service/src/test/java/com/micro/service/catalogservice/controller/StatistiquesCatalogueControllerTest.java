package com.micro.service.catalogservice.controller;

import com.micro.service.catalogservice.config.SecurityConfig;
import com.micro.service.catalogservice.dto.StatistiquesCatalogueDto;
import com.micro.service.catalogservice.service.StatistiquesCatalogueService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StatistiquesCatalogueController.class)
@Import(SecurityConfig.class)
class StatistiquesCatalogueControllerTest {

    private static final StatistiquesCatalogueDto STATS = new StatistiquesCatalogueDto(
            5, 3, 2, 9, 14, 6,
            List.of(
                    new StatistiquesCatalogueDto.RepartitionVille("Casablanca", 2),
                    new StatistiquesCatalogueDto.RepartitionVille("Rabat", 2),
                    new StatistiquesCatalogueDto.RepartitionVille("Fès", 1)),
            List.of(
                    new StatistiquesCatalogueDto.RepartitionDomaine("cyber", 2),
                    new StatistiquesCatalogueDto.RepartitionDomaine("ia", 2),
                    new StatistiquesCatalogueDto.RepartitionDomaine("dev", 1))
    );

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StatistiquesCatalogueService statistiquesCatalogueService;

    @Test
    void statistiques_sansJeton_renvoie401() throws Exception {
        mockMvc.perform(get("/catalog/admin/statistiques"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(statistiquesCatalogueService);
    }

    @Test
    void statistiques_avecRoleEtudiant_renvoie403() throws Exception {
        mockMvc.perform(get("/catalog/admin/statistiques")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_STUDENT"))))
                .andExpect(status().isForbidden());

        verifyNoInteractions(statistiquesCatalogueService);
    }

    @Test
    void statistiques_avecAdmin_renvoieLesCompteursEtRepartitions() throws Exception {
        when(statistiquesCatalogueService.statistiques()).thenReturn(STATS);

        mockMvc.perform(get("/catalog/admin/statistiques").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEcoles").value(5))
                .andExpect(jsonPath("$.ecolesPubliques").value(3))
                .andExpect(jsonPath("$.ecolesPrivees").value(2))
                .andExpect(jsonPath("$.totalFilieres").value(9))
                .andExpect(jsonPath("$.totalFormations").value(14))
                .andExpect(jsonPath("$.formationsAvecCritere").value(6))
                .andExpect(jsonPath("$.repartitionVilles[0].ville").value("Casablanca"))
                .andExpect(jsonPath("$.repartitionVilles[0].ecoles").value(2))
                .andExpect(jsonPath("$.repartitionVilles[2].ville").value("Fès"))
                .andExpect(jsonPath("$.repartitionDomaines[0].domaine").value("cyber"))
                .andExpect(jsonPath("$.repartitionDomaines[0].filieres").value(2))
                .andExpect(jsonPath("$.repartitionDomaines[2].domaine").value("dev"));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor admin() {
        return jwt()
                .jwt(jeton -> jeton.subject("admin-1"))
                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }
}
