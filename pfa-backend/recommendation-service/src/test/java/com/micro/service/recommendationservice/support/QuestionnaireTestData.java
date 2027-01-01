package com.micro.service.recommendationservice.support;

import com.micro.service.recommendationservice.dto.ActiviteCode;
import com.micro.service.recommendationservice.dto.AlternanceCode;
import com.micro.service.recommendationservice.dto.ApresDiplomeCode;
import com.micro.service.recommendationservice.dto.BudgetCode;
import com.micro.service.recommendationservice.dto.DomaineCode;
import com.micro.service.recommendationservice.dto.MatiereCode;
import com.micro.service.recommendationservice.dto.MetierCode;
import com.micro.service.recommendationservice.dto.NiveauCode;
import com.micro.service.recommendationservice.dto.ReponsesQuestionnaire;
import com.micro.service.recommendationservice.dto.TypeBacCode;
import com.micro.service.recommendationservice.dto.TypeEcoleCode;
import com.micro.service.recommendationservice.dto.VilleCode;

import java.math.BigDecimal;
import java.util.List;

/**
 * Jeu de réponses valides partagé par les tests du questionnaire.
 */
public final class QuestionnaireTestData {

    private QuestionnaireTestData() {
    }

    public static ReponsesQuestionnaire reponsesValides() {
        return new ReponsesQuestionnaire(
                NiveauCode.BACHELIER,
                TypeBacCode.SM_A,
                new BigDecimal("14.20"),
                List.of(MatiereCode.MATHS, MatiereCode.PHYSIQUE),
                4,
                4,
                List.of(DomaineCode.DEV, DomaineCode.DATA),
                List.of(ActiviteCode.PROGRAMMER, ActiviteCode.ANALYSER),
                List.of(DomaineCode.GENIE_CIVIL),
                TypeEcoleCode.PRIVE,
                BudgetCode.DE_30K_A_60K,
                List.of(VilleCode.CASABLANCA, VilleCode.RABAT),
                MetierCode.DEVELOPPEUR,
                ApresDiplomeCode.EMPLOI,
                3,
                2,
                5,
                AlternanceCode.OUI
        );
    }
}
