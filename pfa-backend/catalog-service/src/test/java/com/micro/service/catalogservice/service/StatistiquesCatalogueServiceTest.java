package com.micro.service.catalogservice.service;

import com.micro.service.catalogservice.dto.StatistiquesCatalogueDto;
import com.micro.service.catalogservice.entity.DomaineFiliere;
import com.micro.service.catalogservice.entity.StatutEcole;
import com.micro.service.catalogservice.repository.EcoleRepository;
import com.micro.service.catalogservice.repository.FiliereRepository;
import com.micro.service.catalogservice.repository.FormationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatistiquesCatalogueServiceTest {

    @Mock
    private EcoleRepository ecoles;

    @Mock
    private FiliereRepository filieres;

    @Mock
    private FormationRepository formations;

    private StatistiquesCatalogueService service() {
        return new StatistiquesCatalogueService(ecoles, filieres, formations);
    }

    @Test
    void statistiques_agregeLesCompteursEtTrieLesRepartitions() {
        when(ecoles.count()).thenReturn(5L);
        when(ecoles.countByStatut(StatutEcole.PUBLIC)).thenReturn(3L);
        when(ecoles.countByStatut(StatutEcole.PRIVE)).thenReturn(2L);
        when(filieres.count()).thenReturn(9L);
        when(formations.count()).thenReturn(14L);
        when(formations.countByCritereIsNotNull()).thenReturn(6L);

        EcoleRepository.RepartitionVille rabat = repartitionVille("Rabat", 2);
        EcoleRepository.RepartitionVille casablanca = repartitionVille("Casablanca", 2);
        EcoleRepository.RepartitionVille fes = repartitionVille("Fès", 1);
        when(ecoles.compterParVille()).thenReturn(List.of(rabat, fes, casablanca));

        FiliereRepository.RepartitionDomaine ia = repartitionDomaine(DomaineFiliere.IA, 2);
        FiliereRepository.RepartitionDomaine cyber = repartitionDomaine(DomaineFiliere.CYBER, 2);
        FiliereRepository.RepartitionDomaine dev = repartitionDomaine(DomaineFiliere.DEV, 1);
        when(filieres.compterParDomaine()).thenReturn(List.of(ia, dev, cyber));

        StatistiquesCatalogueDto dto = service().statistiques();

        assertThat(dto.totalEcoles()).isEqualTo(5L);
        assertThat(dto.ecolesPubliques()).isEqualTo(3L);
        assertThat(dto.ecolesPrivees()).isEqualTo(2L);
        assertThat(dto.totalFilieres()).isEqualTo(9L);
        assertThat(dto.totalFormations()).isEqualTo(14L);
        assertThat(dto.formationsAvecCritere()).isEqualTo(6L);
        assertThat(dto.repartitionVilles()).containsExactly(
                new StatistiquesCatalogueDto.RepartitionVille("Casablanca", 2),
                new StatistiquesCatalogueDto.RepartitionVille("Rabat", 2),
                new StatistiquesCatalogueDto.RepartitionVille("Fès", 1)
        );
        assertThat(dto.repartitionDomaines()).containsExactly(
                new StatistiquesCatalogueDto.RepartitionDomaine("cyber", 2),
                new StatistiquesCatalogueDto.RepartitionDomaine("ia", 2),
                new StatistiquesCatalogueDto.RepartitionDomaine("dev", 1)
        );

        verify(ecoles).count();
        verify(ecoles).countByStatut(StatutEcole.PUBLIC);
        verify(ecoles).countByStatut(StatutEcole.PRIVE);
        verify(filieres).count();
        verify(formations).count();
        verify(formations).countByCritereIsNotNull();
        verify(ecoles).compterParVille();
        verify(filieres).compterParDomaine();
        verifyNoMoreInteractions(ecoles, filieres, formations);
    }

    @Test
    void statistiques_sansDonnees_retourneDesCompteursNulsEtDesListesVides() {
        when(ecoles.compterParVille()).thenReturn(List.of());
        when(filieres.compterParDomaine()).thenReturn(List.of());

        StatistiquesCatalogueDto dto = service().statistiques();

        assertThat(dto.totalEcoles()).isZero();
        assertThat(dto.ecolesPubliques()).isZero();
        assertThat(dto.ecolesPrivees()).isZero();
        assertThat(dto.totalFilieres()).isZero();
        assertThat(dto.totalFormations()).isZero();
        assertThat(dto.formationsAvecCritere()).isZero();
        assertThat(dto.repartitionVilles()).isEmpty();
        assertThat(dto.repartitionDomaines()).isEmpty();
    }

    private static EcoleRepository.RepartitionVille repartitionVille(String ville, long ecoles) {
        EcoleRepository.RepartitionVille projection = mock(EcoleRepository.RepartitionVille.class);
        when(projection.getVille()).thenReturn(ville);
        when(projection.getEcoles()).thenReturn(ecoles);
        return projection;
    }

    private static FiliereRepository.RepartitionDomaine repartitionDomaine(DomaineFiliere domaine, long filieres) {
        FiliereRepository.RepartitionDomaine projection = mock(FiliereRepository.RepartitionDomaine.class);
        when(projection.getDomaine()).thenReturn(domaine);
        when(projection.getFilieres()).thenReturn(filieres);
        return projection;
    }
}
