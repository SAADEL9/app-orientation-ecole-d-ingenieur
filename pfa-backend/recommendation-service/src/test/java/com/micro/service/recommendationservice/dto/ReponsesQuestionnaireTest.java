package com.micro.service.recommendationservice.dto;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.micro.service.recommendationservice.support.QuestionnaireTestData;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReponsesQuestionnaireTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void deserialisation_duContratCanonique_produitDesReponsesValides() throws Exception {
        String json = """
                {
                  "niveau": "bachelier",
                  "typeBac": "sm_a",
                  "moyenne": 14.2,
                  "matieresFortes": ["maths", "physique"],
                  "niveauMaths": 4,
                  "niveauSciences": 4,
                  "domainesPreferes": ["dev", "data"],
                  "activites": ["programmer", "analyser"],
                  "domainesEviter": ["genie_civil"],
                  "typeEcole": "prive",
                  "budget": "30_60k",
                  "villes": ["Casablanca", "Rabat"],
                  "metierVise": "developpeur",
                  "apresDiplome": "emploi",
                  "international": 3,
                  "theoriePratique": 2,
                  "importanceStages": 5,
                  "alternance": "oui"
                }
                """;

        ReponsesQuestionnaire reponses = objectMapper.readValue(json, ReponsesQuestionnaire.class);

        assertThat(validator.validate(reponses)).isEmpty();
        assertThat(reponses.niveau()).isEqualTo(NiveauCode.BACHELIER);
        assertThat(reponses.typeBac()).isEqualTo(TypeBacCode.SM_A);
        assertThat(reponses.moyenne()).isEqualByComparingTo("14.2");
        assertThat(reponses.matieresFortes()).containsExactly(MatiereCode.MATHS, MatiereCode.PHYSIQUE);
        assertThat(reponses.niveauMaths()).isEqualTo(4);
        assertThat(reponses.niveauSciences()).isEqualTo(4);
        assertThat(reponses.domainesPreferes()).containsExactly(DomaineCode.DEV, DomaineCode.DATA);
        assertThat(reponses.activites()).containsExactly(ActiviteCode.PROGRAMMER, ActiviteCode.ANALYSER);
        assertThat(reponses.domainesEviter()).containsExactly(DomaineCode.GENIE_CIVIL);
        assertThat(reponses.typeEcole()).isEqualTo(TypeEcoleCode.PRIVE);
        assertThat(reponses.budget()).isEqualTo(BudgetCode.DE_30K_A_60K);
        assertThat(reponses.villes()).containsExactly(VilleCode.CASABLANCA, VilleCode.RABAT);
        assertThat(reponses.metierVise()).isEqualTo(MetierCode.DEVELOPPEUR);
        assertThat(reponses.apresDiplome()).isEqualTo(ApresDiplomeCode.EMPLOI);
        assertThat(reponses.international()).isEqualTo(3);
        assertThat(reponses.theoriePratique()).isEqualTo(2);
        assertThat(reponses.importanceStages()).isEqualTo(5);
        assertThat(reponses.alternance()).isEqualTo(AlternanceCode.OUI);
    }

    @Test
    void serialisation_utiliseLesCodesCanoniquesEtNonLesNomsDEnum() throws Exception {
        String json = objectMapper.writeValueAsString(QuestionnaireTestData.reponsesValides());
        JsonNode noeud = objectMapper.readTree(json);

        assertThat(noeud.get("niveau").asText()).isEqualTo("bachelier");
        assertThat(noeud.get("typeBac").asText()).isEqualTo("sm_a");
        assertThat(noeud.get("moyenne").decimalValue()).isEqualByComparingTo("14.20");
        assertThat(textes(noeud.get("matieresFortes"))).containsExactly("maths", "physique");
        assertThat(noeud.get("niveauMaths").asInt()).isEqualTo(4);
        assertThat(noeud.get("niveauSciences").asInt()).isEqualTo(4);
        assertThat(textes(noeud.get("domainesPreferes"))).containsExactly("dev", "data");
        assertThat(textes(noeud.get("activites"))).containsExactly("programmer", "analyser");
        assertThat(textes(noeud.get("domainesEviter"))).containsExactly("genie_civil");
        assertThat(noeud.get("typeEcole").asText()).isEqualTo("prive");
        assertThat(noeud.get("budget").asText()).isEqualTo("30_60k");
        assertThat(textes(noeud.get("villes"))).containsExactly("Casablanca", "Rabat");
        assertThat(noeud.get("metierVise").asText()).isEqualTo("developpeur");
        assertThat(noeud.get("apresDiplome").asText()).isEqualTo("emploi");
        assertThat(noeud.get("international").asInt()).isEqualTo(3);
        assertThat(noeud.get("theoriePratique").asInt()).isEqualTo(2);
        assertThat(noeud.get("importanceStages").asInt()).isEqualTo(5);
        assertThat(noeud.get("alternance").asText()).isEqualTo("oui");
        assertThat(json).doesNotContain("BACHELIER", "GENIE_CIVIL");
    }

    @Test
    void deserialisation_domainesEviterAbsentOuNul_produitUneListeVide() throws Exception {
        ObjectNode sansChamp = objectMapper.valueToTree(QuestionnaireTestData.reponsesValides());
        sansChamp.remove("domainesEviter");
        ObjectNode avecNull = objectMapper.valueToTree(QuestionnaireTestData.reponsesValides());
        avecNull.putNull("domainesEviter");

        assertThat(objectMapper.treeToValue(sansChamp, ReponsesQuestionnaire.class).domainesEviter()).isEmpty();
        assertThat(objectMapper.treeToValue(avecNull, ReponsesQuestionnaire.class).domainesEviter()).isEmpty();
    }

    @Test
    void deserialisation_villesTolereCasseEtAccentsManquants() throws Exception {
        ObjectNode noeud = objectMapper.valueToTree(QuestionnaireTestData.reponsesValides());
        noeud.putArray("villes").add("casablanca").add("Fes").add("KÉNITRA");

        ReponsesQuestionnaire reponses = objectMapper.treeToValue(noeud, ReponsesQuestionnaire.class);

        assertThat(reponses.villes()).containsExactly(VilleCode.CASABLANCA, VilleCode.FES, VilleCode.KENITRA);
    }

    @Test
    void deserialisation_codeInconnu_leveUneException() {
        ObjectNode noeud = objectMapper.valueToTree(QuestionnaireTestData.reponsesValides());
        noeud.put("typeBac", "SM A");

        assertThatThrownBy(() -> objectMapper.treeToValue(noeud, ReponsesQuestionnaire.class))
                .isInstanceOf(JsonProcessingException.class)
                .hasRootCauseInstanceOf(IllegalArgumentException.class)
                .hasRootCauseMessage("Type de bac inconnu : SM A");
    }

    @Test
    void validation_typeEcolePriveeSansBudget_echoueSurLeChampBudget() throws Exception {
        ObjectNode noeud = objectMapper.valueToTree(QuestionnaireTestData.reponsesValides());
        noeud.remove("budget");
        ReponsesQuestionnaire reponses = objectMapper.treeToValue(noeud, ReponsesQuestionnaire.class);

        Set<ConstraintViolation<ReponsesQuestionnaire>> violations = validator.validate(reponses);

        assertThat(violations)
                .extracting(violation -> violation.getPropertyPath().toString())
                .containsExactly("budget");
    }

    @Test
    void validation_typeEcoleLesDeuxSansBudget_echoueSurLeChampBudget() throws Exception {
        ObjectNode noeud = objectMapper.valueToTree(QuestionnaireTestData.reponsesValides());
        noeud.put("typeEcole", "les_deux");
        noeud.remove("budget");
        ReponsesQuestionnaire reponses = objectMapper.treeToValue(noeud, ReponsesQuestionnaire.class);

        assertThat(validator.validate(reponses))
                .extracting(violation -> violation.getPropertyPath().toString())
                .containsExactly("budget");
    }

    @Test
    void validation_typeEcolePubliqueSansBudget_estValide() throws Exception {
        ObjectNode noeud = objectMapper.valueToTree(QuestionnaireTestData.reponsesValides());
        noeud.put("typeEcole", "public");
        noeud.remove("budget");
        ReponsesQuestionnaire reponses = objectMapper.treeToValue(noeud, ReponsesQuestionnaire.class);

        assertThat(validator.validate(reponses)).isEmpty();
    }

    @Test
    void validation_partoutCombineAAutreVille_echoueSurLeChampVilles() throws Exception {
        ObjectNode noeud = objectMapper.valueToTree(QuestionnaireTestData.reponsesValides());
        noeud.putArray("villes").add("partout").add("Rabat");
        ReponsesQuestionnaire reponses = objectMapper.treeToValue(noeud, ReponsesQuestionnaire.class);

        assertThat(validator.validate(reponses))
                .extracting(violation -> violation.getPropertyPath().toString())
                .containsExactly("villes");
    }

    @Test
    void validation_partoutSeul_estValide() throws Exception {
        ObjectNode noeud = objectMapper.valueToTree(QuestionnaireTestData.reponsesValides());
        noeud.putArray("villes").add("partout");
        ReponsesQuestionnaire reponses = objectMapper.treeToValue(noeud, ReponsesQuestionnaire.class);

        assertThat(validator.validate(reponses)).isEmpty();
    }

    private static List<String> textes(JsonNode tableau) {
        List<String> valeurs = new ArrayList<>();
        tableau.forEach(element -> valeurs.add(element.asText()));
        return valeurs;
    }
}
