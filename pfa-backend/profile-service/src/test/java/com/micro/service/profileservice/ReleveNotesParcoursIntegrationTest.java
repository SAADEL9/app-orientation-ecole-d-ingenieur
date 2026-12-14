package com.micro.service.profileservice;

import com.micro.service.profileservice.repository.ReleveNotesRepository;
import com.micro.service.profileservice.repository.StudentProfileRepository;
import com.micro.service.profileservice.catalogue.CatalogueBacService;
import com.micro.service.profileservice.catalogue.NiveauBac;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Parcours des relevés de notes : création, mise à jour, moyenne globale du
 * profil et isolation entre deux étudiants.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ReleveNotesParcoursIntegrationTest extends AbstractPostgresTest {

    private static final UUID ETUDIANT_A = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private static final UUID ETUDIANT_B = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ReleveNotesRepository releveRepository;

    @Autowired
    private StudentProfileRepository profilRepository;

    @Autowired
    private CatalogueBacService catalogueBacService;

    @Test
    void catalogueContientUniquementLesFilieresScientifiquesEtTechnologiquesDemandees() {
        assertThat(catalogueBacService.filieres(NiveauBac.PREMIERE_BAC))
                .extracting(filiere -> filiere.code())
                .containsExactly("1BAC-SM", "1BAC-SE", "1BAC-ST");
        assertThat(catalogueBacService.filieres(NiveauBac.DEUXIEME_BAC))
                .extracting(filiere -> filiere.code())
                .containsExactly("2BAC-SMA", "2BAC-SMB", "2BAC-PC", "2BAC-SVT",
                        "2BAC-AGRO", "2BAC-STE", "2BAC-STM");
        assertThat(catalogueBacService.filieres(null)).allSatisfy(filiere ->
                assertThat(filiere.matieres()).isNotEmpty());
    }

    @Test
    void relevésAlimententLaMoyenneDuProfilEtSeMettentAJour() throws Exception {
        mockMvc.perform(put("/profile")
                        .with(etudiant(ETUDIANT_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"niveauEtudes":"Bac+2","typeBacOuDiplome":"Bac sciences maths","ville":"Rabat"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.moyenne").doesNotExist());

        mockMvc.perform(put("/profile/releves")
                        .with(etudiant(ETUDIANT_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "anneeScolaire": "1ère année Bac",
                                  "notes": [
                                    { "matiere": "Maths", "note": 18.00, "coefficient": 2 },
                                    { "matiere": "Physique", "note": 14.00, "coefficient": 1 }
                                  ]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.moyenne").value(16.67));

        mockMvc.perform(put("/profile/releves")
                        .with(etudiant(ETUDIANT_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "anneeScolaire": "2ème année Bac",
                                  "notes": [
                                    { "matiere": "Maths", "note": 16.00, "coefficient": 2 },
                                    { "matiere": "Philo", "note": 12.00, "coefficient": 2 }
                                  ]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.moyenne").value(14.00));

        mockMvc.perform(get("/profile/releves").with(etudiant(ETUDIANT_A)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].anneeScolaire").value("1ère année Bac"))
                .andExpect(jsonPath("$[1].anneeScolaire").value("2ème année Bac"));

        mockMvc.perform(get("/profile").with(etudiant(ETUDIANT_A)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.moyenne").value(15.14));

        mockMvc.perform(put("/profile/releves")
                        .with(etudiant(ETUDIANT_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "anneeScolaire": "1ère année Bac",
                                  "notes": [
                                    { "matiere": "Maths", "note": 20.00, "coefficient": 1 }
                                  ]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.moyenne").value(20.00));

        mockMvc.perform(get("/profile").with(etudiant(ETUDIANT_A)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.moyenne").value(15.20));

        assertThat(releveRepository.findByUtilisateurIdOrderByAnneeScolaireAsc(ETUDIANT_A)).hasSize(2);
        assertThat(profilRepository.findById(ETUDIANT_A)).isPresent();
    }

    @Test
    void unEtudiantNeVoitNiNeSupprimeLesRelevesDUnAutre() throws Exception {
        mockMvc.perform(put("/profile/releves")
                        .with(etudiant(ETUDIANT_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "anneeScolaire": "1ère année Bac",
                                  "notes": [
                                    { "matiere": "Maths", "note": 15.00, "coefficient": 1 }
                                  ]
                                }
                                """))
                .andExpect(status().isOk());

        UUID releveId = releveRepository.findByUtilisateurIdOrderByAnneeScolaireAsc(ETUDIANT_A).getFirst().getId();

        mockMvc.perform(get("/profile/releves").with(etudiant(ETUDIANT_B)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(delete("/profile/releves/{id}", releveId).with(etudiant(ETUDIANT_B)))
                .andExpect(status().isNotFound());

        assertThat(releveRepository.findById(releveId)).isPresent();
    }

    @Test
    void notesHorsBornesEtCoefficientsInvalidesSontRefuses() throws Exception {
        mockMvc.perform(put("/profile/releves")
                        .with(etudiant(ETUDIANT_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "anneeScolaire": "1ère année Bac",
                                  "notes": [
                                    { "matiere": "Maths", "note": 20.01, "coefficient": 1 }
                                  ]
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/profile/releves")
                        .with(etudiant(ETUDIANT_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "anneeScolaire": "1ère année Bac",
                                  "notes": [
                                    { "matiere": "Maths", "note": 12.00, "coefficient": 0 }
                                  ]
                                }
                                """))
                .andExpect(status().isBadRequest());

        assertThat(releveRepository.findByUtilisateurIdOrderByAnneeScolaireAsc(ETUDIANT_A)).isEmpty();
    }

    private RequestPostProcessor etudiant(UUID utilisateurId) {
        return jwt().jwt(jeton -> jeton.subject(utilisateurId.toString()))
                .authorities(new SimpleGrantedAuthority("ROLE_STUDENT"));
    }
}
