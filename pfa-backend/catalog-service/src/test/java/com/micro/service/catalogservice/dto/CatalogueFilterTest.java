package com.micro.service.catalogservice.dto;

import com.micro.service.catalogservice.entity.StatutEcole;
import com.micro.service.catalogservice.exception.ParametreInvalideException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CatalogueFilterTest {

    @Test
    void depuis_statutEnMinuscules_convertitEnEnum() {
        CatalogueFilter filtre = CatalogueFilter.depuis("prive", null, null, null, null);

        assertThat(filtre.statut()).isEqualTo(StatutEcole.PRIVE);
    }

    @Test
    void depuis_statutInvalide_leveParametreInvalide() {
        assertThatThrownBy(() -> CatalogueFilter.depuis("BIDON", null, null, null, null))
                .isInstanceOf(ParametreInvalideException.class)
                .hasMessageContaining("PUBLIC")
                .hasMessageContaining("PRIVE");
    }

    @Test
    void depuis_espacesSuperflus_nettoieLesChaines() {
        CatalogueFilter filtre = CatalogueFilter.depuis(
                " public ", "  Casablanca  ", "  informatique  ", 45000, "  Cycle ingénieur  "
        );

        assertThat(filtre.statut()).isEqualTo(StatutEcole.PUBLIC);
        assertThat(filtre.ville()).isEqualTo("Casablanca");
        assertThat(filtre.filiere()).isEqualTo("informatique");
        assertThat(filtre.niveau()).isEqualTo("Cycle ingénieur");
        assertThat(filtre.fraisMax()).isEqualTo(45000);
    }

    @Test
    void depuis_chaineVide_devientNull() {
        CatalogueFilter filtre = CatalogueFilter.depuis("  ", "", "   ", null, "");

        assertThat(filtre.statut()).isNull();
        assertThat(filtre.ville()).isNull();
        assertThat(filtre.filiere()).isNull();
        assertThat(filtre.fraisMax()).isNull();
        assertThat(filtre.niveau()).isNull();
    }

    @Test
    void depuis_fraisMaxNegatif_leveParametreInvalide() {
        assertThatThrownBy(() -> CatalogueFilter.depuis(null, null, null, -1, null))
                .isInstanceOf(ParametreInvalideException.class)
                .hasMessageContaining("supérieur ou égal à 0");
    }

    @Test
    void depuis_fraisMaxNul_estAccepte() {
        CatalogueFilter filtre = CatalogueFilter.depuis(null, null, null, 0, null);

        assertThat(filtre.fraisMax()).isZero();
    }
}
