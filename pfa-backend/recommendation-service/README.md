# recommendation-service

Microservice de **recommandation d'orientation** (US14 à US17) : stockage du
questionnaire, moteur de score déterministe, classement personnalisé des
filières avec points d'attention et conditions d'accès, et pondérations
personnelles par compte.

- **Port** : `8084`
- **Base** : PostgreSQL `recommendation_db` (utilisateur `recommendation`)
- **Découverte** : Eureka (`recommendation-service`)
- **Accès via la gateway** : `http://localhost:8080/api/recommendation/...`
- **Swagger** : `http://localhost:8084/swagger-ui.html`

## Stack

Java 21, Spring Boot 4.2, Spring Cloud OpenFeign + Resilience4j, Spring Security
OAuth2 Resource Server (JWT validé via le JWKS de `auth-service`), Spring Data
JPA / Hibernate, PostgreSQL 16, Lombok, springdoc-openapi, JUnit 5, Mockito,
AssertJ.

## Configuration

Principaux réglages (`src/main/resources/application.yml`) :

| Réglage | Valeur par défaut | Rôle |
|---|---|---|
| `server.port` | `8084` | Port HTTP |
| `spring.datasource.url` | `jdbc:postgresql://localhost:5432/recommendation_db` | Base du service (surchargée par Compose) |
| `spring.jpa.hibernate.ddl-auto` | `update` | Schéma créé/mis à jour par Hibernate (développement) |
| `spring.security.oauth2.resourceserver.jwt.jwk-set-uri` | `${AUTH_JWKS_URI:http://localhost:8081/.well-known/jwks.json}` | Clés publiques pour valider les jetons |
| `eureka.client.service-url.defaultZone` | `http://localhost:8761/eureka` | Annuaire Eureka |
| `spring.cloud.openfeign.circuitbreaker.enabled` | `true` | Circuit breaker sur les clients Feign |
| `spring.cloud.circuitbreaker.resilience4j.disable-thread-pool` | `true` | Appels sur le thread appelant (contexte de sécurité conservé) |

Défauts techniques :

- délais Feign : **2 s** de connexion, **3 s** de lecture (`FeignConfig`) ;
- le jeton du requérant est propagé aux appels Feign (`catalog-service`,
  `profile-service`) ;
- en cas d'échec de `catalog-service`, le repli lève
  `CatalogueIndisponibleException` → **503 `CATALOGUE_INDISPONIBLE`** ;
- en cas d'échec de `profile-service`, le classement continue avec la moyenne
  déclarée dans le questionnaire (`profilUtilise=false`, point d'attention
  `PROFIL_INDISPONIBLE`).

## Démarrage local

Prérequis : PostgreSQL sur `localhost:5432` avec `recommendation_db` (le plus
simple : `docker compose up -d postgres` à la racine du dépôt) et
`auth-service` joignable pour le JWKS.

```bash
cd pfa-backend/recommendation-service
./mvnw spring-boot:run
```

## API

Base : `/recommendation` (via la gateway : `/api/recommendation`). Tous les
endpoints exigent un jeton valide ; l'identité du compte vient du jeton
(`sub`), jamais du corps. Les endpoints étudiants (`questionnaire`,
`pondération`, `recommandations`) exigent le rôle `STUDENT` ; les statistiques
exigent `ADMIN`. Un jeton `ADMIN` sur un endpoint étudiant reçoit `403`.

