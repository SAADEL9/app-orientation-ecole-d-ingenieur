package com.micro.service.recommendationservice.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.micro.service.recommendationservice.config.SecurityConfig;
import com.micro.service.recommendationservice.dto.PonderationDto;
import com.micro.service.recommendationservice.dto.PonderationRequest;
import com.micro.service.recommendationservice.recommandation.Ponderation;
import com.micro.service.recommendationservice.service.PonderationService;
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

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PonderationController.class)
@Import(SecurityConfig.class)
class PonderationControllerTest {

    private static final UUID ETUDIANT = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID AUTRE = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PonderationService ponderationService;

    // --- Sécurité ------------------------------------------------------------

    @Test
    void lire_sans_jeton_renvoie_401() throws Exception {
        mockMvc.perform(get("/recommendation/ponderation"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(ponderationService);
    }

    @Test
    void enregistrer_sans_jeton_renvoie_401() throws Exception {
        mockMvc.perform(put("/recommendation/ponderation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps(requeteValide())))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(ponderationService);
    }

    @Test
    void lire_avec_admin_renvoie_403() throws Exception {
        mockMvc.perform(get("/recommendation/ponderation").with(jetonAdmin()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(ponderationService);
    }

    @Test
    void enregistrer_avec_admin_renvoie_403() throws Exception {
        mockMvc.perform(put("/recommendation/ponderation")
                        .with(jetonAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps(requeteValide())))
                .andExpect(status().isForbidden());

        verifyNoInteractions(ponderationService);
    }

    @Test
    void lire_jeton_sans_identifiant_uuid_renvoie_401() throws Exception {
        mockMvc.perform(get("/recommendation/ponderation")
                        .with(jwt()
                                .jwt(jeton -> jeton.subject("pas-un-uuid"))
                                .authorities(new SimpleGrantedAuthority("ROLE_STUDENT"))))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(ponderationService);
    }

    // --- Lecture -------------------------------------------------------------

    @Test
    void lire_renvoie_les_defauts_non_personnalises() throws Exception {
        when(ponderationService.lire(ETUDIANT))
                .thenReturn(PonderationDto.depuis(Ponderation.DEFAUTS, false));

        mockMvc.perform(get("/recommendation/ponderation").with(jetonEtudiant()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.academique").value(30))
                .andExpect(jsonPath("$.domaine").value(25))
                .andExpect(jsonPath("$.contraintes").value(20))
                .andExpect(jsonPath("$.objectifs").value(15))
                .andExpect(jsonPath("$.alternance").value(10))
                .andExpect(jsonPath("$.personnalisee").value(false))
                .andExpect(jsonPath("$.poidsEffectifs.academique").value(30.0))
                .andExpect(jsonPath("$.poidsEffectifs.domaine").value(25.0))
                .andExpect(jsonPath("$.poidsEffectifs.contraintes").value(20.0))
                .andExpect(jsonPath("$.poidsEffectifs.objectifs").value(15.0))
                .andExpect(jsonPath("$.poidsEffectifs.alternance").value(10.0));
    }

    @Test
    void lire_renvoie_les_poids_stockes_et_les_poids_effectifs_normalises() throws Exception {
        when(ponderationService.lire(ETUDIANT))
                .thenReturn(PonderationDto.depuis(new Ponderation(1, 2, 3, 4, 10), true));

        mockMvc.perform(get("/recommendation/ponderation").with(jetonEtudiant()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.academique").value(1))
                .andExpect(jsonPath("$.domaine").value(2))
                .andExpect(jsonPath("$.contraintes").value(3))
                .andExpect(jsonPath("$.objectifs").value(4))
                .andExpect(jsonPath("$.alternance").value(10))
                .andExpect(jsonPath("$.personnalisee").value(true))
                .andExpect(jsonPath("$.poidsEffectifs.academique").value(5.0))
                .andExpect(jsonPath("$.poidsEffectifs.domaine").value(10.0))
                .andExpect(jsonPath("$.poidsEffectifs.contraintes").value(15.0))
                .andExpect(jsonPath("$.poidsEffectifs.objectifs").value(20.0))
                .andExpect(jsonPath("$.poidsEffectifs.alternance").value(50.0));
    }

    // --- Enregistrement ------------------------------------------------------

    @Test
    void enregistrer_transmet_les_valeurs_et_l_identite_du_jeton() throws Exception {
        when(ponderationService.enregistrer(eq(ETUDIANT), any(PonderationRequest.class)))
                .thenReturn(PonderationDto.depuis(new Ponderation(40, 30, 20, 5, 5), true));
        Map<String, Object> corps = requeteValide();
        corps.put("userId", AUTRE.toString());

        mockMvc.perform(put("/recommendation/ponderation")
                        .with(jetonEtudiant())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps(corps)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.academique").value(40))
                .andExpect(jsonPath("$.domaine").value(30))
                .andExpect(jsonPath("$.contraintes").value(20))
                .andExpect(jsonPath("$.objectifs").value(5))
                .andExpect(jsonPath("$.alternance").value(5))
                .andExpect(jsonPath("$.personnalisee").value(true))
                .andExpect(jsonPath("$.poidsEffectifs.academique").value(40.0))
                .andExpect(jsonPath("$.poidsEffectifs.alternance").value(5.0));

        ArgumentCaptor<PonderationRequest> captor = ArgumentCaptor.forClass(PonderationRequest.class);
        verify(ponderationService).enregistrer(eq(ETUDIANT), captor.capture());
        PonderationRequest requete = captor.getValue();
        assertThat(requete.academique()).isEqualTo(40);
        assertThat(requete.domaine()).isEqualTo(30);
        assertThat(requete.contraintes()).isEqualTo(20);
        assertThat(requete.objectifs()).isEqualTo(5);
        assertThat(requete.alternance()).isEqualTo(5);
        verify(ponderationService, never()).enregistrer(eq(AUTRE), any(PonderationRequest.class));
    }

    @Test
    void enregistrer_accepte_les_bornes_0_et_100() throws Exception {
        when(ponderationService.enregistrer(eq(ETUDIANT), any(PonderationRequest.class)))
                .thenReturn(PonderationDto.depuis(new Ponderation(100, 0, 0, 0, 100), true));

        Map<String, Object> corps = requete(100, 0, 0, 0, 100);
        mockMvc.perform(put("/recommendation/ponderation")
                        .with(jetonEtudiant())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps(corps)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.academique").value(100))
                .andExpect(jsonPath("$.domaine").value(0))
                .andExpect(jsonPath("$.alternance").value(100));

        ArgumentCaptor<PonderationRequest> captor = ArgumentCaptor.forClass(PonderationRequest.class);
        verify(ponderationService).enregistrer(eq(ETUDIANT), captor.capture());
        assertThat(captor.getValue().academique()).isEqualTo(100);
        assertThat(captor.getValue().domaine()).isZero();
        assertThat(captor.getValue().alternance()).isEqualTo(100);
    }

    // --- Erreurs 400 ---------------------------------------------------------

    static Stream<Arguments> requetesInvalides() {
        return Stream.of(
                cas("académique négatif", corps -> corps.put("academique", -1), "academique"),
                cas("académique au-dessus de 100", corps -> corps.put("academique", 101), "academique"),
                cas("domaine négatif", corps -> corps.put("domaine", -1), "domaine"),
                cas("domaine au-dessus de 100", corps -> corps.put("domaine", 101), "domaine"),
                cas("contraintes négatives", corps -> corps.put("contraintes", -1), "contraintes"),
                cas("contraintes au-dessus de 100", corps -> corps.put("contraintes", 101), "contraintes"),
                cas("objectifs négatifs", corps -> corps.put("objectifs", -1), "objectifs"),
                cas("objectifs au-dessus de 100", corps -> corps.put("objectifs", 101), "objectifs"),
                cas("alternance négative", corps -> corps.put("alternance", -1), "alternance"),
                cas("alternance au-dessus de 100", corps -> corps.put("alternance", 101), "alternance"),
                cas("académique absent", corps -> corps.remove("academique"), "academique"),
                cas("domaine nul", corps -> corps.put("domaine", null), "domaine"),
                cas("corps vide", Map::clear, "academique")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("requetesInvalides")
    void enregistrer_requete_invalide_renvoie_400_ponderation_invalide(
            String libelle, Consumer<Map<String, Object>> mutation, String champ) throws Exception {
        Map<String, Object> corps = requeteValide();
        mutation.accept(corps);

        mockMvc.perform(put("/recommendation/ponderation")
                        .with(jetonEtudiant())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps(corps)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("PONDERATION_INVALIDE"))
                .andExpect(jsonPath("$.title").value("Pondération invalide"))
                .andExpect(jsonPath("$.champs['" + champ + "']").exists());

        verifyNoInteractions(ponderationService);
    }

    @Test
    void enregistrer_json_malforme_renvoie_400_ponderation_invalide() throws Exception {
        mockMvc.perform(put("/recommendation/ponderation")
                        .with(jetonEtudiant())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"academique\": 40,"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("PONDERATION_INVALIDE"))
                .andExpect(jsonPath("$.title").value("Pondération invalide"));

        verifyNoInteractions(ponderationService);
    }

    @Test
    void enregistrer_valeur_de_mauvais_type_renvoie_400_ponderation_invalide() throws Exception {
        mockMvc.perform(put("/recommendation/ponderation")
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

        verifyNoInteractions(ponderationService);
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

    private static Map<String, Object> requeteValide() {
        return requete(40, 30, 20, 5, 5);
    }

    private static Map<String, Object> requete(int academique, int domaine, int contraintes,
                                               int objectifs, int alternance) {
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("academique", academique);
        corps.put("domaine", domaine);
        corps.put("contraintes", contraintes);
        corps.put("objectifs", objectifs);
        corps.put("alternance", alternance);
        return corps;
    }

    private static String corps(Object valeur) throws JsonProcessingException {
        return OBJECT_MAPPER.writeValueAsString(valeur);
    }

    private static Arguments cas(String libelle, Consumer<Map<String, Object>> mutation, String champ) {
        return Arguments.of(libelle, mutation, champ);
    }
}
