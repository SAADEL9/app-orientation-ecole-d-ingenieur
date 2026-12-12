package com.micro.service.catalogservice.controller;

import com.micro.service.catalogservice.exception.ParametreInvalideException;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PageableFactoryTest {

    private static final Set<String> CHAMPS_TRIABLES = Set.of("nom", "ville", "fraisScolaire");

    @Test
    void creer_parametresValides_retournePageableTrie() {
        Pageable pageable = PageableFactory.creer(1, 10, "fraisScolaire,desc", CHAMPS_TRIABLES);

        assertThat(pageable.getPageNumber()).isEqualTo(1);
        assertThat(pageable.getPageSize()).isEqualTo(10);
        Sort.Order ordre = pageable.getSort().getOrderFor("fraisScolaire");
        assertThat(ordre).isNotNull();
        assertThat(ordre.getDirection()).isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void creer_sensDeTriAbsent_utiliseAscParDefaut() {
        Pageable pageable = PageableFactory.creer(0, 20, "nom", CHAMPS_TRIABLES);

        Sort.Order ordre = pageable.getSort().getOrderFor("nom");
        assertThat(ordre).isNotNull();
        assertThat(ordre.getDirection()).isEqualTo(Sort.Direction.ASC);
    }

    @Test
    void creer_champNonAutorise_leveParametreInvalide() {
        assertThatThrownBy(() -> PageableFactory.creer(0, 20, "statut,asc", CHAMPS_TRIABLES))
                .isInstanceOf(ParametreInvalideException.class)
                .hasMessageContaining("statut");
    }

    @Test
    void creer_sensDeTriInvalide_leveParametreInvalide() {
        assertThatThrownBy(() -> PageableFactory.creer(0, 20, "nom,up", CHAMPS_TRIABLES))
                .isInstanceOf(ParametreInvalideException.class)
                .hasMessageContaining("asc ou desc");
    }

    @Test
    void creer_pageNegative_leveParametreInvalide() {
        assertThatThrownBy(() -> PageableFactory.creer(-1, 20, "nom,asc", CHAMPS_TRIABLES))
                .isInstanceOf(ParametreInvalideException.class);
    }

    @Test
    void creer_tailleSuperieureAMaximum_leveParametreInvalide() {
        assertThatThrownBy(() -> PageableFactory.creer(0, 101, "nom,asc", CHAMPS_TRIABLES))
                .isInstanceOf(ParametreInvalideException.class)
                .hasMessageContaining("100");
    }

    @Test
    void creer_tailleNulle_leveParametreInvalide() {
        assertThatThrownBy(() -> PageableFactory.creer(0, 0, "nom,asc", CHAMPS_TRIABLES))
                .isInstanceOf(ParametreInvalideException.class);
    }
}
