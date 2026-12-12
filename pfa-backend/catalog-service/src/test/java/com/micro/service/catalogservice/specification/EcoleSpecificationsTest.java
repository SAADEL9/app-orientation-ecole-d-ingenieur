package com.micro.service.catalogservice.specification;

import com.micro.service.catalogservice.entity.EcoleIngenieur;
import com.micro.service.catalogservice.entity.StatutEcole;
import com.micro.service.catalogservice.repository.EcoleRepository;
import com.micro.service.catalogservice.support.AbstractPostgresTest;
import com.micro.service.catalogservice.support.CatalogTestData;
import jakarta.persistence.EntityManager;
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
class EcoleSpecificationsTest extends AbstractPostgresTest {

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
    void avecStatut_ecolesPrivees_retourneUniquementLesPrivees() {
        Page<EcoleIngenieur> page = filtrer(EcoleSpecifications.avecStatut(StatutEcole.PRIVE));

        assertThat(page.getContent()).extracting(EcoleIngenieur::getNom).containsExactly("EMSI");
    }

    @Test
    void avecVille_villeEnCasseDifferente_ignoreLaCasse() {
        Page<EcoleIngenieur> page = filtrer(EcoleSpecifications.avecVille("cAsAbLaNcA"));

        assertThat(page.getContent()).extracting(EcoleIngenieur::getNom).containsExactly("EMSI");
    }

    @Test
    void avecFiliere_plusieursFilieresCorrespondantes_neProduitPasDeDoublon() {
        Page<EcoleIngenieur> page = filtrer(EcoleSpecifications.avecFiliere("GÉNIE"));

        // EMSI a deux filières contenant « Génie » : sans distinct, l'école
        // apparaîtrait deux fois et le total serait 4 au lieu de 3.
        assertThat(page.getContent()).extracting(EcoleIngenieur::getNom)
                .containsExactlyInAnyOrder("EMSI", "ENSA", "FST");
        assertThat(page.getTotalElements()).isEqualTo(3);
    }

    @Test
    void avecFraisMax_plafond_retourneLesEcolesSousLeSeuil() {
        Page<EcoleIngenieur> page = filtrer(EcoleSpecifications.avecFraisMax(3000));

        assertThat(page.getContent()).extracting(EcoleIngenieur::getNom)
                .containsExactlyInAnyOrder("ENSA", "FST");
    }

    @Test
    void avecNiveau_plusieursFormationsDeMemeNiveau_neProduitPasDeDoublon() {
        Page<EcoleIngenieur> page = filtrer(EcoleSpecifications.avecNiveau("cycle ingénieur"));

        assertThat(page.getContent()).extracting(EcoleIngenieur::getNom)
                .containsExactlyInAnyOrder("EMSI", "ENSA", "FST");
        assertThat(page.getTotalElements()).isEqualTo(3);
    }

    @Test
    void filtresCombines_statutEtVille_retourneLIntersection() {
        Specification<EcoleIngenieur> specification = EcoleSpecifications
                .avecStatut(StatutEcole.PUBLIC)
                .and(EcoleSpecifications.avecVille("rabat"));

        Page<EcoleIngenieur> page = filtrer(specification);

        assertThat(page.getContent()).extracting(EcoleIngenieur::getNom).containsExactly("ENSA");
    }

    @Test
    void filtresCombines_aucuneCorrespondance_retourneUnePageVide() {
        Specification<EcoleIngenieur> specification = EcoleSpecifications
                .avecStatut(StatutEcole.PUBLIC)
                .and(EcoleSpecifications.avecVille("Paris"));

        Page<EcoleIngenieur> page = filtrer(specification);

        assertThat(page.getContent()).isEmpty();
        assertThat(page.getTotalElements()).isZero();
    }

    private Page<EcoleIngenieur> filtrer(Specification<EcoleIngenieur> specification) {
        return ecoleRepository.findAll(specification, PageRequest.of(0, 20, Sort.by("nom")));
    }
}
