package com.micro.service.recommendationservice.controller;

import com.micro.service.recommendationservice.config.SecurityConfig;
import com.micro.service.recommendationservice.dto.StatistiquesRecommandationDto;
import com.micro.service.recommendationservice.service.StatistiquesService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StatistiquesController.class)
@Import(SecurityConfig.class)
class StatistiquesControllerTest {

    private static final Instant DERNIERE = Instant.parse("2026-03-14T09:30:00Z");
    private static final StatistiquesRecommandationDto STATS = new StatistiquesRecommandationDto(
            20, 12, 3, 9, 4, DERNIERE);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StatistiquesService statistiquesService;

    @Test
    void statistiques_sansJeton_renvoie401() throws Exception {
        mockMvc.perform(get("/recommendation/admin/statistiques"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(statistiquesService);
    }

    @Test
    void statistiques_avecEtudiant_renvoie403() throws Exception {
        mockMvc.perform(get("/recommendation/admin/statistiques").with(jwt()
                        .jwt(jeton -> jeton.subject("22222222-2222-2222-2222-222222222222")
                                .claim("roles", java.util.List.of("STUDENT")))
                        .authorities(new SimpleGrantedAuthority("ROLE_STUDENT"))))
                .andExpect(status().isForbidden());

        verifyNoInteractions(statistiquesService);
    }

    @Test
    void statistiques_avecAdmin_renvoieLesCompteurs() throws Exception {
        when(statistiquesService.statistiques()).thenReturn(STATS);

        mockMvc.perform(get("/recommendation/admin/statistiques").with(jwt()
                        .jwt(jeton -> jeton.subject("11111111-1111-1111-1111-111111111111")
                                .claim("roles", java.util.List.of("ADMIN")))
                        .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSoumissions").value(20))
                .andExpect(jsonPath("$.utilisateursAyantSoumis").value(12))
                .andExpect(jsonPath("$.soumissions7Jours").value(3))
                .andExpect(jsonPath("$.soumissions30Jours").value(9))
                .andExpect(jsonPath("$.ponderationsPersonnalisees").value(4))
                .andExpect(jsonPath("$.derniereSoumission").value("2026-03-14T09:30:00Z"));
    }

    @Test
    void statistiques_sansSoumission_renvoieDerniereSoumissionNulle() throws Exception {
        when(statistiquesService.statistiques())
                .thenReturn(new StatistiquesRecommandationDto(0, 0, 0, 0, 0, null));

        mockMvc.perform(get("/recommendation/admin/statistiques").with(jwt()
                        .jwt(jeton -> jeton.subject("11111111-1111-1111-1111-111111111111"))
                        .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSoumissions").value(0))
                .andExpect(jsonPath("$.derniereSoumission").isEmpty());
    }
}
