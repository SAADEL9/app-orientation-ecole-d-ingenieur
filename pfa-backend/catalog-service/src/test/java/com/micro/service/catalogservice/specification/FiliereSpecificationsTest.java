package com.micro.service.catalogservice.specification;

import com.micro.service.catalogservice.entity.Filiere;
import com.micro.service.catalogservice.entity.StatutEcole;
import com.micro.service.catalogservice.repository.EcoleRepository;
import com.micro.service.catalogservice.repository.FiliereRepository;
import com.micro.service.catalogservice.support.AbstractPostgresTest;
import com.micro.service.catalogservice.support.CatalogTestData;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceUnitUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class FiliereSpecificationsTest extends AbstractPostgresTest {

    @Autowired
    private FiliereRepository filiereRepository;

    @Autowired
    private EcoleRepository ecoleRepository;

    @Autowired
    private EntityManager entityManager;

    @BeforeEach
    void chargerLesDonnees() {
        ecoleRepository.saveAllAndFlush(CatalogTestData.ecolesPourFiltres());
        entityManager.clear();
    }

    @Test
    void avecStatut_statutDeLEcole_filtreLesFilieresEtChargeLEcole() {
        Page<Filiere> page = filtrer(FiliereSpecifications.avecStatut(StatutEcole.PRIVE));

        assertThat(page.getContent()).extracting(Filiere::getNom)
                .containsExactlyInAnyOrder("Génie civil", "Génie informatique");
        PersistenceUnitUtil util = entityManager.getEntityManagerFactory().getPersistenceUnitUtil();
        assertThat(page.getContent()).allSatisfy(filiere -> assertThat(util.isLoaded(filiere, "ecole")).isTrue());
    }

    @Test
    void avecVille_villeDeLEcoleEnCasseDifferente_ignoreLaCasse() {
        Page<Filiere> page = filtrer(FiliereSpecifications.avecVille("RABAT"));

        assertThat(page.getContent()).extracting(Filiere::getNom).containsExactly("Génie électrique");
    }

    @Test
    void avecFiliere_nomPartiel_retourneLaFiliereCorrespondante() {
        Page<Filiere> page = filtrer(FiliereSpecifications.avecFiliere("civil"));

        assertThat(page.getContent()).extracting(Filiere::getNom).containsExactly("Génie civil");
    }

    @Test
    void avecFraisMax_fraisDeLEcole_retourneLesFilieresSousLeSeuil() {
        Page<Filiere> page = filtrer(FiliereSpecifications.avecFraisMax(3000));

        assertThat(page.getContent()).extracting(Filiere::getNom)
                .containsExactlyInAnyOrder("Génie électrique", "Génie informatique");
        assertThat(page.getTotalElements()).isEqualTo(2);
    }

    @Test
    void avecNiveau_plusieursFormationsDeMemeNiveau_neProduitPasDeDoublon() {
        Page<Filiere> page = filtrer(FiliereSpecifications.avecNiveau("CYCLE INGÉNIEUR"));

        assertThat(page.getContent()).extracting(Filiere::getNom)
                .containsExactlyInAnyOrder("Génie électrique", "Génie informatique", "Génie informatique");
        assertThat(page.getTotalElements()).isEqualTo(3);
    }

    @Test
    void filtresCombines_statutEtFiliere_retourneLIntersection() {
        Specification<Filiere> specification = FiliereSpecifications
                .avecStatut(StatutEcole.PUBLIC)
                .and(FiliereSpecifications.avecFiliere("informatique"));

        Page<Filiere> page = filtrer(specification);

        assertThat(page.getContent()).extracting(Filiere::getNom).containsExactly("Génie informatique");
        assertThat(page.getContent().get(0).getEcole().getNom()).isEqualTo("FST");
    }

    @Test
    void filtresCombines_aucuneCorrespondance_retourneUnePageVide() {
        Page<Filiere> page = filtrer(FiliereSpecifications.avecVille("Paris"));

        assertThat(page.getContent()).isEmpty();
        assertThat(page.getTotalElements()).isZero();
    }

    private Page<Filiere> filtrer(Specification<Filiere> specification) {
        return filiereRepository.findAll(specification, PageRequest.of(0, 20, Sort.by("nom")));
    }
}
