package com.micro.service.catalogservice;

import com.micro.service.catalogservice.entity.DomaineFiliere;
import com.micro.service.catalogservice.entity.EcoleIngenieur;
import com.micro.service.catalogservice.entity.Filiere;
import com.micro.service.catalogservice.entity.Formation;
import com.micro.service.catalogservice.entity.StatutEcole;
import com.micro.service.catalogservice.repository.EcoleRepository;
import com.micro.service.catalogservice.support.AbstractPostgresTest;
import com.micro.service.catalogservice.support.CatalogTestData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Parcours de bout en bout : filtrer le catalogue, ouvrir une fiche, comparer.
 * Les données sont créées dans la transaction du test et annulées à la fin.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CatalogParcoursIntegrationTest extends AbstractPostgresTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EcoleRepository ecoleRepository;

    private Long emsiId;
    private Long ensaId;
    private Long filiereInformatiqueEmsiId;
    private Long filiereCivilEmsiId;

    @BeforeEach
    void preparerLeCatalogue() {
        EcoleIngenieur emsi = CatalogTestData.ecole("EMSI", StatutEcole.PRIVE, "Casablanca", "Concours", 45000);
        Filiere informatique = CatalogTestData.ajouterFiliere(emsi, "Génie informatique");
        CatalogTestData.definirDomaines(informatique, DomaineFiliere.DEV, DomaineFiliere.DATA);
        Formation cycleIngenieur = CatalogTestData.ajouterFormation(
                informatique, "Cycle ingénieur", "Cycle ingénieur", 5, "Formation d'ingénieur"
        );
        cycleIngenieur.setAlternance(true);
        CatalogTestData.definirCritere(cycleIngenieur, 13.5, "Mathématiques", "Physique");
        Filiere civil = CatalogTestData.ajouterFiliere(emsi, "Génie civil");
        CatalogTestData.definirDomaines(civil, DomaineFiliere.GENIE_CIVIL);
        CatalogTestData.ajouterFormation(
                civil, "Cycle préparatoire", "Cycle préparatoire", 2, "Tronc commun"
        );

        EcoleIngenieur ensa = CatalogTestData.ecole("ENSA", StatutEcole.PUBLIC, "Rabat", "Concours", 0);
        Filiere informatiqueEnsa = CatalogTestData.ajouterFiliere(ensa, "Génie informatique");
        CatalogTestData.definirDomaines(informatiqueEnsa, DomaineFiliere.DEV, DomaineFiliere.DATA);
        CatalogTestData.ajouterFormation(
                informatiqueEnsa, "Cycle ingénieur", "Cycle ingénieur", 5, "Formation d'ingénieur"
        );

        EcoleIngenieur fst = CatalogTestData.ecole("FST", StatutEcole.PUBLIC, "Fès", "Dossier", 3000);
        Filiere electriqueFst = CatalogTestData.ajouterFiliere(fst, "Génie électrique");
        CatalogTestData.definirDomaines(electriqueFst, DomaineFiliere.ELECTRIQUE, DomaineFiliere.ENERGIE);
        CatalogTestData.ajouterFormation(
                electriqueFst, "Cycle ingénieur", "Cycle ingénieur", 5, "Formation d'ingénieur"
        );

        ecoleRepository.saveAllAndFlush(List.of(emsi, ensa, fst));
        emsiId = emsi.getId();
        ensaId = ensa.getId();
        filiereInformatiqueEmsiId = informatique.getId();
        filiereCivilEmsiId = civil.getId();
    }

    @Test
    void parcoursFiltrerOuvrirUneFichePuisComparer() throws Exception {
        mockMvc.perform(get("/catalog/ecoles").param("statut", "PUBLIC").param("ville", "Rabat"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].nom").value("ENSA"));

        mockMvc.perform(get("/catalog/ecoles/" + ensaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("ENSA"))
                .andExpect(jsonPath("$.filieres[0].nom").value("Génie informatique"))
                .andExpect(jsonPath("$.filieres[0].formations[0].niveau").value("Cycle ingénieur"));

        mockMvc.perform(get("/catalog/ecoles/comparaison").param("ids", ensaId + "," + emsiId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ecoles", hasSize(2)))
                .andExpect(jsonPath("$.ecoles[0].nom").value("ENSA"))
                .andExpect(jsonPath("$.ecoles[1].nom").value("EMSI"));
    }

    @Test
    void listerEcoles_filtreParNom_ignoreLaCasse() throws Exception {
        mockMvc.perform(get("/catalog/ecoles").param("nom", "ems"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].nom").value("EMSI"));
    }

    @Test
    void listerFilieres_filtreParNom_ignoreLaCasse() throws Exception {
        mockMvc.perform(get("/catalog/filieres").param("nom", "CIVIL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].nom").value("Génie civil"));
    }

    @Test
    void listerEcoles_filtreParFiliere_ignoreLaCasse() throws Exception {
        mockMvc.perform(get("/catalog/ecoles").param("filiere", "INFORMATIQUE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[*].nom", contains("EMSI", "ENSA")));
    }

    @Test
    void listerEcoles_filtreParFraisMax_respecteLePlafond() throws Exception {
        mockMvc.perform(get("/catalog/ecoles").param("fraisMax", "3000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[*].nom", contains("ENSA", "FST")));
    }

    @Test
    void consulterEcole_ficheDetaillee_exposeLesFormationsEtLeCritere() throws Exception {
        mockMvc.perform(get("/catalog/ecoles/" + emsiId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("EMSI"))
                .andExpect(jsonPath("$.statut").value("PRIVE"))
                .andExpect(jsonPath("$.filieres", hasSize(2)))
                .andExpect(jsonPath("$.filieres[?(@.nom == 'Génie informatique')].formations[0].critere.moyenneMin",
                        contains(13.5)))
                .andExpect(jsonPath("$.filieres[?(@.nom == 'Génie informatique')].formations[0].critere.matieresCle[0]",
                        contains("Mathématiques")));
    }

    @Test
    void listerFilieres_filtreParNiveau_retourneLesFilieresCorrespondantes() throws Exception {
        mockMvc.perform(get("/catalog/filieres").param("niveau", "cycle préparatoire"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].nom").value("Génie civil"))
                .andExpect(jsonPath("$.content[0].ecole.nom").value("EMSI"));
    }

    @Test
    void consulterFiliere_ficheDetaillee_exposeLEcoleEtLesFormations() throws Exception {
        mockMvc.perform(get("/catalog/filieres/" + filiereInformatiqueEmsiId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Génie informatique"))
                .andExpect(jsonPath("$.ecole.nom").value("EMSI"))
                .andExpect(jsonPath("$.formations[0].critere.moyenneMin").value(13.5));
    }

    @Test
    void referentielFilieres_retourneToutesLesFilieresTrieesParIdAvecDomainesEtAlternance() throws Exception {
        mockMvc.perform(get("/catalog/filieres/reference"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].id").value(filiereInformatiqueEmsiId))
                .andExpect(jsonPath("$[0].nom").value("Génie informatique"))
                .andExpect(jsonPath("$[0].ecole.nom").value("EMSI"))
                .andExpect(jsonPath("$[0].domaines", contains("data", "dev")))
                .andExpect(jsonPath("$[0].formations", hasSize(1)))
                .andExpect(jsonPath("$[0].formations[0].alternance").value(true))
                .andExpect(jsonPath("$[0].formations[0].critere.moyenneMin").value(13.5))
                .andExpect(jsonPath("$[0].formations[0].critere.matieresCle", contains("Mathématiques", "Physique")))
                .andExpect(jsonPath("$[1].id").value(filiereCivilEmsiId))
                .andExpect(jsonPath("$[1].domaines", contains("genie_civil")))
                .andExpect(jsonPath("$[1].formations[0].alternance").value(nullValue()))
                .andExpect(jsonPath("$[3].nom").value("Génie électrique"))
                .andExpect(jsonPath("$[3].domaines", contains("electrique", "energie")));
    }

    @Test
    void comparerFilieres_ordreDeLaReponseConformeAuxIdentifiants() throws Exception {
        mockMvc.perform(get("/catalog/filieres/comparaison")
                        .param("ids", filiereCivilEmsiId + "," + filiereInformatiqueEmsiId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.filieres", hasSize(2)))
                .andExpect(jsonPath("$.filieres[0].nom").value("Génie civil"))
                .andExpect(jsonPath("$.filieres[1].nom").value("Génie informatique"));
    }

    @Test
    void comparerEcoles_identifiantInconnu_retourne404AvecLesAbsents() throws Exception {
        mockMvc.perform(get("/catalog/ecoles/comparaison").param("ids", emsiId + ",999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Ressource introuvable"))
                .andExpect(jsonPath("$.detail").value("Écoles introuvables : 999"));
    }

    @Test
    void listerEcoles_triNonAutorise_retourne400AuFormatProblemDetail() throws Exception {
        mockMvc.perform(get("/catalog/ecoles").param("sort", "statut,asc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Paramètre invalide"))
                .andExpect(jsonPath("$.status").value(400));
    }
}
