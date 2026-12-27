# catalog-service

Microservice de **consultation du catalogue** des écoles d'ingénieurs et des
filières (RF6 à RF10) : listes paginées et filtrables, fiches détaillées et
comparaison de 2 à 3 éléments.

- **Port** : `8082`
- **Base** : PostgreSQL `catalog_db` (utilisateur `catalog`)
- **Découverte** : Eureka (`catalog-service`)
- **Accès via la gateway** : `http://localhost:8080/api/catalog/...`

## Stack

Java 21, Spring Boot 4.2,
Spring Data JPA / Hibernate, PostgreSQL 16, springdoc-openapi, JUnit 5, Mockito,
Testcontainers et JaCoCo.

## Démarrage local

Prérequis : un PostgreSQL joignable sur `localhost:5432` avec la base
`catalog_db` (le plus simple : `docker compose up -d postgres` à la racine du
dépôt).

```bash
cd pfa-backend/catalog-service
./mvnw spring-boot:run
```

Le schéma est créé/mis à jour par Hibernate (`spring.jpa.hibernate.ddl-auto: update`).
Sous Windows, si Docker ne tourne que dans WSL, lancez les commandes Maven depuis
un terminal WSL.

### Données de démonstration

```bash
# à la racine du dépôt, après un premier démarrage du service (schéma créé)
docker compose exec -T postgres psql -U catalog -d catalog_db < infra/postgres/seed-catalog.sql
```

Le script `infra/postgres/seed-catalog.sql` est **idempotent** et contient
uniquement des données **fictives** (5 écoles, 9 filières, 10 formations).

## API

