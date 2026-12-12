package com.micro.service.catalogservice.service;

import com.micro.service.catalogservice.dto.CatalogueFilter;
import com.micro.service.catalogservice.dto.EcoleDetail;
import com.micro.service.catalogservice.dto.EcoleResume;
import com.micro.service.catalogservice.entity.EcoleIngenieur;
import com.micro.service.catalogservice.exception.RessourceIntrouvableException;
import com.micro.service.catalogservice.repository.EcoleRepository;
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
class EcoleServiceTest {

    private static final CatalogueFilter AUCUN_FILTRE =
            CatalogueFilter.depuis(null, null, null, null, null);

    @Mock
    private EcoleRepository ecoleRepository;

    @InjectMocks
    private EcoleService ecoleService;

    @Test
    void lister_pageDemandee_retourneLesResumesEtTransmetLePageable() {
        EcoleIngenieur ecole = CatalogTestData.ecoleComplete();
        ecole.setId(1L);
        Pageable pageable = PageRequest.of(0, 20, Sort.by("nom"));
        when(ecoleRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(ecole), pageable, 1));

        Page<EcoleResume> page = ecoleService.lister(AUCUN_FILTRE, pageable);

        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent()).extracting(EcoleResume::nom).containsExactly("EMSI");
        verify(ecoleRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void obtenir_ecoleExistante_retourneLaFicheDetaillee() {
        EcoleIngenieur ecole = CatalogTestData.ecoleComplete();
        ecole.setId(1L);
        when(ecoleRepository.findWithFilieresById(1L)).thenReturn(Optional.of(ecole));

        EcoleDetail detail = ecoleService.obtenir(1L);

        assertThat(detail.id()).isEqualTo(1L);
        assertThat(detail.nom()).isEqualTo("EMSI");
        assertThat(detail.filieres()).hasSize(2);
        verify(ecoleRepository).findWithFilieresById(1L);
    }

    @Test
    void obtenir_ecoleInconnue_leveRessourceIntrouvable() {
        when(ecoleRepository.findWithFilieresById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ecoleService.obtenir(99L))
                .isInstanceOf(RessourceIntrouvableException.class)
                .hasMessage("École 99 introuvable");
    }
}
