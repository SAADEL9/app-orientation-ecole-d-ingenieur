# TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`

> Fichier de consignes destiné à un agent de développement (ex. Claude Code).
> Lis **tout** ce fichier avant d'écrire du code, puis exécute les étapes **dans l'ordre**.
> Après chaque étape : lance `./mvnw -B verify`, résume ce que tu as fait, liste tes hypothèses, puis **arrête-toi et attends la validation** avant de passer à la suivante.

---

## 1. Contexte

Plateforme web d'orientation des **bacheliers** (étudiants qui viennent d'obtenir le bac) vers les écoles d'ingénieurs au Maroc, publiques et privées, avec un coach virtuel IA (plus tard).

- Architecture **microservices**, dépôt unique : `app-orientation-ecole-d-ingenieur/`.
- Backend dans `pfa-backend/` : un projet Maven **indépendant par service** (pas de `pom.xml` parent commun).
- Stack : **Java 21**, **Spring Boot 4.2.0**, **Spring Cloud 2026.0.0**, Spring Data JPA (Hibernate 7), PostgreSQL 16, Lombok, springdoc-openapi.
- Découverte de services : **Eureka**. La gateway (Spring Cloud Gateway Server MVC) route `/api/catalog/**` vers `lb://catalog-service` avec `StripPrefix=1` : le service reçoit donc les URL sous **`/catalog/...`**.
- Le service concerné ici : **`pfa-backend/catalog-service`** (port **8082**, base `catalog_db`, utilisateur `catalog`).
- Branche de travail : **`feature/catalog-consultation`**.

## 2. Exigences à réaliser

| Réf. | Exigence | Priorité |
|---|---|---|
| RF6 | Consulter le catalogue des écoles et des filières | Élevée |
| RF7 | Filtrer les résultats selon le statut, la ville, la filière, les frais et le niveau d'entrée | Élevée |
| RF8 | Consulter une fiche détaillée pour chaque école | Élevée |
| RF9 | Consulter les informations détaillées d'une filière | Élevée |
| RF10 | Comparer jusqu'à trois écoles ou filières | Élevée |

## 3. Règles de travail (obligatoires)

1. **Périmètre de fichiers** : tu modifies uniquement `pfa-backend/catalog-service/**`, `.github/workflows/catalog-service-ci.yml` (à créer) et, si demandé, `infra/postgres/seed-catalog.sql`. **Ne touche à aucun autre service, ni à la gateway, ni à `docker-compose.yml`.**
2. **Git** : travaille sur `feature/catalog-consultation`. Ne pousse jamais sur `main`. Un commit par étape, au format *Conventional Commits* : `feat(catalog): …`, `test(catalog): …`, `ci(catalog): …`, `docs(catalog): …`.
3. **Dépendances** : n'ajoute que celles listées dans ce fichier. Toute autre dépendance doit être justifiée dans ton résumé.
4. **Versions** : ne fixe pas de version pour ce que gère le BOM de Spring Boot ou de Spring Cloud. **Vérifie les imports** : Spring Boot 4 a réorganisé les packages et les starters de test (ne suppose pas ceux de Spring Boot 3).
5. **Nommage** : identifiants du domaine en français (comme dans le diagramme de classes), identifiants techniques en anglais, messages d'erreur destinés à l'utilisateur en français.
6. **Ambiguïté** : en cas de doute, pose la question plutôt que de deviner. Liste tes hypothèses à la fin de chaque étape.
7. **Pas de sur-ingénierie** : pas de cache, pas de sécurité JWT, pas de Flyway, pas de CRUD d'administration (voir §8).

## 4. Modèle de données (déjà créé : lis le code, ne le recrée pas)

Package `com.micro.service.catalogservice.entity` :

