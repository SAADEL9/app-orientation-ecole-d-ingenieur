# Graph Report - pfa  (2026-12-18)

## Corpus Check
- 237 files · ~68,289 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 68 file(s) not represented in the graph (top: (none) 38, .properties 18, .cmd 9)

## Summary
- 1655 nodes · 4529 edges · 98 communities (51 shown, 47 thin omitted)
- Extraction: 96% EXTRACTED · 4% INFERRED · 0% AMBIGUOUS · INFERRED: 189 edges (avg confidence: 0.87)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `a150e48e`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AuthService
- RefreshToken
- PasswordResetServiceTest
- AuthController
- options
- StudentTranscriptsComponent
- package.json
- compilerOptions
- AuthController.java
- home.component.ts
- org.springframework.boot.autoconfigure.SpringBootApplication
- Masari - Etat reel du projet realise
- tsconfig.app.json
- generate-dev-keys.sh
- com.saad:api-gateway
- com.saad:auth-service
- com.saad:pfa-backend
- list
- app.component.ts
- FiliereBacDto
- ReleveNotesController.java
- EcoleIngenieur.java
- Masari — Engineering school orientation platform
- TokenServiceTest.java
- google-sign-in-button.component.ts
- Masari – Page d'accueil (Angular 18)
- catalog.models.ts
- AGENTS.md
- auth-service/README.md
- GoogleConfig.java
- com.micro.service:catalog-service
- com.micro.service:config-service
- com.micro.service:eureka-service
- com.micro.service:profile-service
- com.micro.service:recommendation-service
- com.micro.service:tracking-service
- ReleveNotes
- QuestionnaireComponent
- EcoleIngenieur
- catalog-testing.ts
- devDependencies
- org.junit.jupiter.api.Test
- student-profile.component.ts
- API
- ReleveNotesControllerTest
- User
- EcoleControllerTest
- FiliereSpecificationsTest
- 5. Contrat d'API (base : `/catalog`)
- TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`
- FiliereControllerTest
- dependencies
- ReleveNotesService.java
- GlobalExceptionHandler
- StudentProfileComponent
- tsconfig.spec.json
- @angular/core
- CatalogKind
- ReleveNotesService
- .ecole
- karma.conf.js
- CatalogListComponent
- org.springframework.data.jpa.repository.JpaRepository
- ProfileControllerTest
- CatalogComparisonComponent
- AbstractPostgresTest
- PasswordResetService
- CatalogueFilter
- ReleveNotesDto
- EcoleControllerTest.java
- Plan de réalisation du frontend catalogue Masari
- .comparerEcoles
- .creer
- RessourceIntrouvableException
- .filiere
- FiliereServiceTest.java
- 9. Étapes
- 4. Parcours et écrans
- TypeEvaluation
- NiveauBac
- admin.component.ts
- RegisterComponent

## God Nodes (most connected - your core abstractions)
1. `@angular/core` - 45 edges
2. `EcoleIngenieur` - 40 edges
3. `Filiere` - 38 edges
4. `QuestionnaireComponent` - 36 edges
5. `StudentTranscriptsComponent` - 34 edges
6. `AuthService` - 31 edges
7. `ReleveNotesService` - 31 edges
8. `User` - 30 edges
9. `StatutEcole` - 29 edges
10. `@angular/common` - 26 edges

## Surprising Connections (you probably didn't know these)
- `Étape 4 : filtres, RF7` --references--> `CatalogueFilter`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/catalog-service/src/main/java/com/micro/service/catalogservice/dto/CatalogueFilter.java
- `10. Hypothèses à valider avec l'équipe` --references--> `EcoleIngenieur`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/catalog-service/src/main/java/com/micro/service/catalogservice/entity/EcoleIngenieur.java
- `Direction visuelle` --references--> `AppComponent`  [INFERRED]
  FRONTEND_CATALOGUE_PLAN.md → frontend/src/app/app.component.ts
- `7. Stratégie de tests (JUnit Jupiter, obligatoire)` --references--> `PasswordResetServiceTest`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/auth-service/src/test/java/com/saad/authservice/service/PasswordResetServiceTest.java
- `5. Contrat d'API (base : `/catalog`)` --references--> `ComparaisonEcolesResponse`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/catalog-service/src/main/java/com/micro/service/catalogservice/dto/ComparaisonEcolesResponse.java

## Import Cycles
- None detected.

## Communities (98 total, 47 thin omitted)

