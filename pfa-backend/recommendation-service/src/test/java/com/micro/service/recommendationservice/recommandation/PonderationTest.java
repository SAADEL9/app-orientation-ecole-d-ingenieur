package com.micro.service.recommendationservice.recommandation;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class PonderationTest {

    @Test
    void les_defauts_respectent_le_barème_du_plan() {
        assertThat(Ponderation.DEFAUTS.academique()).isEqualTo(30);
        assertThat(Ponderation.DEFAUTS.domaine()).isEqualTo(25);
        assertThat(Ponderation.DEFAUTS.contraintes()).isEqualTo(20);
        assertThat(Ponderation.DEFAUTS.objectifs()).isEqualTo(15);
        assertThat(Ponderation.DEFAUTS.alternance()).isEqualTo(10);
        assertThat(Ponderation.DEFAUTS.somme()).isEqualTo(100);
    }

    @Test
    void des_poids_de_somme_100_sont_conserves_tels_quels() {
        Ponderation.PoidsEffectifs poids = new Ponderation(40, 30, 20, 5, 5).poidsEffectifs();

        assertThat(poids.academique()).isEqualByComparingTo("40");
        assertThat(poids.domaine()).isEqualByComparingTo("30");
        assertThat(poids.contraintes()).isEqualByComparingTo("20");
        assertThat(poids.objectifs()).isEqualByComparingTo("5");
        assertThat(poids.alternance()).isEqualByComparingTo("5");
        assertThat(somme(poids)).isEqualByComparingTo("100");
    }

    @Test
    void des_poids_de_somme_differente_sont_normalises_en_pourcentages() {
        Ponderation.PoidsEffectifs poids = new Ponderation(1, 2, 3, 4, 10).poidsEffectifs();

        assertThat(poids.academique()).isEqualByComparingTo("5");
        assertThat(poids.domaine()).isEqualByComparingTo("10");
        assertThat(poids.contraintes()).isEqualByComparingTo("15");
        assertThat(poids.objectifs()).isEqualByComparingTo("20");
        assertThat(poids.alternance()).isEqualByComparingTo("50");
        assertThat(somme(poids)).isEqualByComparingTo("100");
    }

    @Test
    void des_poids_egaux_donnent_vingt_pour_cent_par_axe() {
        Ponderation.PoidsEffectifs poids = new Ponderation(1, 1, 1, 1, 1).poidsEffectifs();

        assertThat(poids.academique()).isEqualByComparingTo("20");
        assertThat(poids.domaine()).isEqualByComparingTo("20");
        assertThat(poids.contraintes()).isEqualByComparingTo("20");
        assertThat(poids.objectifs()).isEqualByComparingTo("20");
        assertThat(poids.alternance()).isEqualByComparingTo("20");
    }

    @Test
    void une_somme_nulle_retombe_sur_les_defauts() {
        Ponderation nulle = new Ponderation(0, 0, 0, 0, 0);

        assertThat(nulle.sommeNulle()).isTrue();
        assertThat(nulle.ouDefauts()).isEqualTo(Ponderation.DEFAUTS);
        Ponderation.PoidsEffectifs poids = nulle.poidsEffectifs();
        assertThat(poids.academique()).isEqualByComparingTo("30");
        assertThat(poids.domaine()).isEqualByComparingTo("25");
        assertThat(poids.contraintes()).isEqualByComparingTo("20");
        assertThat(poids.objectifs()).isEqualByComparingTo("15");
        assertThat(poids.alternance()).isEqualByComparingTo("10");
    }

    @Test
    void des_poids_non_nuls_ne_sont_pas_remplaces_par_les_defauts() {
        Ponderation personnalisee = new Ponderation(40, 30, 20, 5, 5);

        assertThat(personnalisee.sommeNulle()).isFalse();
        assertThat(personnalisee.ouDefauts()).isSameAs(personnalisee);
    }

    @Test
    void la_normalisation_arrondit_au_cent_centieme_de_pour_cent() {
        Ponderation.PoidsEffectifs poids = new Ponderation(1, 1, 1, 1, 2).poidsEffectifs();

        assertThat(poids.academique()).isEqualByComparingTo("16.6667");
        assertThat(poids.alternance()).isEqualByComparingTo("33.3333");
        assertThat(somme(poids)).isBetween(new BigDecimal("99.9998"), new BigDecimal("100.0002"));
    }

    @Test
    void un_poids_hors_bornes_est_refuse() {
        assertThatIllegalArgumentException().isThrownBy(() -> new Ponderation(-1, 25, 20, 15, 10));
        assertThatIllegalArgumentException().isThrownBy(() -> new Ponderation(30, 101, 20, 15, 10));
        assertThatIllegalArgumentException().isThrownBy(() -> new Ponderation(30, 25, -5, 15, 10));
        assertThatIllegalArgumentException().isThrownBy(() -> new Ponderation(30, 25, 20, 101, 10));
        assertThatIllegalArgumentException().isThrownBy(() -> new Ponderation(30, 25, 20, 15, -1));
    }

    @Test
    void les_bornes_0_et_100_sont_acceptees() {
        Ponderation p = new Ponderation(100, 0, 0, 0, 0);
        Ponderation.PoidsEffectifs poids = p.poidsEffectifs();

        assertThat(poids.academique()).isEqualByComparingTo("100");
        assertThat(poids.domaine()).isEqualByComparingTo("0");
        assertThat(poids.contraintes()).isEqualByComparingTo("0");
        assertThat(poids.objectifs()).isEqualByComparingTo("0");
        assertThat(poids.alternance()).isEqualByComparingTo("0");
    }

    private static BigDecimal somme(Ponderation.PoidsEffectifs poids) {
        return poids.academique()
                .add(poids.domaine())
                .add(poids.contraintes())
                .add(poids.objectifs())
                .add(poids.alternance());
    }
}