```
StatutEcole        enum { PUBLIC, PRIVE }                (ajout nécessaire au filtre RF7)
EcoleIngenieur     id, nom, statut, ville, typeConcours, fraisScolaire (Integer)
                   1 ──< Filiere   (cascade ALL, orphanRemoval)
Filiere            id, nom, ecole (ManyToOne LAZY)
                   1 ──< Formation
Formation          id, nom, niveau (String), duree (Integer, en années), description (text),
                   filiere (ManyToOne LAZY), critere (OneToOne CritereAdmission)
CritereAdmission   id, formation (OneToOne LAZY), moyenneMin (Double), matieresCle (List<String>, ElementCollection)
```

Tables : `ecole_ingenieur`, `filiere`, `formation`, `critere_admission`, `critere_matiere_cle`.
Colonnes en `snake_case` (stratégie de nommage par défaut de Spring) : `frais_scolaire`, `type_concours`, `ecole_id`, `filiere_id`, `moyenne_min`…

Une filière appartient à **une seule école**. `niveau` est un texte libre (ex. « Cycle ingénieur »).

## 5. Contrat d'API (base : `/catalog`)

Tous les endpoints sont en **GET** et **publics** (le visiteur peut consulter le catalogue).

| Endpoint | Exigence | Réponse |
|---|---|---|
| `GET /catalog/ecoles` | RF6, RF7 | `Page<EcoleResume>` |
| `GET /catalog/ecoles/{id}` | RF8 | `EcoleDetail` (404 si inconnue) |
| `GET /catalog/filieres` | RF6, RF7 | `Page<FiliereResume>` |
| `GET /catalog/filieres/{id}` | RF9 | `FiliereDetail` (404 si inconnue) |
| `GET /catalog/ecoles/comparaison?ids=1,2,3` | RF10 | `ComparaisonEcolesResponse` |
| `GET /catalog/filieres/comparaison?ids=1,2,3` | RF10 | `ComparaisonFilieresResponse` |

### Filtres (RF7), identiques pour `/ecoles` et `/filieres`, combinés en **ET**, tous optionnels

| Paramètre | Sémantique |
|---|---|
| `statut` | `PUBLIC` ou `PRIVE` (valeur invalide → 400) |
| `ville` | égalité, insensible à la casse, espaces retirés |
| `filiere` | nom de filière contenant la valeur, insensible à la casse |
| `fraisMax` | `fraisScolaire <= fraisMax` (entier ≥ 0) |
| `niveau` | égalité insensible à la casse sur `formation.niveau` |

Pour `/ecoles`, `filiere` et `niveau` s'appliquent aux filières/formations de l'école (une école est retenue si **au moins une** correspond ; utiliser `distinct`). Pour `/filieres`, `statut`, `ville` et `fraisMax` s'appliquent à l'école de la filière.

### Pagination et tri

Paramètres `page` (défaut 0), `size` (défaut 20, **maximum 100**), `sort` (défaut `nom,asc`). Liste blanche des champs triables : `nom`, `ville`, `fraisScolaire` pour les écoles ; `nom` pour les filières. Un champ non autorisé → 400.

### DTO (des `record` Java, dans le package `dto` ; **ne jamais exposer une entité**)

```
EcoleResume(Long id, String nom, StatutEcole statut, String ville, String typeConcours, Integer fraisScolaire)
FiliereResume(Long id, String nom, EcoleResume ecole)
CritereAdmissionDto(Double moyenneMin, List<String> matieresCle)
FormationDto(Long id, String nom, String niveau, Integer duree, String description, CritereAdmissionDto critere)
FiliereAvecFormations(Long id, String nom, List<FormationDto> formations)
EcoleDetail(Long id, String nom, StatutEcole statut, String ville, String typeConcours,
            Integer fraisScolaire, List<FiliereAvecFormations> filieres)
FiliereDetail(Long id, String nom, EcoleResume ecole, List<FormationDto> formations)
ComparaisonEcolesResponse(List<EcoleDetail> ecoles)
ComparaisonFilieresResponse(List<FiliereDetail> filieres)
```

### Règles de la comparaison (RF10)

- `ids` doit contenir **2 ou 3 identifiants distincts** ; sinon → **400**.
- Si un identifiant n'existe pas → **404** (message qui liste les identifiants introuvables).
- L'ordre de la réponse suit l'ordre des `ids` reçus.

