package com.micro.service.catalogservice.repository;

import com.micro.service.catalogservice.entity.EcoleIngenieur;
import com.micro.service.catalogservice.entity.Filiere;
import com.micro.service.catalogservice.entity.StatutEcole;
import com.micro.service.catalogservice.support.AbstractPostgresTest;
import com.micro.service.catalogservice.support.CatalogTestData;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceUnitUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class EcoleRepositoryTest extends AbstractPostgresTest {

    @Autowired
    private EcoleRepository ecoleRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void saveAndFlush_ecoleComplete_persisteLeGrapheEntier() {
        EcoleIngenieur ecole = CatalogTestData.ecoleComplete();

        EcoleIngenieur enregistree = ecoleRepository.saveAndFlush(ecole);
        entityManager.clear();

        EcoleIngenieur rechargee = ecoleRepository.findWithFilieresById(enregistree.getId()).orElseThrow();
        assertThat(rechargee.getFilieres()).hasSize(2);

        Filiere informatique = rechargee.getFilieres().stream()
                .filter(filiere -> "Génie informatique".equals(filiere.getNom()))
                .findFirst()
                .orElseThrow();
        assertThat(informatique.getFormations()).hasSize(1);
        assertThat(informatique.getFormations().get(0).getCritere()).isNotNull();
        assertThat(informatique.getFormations().get(0).getCritere().getMatieresCle())
                .containsExactlyInAnyOrder("Mathématiques", "Physique");
    }

    @Test
    void findWithFilieresById_ecoleExistante_chargeLesFilieres() {
        EcoleIngenieur enregistree = ecoleRepository.saveAndFlush(CatalogTestData.ecoleComplete());
        entityManager.clear();

        EcoleIngenieur rechargee = ecoleRepository.findWithFilieresById(enregistree.getId()).orElseThrow();

        PersistenceUnitUtil util = entityManager.getEntityManagerFactory().getPersistenceUnitUtil();
        assertThat(util.isLoaded(rechargee, "filieres")).isTrue();
        assertThat(rechargee.getFilieres()).hasSize(2);
    }

    @Test
    void findWithFilieresById_ecoleInconnue_retourneOptionalVide() {
        assertThat(ecoleRepository.findWithFilieresById(-1L)).isEmpty();
    }

    @Test
    void findAll_pageableAvecTri_retourneLesEcolesTrieesParNom() {
        ecoleRepository.saveAll(List.of(
                CatalogTestData.ecole("Zzz Institut", StatutEcole.PUBLIC, "Rabat", null, 0),
                CatalogTestData.ecole("Aaa Institut", StatutEcole.PUBLIC, "Fès", null, 0),
                CatalogTestData.ecole("Mmm Institut", StatutEcole.PRIVE, "Casablanca", null, 0)
        ));
        ecoleRepository.flush();

        Page<EcoleIngenieur> page = ecoleRepository.findAll(
                PageRequest.of(0, 2, Sort.by(Sort.Direction.ASC, "nom"))
        );

        assertThat(page.getContent())
                .extracting(EcoleIngenieur::getNom)
                .containsExactly("Aaa Institut", "Mmm Institut");
        assertThat(page.getTotalElements()).isEqualTo(3);
        assertThat(page.getTotalPages()).isEqualTo(2);
    }

    @Test
    void findWithFilieresByIdIn_chargeLesFilieresDeChaqueEcole() {
        EcoleIngenieur emsi = CatalogTestData.ecoleComplete();
        EcoleIngenieur ensa = CatalogTestData.ecole("ENSA", StatutEcole.PUBLIC, "Rabat", "Concours", 0);
        CatalogTestData.ajouterFiliere(ensa, "Génie civil");
        ecoleRepository.saveAllAndFlush(List.of(emsi, ensa));
        entityManager.clear();

        List<EcoleIngenieur> ecoles = ecoleRepository.findWithFilieresByIdIn(
                List.of(emsi.getId(), ensa.getId())
        );

        PersistenceUnitUtil util = entityManager.getEntityManagerFactory().getPersistenceUnitUtil();
        assertThat(ecoles).hasSize(2);
        assertThat(ecoles).allSatisfy(ecole -> assertThat(util.isLoaded(ecole, "filieres")).isTrue());
    }
}
