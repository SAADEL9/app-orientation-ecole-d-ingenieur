package com.micro.service.catalogservice.mapper;

import com.micro.service.catalogservice.dto.CritereAdmissionDto;
import com.micro.service.catalogservice.dto.FiliereAvecFormations;
import com.micro.service.catalogservice.dto.FiliereDetail;
import com.micro.service.catalogservice.dto.FiliereResume;
import com.micro.service.catalogservice.dto.FormationDto;
import com.micro.service.catalogservice.entity.CritereAdmission;
import com.micro.service.catalogservice.entity.DomaineFiliere;
import com.micro.service.catalogservice.entity.EcoleIngenieur;
import com.micro.service.catalogservice.entity.Filiere;
import com.micro.service.catalogservice.entity.Formation;
import com.micro.service.catalogservice.entity.StatutEcole;
import com.micro.service.catalogservice.support.CatalogTestData;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FiliereMapperTest {

    @Test
    void toResume_filiereAvecEcole_mappeEcoleEtChampsSimples() {
        EcoleIngenieur ecole = CatalogTestData.ecole("EMSI", StatutEcole.PRIVE, "Casablanca", "Concours", 45000);
        ecole.setId(2L);
        Filiere filiere = CatalogTestData.ajouterFiliere(ecole, "Génie informatique");
        filiere.setId(11L);

        FiliereResume resume = FiliereMapper.toResume(filiere);

        assertThat(resume.id()).isEqualTo(11L);
        assertThat(resume.nom()).isEqualTo("Génie informatique");
        assertThat(resume.ecole().id()).isEqualTo(2L);
        assertThat(resume.ecole().nom()).isEqualTo("EMSI");
        assertThat(resume.ecole().ville()).isEqualTo("Casablanca");
    }

    @Test
    void toDetail_filiereAvecFormations_mappeEcoleFormationsEtCriteres() {
        EcoleIngenieur ecole = CatalogTestData.ecole("EMSI", StatutEcole.PRIVE, "Casablanca", "Concours", 45000);
        Filiere filiere = CatalogTestData.ajouterFiliere(ecole, "Génie informatique");
        Formation formation = CatalogTestData.ajouterFormation(
                filiere, "Cycle ingénieur", "Cycle ingénieur", 5, "Formation d'ingénieur"
        );
        CatalogTestData.definirCritere(formation, 14.0, "Mathématiques", "Informatique");

        FiliereDetail detail = FiliereMapper.toDetail(filiere);

        assertThat(detail.nom()).isEqualTo("Génie informatique");
        assertThat(detail.ecole().nom()).isEqualTo("EMSI");
        assertThat(detail.formations()).hasSize(1);

        FormationDto formationDto = detail.formations().get(0);
        assertThat(formationDto.nom()).isEqualTo("Cycle ingénieur");
        assertThat(formationDto.critere()).isNotNull();
        assertThat(formationDto.critere().moyenneMin()).isEqualTo(14.0);
        assertThat(formationDto.critere().matieresCle()).containsExactly("Mathématiques", "Informatique");
    }

    @Test
    void toAvecFormations_filiereAvecFormations_mappeSansExposerLEcole() {
        EcoleIngenieur ecole = CatalogTestData.ecole("EMSI", StatutEcole.PRIVE, "Casablanca", "Concours", 45000);
        Filiere filiere = CatalogTestData.ajouterFiliere(ecole, "Génie civil");
        CatalogTestData.ajouterFormation(filiere, "Cycle préparatoire", "Cycle préparatoire", 2, "Tronc commun");

        FiliereAvecFormations dto = FiliereMapper.toAvecFormations(filiere);

        assertThat(dto.nom()).isEqualTo("Génie civil");
        assertThat(dto.formations()).hasSize(1);
        assertThat(dto.formations().get(0).nom()).isEqualTo("Cycle préparatoire");
    }

    @Test
    void toCritere_critereAbsent_retourneNull() {
        assertThat(FiliereMapper.toCritere(null)).isNull();
    }

    @Test
    void toCritere_matieresCleAbsentes_retourneListeVide() {
        CritereAdmission critere = new CritereAdmission();
        critere.setMoyenneMin(12.0);
        critere.setMatieresCle(null);

        CritereAdmissionDto dto = FiliereMapper.toCritere(critere);

        assertThat(dto.moyenneMin()).isEqualTo(12.0);
        assertThat(dto.matieresCle()).isEmpty();
    }

    @Test
    void toDetail_filiereAvecDomainesEtAlternance_exposeLesCodesDansLOrdreDeDeclaration() {
        EcoleIngenieur ecole = CatalogTestData.ecole("EMSI", StatutEcole.PRIVE, "Casablanca", "Concours", 45000);
        Filiere filiere = CatalogTestData.ajouterFiliere(ecole, "Génie informatique");
        CatalogTestData.definirDomaines(filiere, DomaineFiliere.CYBER, DomaineFiliere.DEV, DomaineFiliere.IA);
        Formation formation = CatalogTestData.ajouterFormation(
                filiere, "Cycle ingénieur en alternance", "Cycle ingénieur", 5, "Formation en alternance"
        );
        formation.setAlternance(true);

        FiliereDetail detail = FiliereMapper.toDetail(filiere);

        assertThat(detail.domaines()).containsExactly(
                DomaineFiliere.IA, DomaineFiliere.DEV, DomaineFiliere.CYBER
        );
        assertThat(detail.domaines()).extracting(DomaineFiliere::getCode)
                .containsExactly("ia", "dev", "cyber");
        assertThat(detail.formations().get(0).alternance()).isTrue();
    }

    @Test
    void toResume_filiereSansDomaine_retourneUneListeVide() {
        EcoleIngenieur ecole = CatalogTestData.ecole("EMSI", StatutEcole.PRIVE, "Casablanca", "Concours", 45000);
        Filiere filiere = CatalogTestData.ajouterFiliere(ecole, "Génie civil");
        filiere.setDomaines(null);

        FiliereResume resume = FiliereMapper.toResume(filiere);

        assertThat(resume.domaines()).isEmpty();
    }

    @Test
    void toFormation_alternanceNonRenseignee_resteNulle() {
        Filiere filiere = CatalogTestData.ajouterFiliere(
                CatalogTestData.ecole("EMSI", StatutEcole.PRIVE, "Casablanca", "Concours", 45000),
                "Génie civil"
        );
        Formation formation = CatalogTestData.ajouterFormation(
                filiere, "Cycle préparatoire", "Cycle préparatoire", 2, "Tronc commun"
        );

        assertThat(FiliereMapper.toFormation(formation).alternance()).isNull();
    }
}