| Endpoint | Réponse | Rôle |
|---|---|---|
| `POST /recommendation/questionnaire` | `201` `QuestionnaireSubmissionResponse` | `STUDENT` - enregistrer une soumission (contrat v2) |
| `GET /recommendation/questionnaire/derniere` | `200` `DerniereSoumissionResponse` | `STUDENT` - dernière soumission (`404` `QUESTIONNAIRE_ABSENT` si aucune) |
| `GET /recommendation/recommandations?page=0&size=20` | `200` `RecommandationResponse` | `STUDENT` - classement paginé avec les pondérations enregistrées |
| `POST /recommendation/recommandations/apercu?page=0&size=20` | `200` `RecommandationResponse` | `STUDENT` - même classement avec cinq poids dans le corps, sans lecture ni écriture |
| `GET /recommendation/ponderation` | `200` `PonderationDto` | `STUDENT` - poids du compte (défauts 30/25/20/15/10 sans ligne) |
| `PUT /recommendation/ponderation` | `200` `PonderationDto` | `STUDENT` - enregistrer les cinq poids (idempotent, une ligne par compte) |
| `GET /recommendation/admin/statistiques` | `200` `StatistiquesRecommandationDto` | `ADMIN` - compteurs agrégés de l'activité |

Pagination : `page ≥ 0`, `size` entre `1` et `50` (défaut `page=0`, `size=20`).
Les rangs sont globaux et attribués **avant** pagination.

