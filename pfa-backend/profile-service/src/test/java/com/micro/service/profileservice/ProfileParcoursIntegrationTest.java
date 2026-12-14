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
                                  "ville": " Rabat ",
                                  "anneeBac": 2024,
                                  "mentionBac": " Très bien ",
                                  "moyenneBac": 16.50,
                                  "moyenneExamenRegional": 15.75,
                                  "moyenneExamenNational": 17.25
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.complet").value(true))
                .andExpect(jsonPath("$.niveauEtudes").value("Bac"))
                .andExpect(jsonPath("$.ville").value("Rabat"))
                .andExpect(jsonPath("$.anneeBac").value(2024))
                .andExpect(jsonPath("$.mentionBac").value("Très bien"))
                .andExpect(jsonPath("$.moyenneBac").value(16.50))
                .andExpect(jsonPath("$.moyenneExamenRegional").value(15.75))
                .andExpect(jsonPath("$.moyenneExamenNational").value(17.25));

        mockMvc.perform(get("/profile").with(etudiant(ETUDIANT_A)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.complet").value(true))
                .andExpect(jsonPath("$.typeBacOuDiplome").value("Bac sciences maths"))
                .andExpect(jsonPath("$.moyenneBac").value(16.50));

        mockMvc.perform(get("/profile").with(etudiant(ETUDIANT_B)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.complet").value(false))
                .andExpect(jsonPath("$.niveauEtudes").value("Bac"));

        assertThat(profilRepository.findById(ETUDIANT_A)).isPresent();
        assertThat(profilRepository.findById(ETUDIANT_B)).isEmpty();
    }

    @Test
    void champsVidesSontRefuses() throws Exception {
        mockMvc.perform(put("/profile")
                        .with(etudiant(ETUDIANT_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"niveauEtudes":"","typeBacOuDiplome":"Bac","ville":""}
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
                                {"niveauEtudes":"Bac","typeBacOuDiplome":"Bac SVT","ville":"Fès"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(put("/profile")
                        .with(etudiant(ETUDIANT_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"niveauEtudes":"Bac+1","typeBacOuDiplome":"Licence","ville":"Casablanca"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.niveauEtudes").value("Bac"))
                .andExpect(jsonPath("$.ville").value("Casablanca"));

        assertThat(profilRepository.findById(ETUDIANT_A)).isPresent();
        assertThat(profilRepository.count()).isEqualTo(1);
    }

    private RequestPostProcessor etudiant(UUID utilisateurId) {
        return jwt().jwt(jeton -> jeton.subject(utilisateurId.toString()))
                .authorities(new SimpleGrantedAuthority("ROLE_STUDENT"));
    }
}