### Community 1 - "RefreshToken"
Cohesion: 0.22
Nodes (5): RefreshToken, RefreshTokenRepository, TokenService, RefreshTokenTests, TokenServiceTest

### Community 3 - "AuthController"
Cohesion: 0.14
Nodes (6): AuthController, UserDto, AuthResponse, MessageResponse, 7. Stratégie de tests (JUnit Jupiter, obligatoire), Étape 1 : fondations

### Community 4 - "options"
Cohesion: 0.05
Nodes (45): build, serve, test, builder, configurations, defaultConfiguration, options, development (+37 more)

### Community 5 - "StudentTranscriptsComponent"
Cohesion: 0.07
Nodes (12): FiliereBac, MatiereBac, NiveauBac, NoteMatiere, ReleveNotes, ReleveNotesService, ResumeAcademique, TypeEvaluation (+4 more)

### Community 6 - "package.json"
Cohesion: 0.10
Nodes (19): name, private, version, @angular/animations, @angular/cdk, @angular/cli, @angular/compiler, @angular/compiler-cli (+11 more)

### Community 7 - "compilerOptions"
Cohesion: 0.08
Nodes (23): angularCompilerOptions, enableI18nLegacyMessageIdFormat, strictInjectionParameters, strictInputAccessModifiers, strictTemplates, compileOnSave, compilerOptions, declaration (+15 more)

### Community 8 - "AuthController.java"
Cohesion: 0.10
Nodes (7): Provider, GOOGLE, LOCAL, Role, ADMIN, STUDENT, RoleRequest

### Community 9 - "home.component.ts"
Cohesion: 0.14
Nodes (5): HeroComponent, HomeComponent, SchoolsPreviewComponent, StatsComponent, StepsComponent

### Community 10 - "org.springframework.boot.autoconfigure.SpringBootApplication"
Cohesion: 0.10
Nodes (9): ApiGatewayApplication, AuthServiceApplication, CatalogServiceApplication, ConfigServiceApplication, EurekaServiceApplication, ProfileServiceApplication, RecommendationServiceApplication, PfaBackendApplication (+1 more)

### Community 11 - "Masari - Etat reel du projet realise"
Cohesion: 0.08
Nodes (25): Application Angular, Architecture du backend, Authentification et autorisations, Avec Docker Compose, Backend, Catalogue des ecoles et filieres, Ce qui a ete realise, Demarrage rapide (+17 more)

### Community 15 - "tsconfig.app.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 20 - "list"
Cohesion: 0.12
Nodes (12): ComparaisonEcolesResponse, ComparaisonFilieresResponse, CritereAdmissionDto, EcoleDetail, EcoleResume, FiliereAvecFormations, FiliereDetail, FiliereResume (+4 more)

### Community 21 - "app.component.ts"
Cohesion: 0.14
Nodes (4): AppComponent, ChatbotComponent, FooterComponent, NavbarComponent

### Community 22 - "FiliereBacDto"
Cohesion: 0.21
Nodes (3): CatalogueBacService, FiliereBacDto, MatiereBacDto

### Community 23 - "ReleveNotesController.java"
Cohesion: 0.10
Nodes (15): EcoleController, FiliereController, ComparaisonService, EcoleService, FiliereService, CatalogueBacController, ProfileController, ReleveNotesController (+7 more)

### Community 30 - "EcoleIngenieur.java"
Cohesion: 0.16
Nodes (4): CritereAdmission, Formation, StudentProfile, QuestionnaireSubmission

### Community 31 - "Masari — Engineering school orientation platform"
Cohesion: 0.09
Nodes (22): Accounts and access (`auth-service`), API overview, Architecture, Backend, Configuration, Features, Frontend, Getting started (Docker) (+14 more)

### Community 32 - "TokenServiceTest.java"
Cohesion: 0.07
Nodes (8): JwtConfig, RsaKeyProperties, SecurityConfig, JwksController, OpenApiConfig, OpenApiConfig, SecurityConfig, SecurityConfig

### Community 33 - "google-sign-in-button.component.ts"
Cohesion: 0.21
Nodes (5): GoogleCredentialResponse, GoogleIdentityServices, GoogleSignInButtonComponent, initialize(), Window

### Community 34 - "Masari – Page d'accueil (Angular 18)"
Cohesion: 0.40
Nodes (4): Connexion Google, Lancer le projet, Masari – Page d'accueil (Angular 18), Structure

### Community 35 - "catalog.models.ts"
Cohesion: 0.19
Nodes (11): CritereComparaison, CatalogFilters, CritereAdmission, EcoleDetail, EcoleResume, FiliereAvecFormations, FiliereDetail, FiliereResume (+3 more)

