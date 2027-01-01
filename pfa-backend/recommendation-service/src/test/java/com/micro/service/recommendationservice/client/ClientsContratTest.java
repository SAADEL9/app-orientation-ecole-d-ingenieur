package com.micro.service.recommendationservice.client;

import com.micro.service.recommendationservice.client.dto.CategorieMatiereCode;
import com.micro.service.recommendationservice.client.dto.FiliereReferenceDto;
import com.micro.service.recommendationservice.client.dto.ProfilDto;
import com.micro.service.recommendationservice.client.dto.ResumeAcademiqueDto;
import com.micro.service.recommendationservice.client.dto.StatutEcoleCode;
import com.micro.service.recommendationservice.config.FeignConfig;
import com.micro.service.recommendationservice.dto.DomaineCode;
import feign.Client;
import feign.Feign;
import feign.Request;
import feign.Response;
import feign.codec.Decoder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.boot.http.converter.autoconfigure.ClientHttpMessageConvertersCustomizer;
import org.springframework.cloud.openfeign.support.FeignHttpMessageConverters;
import org.springframework.cloud.openfeign.support.HttpMessageConverterCustomizer;
import org.springframework.cloud.openfeign.support.SpringDecoder;
import org.springframework.cloud.openfeign.support.SpringMvcContract;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Vérifie le contrat de désérialisation des clients Feign avec le décodeur
 * Spring (convertisseurs HTTP de Boot) et un client Feign en mémoire, sans
 * réseau.
 */
class ClientsContratTest {

    private static final Decoder DECODER = decoderSpring();

    @AfterEach
    void nettoyerContexte() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void catalogue_reference_deserialiseLesDomainesLesFormationsEtLeCritere() {
        StubClient http = new StubClient().repondre(NOTRE_REFERENCE);
        SecurityContextHolder.getContext().setAuthentication(
                new JwtAuthenticationToken(jeton("jeton-etudiant")));
        CatalogueClient client = feign(CatalogueClient.class, "http://catalog-service", http);

        List<FiliereReferenceDto> filieres = client.filieresReference();

        assertThat(filieres).hasSize(1);
        FiliereReferenceDto filiere = filieres.get(0);
        assertThat(filiere.id()).isEqualTo(1L);
        assertThat(filiere.nom()).isEqualTo("Génie informatique");
        assertThat(filiere.ecole().nom()).isEqualTo("École fictive Atlas");
        assertThat(filiere.ecole().statut()).isEqualTo(StatutEcoleCode.PRIVE);
        assertThat(filiere.ecole().ville()).isEqualTo("Casablanca");
        assertThat(filiere.ecole().typeConcours()).isEqualTo("Concours");
        assertThat(filiere.ecole().fraisScolaire()).isEqualTo(45_000);
        assertThat(filiere.domaines()).containsExactly(
                DomaineCode.DEV, DomaineCode.DATA, DomaineCode.IA, DomaineCode.CYBER);
        assertThat(filiere.formations()).hasSize(1);
        var formation = filiere.formations().get(0);
        assertThat(formation.id()).isEqualTo(1L);
        assertThat(formation.niveau()).isEqualTo("Cycle ingénieur");
        assertThat(formation.duree()).isEqualTo(5);
        assertThat(formation.alternance()).isFalse();
        assertThat(formation.critere().moyenneMin()).isEqualTo(13.5);
        assertThat(formation.critere().matieresCle()).containsExactly("Mathématiques", "Physique");

        Request requete = http.derniereRequete();
        assertThat(requete.httpMethod()).isEqualTo(Request.HttpMethod.GET);
        assertThat(requete.url()).isEqualTo("http://catalog-service/catalog/filieres/reference");
        assertThat(headerAuthorization(requete)).containsExactly("Bearer jeton-etudiant");
    }

