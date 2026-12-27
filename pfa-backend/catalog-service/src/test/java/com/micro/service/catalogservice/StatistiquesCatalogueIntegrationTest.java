package com.micro.service.catalogservice;

import com.micro.service.catalogservice.entity.EcoleIngenieur;
import com.micro.service.catalogservice.repository.EcoleRepository;
import com.micro.service.catalogservice.support.AbstractPostgresTest;
import com.micro.service.catalogservice.support.CatalogTestData;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Vérifie les requêtes d'agrégation du catalogue sur PostgreSQL (group by ville/domaine, comptages). */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class StatistiquesCatalogueIntegrationTest extends AbstractPostgresTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EcoleRepository ecoleRepository;

    @Test
    void statistiques_agregeLesDonneesReellementPersistees() throws Exception {
        List<EcoleIngenieur> ecoles = CatalogTestData.ecolesPourFiltres();
        CatalogTestData.definirCritere(
                ecoles.get(0).getFilieres().get(0).getFormations().get(0), 12.0, "Mathématiques");
        CatalogTestData.definirCritere(
                ecoles.get(2).getFilieres().get(0).getFormations().get(0), 13.0, "Physique");
        ecoleRepository.saveAll(ecoles);

        mockMvc.perform(get("/catalog/admin/statistiques")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEcoles").value(3))
                .andExpect(jsonPath("$.ecolesPubliques").value(2))
                .andExpect(jsonPath("$.ecolesPrivees").value(1))
                .andExpect(jsonPath("$.totalFilieres").value(4))
                .andExpect(jsonPath("$.totalFormations").value(5))
                .andExpect(jsonPath("$.formationsAvecCritere").value(2))
                .andExpect(jsonPath("$.repartitionVilles.length()").value(3))
                .andExpect(jsonPath("$.repartitionVilles[0].ville").value("Casablanca"))
                .andExpect(jsonPath("$.repartitionVilles[0].ecoles").value(1))
                .andExpect(jsonPath("$.repartitionVilles[1].ville").value("Fès"))
                .andExpect(jsonPath("$.repartitionVilles[2].ville").value("Rabat"))
                .andExpect(jsonPath("$.repartitionDomaines.length()").value(5))
                .andExpect(jsonPath("$.repartitionDomaines[0].domaine").value("data"))
                .andExpect(jsonPath("$.repartitionDomaines[0].filieres").value(2))
                .andExpect(jsonPath("$.repartitionDomaines[1].domaine").value("dev"))
                .andExpect(jsonPath("$.repartitionDomaines[1].filieres").value(2))
                .andExpect(jsonPath("$.repartitionDomaines[2].domaine").value("electrique"))
                .andExpect(jsonPath("$.repartitionDomaines[2].filieres").value(1));
    }
}
