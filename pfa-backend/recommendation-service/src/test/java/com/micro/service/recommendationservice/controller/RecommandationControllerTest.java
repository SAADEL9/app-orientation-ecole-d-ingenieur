package com.micro.service.recommendationservice.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.micro.service.recommendationservice.client.dto.CritereDto;
import com.micro.service.recommendationservice.client.dto.EcoleDto;
import com.micro.service.recommendationservice.client.dto.FormationDto;
import com.micro.service.recommendationservice.client.dto.StatutEcoleCode;
import com.micro.service.recommendationservice.config.SecurityConfig;
import com.micro.service.recommendationservice.dto.ConditionsAccesDto;
import com.micro.service.recommendationservice.dto.DomaineCode;
import com.micro.service.recommendationservice.dto.FormationRecommandeeDto;
import com.micro.service.recommendationservice.dto.PointAttentionDto;
import com.micro.service.recommendationservice.dto.PonderationDto;
import com.micro.service.recommendationservice.dto.PonderationRequest;
import com.micro.service.recommendationservice.dto.RecommandationFiliereDto;
import com.micro.service.recommendationservice.dto.RecommandationResponse;
import com.micro.service.recommendationservice.exception.CatalogueIndisponibleException;
import com.micro.service.recommendationservice.exception.PaginationInvalideException;
import com.micro.service.recommendationservice.exception.QuestionnaireAbsentException;
import com.micro.service.recommendationservice.recommandation.CritereScore;
import com.micro.service.recommendationservice.recommandation.MoteurRecommandation;
import com.micro.service.recommendationservice.recommandation.PointAttention;
import com.micro.service.recommendationservice.recommandation.Ponderation;
import com.micro.service.recommendationservice.service.RecommandationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RecommandationController.class)
@Import(SecurityConfig.class)
class RecommandationControllerTest {

    private static final UUID ETUDIANT = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID AUTRE = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final Instant CALCULE_LE = Instant.parse("2026-12-19T10:00:00Z");
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RecommandationService recommandationService;

    // --- Sécurité ------------------------------------------------------------