    @Test
    void profil_deserialiseLeProfilEtLeResumeAcademiqueEtPropageLeJeton() {
        SecurityContextHolder.getContext().setAuthentication(
                new JwtAuthenticationToken(jeton("jeton-profil")));
        StubClient http = new StubClient().repondre(PROFIL);
        ProfilClient client = feign(ProfilClient.class, "http://profile-service", http);

        Optional<ProfilDto> profil = client.obtenirProfil();

        assertThat(profil).isPresent();
        ProfilDto p = profil.get();
        assertThat(p.niveauEtudes()).isEqualTo("Bac");
        assertThat(p.typeBacOuDiplome()).isEqualTo("Bac sciences maths");
        assertThat(p.anneeBac()).isEqualTo(2024);
        assertThat(p.mentionBac()).isEqualTo("Très bien");
        assertThat(p.moyenneBac()).isEqualByComparingTo("16.50");
        assertThat(p.moyenneExamenRegional()).isEqualByComparingTo("15.75");
        assertThat(p.moyenneExamenNational()).isEqualByComparingTo("17.25");
        assertThat(p.moyenne()).isEqualByComparingTo("15.50");
        assertThat(p.ville()).isEqualTo("Rabat");
        assertThat(p.complet()).isTrue();
        assertThat(p.modifieLe()).isEqualTo(Instant.parse("2026-12-13T10:00:00Z"));
        Request requeteProfil = http.derniereRequete();
        assertThat(requeteProfil.url()).isEqualTo("http://profile-service/profile");
        assertThat(headerAuthorization(requeteProfil)).containsExactly("Bearer jeton-profil");

        http.repondre(RESUME);
        Optional<ResumeAcademiqueDto> resume = client.obtenirResumeAcademique();

        assertThat(resume).isPresent();
        ResumeAcademiqueDto r = resume.get();
        assertThat(r.moyenneGenerale()).isEqualByComparingTo("15.50");
        assertThat(r.moyennePremiereBac()).isEqualByComparingTo("14.80");
        assertThat(r.moyenneDeuxiemeBac()).isEqualByComparingTo("16.20");
        assertThat(r.progression()).isEqualByComparingTo("1.40");
        assertThat(r.moyennesParCategorie()).hasSize(2);
        assertThat(r.moyennesParCategorie().get(0).categorie()).isEqualTo(CategorieMatiereCode.MATHEMATIQUES);
        assertThat(r.moyennesParCategorie().get(0).moyenne()).isEqualByComparingTo("16.00");
        assertThat(r.meilleuresMatieres()).hasSize(1);
        assertThat(r.meilleuresMatieres().get(0).matiereCode()).isEqualTo("MATH");
        assertThat(r.meilleuresMatieres().get(0).matiere()).isEqualTo("Mathématiques");
        assertThat(r.meilleuresMatieres().get(0).categorie()).isEqualTo(CategorieMatiereCode.MATHEMATIQUES);
        assertThat(r.meilleuresMatieres().get(0).note()).isEqualByComparingTo("17.50");
        Request requeteResume = http.derniereRequete();
        assertThat(requeteResume.url()).isEqualTo("http://profile-service/profile/releves/resume");
        assertThat(headerAuthorization(requeteResume)).containsExactly("Bearer jeton-profil");
        assertThat(http.nombreRequetes()).isEqualTo(2);
    }

    @Test
    void sansJeton_aucunHeaderAuthorizationNEstEnvoye() {
        StubClient http = new StubClient().repondre(NOTRE_REFERENCE);
        CatalogueClient client = feign(CatalogueClient.class, "http://catalog-service", http);

        assertThat(client.filieresReference()).hasSize(1);
        assertThat(headerAuthorization(http.derniereRequete())).isNull();
    }

    private static <T> T feign(Class<T> type, String baseUrl, Client client) {
        return Feign.builder()
                .client(client)
                .contract(new SpringMvcContract())
                .decoder(DECODER)
                .requestInterceptor(new FeignConfig().propagationAuthorizationInterceptor())
                .target(type, baseUrl);
    }

