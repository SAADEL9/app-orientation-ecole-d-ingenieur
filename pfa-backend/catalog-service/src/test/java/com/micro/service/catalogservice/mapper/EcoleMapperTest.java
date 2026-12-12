package com.micro.service.catalogservice.mapper;

import com.micro.service.catalogservice.dto.EcoleDetail;
import com.micro.service.catalogservice.dto.EcoleResume;
import com.micro.service.catalogservice.dto.FiliereAvecFormations;
import com.micro.service.catalogservice.dto.FormationDto;
import com.micro.service.catalogservice.entity.EcoleIngenieur;
import com.micro.service.catalogservice.entity.StatutEcole;
import com.micro.service.catalogservice.support.CatalogTestData;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EcoleMapperTest {

    @Test
    void toResume_ecoleComplete_mappeLesChampsSimples() {
        EcoleIngenieur ecole = CatalogTestData.ecole("EMSI", StatutEcole.PRIVE, "Casablanca", "Concours", 45000);
        ecole.setId(7L);

        EcoleResume resume = EcoleMapper.toResume(ecole);

        assertThat(resume.id()).isEqualTo(7L);
        assertThat(resume.nom()).isEqualTo("EMSI");
        assertThat(resume.statut()).isEqualTo(StatutEcole.PRIVE);
        assertThat(resume.ville()).isEqualTo("Casablanca");
        assertThat(resume.typeConcours()).isEqualTo("Concours");
        assertThat(resume.fraisScolaire()).isEqualTo(45000);
    }

    @Test
    void toDetail_ecoleAvecFilieres_mappeFilieresFormationsEtCriteres() {
        EcoleIngenieur ecole = CatalogTestData.ecoleComplete();
        ecole.setId(1L);

        EcoleDetail detail = EcoleMapper.toDetail(ecole);

        assertThat(detail.id()).isEqualTo(1L);
        assertThat(detail.nom()).isEqualTo("EMSI");
        assertThat(detail.filieres()).hasSize(2);

        FiliereAvecFormations informatique = detail.filieres().get(0);
        assertThat(informatique.nom()).isEqualTo("Génie informatique");
        assertThat(informatique.formations()).hasSize(1);

        FormationDto formation = informatique.formations().get(0);
        assertThat(formation.nom()).isEqualTo("Cycle ingénieur");
        assertThat(formation.niveau()).isEqualTo("Cycle ingénieur");
        assertThat(formation.duree()).isEqualTo(5);
        assertThat(formation.description()).isEqualTo("Formation d'ingénieur en informatique");
        assertThat(formation.critere()).isNotNull();
        assertThat(formation.critere().moyenneMin()).isEqualTo(13.5);
        assertThat(formation.critere().matieresCle()).containsExactly("Mathématiques", "Physique");

        FiliereAvecFormations civil = detail.filieres().get(1);
        assertThat(civil.nom()).isEqualTo("Génie civil");
        assertThat(civil.formations()).hasSize(1);
        assertThat(civil.formations().get(0).critere()).isNull();
    }

    @Test
    void toDetail_ecoleSansFiliere_retourneListeVide() {
        EcoleIngenieur ecole = CatalogTestData.ecole("ENSA", StatutEcole.PUBLIC, "Rabat", null, 0);

        EcoleDetail detail = EcoleMapper.toDetail(ecole);

        assertThat(detail.filieres()).isEmpty();
    }
}
