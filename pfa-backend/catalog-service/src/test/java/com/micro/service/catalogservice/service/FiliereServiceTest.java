package com.micro.service.catalogservice.service;

import com.micro.service.catalogservice.dto.CatalogueFilter;
import com.micro.service.catalogservice.dto.FiliereDetail;
import com.micro.service.catalogservice.dto.FiliereResume;
import com.micro.service.catalogservice.entity.DomaineFiliere;
import com.micro.service.catalogservice.entity.EcoleIngenieur;
import com.micro.service.catalogservice.entity.Filiere;
import com.micro.service.catalogservice.entity.Formation;
import com.micro.service.catalogservice.entity.StatutEcole;
import com.micro.service.catalogservice.exception.RessourceIntrouvableException;
import com.micro.service.catalogservice.repository.FiliereRepository;
import com.micro.service.catalogservice.support.CatalogTestData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FiliereServiceTest {

    private static final CatalogueFilter AUCUN_FILTRE =
            CatalogueFilter.depuis(null, null, null, null, null);

    @Mock
    private FiliereRepository filiereRepository;

    @InjectMocks
    private FiliereService filiereService;

    @Test
    void lister_pageDemandee_retourneLesResumesAvecEcole() {
        EcoleIngenieur ecole = CatalogTestData.ecole("EMSI", StatutEcole.PRIVE,
                "Casablanca", "Concours", 45000);
        ecole.setId(2L);
        Filiere filiere = CatalogTestData.ajouterFiliere(ecole, "Génie informatique");
        filiere.setId(10L);
        Pageable pageable = PageRequest.of(0, 20, Sort.by("nom"));
        when(filiereRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(filiere), pageable, 1));

        Page<FiliereResume> page = filiereService.lister(AUCUN_FILTRE, pageable);

        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent()).extracting(FiliereResume::nom).containsExactly("Génie informatique");
        assertThat(page.getContent().get(0).ecole().nom()).isEqualTo("EMSI");
        verify(filiereRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void obtenir_filiereExistante_retourneLaFicheDetaillee() {
        EcoleIngenieur ecole = CatalogTestData.ecole("EMSI", StatutEcole.PRIVE,
                "Casablanca", "Concours", 45000);
        Filiere filiere = CatalogTestData.ajouterFiliere(ecole, "Génie informatique");
        filiere.setId(10L);
        CatalogTestData.ajouterFormation(filiere, "Cycle ingénieur", "Cycle ingénieur", 5, "Formation d'ingénieur");
        when(filiereRepository.findWithEcoleById(10L)).thenReturn(Optional.of(filiere));

        FiliereDetail detail = filiereService.obtenir(10L);

        assertThat(detail.id()).isEqualTo(10L);
        assertThat(detail.nom()).isEqualTo("Génie informatique");
        assertThat(detail.ecole().nom()).isEqualTo("EMSI");
        assertThat(detail.formations()).hasSize(1);
        verify(filiereRepository).findWithEcoleById(10L);
    }

    @Test
    void obtenir_filiereInconnue_leveRessourceIntrouvable() {
        when(filiereRepository.findWithEcoleById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> filiereService.obtenir(99L))
                .isInstanceOf(RessourceIntrouvableException.class)
                .hasMessage("Filière 99 introuvable");
    }

    @Test
    void listerReference_retourneToutesLesFilieresAvecDomainesFormationsEtCriteres() {
        EcoleIngenieur ecole = CatalogTestData.ecole("EMSI", StatutEcole.PRIVE,
                "Casablanca", "Concours", 45000);
        ecole.setId(2L);
        Filiere informatique = CatalogTestData.ajouterFiliere(ecole, "Génie informatique");
        informatique.setId(10L);
        CatalogTestData.definirDomaines(informatique, DomaineFiliere.CYBER, DomaineFiliere.DEV);
        Formation formation = CatalogTestData.ajouterFormation(
                informatique, "Cycle ingénieur en alternance", "Cycle ingénieur", 5, "Formation en alternance"
        );
        formation.setAlternance(true);
        CatalogTestData.definirCritere(formation, 13.5, "Mathématiques");

        Filiere civil = CatalogTestData.ajouterFiliere(ecole, "Génie civil");
        civil.setId(11L);
        CatalogTestData.definirDomaines(civil, DomaineFiliere.GENIE_CIVIL);

        when(filiereRepository.findAllByOrderByIdAsc()).thenReturn(List.of(informatique, civil));

        List<FiliereDetail> reference = filiereService.listerReference();

        assertThat(reference).extracting(FiliereDetail::id).containsExactly(10L, 11L);
        FiliereDetail premier = reference.get(0);
        assertThat(premier.ecole().nom()).isEqualTo("EMSI");
        assertThat(premier.domaines()).containsExactly(DomaineFiliere.DEV, DomaineFiliere.CYBER);
        assertThat(premier.formations()).hasSize(1);
        assertThat(premier.formations().get(0).alternance()).isTrue();
        assertThat(premier.formations().get(0).critere().moyenneMin()).isEqualTo(13.5);
        assertThat(premier.formations().get(0).critere().matieresCle()).containsExactly("Mathématiques");
        assertThat(reference.get(1).formations()).isEmpty();
        verify(filiereRepository).findAllByOrderByIdAsc();
    }
}
