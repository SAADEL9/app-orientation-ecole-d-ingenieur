package com.micro.service.recommendationservice.support;

import com.micro.service.recommendationservice.dto.AlternanceCode;
import com.micro.service.recommendationservice.dto.BudgetCode;
import com.micro.service.recommendationservice.dto.DomaineCode;
import com.micro.service.recommendationservice.dto.MatiereCode;
import com.micro.service.recommendationservice.dto.MetierCode;
import com.micro.service.recommendationservice.dto.ReponsesQuestionnaire;
import com.micro.service.recommendationservice.dto.TypeEcoleCode;
import com.micro.service.recommendationservice.dto.VilleCode;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 * Construit des réponses au questionnaire en ne surchargeant que les champs
 * utiles au cas de test. Les autres reprennent le jeu valide partagé.
 */
public final class ReponsesTestBuilder {

    private final ReponsesQuestionnaire base = QuestionnaireTestData.reponsesValides();
    private BigDecimal moyenne = base.moyenne();
    private List<MatiereCode> matieresFortes = base.matieresFortes();
    private List<DomaineCode> domainesPreferes = base.domainesPreferes();
    private List<DomaineCode> domainesEviter = base.domainesEviter();
    private TypeEcoleCode typeEcole = base.typeEcole();
    private BudgetCode budget = base.budget();
    private List<VilleCode> villes = base.villes();
    private MetierCode metierVise = base.metierVise();
    private AlternanceCode alternance = base.alternance();

    private ReponsesTestBuilder() {
    }

    public static ReponsesTestBuilder depart() {
        return new ReponsesTestBuilder();
    }

    public ReponsesTestBuilder moyenne(String valeur) {
        this.moyenne = new BigDecimal(valeur);
        return this;
    }

    public ReponsesTestBuilder moyenne(BigDecimal valeur) {
        this.moyenne = valeur;
        return this;
    }

    public ReponsesTestBuilder matieresFortes(MatiereCode... valeurs) {
        this.matieresFortes = List.of(valeurs);
        return this;
    }

    public ReponsesTestBuilder domainesPreferes(DomaineCode... valeurs) {
        this.domainesPreferes = List.of(valeurs);
        return this;
    }

    public ReponsesTestBuilder domainesEviter(DomaineCode... valeurs) {
        this.domainesEviter = Arrays.asList(valeurs);
        return this;
    }

    public ReponsesTestBuilder typeEcole(TypeEcoleCode valeur) {
        this.typeEcole = valeur;
        return this;
    }

    public ReponsesTestBuilder budget(BudgetCode valeur) {
        this.budget = valeur;
        return this;
    }

    public ReponsesTestBuilder villes(VilleCode... valeurs) {
        this.villes = List.of(valeurs);
        return this;
    }

    public ReponsesTestBuilder metierVise(MetierCode valeur) {
        this.metierVise = valeur;
        return this;
    }

    public ReponsesTestBuilder alternance(AlternanceCode valeur) {
        this.alternance = valeur;
        return this;
    }

    public ReponsesQuestionnaire construire() {
        return new ReponsesQuestionnaire(
                base.niveau(),
                base.typeBac(),
                moyenne,
                matieresFortes,
                base.niveauMaths(),
                base.niveauSciences(),
                domainesPreferes,
                base.activites(),
                domainesEviter,
                typeEcole,
                budget,
                villes,
                metierVise,
                base.apresDiplome(),
                base.international(),
                base.theoriePratique(),
                base.importanceStages(),
                alternance
        );
    }
}