    private static Decoder decoderSpring() {
        DefaultListableBeanFactory beanFactory = new DefaultListableBeanFactory();
        FeignHttpMessageConverters converters = new FeignHttpMessageConverters(
                beanFactory.getBeanProvider(ClientHttpMessageConvertersCustomizer.class),
                beanFactory.getBeanProvider(HttpMessageConverterCustomizer.class));
        beanFactory.registerSingleton("feignHttpMessageConverters", converters);
        return new SpringDecoder(beanFactory.getBeanProvider(FeignHttpMessageConverters.class));
    }

    private static List<String> headerAuthorization(Request requete) {
        for (var entree : requete.headers().entrySet()) {
            if (HttpHeaders.AUTHORIZATION.equalsIgnoreCase(entree.getKey())) {
                return new ArrayList<>(entree.getValue());
            }
        }
        return null;
    }

    private static Jwt jeton(String token) {
        return Jwt.withTokenValue(token)
                .header("alg", "RS256")
                .subject("11111111-1111-1111-1111-111111111111")
                .issuedAt(Instant.parse("2026-12-19T09:00:00Z"))
                .expiresAt(Instant.parse("2026-12-19T11:00:00Z"))
                .build();
    }

    private static final class StubClient implements Client {

        private final List<Request> requetes = new ArrayList<>();
        private String corps = "";

        StubClient repondre(String corps) {
            this.corps = corps;
            return this;
        }

        @Override
        public Response execute(Request request, Request.Options options) throws IOException {
            requetes.add(request);
            return Response.builder()
                    .status(200)
                    .reason("OK")
                    .request(request)
                    .headers(Map.of(HttpHeaders.CONTENT_TYPE, List.of(MediaType.APPLICATION_JSON_VALUE)))
                    .body(corps, StandardCharsets.UTF_8)
                    .build();
        }

        Request derniereRequete() {
            assertThat(requetes).isNotEmpty();
            return requetes.get(requetes.size() - 1);
        }

        int nombreRequetes() {
            return requetes.size();
        }
    }

    private static final String NOTRE_REFERENCE = """
            [
              {
                "id": 1,
                "nom": "Génie informatique",
                "ecole": {
                  "id": 1,
                  "nom": "École fictive Atlas",
                  "statut": "PRIVE",
                  "ville": "Casablanca",
                  "typeConcours": "Concours",
                  "fraisScolaire": 45000
                },
                "domaines": ["dev", "data", "ia", "cyber"],
                "formations": [
                  {
                    "id": 1,
                    "nom": "Cycle ingénieur",
                    "niveau": "Cycle ingénieur",
                    "duree": 5,
                    "description": "Formation d'ingénieur en informatique",
                    "critere": {
                      "moyenneMin": 13.5,
                      "matieresCle": ["Mathématiques", "Physique"]
                    },
                    "alternance": false
                  }
                ]
              }
            ]
            """;

    private static final String PROFIL = """
            {
              "niveauEtudes": "Bac",
              "typeBacOuDiplome": "Bac sciences maths",
              "anneeBac": 2024,
              "mentionBac": "Très bien",
              "moyenneBac": 16.50,
              "moyenneExamenRegional": 15.75,
              "moyenneExamenNational": 17.25,
              "moyenne": 15.50,
              "ville": "Rabat",
              "complet": true,
              "modifieLe": "2026-12-13T10:00:00Z"
            }
            """;

    private static final String RESUME = """
            {
              "moyenneGenerale": 15.50,
              "moyennePremiereBac": 14.80,
              "moyenneDeuxiemeBac": 16.20,
              "progression": 1.40,
              "moyennesParCategorie": [
                {"categorie": "MATHEMATIQUES", "moyenne": 16.00},
                {"categorie": "PHYSIQUE_CHIMIE", "moyenne": 14.25}
              ],
              "meilleuresMatieres": [
                {
                  "matiereCode": "MATH",
                  "matiere": "Mathématiques",
                  "categorie": "MATHEMATIQUES",
                  "note": 17.50
                }
              ]
            }
            """;
}