### Community 45 - "ReleveNotes"
Cohesion: 0.20
Nodes (4): ReleveNotes, ReleveNotesRepository, ReleveNotesParcoursIntegrationTest, ReleveNotesServiceTest

### Community 46 - "QuestionnaireComponent"
Cohesion: 0.10
Nodes (9): minArrayLength(), QuestionnaireComponent, domaines, QUESTIONNAIRE_STEPS, QuestionnaireField, QuestionnaireFieldKind, QuestionnaireOption, QuestionnaireStep (+1 more)

### Community 48 - "EcoleIngenieur"
Cohesion: 0.25
Nodes (3): EcoleIngenieur, EcoleSpecifications, EcoleSpecificationsTest

### Community 49 - "catalog-testing.ts"
Cohesion: 0.22
Nodes (12): setup(), setup(), setup(), Formation, ActivatedRouteStubOptions, createActivatedRouteStub(), ecoleDetail(), ecoleResume() (+4 more)

### Community 50 - "devDependencies"
Cohesion: 0.18
Nodes (11): devDependencies, @angular/cli, @angular/compiler-cli, @angular-devkit/build-angular, @angular/platform-browser-dynamic, jasmine-core, karma, karma-chrome-launcher (+3 more)

### Community 51 - "org.junit.jupiter.api.Test"
Cohesion: 0.08
Nodes (10): ApiGatewayApplicationTests, AuthServiceApplicationTests, SecurityConfigTest, CatalogParcoursIntegrationTest, ConfigServiceApplicationTests, EurekaServiceApplicationTests, ProfileServiceApplicationTests, RecommendationServiceApplicationTests (+2 more)

### Community 52 - "student-profile.component.ts"
Cohesion: 0.24
Nodes (4): fr, ChampProfil, TYPES_BAC, StudentProfileService

### Community 53 - "API"
Cohesion: 0.15
Nodes (13): API, catalog-service, Comparaison (RF10), Configuration, Documentation interactive, Données de démonstration, Démarrage local, Erreurs (+5 more)

### Community 55 - "User"
Cohesion: 0.16
Nodes (3): PasswordResetToken, User, AccessTokenTests

### Community 58 - "5. Contrat d'API (base : `/catalog`)"
Cohesion: 0.40
Nodes (5): 5. Contrat d'API (base : `/catalog`), DTO (des `record` Java, dans le package `dto` ; **ne jamais exposer une entité**), Format des erreurs, Pagination et tri, Règles de la comparaison (RF10)

### Community 59 - "TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`"
Cohesion: 0.20
Nodes (7): 10. Hypothèses à valider avec l'équipe, 1. Contexte, 2. Exigences à réaliser, 3. Règles de travail (obligatoires), 6. Bonnes pratiques à respecter, 8. Hors périmètre (ne pas faire), TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`

### Community 61 - "dependencies"
Cohesion: 0.10
Nodes (19): dependencies, @angular/animations, @angular/cdk, @angular/common, @angular/compiler, @angular/core, @angular/forms, @angular/material (+11 more)

### Community 62 - "ReleveNotesService.java"
Cohesion: 0.12
Nodes (16): CategorieMatiere, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES, MATHEMATIQUES, PHYSIQUE_CHIMIE, SCIENCES_AGRONOMIQUES (+8 more)

### Community 65 - "tsconfig.spec.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 66 - "@angular/core"
Cohesion: 0.09
Nodes (21): 6. Structure Angular suggérée, routes, adminGuard(), authGuard(), authInterceptor(), AuthResponse, GoogleConfig, ForgotPasswordComponent (+13 more)

### Community 67 - "CatalogKind"
Cohesion: 0.19
Nodes (3): CatalogDetailComponent, CatalogKind, ComparisonSelectionService

### Community 69 - ".ecole"
Cohesion: 0.14
Nodes (5): FiliereRepository, EcoleMapperTest, FiliereMapperTest, FiliereRepositoryTest, FiliereServiceTest

### Community 70 - "karma.conf.js"
Cohesion: 0.29
Nodes (3): browserBinary, fs, path

### Community 81 - "AbstractPostgresTest"
Cohesion: 0.15
Nodes (5): CatalogServiceApplicationTests, AbstractPostgresTest, DockerDisponibleCondition, AbstractPostgresTest, DockerDisponibleCondition