Base : `/catalog`. Les lectures publiques ci-dessous sont en `GET` et restent
accessibles sans jeton ; les écritures d'administration sont documentées dans
la section [Administration](#administration-us30-us34).

| Endpoint | Réf. | Réponse |
|---|---|---|
| `GET /catalog/ecoles` | RF6, RF7 | `Page<EcoleResume>` |
| `GET /catalog/ecoles/{id}` | RF8 | `EcoleDetail` (`404` si inconnue) |
| `GET /catalog/ecoles/comparaison?ids=1,2,3` | RF10 | `ComparaisonEcolesResponse` |
| `GET /catalog/filieres` | RF6, RF7 | `Page<FiliereResume>` |
| `GET /catalog/filieres/{id}` | RF9 | `FiliereDetail` (`404` si inconnue) |
| `GET /catalog/filieres/comparaison?ids=1,2,3` | RF10 | `ComparaisonFilieresResponse` |
| `GET /catalog/filieres/reference` | moteur de recommandation | `List<FiliereDetail>` non paginée, triée par `id` |

Chaque filière expose ses `domaines` (codes stables en minuscules : `ia`,
`data`, `dev`, `cyber`, `telecoms`, `genie_civil`, `mecanique`, `electrique`,
`energie`, `industriel`, `biomedical`) ; chaque formation expose `alternance`
(`true`, `false` ou `null` si l'information n'est pas renseignée).

### Filtres (RF7), combinés en ET, tous optionnels

| Paramètre | Sémantique |
|---|---|
| `statut` | `PUBLIC` ou `PRIVE` (valeur invalide → `400`) |
| `ville` | égalité insensible à la casse, espaces retirés |
| `filiere` | nom de filière contenant la valeur, insensible à la casse |
| `fraisMax` | `fraisScolaire <= fraisMax` (entier ≥ 0) |
| `niveau` | égalité insensible à la casse sur `formation.niveau` |

Pour `/ecoles`, `filiere` et `niveau` portent sur les filières/formations de
l'école (au moins une correspondance, sans doublon). Pour `/filieres`, `statut`,
`ville` et `fraisMax` portent sur l'école de la filière.

### Pagination et tri

`page` (défaut `0`), `size` (défaut `20`, maximum `100`), `sort` (défaut
`nom,asc`). Champs triables : `nom`, `ville`, `fraisScolaire` pour les écoles ;
`nom` pour les filières. Tout paramètre invalide → `400`.

### Référentiel pour la recommandation

`GET /catalog/filieres/reference` retourne toutes les filières avec leur école,
leurs domaines, leurs formations et leurs critères d'admission en un seul appel
(lecture seule, sans pagination). Il est destiné au `recommendation-service`
pour calculer les scores de compatibilité sans boucle N+1.

### Comparaison (RF10)

`ids` doit contenir **2 ou 3 identifiants distincts** (sinon `400`). Un
identifiant inexistant → `404` avec la liste des identifiants absents. L'ordre
de la réponse suit celui des `ids` reçus.

### Erreurs

Format `ProblemDetail` (RFC 9457) : `400` (paramètre ou comparaison invalide),
`404` (ressource introuvable), `500` (erreur générique, sans détail technique).

### Exemples

```bash
# écoles publiques de Rabat
curl 'http://localhost:8082/catalog/ecoles?statut=PUBLIC&ville=Rabat'

# écoles proposant une filière informatique, triées par frais croissants
curl 'http://localhost:8082/catalog/ecoles?filiere=informatique&sort=fraisScolaire,asc&size=5'

# fiche détaillée puis comparaison
curl 'http://localhost:8082/catalog/ecoles/1'
curl 'http://localhost:8082/catalog/ecoles/comparaison?ids=1,3'

# via la gateway (stack complète lancée)
curl 'http://localhost:8080/api/catalog/filieres?niveau=Cycle%20ing%C3%A9nieur'
```

## Administration (US30, US34)

Les écritures et les statistiques d'administration exigent un jeton valide
portant le rôle `ADMIN` (claim `roles` converti en `ROLE_ADMIN` par
`SecurityConfig`, `@EnableMethodSecurity` + `@PreAuthorize("hasRole('ADMIN')")`).
Les routes `/catalog/admin/**` sont également protégées au niveau de la chaîne
HTTP : sans jeton `401`, avec un jeton `STUDENT` `403`. Les lectures publiques
ci-dessus restent inchangées et accessibles sans jeton.

| Méthode | Endpoint (via la gateway) | Rôle | Réponse |
|---|---|---|---|
| `POST` | `/api/catalog/admin/ecoles` | `ADMIN` | `201` `EcoleDetail` |
| `PUT` | `/api/catalog/admin/ecoles/{id}` | `ADMIN` | `200` `EcoleDetail` |
| `DELETE` | `/api/catalog/admin/ecoles/{id}` | `ADMIN` | `204`, ou `409 ECOLE_NON_VIDE` si elle contient des filières |
| `POST` | `/api/catalog/admin/filieres` | `ADMIN` | `201` `FiliereDetail` |
| `PUT` | `/api/catalog/admin/filieres/{id}` | `ADMIN` | `200` `FiliereDetail` |
| `DELETE` | `/api/catalog/admin/filieres/{id}` | `ADMIN` | `204`, ou `409 FILIERE_NON_VIDE` si elle contient des formations |
| `POST` | `/api/catalog/admin/filieres/{filiereId}/formations` | `ADMIN` | `201` `FormationDto` |
| `PUT` | `/api/catalog/admin/formations/{id}` | `ADMIN` | `200` `FormationDto` |
| `DELETE` | `/api/catalog/admin/formations/{id}` | `ADMIN` | `204` (supprime aussi son critère) |
| `PUT` | `/api/catalog/admin/formations/{id}/critere-admission` | `ADMIN` | `200` `CritereAdmissionDto` (création ou mise à jour) |
| `DELETE` | `/api/catalog/admin/formations/{id}/critere-admission` | `ADMIN` | `204`, ou `404 CRITERE_INTROUVABLE` |
| `GET` | `/api/catalog/admin/statistiques` | `ADMIN` | `200` compteurs agrégés (voir ci-dessous) |

Corps des requêtes :

- école : `{ "nom", "statut": "PUBLIC"|"PRIVE", "ville", "typeConcours"?, "fraisScolaire"? }` ;
- filière : `{ "nom", "ecoleId", "domaines": ["ia", "data", ...] }` (1 à 11
  domaines parmi `ia`, `data`, `dev`, `cyber`, `telecoms`, `genie_civil`,
  `mecanique`, `electrique`, `energie`, `industriel`, `biomedical`) ;
- formation : `{ "nom", "niveau"?, "duree"?, "description"?, "alternance"? }` ;
- critère d'admission : `{ "moyenneMin"?: 0-20, "matieresCle"?: [ ... ] }`
  (10 matières clés maximum, pas de doublon).

Erreurs (`ProblemDetail` RFC 9457 avec propriété `code`) :

| HTTP | `code` | Cas |
|---|---|---|
| `400` | `CORPS_INVALIDE` | JSON malformé, champ manquant ou invalide (`champs` par champ) |
| `400` | `PARAMETRE_INVALIDE` | Paramètre ou identifiant numérique invalide |
| `400` | `DOMAINE_INVALIDE`, `DOMAINE_DUPLIQUE` | Domaine inconnu ou sélectionné plusieurs fois |
| `400` | `MATIERE_INVALIDE`, `MATIERE_DUPLIQUEE` | Matière clé vide/trop longue ou en double |
| `404` | `RESSOURCE_INTROUVABLE`, `CRITERE_INTROUVABLE` | École, filière, formation ou critère inconnu |
| `409` | `ECOLE_NON_VIDE`, `FILIERE_NON_VIDE` | Suppression bloquée par des enfants |

`GET /catalog/admin/statistiques` renvoie uniquement des compteurs agrégés
(group by en base, sans chargement de toutes les entités) :

```json
{
  "totalEcoles": 5, "ecolesPubliques": 3, "ecolesPrivees": 2,
  "totalFilieres": 9, "totalFormations": 14, "formationsAvecCritere": 6,
  "repartitionVilles": [{ "ville": "Casablanca", "ecoles": 2 }],
  "repartitionDomaines": [{ "domaine": "ia", "filieres": 2 }]
}
```

Répartitions triées par effectif décroissant puis libellé croissant.

Exemples via la gateway :

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@example.com","password":"ChangeMe123!"}' | jq -r .accessToken)

# Créer une école, une filière, une formation puis son critère
curl -s -X POST http://localhost:8080/api/catalog/admin/ecoles \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"nom":"EMSI Test","statut":"PRIVE","ville":"Casablanca","typeConcours":"Dossier","fraisScolaire":45000}'
curl -s -X POST http://localhost:8080/api/catalog/admin/filieres \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"nom":"Génie des données","ecoleId":1,"domaines":["data","ia"]}'
curl -s -X POST http://localhost:8080/api/catalog/admin/filieres/1/formations \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"nom":"Cycle ingénieur","niveau":"Cycle ingénieur","duree":5,"alternance":true}'
curl -s -X PUT http://localhost:8080/api/catalog/admin/formations/1/critere-admission \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"moyenneMin":13.5,"matieresCle":["Mathématiques","Physique"]}'

# Statistiques du catalogue
curl -s http://localhost:8080/api/catalog/admin/statistiques \
  -H "Authorization: Bearer $TOKEN"
```

## Documentation interactive

- Swagger UI : <http://localhost:8082/swagger-ui.html>
- OpenAPI JSON : <http://localhost:8082/v3/api-docs>

## Tests et couverture

```bash
./mvnw -B test     # tests unitaires, contrôleurs et services
./mvnw -B verify   # + tests Testcontainers, packaging et rapport JaCoCo
```

- Les tests de persistance et d'intégration utilisent **Testcontainers**
  (PostgreSQL 16). Si aucun démon Docker n'est joignable depuis la JVM, ils sont
  **ignorés** avec un message explicite (pour exécuter la suite complète sous
  Windows, lancer Maven depuis WSL ou exposer Docker).
- Rapport JaCoCo : `target/site/jacoco/index.html`.
- La règle de couverture (70 % d'instructions sur `service` et `specification`)
  est vérifiée lorsque la variable d'environnement `CI` est définie — c'est le
  cas dans GitHub Actions, où tous les tests tournent.

## Configuration

Valeurs par défaut dans `src/main/resources/application.yml`, surchargeables par
variables d'environnement :

| Propriété | Variable | Défaut |
|---|---|---|
| `server.port` | `SERVER_PORT` | `8082` |
| `spring.datasource.url` | `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/catalog_db` |
| `spring.datasource.username` | `SPRING_DATASOURCE_USERNAME` | `catalog` |
| `spring.datasource.password` | `SPRING_DATASOURCE_PASSWORD` | `catalog` |
| `spring.security.oauth2.resourceserver.jwt.jwk-set-uri` | `AUTH_JWKS_URI` | `http://localhost:8081/.well-known/jwks.json` |
| `app.auth.issuer` | `APP_AUTH_ISSUER` | `orientation-auth` |
| `eureka.client.service-url.defaultZone` | `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE` | `http://localhost:8761/eureka` |

## Organisation des packages

```
controller   endpoints REST, validation pagination/tri
service      logique de lecture et comparaison (transactions readOnly)
repository   Spring Data JPA (Specification, EntityGraph)
specification filtres RF7 (une méthode par critère)
mapper       mapping entité → DTO
dto          records exposés par l'API
exception    exceptions métier + GlobalExceptionHandler (ProblemDetail)
config       configuration OpenAPI
```