### Format des erreurs

Utiliser `ProblemDetail` (RFC 9457) via un `@RestControllerAdvice` : 400 (paramètre invalide, comparaison invalide), 404 (ressource introuvable), 500 (erreur générique, sans détail technique). Exceptions métier dédiées : `RessourceIntrouvableException`, `ComparaisonInvalideException`.

## 6. Bonnes pratiques à respecter

- **Couches** : `controller` → `service` → `repository`. Pas de logique métier dans les contrôleurs, pas de repository appelé depuis un contrôleur.
- **Injection par constructeur** (`@RequiredArgsConstructor`), jamais `@Autowired` sur un champ.
- **Transactions** : `@Transactional(readOnly = true)` sur les services de lecture ; le mapping entité → DTO se fait **dans** la transaction.
- **JPA** : `spring.jpa.open-in-view: false` ; `spring.jpa.properties.hibernate.default_batch_fetch_size: 50` pour éviter le problème N+1 ; pas de `fetch join` sur deux collections `List` à la fois (risque de `MultipleBagFetchException`). Pour la liste des filières, charger l'école avec un `@EntityGraph(attributePaths = "ecole")`.
- **Entités** : pas de `@Data` Lombok (boucles `equals`/`toString` sur les relations).
- **Mapping** : classes de mapping manuelles (`EcoleMapper`, `FiliereMapper`), sans dépendance supplémentaire.
- **Documentation** : annotations springdoc (`@Operation`, `@Parameter`, `@ApiResponse`) sur chaque endpoint.
- **Logs** : SLF4J (`@Slf4j`), jamais de `System.out`. Pas de donnée sensible dans les logs.
- **Index** : ajouter sur `ecole_ingenieur` des index sur `ville` et `statut` (`@Table(indexes = …)`).
- **Schéma** : `ddl-auto: update` reste réservé au développement (Flyway viendra plus tard : ne pas l'ajouter).

## 7. Stratégie de tests (JUnit Jupiter, obligatoire)

L'objectif DevOps : **chaque étape est livrée avec ses tests**, et la CI les exécute à chaque *push* et *pull request*.

| Niveau | Outil | Ce qu'on teste |
|---|---|---|
| Unitaire | JUnit Jupiter + Mockito + AssertJ | services, mapping, validation de la comparaison |
| Contrôleur | `@WebMvcTest` + `MockMvc` + `@MockitoBean` | codes HTTP, paramètres, format JSON, `ProblemDetail` |
| Persistance | `@DataJpaTest` + **Testcontainers PostgreSQL** | repositories et `Specification` (filtres) |
| Intégration | `@SpringBootTest` + MockMvc + Testcontainers | parcours complets de bout en bout |

Règles :
- JUnit Jupiter (`org.junit.jupiter.api.*`) fourni par `spring-boot-starter-test` : ne fixe aucune version.
- Dépendances de test à vérifier dans le `pom.xml` (starters modulaires de Spring Boot 4) : `spring-boot-starter-test`, `spring-boot-starter-data-jpa-test`, `spring-boot-starter-webmvc-test`, `spring-boot-testcontainers`, et les modules Testcontainers **PostgreSQL** et **JUnit Jupiter** (les noms d'artefacts varient selon la version de Testcontainers : `postgresql` / `junit-jupiter`, ou `testcontainers-postgresql` / `testcontainers-junit-jupiter` ; vérifie dans le BOM).
- **Désactiver Eureka et le client de config dans les tests** : `src/test/resources/application-test.yml` avec `eureka.client.enabled: false` et `spring.cloud.config.enabled: false`, activé par `@ActiveProfiles("test")`.
- Nommage des méthodes : `methode_condition_resultatAttendu` (comme dans `PasswordResetServiceTest` d'`auth-service`).
- Données de test créées par une classe utilitaire `CatalogTestData` (pas de dépendance à la base de développement).
- Un test = un comportement. Pas de test qui dépend de l'ordre d'exécution.
- **JaCoCo** : rapport généré par `./mvnw verify` ; couverture minimale **70 %** (instructions) sur les packages `service` et `specification` (exclure `entity`, `dto`, `config` et la classe `…Application`).

## 8. Hors périmètre (ne pas faire)

Sécurité et JWT, CRUD d'administration (créer/modifier des écoles), recommandation, profil étudiant, test d'orientation, Flyway, cache, étudiants de niveau bac+2, modification de la gateway ou d'`auth-service`.

---

## 9. Étapes

### Étape 0 : prérequis

- [ ] Branche `feature/catalog-consultation` à jour (`git merge main`).
- [ ] `./mvnw -B -DskipTests package` réussit dans `pfa-backend/catalog-service` (Java 21).
- [ ] `catalog-service` démarre avec PostgreSQL (`docker compose up -d postgres`) et les cinq tables existent.
- [ ] Lis les entités existantes et le `application.yml`.

**Livrable** : un court état des lieux (versions, dépendances présentes, écarts éventuels avec ce fichier). Aucun code.

### Étape 1 : fondations

- [ ] Structure de packages : `controller`, `service`, `repository`, `dto`, `mapper`, `specification`, `exception`, `config`.
- [ ] `application.yml` : `open-in-view: false`, `default_batch_fetch_size: 50`, springdoc.
- [ ] `exception/` : `RessourceIntrouvableException`, `ComparaisonInvalideException`, `GlobalExceptionHandler` (`ProblemDetail`).
- [ ] Index sur `ecole_ingenieur(ville)` et `ecole_ingenieur(statut)`.
- [ ] Dépendances de test (§7) et `src/test/resources/application-test.yml`.
- [ ] **Tests** : test de démarrage du contexte avec Testcontainers PostgreSQL ; test unitaire du `GlobalExceptionHandler` (404 et 400 renvoient un `ProblemDetail`).

**Critères** : `./mvnw -B verify` vert.

### Étape 2 : repositories, DTO et mapping

- [ ] `EcoleRepository` et `FiliereRepository` (avec `JpaSpecificationExecutor`), `FormationRepository` si nécessaire.
- [ ] Tous les DTO du §5 et les mappers.
- [ ] **Tests** : `@DataJpaTest` (Testcontainers) sur les repositories ; tests unitaires des mappers (y compris critères et matières clés).

### Étape 3 : lecture, RF6, RF8, RF9

- [ ] `EcoleService` et `FiliereService` : liste paginée, fiche détaillée (404 si absente).
- [ ] `EcoleController` et `FiliereController` : `GET /catalog/ecoles`, `/catalog/ecoles/{id}`, `/catalog/filieres`, `/catalog/filieres/{id}`. Pagination et tri avec liste blanche (§5).
- [ ] Documentation springdoc.
- [ ] **Tests** : services (Mockito) ; `@WebMvcTest` pour chaque endpoint (200, 404, pagination, tri interdit → 400).

**Critères** : les quatre endpoints répondent avec les données de test de l'étape 0.

### Étape 4 : filtres, RF7

- [ ] `EcoleSpecifications` et `FiliereSpecifications` (une méthode par filtre, composées en ET ; `distinct` si jointure).
- [ ] Un objet `CatalogueFilter` (record) construit depuis les paramètres ; conversion de `statut` en enum, `400` si invalide.
- [ ] Brancher les filtres sur les deux endpoints de liste.
- [ ] **Tests** : `@DataJpaTest` (Testcontainers) avec jeu de données contrôlé : chaque filtre seul, filtres combinés, aucun résultat, insensibilité à la casse, école avec plusieurs filières (pas de doublon dans la page). `@WebMvcTest` : paramètres invalides.

### Étape 5 : comparaison, RF10

- [ ] `ComparaisonService` : validation de `ids` (2 à 3, distincts), 404 avec la liste des identifiants absents, ordre conservé.
- [ ] Endpoints `/catalog/ecoles/comparaison` et `/catalog/filieres/comparaison` (vérifier que le chemin littéral `comparaison` ne rentre pas en conflit avec `/{id}`).
- [ ] **Tests** : 2 ids OK, 3 ids OK, 1 id → 400, 4 ids → 400, doublons → 400, id inconnu → 404, ordre respecté.

### Étape 6 : intégration et couverture

- [ ] Tests `@SpringBootTest` + MockMvc + Testcontainers : parcours « filtrer → ouvrir une fiche → comparer ».
- [ ] Ajouter **JaCoCo** (`jacoco-maven-plugin`, dernière version stable) : rapport + règle de couverture minimale 70 % (§7).
- [ ] Supprimer `PingController` (devenu inutile).
- [ ] Optionnel : `infra/postgres/seed-catalog.sql` avec des données de **démonstration clairement fictives** (aucune fausse information sur de vraies écoles).

### Étape 7 : DevOps (CI et conteneur)

- [ ] Vérifier que le `Dockerfile` du service construit une image qui démarre (s'inspirer de celui d'`auth-service`). Les tests ne sont pas exécutés dans le build Docker (`-DskipTests`) : ils le sont en CI.
- [ ] Créer `.github/workflows/catalog-service-ci.yml` :

```yaml
name: catalog-service CI

on:
  push:
    branches: [main]
    paths:
      - "pfa-backend/catalog-service/**"
      - ".github/workflows/catalog-service-ci.yml"
  pull_request:
    paths:
      - "pfa-backend/catalog-service/**"
      - ".github/workflows/catalog-service-ci.yml"

jobs:
  build-test:
    runs-on: ubuntu-latest
    defaults:
      run:
        working-directory: pfa-backend/catalog-service
    steps:
      - uses: actions/checkout@v4          # utiliser la dernière version majeure disponible
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: "21"
          cache: maven
      - name: Rendre le wrapper Maven exécutable
        run: chmod +x mvnw
      - name: Build, tests et couverture
        run: ./mvnw -B verify
      - name: Publier le rapport JaCoCo
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: jacoco-report
          path: pfa-backend/catalog-service/target/site/jacoco
      - name: Construire l'image Docker
        run: docker build -t catalog-service:ci .
```

- [ ] Rédiger `pfa-backend/catalog-service/README.md` : description, endpoints, paramètres, commandes (`./mvnw -B verify`, lancement local, Swagger UI).
- [ ] Vérifier à travers la gateway (services lancés) : `curl http://localhost:8080/api/catalog/ecoles` renvoie une page JSON.

### Étape 8 : clôture

- [ ] `./mvnw -B verify` vert, aucun test ignoré (`@Disabled`), pas de code commenté, pas de TODO oublié.
- [ ] `git status` propre : pas de `target/`, `.idea/`, `.env` ni clé `*.pem` dans les commits.
- [ ] Résumé final : endpoints livrés, hypothèses (§10), couverture obtenue, points à valider.
- [ ] Préparer la description de la pull request (vers `main`) : objectif, exigences couvertes (RF6 à RF10), comment tester, remarques pour le relecteur.

## 10. Hypothèses à valider avec l'équipe

1. **`statut`** (public/privé) est ajouté à `EcoleIngenieur` : nécessaire à RF7, absent du diagramme de classes d'origine.
2. **Comparaison** : de 2 à 3 éléments (« jusqu'à trois » ; un seul élément n'a pas de sens à comparer).
3. **Frais** : le filtre `fraisMax` s'applique à `fraisScolaire` de l'école (valeur annuelle, en dirhams).
4. **Niveau d'entrée** : filtre sur `Formation.niveau` (texte libre) ; à affiner si le diagramme définit des valeurs fixes.
5. **Accès public** en lecture : le visiteur non connecté peut consulter et comparer.
6. Les attributs `adresse`, `description`, `siteWeb`, `telephone` d'une école (utiles à la fiche RF8) ne figurent pas dans le diagramme : non ajoutés tant que l'équipe n'a pas validé.
