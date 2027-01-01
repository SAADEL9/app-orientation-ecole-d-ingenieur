package com.micro.service.catalogservice.config;

import com.micro.testsupport.SecurityTestAdminController;
import com.micro.testsupport.SecurityTestPublicController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({SecurityTestPublicController.class, SecurityTestAdminController.class})
@Import({SecurityConfig.class, SecurityTestPublicController.class, SecurityTestAdminController.class})
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void lecturePublique_sansJeton_resteAutorisee() throws Exception {
        mockMvc.perform(get("/catalog/ecoles"))
                .andExpect(status().isOk());
    }

    @Test
    void ecritureAdmin_sansJeton_renvoie401() throws Exception {
        mockMvc.perform(post("/catalog/admin/ecoles"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void ecritureAdmin_avecRoleEtudiant_renvoie403() throws Exception {
        mockMvc.perform(post("/catalog/admin/ecoles").with(jeton("ROLE_STUDENT")))
                .andExpect(status().isForbidden());
    }

    @Test
    void ecritureAdmin_avecRoleAdmin_estAutorisee() throws Exception {
        mockMvc.perform(post("/catalog/admin/ecoles").with(jeton("ROLE_ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void convertisseur_mappeLeClaimRolesVersLesAutoritesRole() {
        Jwt jwt = Jwt.withTokenValue("jeton")
                .header("alg", "none")
                .claim("roles", List.of("ADMIN", "STUDENT"))
                .build();

        Authentication authentification = SecurityConfig.jwtAuthenticationConverter().convert(jwt);

        assertThat(authentification).isNotNull();
        assertThat(authentification.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .filteredOn(autorite -> autorite.startsWith("ROLE_"))
                .containsExactlyInAnyOrder("ROLE_ADMIN", "ROLE_STUDENT");
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor jeton(String autorite) {
        return jwt().authorities(new SimpleGrantedAuthority(autorite));
    }
}