`GET /recommendation/admin/statistiques` (réservé au rôle `ADMIN`) renvoie
uniquement des compteurs, sans donnée personnelle ni détail de réponse :
`{ totalSoumissions, utilisateursAyantSoumis, soumissions7Jours, soumissions30Jours, ponderationsPersonnalisees, derniereSoumission }`
(`derniereSoumission` : date ISO 8601 ou `null` ; seuils de 7 et 30 jours
calculés à partir de l'instant courant côté service).

Le claim `roles` est converti en autorités `ROLE_*` par `SecurityConfig`
(`@EnableMethodSecurity`) : un jeton absent renvoie `401`, un jeton `STUDENT`
sur `/recommendation/admin/**` reçoit `403` (y compris via
`GlobalExceptionHandler`, qui traduit `AccessDeniedException` en `ProblemDetail`
`403`), et un jeton `ADMIN` sur `/recommendation/{questionnaire,ponderation,recommandations}/**`
reçoit `403` au niveau HTTP. Exemple via la gateway :

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@example.com","password":"ChangeMe123!"}' | jq -r .accessToken)
curl -s http://localhost:8080/api/recommendation/admin/statistiques \
  -H "Authorization: Bearer $TOKEN"
```

### Erreurs (`ProblemDetail`, RFC 9457)

Toutes les erreurs utilisateur renvoient un `ProblemDetail` avec une propriété
d'extension `code` et, si pertinent, `champs` (messages par champ) :

| HTTP | `code` | Cas |
|---|---|---|
| `400` | `QUESTIONNAIRE_INVALIDE` | Champ manquant ou hors bornes, code inconnu, incohérence, JSON malformé, valeur de mauvais type |
| `400` | `PONDERATION_INVALIDE` | Poids absent, hors `0–100`, valeur de mauvais type, JSON malformé |
| `400` | `PAGINATION_INVALIDE` | `page < 0`, `size` hors `1–50`, `page`/`size` non entier |
| `400` | `PARAMETRE_INVALIDE` | Paramètre de requête invalide hors pagination |
| `401` | - | Jeton absent, invalide, ou `sub` non UUID |
| `403` | - | Rôle insuffisant (`STUDENT` requis sur `/recommendation/{questionnaire,ponderation,recommandations}/**`, `ADMIN` sur `/recommendation/admin/**`) |
| `404` | `QUESTIONNAIRE_ABSENT` | Aucun questionnaire pour le compte |
| `503` | `CATALOGUE_INDISPONIBLE` | Référentiel du catalogue injoignable |

## Contrat questionnaire — version 2

`POST /recommendation/questionnaire` attend un objet **plat** :
`{ "answers": { ... } }`. La version `2` est stockée avec la soumission ; une
soumission antérieure sans version est relue en version `1`.

| Champ | Type | Contraintes |
|---|---|---|
| `niveau` | code | `2bac`, `bachelier` |
| `typeBac` | code | `sm_a`, `sm_b`, `pc`, `svt`, `ste`, `stm`, `economie`, `autre` |
| `moyenne` | décimal | `0–20`, au plus 2 décimales |
| `matieresFortes` | liste de codes | 1 à 3 : `maths`, `physique`, `chimie`, `svt`, `informatique`, `sciences_ingenieur`, `langues` |
| `niveauMaths`, `niveauSciences` | entier | `1–5` |
| `domainesPreferes` | liste de codes | 1 à 3 : `ia`, `data`, `dev`, `cyber`, `telecoms`, `genie_civil`, `mecanique`, `electrique`, `energie`, `industriel`, `biomedical` |
| `activites` | liste de codes | au moins 1 : `programmer`, `construire`, `analyser`, `organiser`, `experimenter` |
| `domainesEviter` | liste de codes | 0 à 3 (mêmes codes que les domaines) |
| `typeEcole` | code | `public`, `prive`, `les_deux` |
| `budget` | code | `moins_30k`, `30_60k`, `60_90k`, `plus_90k` ; obligatoire si `typeEcole` ≠ `public` |
| `villes` | liste de codes | au moins 1 : `Casablanca`, `Rabat`, `Marrakech`, `Fès`, `Meknès`, `Tanger`, `Agadir`, `Oujda`, `Kénitra`, `El Jadida`, `Settat`, `partout` ; `partout` est exclusif |
| `metierVise` | code | `developpeur`, `data_scientist`, `cyber`, `reseaux`, `civil`, `mecanique`, `industriel`, `energie`, `inconnu` |
| `apresDiplome` | code | `emploi`, `entrepreneuriat`, `recherche`, `poursuite_etudes` |
| `international`, `theoriePratique`, `importanceStages` | entier | `1–5` |
| `alternance` | code | `oui`, `non`, `peu_importe` |

Les codes sont **stables et non accentués** (sauf les noms de villes du
catalogue) ; les libellés français ne sont jamais envoyés à l'API.

## Moteur de score

Le moteur (`recommandation/MoteurRecommandation`) est **pur et déterministe** :
sans Spring, réseau, horloge ni aléatoire. Pour chaque filière, chaque
formation est évaluée ; seule la formation au meilleur score est retenue
(départage : score, sous-score académique, admissibilité, id puis nom de la
formation). Une filière produit donc exactement une ligne.

### Pondérations

Cinq poids entiers `0–100` : `academique`, `domaine`, `contraintes`,
`objectifs`, `alternance`. Défauts : **30 / 25 / 20 / 15 / 10**.

Les poids ne sont jamais utilisés bruts : ils sont normalisés en poids
effectifs dont la somme vaut 100 :
`poidsEffectif_i = poids_i / Σpoids × 100`, arrondi `HALF_UP` à 4 décimales.
Une somme nulle revient aux défauts. `personnalisee` vaut `true` dès qu'une
ligne existe pour le compte (ou pour un aperçu).

### Sous-scores (0–100)

- **Académique** : seuil absent → `60` (admissible, neutre). Seuil atteint :
  `base = 70 + 30 × min(1, (moyenne − seuil) / max(0,01, 20 − seuil))`. Seuil
  non atteint : `base = 70 × moyenne / seuil`. Couverture des matières clés :
  `|clés ∩ matières fortes| / |clés|` (1 si aucune clé).
  `sousScore = round(0,75 × base + 0,25 × 100 × couverture)`. Les matières
  fortes viennent du questionnaire et du relevé (notes ≥ 12). Une filière sans
  formation reçoit `60` avec `admissible=false`.
- **Domaine** : match au rang 1/2/3 des domaines préférés → `100` / `75` / `50` ;
  sinon domaine à éviter → `0` ; sinon `20`. Un domaine à la fois préféré et à
  éviter garde le score du match avec un point d'attention `INFO`.
- **Contraintes** : `round(0,4 × ville + 0,4 × budget + 0,2 × type)`.
  Ville : `100` si `partout` ou ville acceptée, sinon `0`. Budget : `100` si
  frais ≤ plafond (`30 000` / `60 000` / `90 000` / ∞), sinon
  `100 × max(0, 1 − (frais − plafond) / plafond)` ; non applicable → `100`.
  Type : `100` si correspondance ou `les_deux`, sinon `30`.
- **Objectifs** : métier `inconnu` → `60` ; domaines cibles du métier
  (`developpeur` → `dev`, `data_scientist` → `data`/`ia`, `cyber` → `cyber`,
  `reseaux` → `telecoms`, `civil` → `genie_civil`, etc.) présents dans la
  filière → `100` ; sinon domaine préféré partagé → `60` ; sinon `25`.
- **Alternance** : `oui` → `100` si une formation est en alternance, sinon
  `30` ; `non` → `100` si aucune formation en alternance, sinon `70` ;
  `peu_importe` → `80` ; absent → `60`.

### Score final et tri

`score = round(Σ(poidsEffectif_i × sousScore_i) / 100)`, borné à `0–100`.
Chaque critère expose sa contribution arrondie (`poidsEffectif × sousScore / 100`)
et une explication en français.

Tri du classement : **admissibles d'abord**, puis score décroissant, sous-score
académique décroissant, nom de filière (insensible à la casse), identifiant.
Critères non évaluables faute de données catalogue : `theoriePratique`,
`importanceStages`, `apresDiplome`, `international`.

### Points d'attention

Dédupliqués par cause puis triés par gravité (`BLOQUANT` > `ATTENTION` > `INFO`).

| Code | Gravité | Déclencheur |
|---|---|---|
| `MOYENNE_SOUS_SEUIL` | `BLOQUANT` | Moyenne effective < seuil de la formation retenue |
| `MATIERE_CLE_NON_MISE_EN_AVANT` | `ATTENTION` | Une matière clé de la formation n'est pas couverte par les matières fortes |
| `DOMAINE_A_EVITER` | `ATTENTION` (ou `INFO` en conflit avec un domaine préféré) | Filière dans un domaine à éviter |
| `BUDGET_DEPASSE` | `ATTENTION` | Frais > plafond du budget déclaré |
| `VILLE_NON_SOUHAITEE` | `ATTENTION` | Ville de l'école non acceptée (hors `partout`) |
| `TYPE_ECOLE_DIFFERENT` | `INFO` | Statut de l'école différent du type souhaité |
| `ADMISSION_SUR_CONCOURS` | `INFO` | École à admission sur concours |
| `ALTERNANCE_NON_DISPONIBLE` | `INFO` | Alternance souhaitée mais aucune formation en alternance |
| `PROFIL_ACADEMIQUE_INCOMPLET` | `INFO` | Profil présent mais incomplet ou sans moyenne |
| `PROFIL_INDISPONIBLE` | `INFO` | `profile-service` indisponible, moyenne déclarée utilisée |

### Conditions d'accès

Chaque ligne expose `conditionsAcces` : moyenne minimale, matières clés, type
de concours, frais scolaires, statut, ville, niveau et durée de la formation
retenue (champs nuls si la filière n'a pas de formation).

## Logs

- `INFO` à chaque calcul : `userId`, `mode` (`classement`/`apercu`), nombre de
  filières, `page`, `size`, durée en millisecondes.
- `WARN` sur dégradation : `profile-service` indisponible (repli sur la moyenne
  déclarée), relevé académique indisponible, `catalog-service` indisponible.
- `ERROR` uniquement sur erreur interne non gérée.

## Tests

```bash
cd pfa-backend/recommendation-service
./mvnw test
```

Les tests sont sans réseau ni Docker : moteur en JUnit pur, services avec mocks
Mockito, contrôleurs en `@WebMvcTest`, clients Feign avec mocks HTTP et replis
vérifiés.
