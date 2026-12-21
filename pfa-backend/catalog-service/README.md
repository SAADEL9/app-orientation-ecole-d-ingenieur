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

Base : `/catalog`. Tous les endpoints sont publics et en `GET`.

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
