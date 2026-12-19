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
class FiliereRepositoryTest extends AbstractPostgresTest {

    @Autowired
    private FiliereRepository filiereRepository;

    @Autowired
    private EcoleRepository ecoleRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void saveAndFlush_filiereAvecFormations_persisteLesFormationsEtCriteres() {
        EcoleIngenieur ecole = CatalogTestData.ecoleComplete();
        EcoleIngenieur enregistree = ecoleRepository.saveAndFlush(ecole);
        Long filiereId = enregistree.getFilieres().get(0).getId();
        entityManager.clear();

        Filiere rechargee = filiereRepository.findById(filiereId).orElseThrow();

        assertThat(rechargee.getFormations()).hasSize(1);
        assertThat(rechargee.getFormations().get(0).getCritere()).isNotNull();
        assertThat(rechargee.getEcole().getNom()).isEqualTo("EMSI");
    }

    @Test
    void findWithEcoleById_filiereExistante_chargeLEcole() {
        EcoleIngenieur ecole = CatalogTestData.ecole("EMSI", StatutEcole.PRIVE, "Casablanca", "Concours", 45000);
        Filiere filiere = CatalogTestData.ajouterFiliere(ecole, "Génie informatique");
        ecoleRepository.saveAndFlush(ecole);
        entityManager.clear();

        Filiere rechargee = filiereRepository.findWithEcoleById(filiere.getId()).orElseThrow();

        PersistenceUnitUtil util = entityManager.getEntityManagerFactory().getPersistenceUnitUtil();
        assertThat(util.isLoaded(rechargee, "ecole")).isTrue();
        assertThat(rechargee.getEcole().getNom()).isEqualTo("EMSI");
    }

    @Test
    void findWithEcoleById_filiereInconnue_retourneOptionalVide() {
        assertThat(filiereRepository.findWithEcoleById(-1L)).isEmpty();
    }

    @Test
    void findAll_pageable_chargeLEcoleDeChaqueFiliere() {
        EcoleIngenieur emsi = CatalogTestData.ecole("EMSI", StatutEcole.PRIVE, "Casablanca", "Concours", 45000);
        CatalogTestData.ajouterFiliere(emsi, "Génie informatique");
        EcoleIngenieur ensa = CatalogTestData.ecole("ENSA", StatutEcole.PUBLIC, "Rabat", "Concours", 0);
        CatalogTestData.ajouterFiliere(ensa, "Génie civil");
        ecoleRepository.saveAllAndFlush(java.util.List.of(emsi, ensa));
        entityManager.clear();

        Page<Filiere> page = filiereRepository.findAll(
                PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "nom"))
        );

        PersistenceUnitUtil util = entityManager.getEntityManagerFactory().getPersistenceUnitUtil();
        assertThat(page.getContent()).hasSize(2);
        assertThat(page.getContent())
                .extracting(Filiere::getNom)
                .containsExactly("Génie civil", "Génie informatique");
        assertThat(page.getContent())
                .allSatisfy(filiere -> assertThat(util.isLoaded(filiere, "ecole")).isTrue());
    }

    @Test
    void findWithEcoleByIdIn_chargeLEcoleDeChaqueFiliere() {
        EcoleIngenieur emsi = CatalogTestData.ecole("EMSI", StatutEcole.PRIVE, "Casablanca", "Concours", 45000);
        Filiere informatique = CatalogTestData.ajouterFiliere(emsi, "Génie informatique");
        EcoleIngenieur ensa = CatalogTestData.ecole("ENSA", StatutEcole.PUBLIC, "Rabat", "Concours", 0);
        Filiere civil = CatalogTestData.ajouterFiliere(ensa, "Génie civil");
        ecoleRepository.saveAllAndFlush(List.of(emsi, ensa));
        entityManager.clear();

        List<Filiere> filieres = filiereRepository.findWithEcoleByIdIn(
                List.of(informatique.getId(), civil.getId())
        );

        PersistenceUnitUtil util = entityManager.getEntityManagerFactory().getPersistenceUnitUtil();
        assertThat(filieres).hasSize(2);
        assertThat(filieres).allSatisfy(filiere -> assertThat(util.isLoaded(filiere, "ecole")).isTrue());
    }

    @Test
    void findAllByOrderByIdAsc_chargeEcoleDomainesFormationsEtCriteresDansLOrdre() {
        EcoleIngenieur emsi = CatalogTestData.ecoleComplete();
        Filiere informatique = emsi.getFilieres().get(0);
        Filiere civil = emsi.getFilieres().get(1);
        EcoleIngenieur ensa = CatalogTestData.ecole("ENSA", StatutEcole.PUBLIC, "Rabat", "Concours", 0);
        CatalogTestData.ajouterFiliere(ensa, "Génie électrique");
        ecoleRepository.saveAllAndFlush(List.of(emsi, ensa));
        Long informatiqueId = informatique.getId();
        Long civilId = civil.getId();
        Long electriqueId = ensa.getFilieres().get(0).getId();
        entityManager.clear();

        List<Filiere> filieres = filiereRepository.findAllByOrderByIdAsc();

        PersistenceUnitUtil util = entityManager.getEntityManagerFactory().getPersistenceUnitUtil();
        assertThat(filieres).hasSize(3);
        assertThat(filieres).extracting(Filiere::getId)
                .containsExactly(informatiqueId, civilId, electriqueId);
        assertThat(filieres).allSatisfy(filiere -> {
            assertThat(util.isLoaded(filiere, "ecole")).isTrue();
            assertThat(util.isLoaded(filiere, "formations")).isTrue();
        });

        Filiere rechargee = filieres.get(0);
        assertThat(rechargee.getEcole().getNom()).isEqualTo("EMSI");
        assertThat(rechargee.getDomaines()).containsExactlyInAnyOrder(
                com.micro.service.catalogservice.entity.DomaineFiliere.DEV,
                com.micro.service.catalogservice.entity.DomaineFiliere.DATA,
                com.micro.service.catalogservice.entity.DomaineFiliere.IA,
                com.micro.service.catalogservice.entity.DomaineFiliere.CYBER
        );
        assertThat(rechargee.getFormations()).hasSize(1);
        assertThat(rechargee.getFormations().get(0).getCritere()).isNotNull();
        assertThat(rechargee.getFormations().get(0).getCritere().getMoyenneMin()).isEqualTo(13.5);
    }
}
