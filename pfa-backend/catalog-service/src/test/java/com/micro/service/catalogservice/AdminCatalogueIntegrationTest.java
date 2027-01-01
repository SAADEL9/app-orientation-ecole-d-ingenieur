package com.micro.service.catalogservice;

import com.jayway.jsonpath.JsonPath;
import com.micro.service.catalogservice.repository.EcoleRepository;
import com.micro.service.catalogservice.support.AbstractPostgresTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Parcours admin complet du catalogue : école, filière, formation et critère
 * créés via les endpoints d'administration, puis exposés inchangés par le
 * référentiel public utilisé par le moteur de recommandation.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminCatalogueIntegrationTest extends AbstractPostgresTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EcoleRepository ecoleRepository;

    @AfterEach
    void nettoyerLesDonneesCreees() {
        ecoleRepository.deleteAll();
    }

    @Test
    void parcoursAdmin_ecoleFiliereFormationCritere_estExposeParLeReferentielPublic() throws Exception {
        long ecoleId = idDe(mockMvc.perform(post("/catalog/admin/ecoles")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nom": "ENSIAS",
                                  "statut": "PUBLIC",
                                  "ville": "Rabat",
                                  "typeConcours": "Concours",
                                  "fraisScolaire": 0
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn());

        long filiereId = idDe(mockMvc.perform(post("/catalog/admin/filieres")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nom": "Génie informatique",
                                  "ecoleId": %d,
                                  "domaines": ["ia", "data", "dev", "cyber"]
                                }
                                """.formatted(ecoleId)))
                .andExpect(status().isCreated())
                .andReturn());

        long formationId = idDe(mockMvc.perform(post("/catalog/admin/filieres/" + filiereId + "/formations")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nom": "Cycle ingénieur",
                                  "niveau": "Bac+2 à Bac+5",
                                  "duree": 3,
                                  "description": "Formation d'ingénieur",
                                  "alternance": true
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nom").value("Cycle ingénieur"))
                .andExpect(jsonPath("$.critere").doesNotExist())
                .andReturn());

        mockMvc.perform(put("/catalog/admin/formations/" + formationId + "/critere-admission")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "moyenneMin": 13.0,
                                  "matieresCle": ["Mathématiques", "Physique", "Informatique"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.moyenneMin").value(13.0))
                .andExpect(jsonPath("$.matieresCle", hasSize(3)));

        mockMvc.perform(get("/catalog/filieres/reference"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(filiereId))
                .andExpect(jsonPath("$[0].nom").value("Génie informatique"))
                .andExpect(jsonPath("$[0].ecole.nom").value("ENSIAS"))
                .andExpect(jsonPath("$[0].domaines", contains("ia", "data", "dev", "cyber")))
                .andExpect(jsonPath("$[0].formations", hasSize(1)))
                .andExpect(jsonPath("$[0].formations[0].id").value(formationId))
                .andExpect(jsonPath("$[0].formations[0].alternance").value(true))
                .andExpect(jsonPath("$[0].formations[0].critere.moyenneMin").value(13.0))
                .andExpect(jsonPath("$[0].formations[0].critere.matieresCle",
                        contains("Mathématiques", "Physique", "Informatique")));
    }

    @Test
    void parcoursAdmin_suppressionRespecteLesGardeFousEtCascadeLeCritere() throws Exception {
        long ecoleId = idDe(mockMvc.perform(post("/catalog/admin/ecoles")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom": "EHTP", "statut": "PUBLIC", "ville": "Casablanca"}
                                """))
                .andExpect(status().isCreated())
                .andReturn());

        long filiereId = idDe(mockMvc.perform(post("/catalog/admin/filieres")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom": "Génie civil", "ecoleId": %d, "domaines": ["genie_civil"]}
                                """.formatted(ecoleId)))
                .andExpect(status().isCreated())
                .andReturn());

        long formationId = idDe(mockMvc.perform(post("/catalog/admin/filieres/" + filiereId + "/formations")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom": "Cycle ingénieur", "duree": 3}
                                """))
                .andExpect(status().isCreated())
                .andReturn());

        mockMvc.perform(put("/catalog/admin/formations/" + formationId + "/critere-admission")
                        .with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"moyenneMin": 12.5, "matieresCle": ["Mathématiques"]}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/catalog/admin/ecoles/" + ecoleId).with(admin()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ECOLE_NON_VIDE"));

        mockMvc.perform(delete("/catalog/admin/filieres/" + filiereId).with(admin()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("FILIERE_NON_VIDE"));

        mockMvc.perform(delete("/catalog/admin/formations/" + formationId + "/critere-admission").with(admin()))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/catalog/admin/formations/" + formationId + "/critere-admission").with(admin()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CRITERE_INTROUVABLE"));

        mockMvc.perform(get("/catalog/filieres/" + filiereId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.formations[0].critere").value(nullValue()));

        mockMvc.perform(delete("/catalog/admin/formations/" + formationId).with(admin()))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/catalog/admin/filieres/" + filiereId).with(admin()))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/catalog/admin/ecoles/" + ecoleId).with(admin()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/catalog/filieres/reference"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    private static long idDe(MvcResult result) throws Exception {
        Object id = JsonPath.read(
                result.getResponse().getContentAsString(StandardCharsets.UTF_8), "$.id");
        return ((Number) id).longValue();
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor admin() {
        return jwt()
                .jwt(jeton -> jeton.subject("admin-integration"))
                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }
}