    @Test
    void classer_sansJeton_renvoie401() throws Exception {
        mockMvc.perform(get("/recommendation/recommandations"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(recommandationService);
    }

    @Test
    void apercu_sansJeton_renvoie401() throws Exception {
        mockMvc.perform(post("/recommendation/recommandations/apercu")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps(ponderationValide())))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(recommandationService);
    }

    @Test
    void classer_avecAdmin_renvoie403() throws Exception {
        mockMvc.perform(get("/recommendation/recommandations").with(jetonAdmin()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(recommandationService);
    }

    @Test
    void apercu_avecAdmin_renvoie403() throws Exception {
        mockMvc.perform(post("/recommendation/recommandations/apercu")
                        .with(jetonAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps(ponderationValide())))
                .andExpect(status().isForbidden());

        verifyNoInteractions(recommandationService);
    }

    @Test
    void classer_jetonSansIdentifiantUuid_renvoie401() throws Exception {
        mockMvc.perform(get("/recommendation/recommandations")
                        .with(jwt()
                                .jwt(jeton -> jeton.subject("pas-un-uuid"))
                                .authorities(new SimpleGrantedAuthority("ROLE_STUDENT"))))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(recommandationService);
    }

    @Test
    void apercu_jetonSansIdentifiantUuid_renvoie401() throws Exception {
        mockMvc.perform(post("/recommendation/recommandations/apercu")
                        .with(jwt()
                                .jwt(jeton -> jeton.subject("pas-un-uuid"))
                                .authorities(new SimpleGrantedAuthority("ROLE_STUDENT")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps(ponderationValide())))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(recommandationService);
    }

    // --- Classement (GET) ----------------------------------------------------

    @Test
    void classer_renvoieLaPageParDefautEtLeContratComplet() throws Exception {
        when(recommandationService.recommander(ETUDIANT, 0, 20))
                .thenReturn(reponse(0, 20, PonderationDto.depuis(Ponderation.DEFAUTS, false)));

        mockMvc.perform(get("/recommendation/recommandations").with(jetonEtudiant()))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.calculeLe").value("2026-12-19T10:00:00Z"))
                .andExpect(jsonPath("$.profilUtilise").value(true))
                .andExpect(jsonPath("$.ponderation.academique").value(30))
                .andExpect(jsonPath("$.ponderation.domaine").value(25))
                .andExpect(jsonPath("$.ponderation.contraintes").value(20))
                .andExpect(jsonPath("$.ponderation.objectifs").value(15))
                .andExpect(jsonPath("$.ponderation.alternance").value(10))
                .andExpect(jsonPath("$.ponderation.personnalisee").value(false))
                .andExpect(jsonPath("$.ponderation.poidsEffectifs.academique").value(30.0))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.total").value(9))
                .andExpect(jsonPath("$.items[0].rang").value(6))
                .andExpect(jsonPath("$.items[0].filiereId").value(1))
                .andExpect(jsonPath("$.items[0].filiereNom").value("Génie informatique"))
                .andExpect(jsonPath("$.items[0].ecole.id").value(1))
                .andExpect(jsonPath("$.items[0].ecole.nom").value("École Atlas"))
                .andExpect(jsonPath("$.items[0].ecole.statut").value("PRIVE"))
                .andExpect(jsonPath("$.items[0].ecole.ville").value("Casablanca"))
                .andExpect(jsonPath("$.items[0].ecole.typeConcours").value("Concours"))
                .andExpect(jsonPath("$.items[0].ecole.fraisScolaire").value(45_000))
                .andExpect(jsonPath("$.items[0].domaines[0]").value("dev"))
                .andExpect(jsonPath("$.items[0].domaines[1]").value("data"))
                .andExpect(jsonPath("$.items[0].formation.id").value(11))
                .andExpect(jsonPath("$.items[0].formation.nom").value("Formation A"))
                .andExpect(jsonPath("$.items[0].formation.niveau").value("Cycle ingénieur"))
                .andExpect(jsonPath("$.items[0].formation.duree").value(5))
                .andExpect(jsonPath("$.items[0].formation.alternance").value(false))
                .andExpect(jsonPath("$.items[0].score").value(78))
                .andExpect(jsonPath("$.items[0].admissible").value(true))
                .andExpect(jsonPath("$.items[0].conditionsAcces.moyenneMin").value(13.0))
                .andExpect(jsonPath("$.items[0].conditionsAcces.matieresCle[0]").value("Mathématiques"))
                .andExpect(jsonPath("$.items[0].conditionsAcces.typeConcours").value("Concours"))
                .andExpect(jsonPath("$.items[0].conditionsAcces.fraisScolaire").value(45_000))
                .andExpect(jsonPath("$.items[0].conditionsAcces.statut").value("PRIVE"))
                .andExpect(jsonPath("$.items[0].conditionsAcces.ville").value("Casablanca"))
                .andExpect(jsonPath("$.items[0].conditionsAcces.niveau").value("Cycle ingénieur"))
                .andExpect(jsonPath("$.items[0].conditionsAcces.duree").value(5))
                .andExpect(jsonPath("$.items[0].criteres[0].cle").value("academique"))
                .andExpect(jsonPath("$.items[0].criteres[0].libelle").value("Adéquation académique"))
                .andExpect(jsonPath("$.items[0].criteres[0].poids").value(30))
                .andExpect(jsonPath("$.items[0].criteres[0].poidsEffectif").value(30.0))
                .andExpect(jsonPath("$.items[0].criteres[0].sousScore").value(82))
                .andExpect(jsonPath("$.items[0].criteres[0].contribution").value(25))
                .andExpect(jsonPath("$.items[0].criteres[0].explication").value("Explication académique"))
                .andExpect(jsonPath("$.items[0].pointsAttention[0].code").value("DOMAINE_A_EVITER"))
                .andExpect(jsonPath("$.items[0].pointsAttention[0].gravite").value("INFO"))
                .andExpect(jsonPath("$.items[0].pointsAttention[0].message").value("Message d'attention"))
                .andExpect(jsonPath("$.criteresNonEvaluables.length()").value(4))
                .andExpect(jsonPath("$.criteresNonEvaluables[0].cle").value("theoriePratique"))
                .andExpect(jsonPath("$.criteresNonEvaluables[0].raison")
                        .value("Aucune donnée équivalente au catalogue"));

        verify(recommandationService).recommander(ETUDIANT, 0, 20);
    }

    @Test
    void classer_transmetPageEtSize() throws Exception {
        when(recommandationService.recommander(ETUDIANT, 1, 5))
                .thenReturn(reponse(1, 5, PonderationDto.depuis(Ponderation.DEFAUTS, false)));

        mockMvc.perform(get("/recommendation/recommandations")
                        .with(jetonEtudiant())
                        .param("page", "1")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.total").value(9))
                .andExpect(jsonPath("$.items[0].rang").value(6));

        verify(recommandationService).recommander(ETUDIANT, 1, 5);
    }

    @Test
    void classer_paginationInvalide_renvoie400PaginationInvalide() throws Exception {
        when(recommandationService.recommander(ETUDIANT, -1, 20))
                .thenThrow(new PaginationInvalideException(
                        "Le numéro de page doit être supérieur ou égal à 0"));

        mockMvc.perform(get("/recommendation/recommandations")
                        .with(jetonEtudiant())
                        .param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("PAGINATION_INVALIDE"))
                .andExpect(jsonPath("$.title").value("Pagination invalide"))
                .andExpect(jsonPath("$.detail").value("Le numéro de page doit être supérieur ou égal à 0"));
    }

    @Test
    void classer_sizeHorsBornes_renvoie400PaginationInvalide() throws Exception {
        when(recommandationService.recommander(ETUDIANT, 0, 51))
                .thenThrow(new PaginationInvalideException(
                        "La taille de page doit être comprise entre 1 et 50"));

        mockMvc.perform(get("/recommendation/recommandations")
                        .with(jetonEtudiant())
                        .param("size", "51"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("PAGINATION_INVALIDE"))
                .andExpect(jsonPath("$.title").value("Pagination invalide"))
                .andExpect(jsonPath("$.detail").value("La taille de page doit être comprise entre 1 et 50"));
    }

    @Test
    void classer_pageNonEntiere_renvoie400PaginationInvalide() throws Exception {
        mockMvc.perform(get("/recommendation/recommandations")
                        .with(jetonEtudiant())
                        .param("page", "une"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("PAGINATION_INVALIDE"))
                .andExpect(jsonPath("$.title").value("Pagination invalide"))
                .andExpect(jsonPath("$.detail").value("Le paramètre page doit être un entier"));

        verifyNoInteractions(recommandationService);
    }

    @Test
    void classer_sansQuestionnaire_renvoie404QuestionnaireAbsent() throws Exception {
        when(recommandationService.recommander(ETUDIANT, 0, 20))
                .thenThrow(new QuestionnaireAbsentException(
                        "Aucun questionnaire n'a été enregistré pour ce compte"));

        mockMvc.perform(get("/recommendation/recommandations").with(jetonEtudiant()))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("QUESTIONNAIRE_ABSENT"))
                .andExpect(jsonPath("$.title").value("Questionnaire absent"))
                .andExpect(jsonPath("$.detail").value("Aucun questionnaire n'a été enregistré pour ce compte"));
    }

    @Test
    void classer_catalogueIndisponible_renvoie503CatalogueIndisponible() throws Exception {
        when(recommandationService.recommander(ETUDIANT, 0, 20))
                .thenThrow(new CatalogueIndisponibleException(new IllegalStateException("catalog down")));

        mockMvc.perform(get("/recommendation/recommandations").with(jetonEtudiant()))
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("CATALOGUE_INDISPONIBLE"))
                .andExpect(jsonPath("$.title").value("Catalogue indisponible"))
                .andExpect(jsonPath("$.detail").value(CatalogueIndisponibleException.MESSAGE_PAR_DEFAUT));
    }

    // --- Aperçu (POST) -------------------------------------------------------

    @Test
    void apercu_transmetLaPonderationEtIgnoreLIdentifiantDuCorps() throws Exception {
        when(recommandationService.apercu(eq(ETUDIANT), eq(0), eq(20), any(PonderationRequest.class)))
                .thenReturn(reponse(0, 20,
                        PonderationDto.depuis(new Ponderation(40, 30, 20, 5, 5), true)));
        Map<String, Object> corps = ponderationValide();
        corps.put("userId", AUTRE.toString());

        mockMvc.perform(post("/recommendation/recommandations/apercu")
                        .with(jetonEtudiant())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps(corps)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ponderation.academique").value(40))
                .andExpect(jsonPath("$.ponderation.domaine").value(30))
                .andExpect(jsonPath("$.ponderation.personnalisee").value(true))
                .andExpect(jsonPath("$.ponderation.poidsEffectifs.alternance").value(5.0))
                .andExpect(jsonPath("$.items[0].rang").value(6));

        ArgumentCaptor<PonderationRequest> captor = ArgumentCaptor.forClass(PonderationRequest.class);
        verify(recommandationService).apercu(eq(ETUDIANT), eq(0), eq(20), captor.capture());
        PonderationRequest requete = captor.getValue();
        assertThat(requete.academique()).isEqualTo(40);
        assertThat(requete.domaine()).isEqualTo(30);
        assertThat(requete.contraintes()).isEqualTo(20);
        assertThat(requete.objectifs()).isEqualTo(5);
        assertThat(requete.alternance()).isEqualTo(5);
        verify(recommandationService, never()).apercu(eq(AUTRE), anyInt(), anyInt(),
                any(PonderationRequest.class));
    }

    @Test
    void apercu_transmetPageEtSize() throws Exception {
        when(recommandationService.apercu(eq(ETUDIANT), eq(1), eq(5), any(PonderationRequest.class)))
                .thenReturn(reponse(1, 5,
                        PonderationDto.depuis(new Ponderation(40, 30, 20, 5, 5), true)));

        mockMvc.perform(post("/recommendation/recommandations/apercu")
                        .with(jetonEtudiant())
                        .param("page", "1")
                        .param("size", "5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps(ponderationValide())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(5));

        verify(recommandationService).apercu(eq(ETUDIANT), eq(1), eq(5), any(PonderationRequest.class));
    }

    static Stream<Arguments> ponderationsInvalides() {
        return Stream.of(
                cas("académique absent", corps -> corps.remove("academique"), "academique"),
                cas("académique négatif", corps -> corps.put("academique", -1), "academique"),
                cas("domaine au-dessus de 100", corps -> corps.put("domaine", 101), "domaine"),
                cas("contraintes négatives", corps -> corps.put("contraintes", -1), "contraintes"),
                cas("objectifs nuls", corps -> corps.put("objectifs", null), "objectifs"),
                cas("alternance au-dessus de 100", corps -> corps.put("alternance", 101), "alternance"),
                cas("corps vide", Map::clear, "academique")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("ponderationsInvalides")
    void apercu_ponderationInvalide_renvoie400PonderationInvalide(
            String libelle, Consumer<Map<String, Object>> mutation, String champ) throws Exception {
        Map<String, Object> corps = ponderationValide();
        mutation.accept(corps);

        mockMvc.perform(post("/recommendation/recommandations/apercu")
                        .with(jetonEtudiant())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps(corps)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("PONDERATION_INVALIDE"))
                .andExpect(jsonPath("$.title").value("Pondération invalide"))
                .andExpect(jsonPath("$.champs['" + champ + "']").exists());

        verifyNoInteractions(recommandationService);
    }

    @Test
    void apercu_jsonMalforme_renvoie400PonderationInvalide() throws Exception {
        mockMvc.perform(post("/recommendation/recommandations/apercu")
                        .with(jetonEtudiant())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"academique\": 40,"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("PONDERATION_INVALIDE"))
                .andExpect(jsonPath("$.title").value("Pondération invalide"));

        verifyNoInteractions(recommandationService);
    }

    @Test
    void apercu_valeurDeMauvaisType_renvoie400PonderationInvalide() throws Exception {
        mockMvc.perform(post("/recommendation/recommandations/apercu")
                        .with(jetonEtudiant())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"academique": "beaucoup", "domaine": 25, "contraintes": 20,
                                 "objectifs": 15, "alternance": 10}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("PONDERATION_INVALIDE"))
                .andExpect(jsonPath("$.title").value("Pondération invalide"))
                .andExpect(jsonPath("$.champs['academique']").exists());

        verifyNoInteractions(recommandationService);
    }

    @Test
    void apercu_sansQuestionnaire_renvoie404QuestionnaireAbsent() throws Exception {
        when(recommandationService.apercu(eq(ETUDIANT), eq(0), eq(20), any(PonderationRequest.class)))
                .thenThrow(new QuestionnaireAbsentException(
                        "Aucun questionnaire n'a été enregistré pour ce compte"));

        mockMvc.perform(post("/recommendation/recommandations/apercu")
                        .with(jetonEtudiant())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps(ponderationValide())))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("QUESTIONNAIRE_ABSENT"));
    }

    @Test
    void apercu_catalogueIndisponible_renvoie503CatalogueIndisponible() throws Exception {
        when(recommandationService.apercu(eq(ETUDIANT), eq(0), eq(20), any(PonderationRequest.class)))
                .thenThrow(new CatalogueIndisponibleException(new IllegalStateException("catalog down")));

        mockMvc.perform(post("/recommendation/recommandations/apercu")
                        .with(jetonEtudiant())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps(ponderationValide())))
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("CATALOGUE_INDISPONIBLE"));
    }

    @Test
    void apercu_paginationInvalide_renvoie400PaginationInvalide() throws Exception {
        when(recommandationService.apercu(eq(ETUDIANT), eq(-1), eq(20), any(PonderationRequest.class)))
                .thenThrow(new PaginationInvalideException(
                        "Le numéro de page doit être supérieur ou égal à 0"));

        mockMvc.perform(post("/recommendation/recommandations/apercu")
                        .with(jetonEtudiant())
                        .param("page", "-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps(ponderationValide())))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("PAGINATION_INVALIDE"))
                .andExpect(jsonPath("$.title").value("Pagination invalide"));
    }

    // --- Outils --------------------------------------------------------------

    private static org.springframework.test.web.servlet.request.RequestPostProcessor jetonEtudiant() {
        return jwt()
                .jwt(jeton -> jeton.subject(ETUDIANT.toString()))
                .authorities(new SimpleGrantedAuthority("ROLE_STUDENT"));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor jetonAdmin() {
        return jwt()
                .jwt(jeton -> jeton.subject("99999999-9999-9999-9999-999999999999"))
                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }

    private static RecommandationResponse reponse(int page, int size, PonderationDto ponderation) {
        EcoleDto ecole = new EcoleDto(1L, "École Atlas", StatutEcoleCode.PRIVE, "Casablanca",
                "Concours", 45_000);
        FormationDto formation = new FormationDto(11L, "Formation A", "Cycle ingénieur", 5,
                "Description", new CritereDto(13.0, List.of("Mathématiques")), false);
        RecommandationFiliereDto ligne = new RecommandationFiliereDto(
                6,
                1L,
                "Génie informatique",
                ecole,
                List.of(DomaineCode.DEV, DomaineCode.DATA),
                new FormationRecommandeeDto(formation.id(), formation.nom(), formation.niveau(),
                        formation.duree(), formation.alternance()),
                78,
                true,
                new ConditionsAccesDto(13.0, List.of("Mathématiques"), "Concours", 45_000,
                        StatutEcoleCode.PRIVE, "Casablanca", "Cycle ingénieur", 5),
                List.of(new CritereScore("academique", "Adéquation académique", 30,
                        new BigDecimal("30.0000"), 82, 25, "Explication académique")),
                List.of(new PointAttentionDto("DOMAINE_A_EVITER", PointAttention.Gravite.INFO,
                        "Message d'attention"))
        );
        return new RecommandationResponse(
                CALCULE_LE,
                true,
                ponderation,
                page,
                size,
                9,
                List.of(ligne),
                MoteurRecommandation.criteresNonEvaluables()
        );
    }

    private static Map<String, Object> ponderationValide() {
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("academique", 40);
        corps.put("domaine", 30);
        corps.put("contraintes", 20);
        corps.put("objectifs", 5);
        corps.put("alternance", 5);
        return corps;
    }

    private static String corps(Object valeur) throws JsonProcessingException {
        return OBJECT_MAPPER.writeValueAsString(valeur);
    }

    private static Arguments cas(String libelle, Consumer<Map<String, Object>> mutation, String champ) {
        return Arguments.of(libelle, mutation, champ);
    }
}
