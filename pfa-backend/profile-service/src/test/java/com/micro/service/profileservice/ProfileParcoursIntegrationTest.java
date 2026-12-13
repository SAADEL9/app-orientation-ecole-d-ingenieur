package com.micro.service.profileservice;

import com.micro.service.profileservice.repository.StudentProfileRepository;
import com.micro.service.profileservice.support.AbstractPostgresTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Parcours de bout en bout du profil : lecture, enregistrement, validation
 * et isolation entre deux étudiants. Les données sont annulées à la fin.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ProfileParcoursIntegrationTest extends AbstractPostgresTest {

    private static final UUID ETUDIANT_A = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private static final UUID ETUDIANT_B = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentProfileRepository profilRepository;

    @Test
    void profilVidePuisEnregistrementPuisIsolationEntreEtudiants() throws Exception {
        mockMvc.perform(get("/profile").with(etudiant(ETUDIANT_A)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.complet").value(false));

        mockMvc.perform(put("/profile")
                        .with(etudiant(ETUDIANT_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "niveauEtudes": " Bac+2 ",
                                  "typeBacOuDiplome": "Bac sciences maths",
                                  "moyenne": 16.25,
                                  "ville": " Rabat "
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.complet").value(true))
                .andExpect(jsonPath("$.niveauEtudes").value("Bac+2"))
                .andExpect(jsonPath("$.moyenne").value(16.25))
                .andExpect(jsonPath("$.ville").value("Rabat"));

        mockMvc.perform(get("/profile").with(etudiant(ETUDIANT_A)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.complet").value(true))
                .andExpect(jsonPath("$.typeBacOuDiplome").value("Bac sciences maths"));

        mockMvc.perform(get("/profile").with(etudiant(ETUDIANT_B)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.complet").value(false))
                .andExpect(jsonPath("$.niveauEtudes").doesNotExist());

        assertThat(profilRepository.findById(ETUDIANT_A)).isPresent();
        assertThat(profilRepository.findById(ETUDIANT_B)).isEmpty();
    }

    @Test
    void moyenneHorsBornesEtChampsVidesSontRefuses() throws Exception {
        mockMvc.perform(put("/profile")
                        .with(etudiant(ETUDIANT_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"niveauEtudes":"Bac+2","typeBacOuDiplome":"Bac","moyenne":21,"ville":"Rabat"}
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/profile")
                        .with(etudiant(ETUDIANT_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"niveauEtudes":"Bac+2","typeBacOuDiplome":"Bac","moyenne":-0.5,"ville":"Rabat"}
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/profile")
                        .with(etudiant(ETUDIANT_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"niveauEtudes":"","typeBacOuDiplome":"Bac","moyenne":12,"ville":""}
                                """))
                .andExpect(status().isBadRequest());

        assertThat(profilRepository.findById(ETUDIANT_A)).isEmpty();
    }

    @Test
    void seulsLesEtudiantsAuthentifiesAccedentAuProfil() throws Exception {
        mockMvc.perform(get("/profile"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/profile").with(jwt()
                        .jwt(jeton -> jeton.subject(ETUDIANT_A.toString()))
                        .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void leProfilEstMisAJourSansCreerDeDoublon() throws Exception {
        mockMvc.perform(put("/profile")
                        .with(etudiant(ETUDIANT_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"niveauEtudes":"Bac","typeBacOuDiplome":"Bac SVT","moyenne":12,"ville":"Fès"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(put("/profile")
                        .with(etudiant(ETUDIANT_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"niveauEtudes":"Bac+1","typeBacOuDiplome":"Licence","moyenne":14.75,"ville":"Casablanca"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.niveauEtudes").value("Bac+1"))
                .andExpect(jsonPath("$.ville").value("Casablanca"));

        assertThat(profilRepository.findById(ETUDIANT_A))
                .get()
                .extracting(profil -> profil.getMoyenne())
                .satisfies(moyenne -> assertThat((BigDecimal) moyenne).isEqualByComparingTo("14.75"));
        assertThat(profilRepository.count()).isEqualTo(1);
    }

    private RequestPostProcessor etudiant(UUID utilisateurId) {
        return jwt().jwt(jeton -> jeton.subject(utilisateurId.toString()))
                .authorities(new SimpleGrantedAuthority("ROLE_STUDENT"));
    }
}
