package com.saad.authservice.controller;

import com.saad.authservice.config.SecurityConfig;
import com.saad.authservice.dto.StatistiquesUtilisateursDto;
import com.saad.authservice.exception.AuthExceptionHandler;
import com.saad.authservice.service.StatistiquesService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StatistiquesController.class)
@Import({SecurityConfig.class, AuthExceptionHandler.class})
class StatistiquesControllerTest {

    private static final StatistiquesUtilisateursDto STATS = new StatistiquesUtilisateursDto(
            10, 8, 2, 7, 3, 2, 5);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StatistiquesService statistiquesService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void statistiques_sansJeton_renvoie401() throws Exception {
        mockMvc.perform(get("/auth/statistiques"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(statistiquesService);
    }

    @Test
    void statistiques_avecEtudiant_renvoie403() throws Exception {
        mockMvc.perform(get("/auth/statistiques").with(jwt()
                        .jwt(j -> j.subject("22222222-2222-2222-2222-222222222222"))
                        .authorities(new SimpleGrantedAuthority("ROLE_STUDENT"))))
                .andExpect(status().isForbidden());

        verifyNoInteractions(statistiquesService);
    }

    @Test
    void statistiques_avecAdmin_renvoieLesCompteurs() throws Exception {
        when(statistiquesService.statistiques()).thenReturn(STATS);

        mockMvc.perform(get("/auth/statistiques").with(jwt()
                        .jwt(j -> j.subject("11111111-1111-1111-1111-111111111111"))
                        .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalUtilisateurs").value(10))
                .andExpect(jsonPath("$.etudiants").value(8))
                .andExpect(jsonPath("$.admins").value(2))
                .andExpect(jsonPath("$.comptesActifs").value(7))
                .andExpect(jsonPath("$.comptesDesactives").value(3))
                .andExpect(jsonPath("$.nouveaux7Jours").value(2))
                .andExpect(jsonPath("$.nouveaux30Jours").value(5));
    }
}