### Community 82 - "PasswordResetService"
Cohesion: 0.23
Nodes (3): UserRepository, PasswordResetMailer, PasswordResetService

### Community 83 - "CatalogueFilter"
Cohesion: 0.23
Nodes (3): CatalogueFilter, ParametreInvalideException, CatalogueFilterTest

### Community 84 - "ReleveNotesDto"
Cohesion: 0.24
Nodes (3): NoteMatiereDto, ReleveNotesDto, ReleveNotesMapper

### Community 85 - "EcoleControllerTest.java"
Cohesion: 0.05
Nodes (14): ForgotPasswordRequest, GoogleRequest, LoginRequest, RegisterRequest, ResetPasswordRequest, StudentProfileDto, StudentProfileRequest, StudentProfileMapper (+6 more)

### Community 86 - "Plan de réalisation du frontend catalogue Masari"
Cohesion: 0.15
Nodes (13): 1. Objectif, 3. Alignement avec le design existant, 5. Contrat d'intégration API, 7. Critères d'acceptation frontend, 8. Ordre conseillé d'implémentation, 9. Références du dépôt, Direction visuelle, Erreurs et états réseau (+5 more)

### Community 90 - ".filiere"
Cohesion: 0.29
Nodes (7): 2. Etat actuel du projet, A réaliser côté frontend, Déjà disponible, Limites du modèle actuel, Filtres (RF7), combinés en ET, tous optionnels, 4. Modèle de données (déjà créé : lis le code, ne le recrée pas), Filtres (RF7), identiques pour `/ecoles` et `/filieres`, combinés en **ET**, tous optionnels

### Community 91 - "FiliereServiceTest.java"
Cohesion: 0.15
Nodes (6): StatutEcole, PRIVE, PUBLIC, EcoleRepository, EcoleRepositoryTest, CatalogTestData

### Community 92 - "9. Étapes"
Cohesion: 0.25
Nodes (8): 9. Étapes, Étape 0 : prérequis, Étape 2 : repositories, DTO et mapping, Étape 4 : filtres, RF7, Étape 5 : comparaison, RF10, Étape 6 : intégration et couverture, Étape 7 : DevOps (CI et conteneur), Étape 8 : clôture

### Community 93 - "4. Parcours et écrans"
Cohesion: 0.33
Nodes (6): 4. Parcours et écrans, A. Catalogue des écoles, B. Catalogue des filières, C. Fiche école, D. Fiche filière, E. Comparaison

### Community 94 - "TypeEvaluation"
Cohesion: 0.22
Nodes (7): CatalogueBacProperties, FiliereProperties, MatiereProperties, TypeEvaluation, CONTROLE_CONTINU, EXAMEN_NATIONAL, EXAMEN_REGIONAL

### Community 95 - "NiveauBac"
Cohesion: 0.29
Nodes (3): NiveauBac, DEUXIEME_BAC, PREMIERE_BAC

## Knowledge Gaps
- **45 isolated node(s):** `@angular/animations`, `@angular/compiler`, `tslib`, `zone.js`, `@angular-devkit/build-angular` (+40 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 451 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **47 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Étape 5 : comparaison, RF10` connect `9. Étapes` to `CatalogKind`, `ReleveNotesController.java`?**
  _High betweenness centrality (0.268) - this node is a cross-community bridge._
- **What connects `@angular/animations`, `@angular/compiler`, `tslib` to the rest of the system?**
  _45 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AuthService` be split into smaller, more focused modules?**
  _Cohesion score 0.11052631578947368 - nodes in this community are weakly interconnected._
- **Why does `ComparaisonService` connect `ReleveNotesController.java` to `ReleveNotesService`, `.ecole`, `9. Étapes`, `list`, `EcoleControllerTest.java`, `.comparerEcoles`, `EcoleControllerTest`, `RessourceIntrouvableException`, `FiliereServiceTest.java`, `FiliereControllerTest`?**
  _High betweenness centrality (0.264) - this node is a cross-community bridge._
- **Should `AuthController` be split into smaller, more focused modules?**
  _Cohesion score 0.13763440860215054 - nodes in this community are weakly interconnected._
- **Why does `CatalogKind` connect `CatalogKind` to `CatalogComparisonComponent`, `catalog-testing.ts`, `catalog.models.ts`, `CatalogListComponent`?**
  _High betweenness centrality (0.194) - this node is a cross-community bridge._
- **Should `options` be split into smaller, more focused modules?**
  _Cohesion score 0.050241545893719805 - nodes in this community are weakly interconnected._