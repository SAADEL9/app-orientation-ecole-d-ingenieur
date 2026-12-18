# Graph Report - pfa  (2026-12-15)

## Corpus Check
- 235 files · ~67,605 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 67 file(s) not represented in the graph (top: (none) 37, .properties 18, .cmd 9)

## Summary
- 1649 nodes · 4512 edges · 97 communities (47 shown, 50 thin omitted)
- Extraction: 96% EXTRACTED · 4% INFERRED · 0% AMBIGUOUS · INFERRED: 189 edges (avg confidence: 0.87)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `8a71a30e`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AuthService
- .findByTokenHash
- PasswordResetServiceTest
- AuthController
- options
- StudentTranscriptsComponent
- package.json
- compilerOptions
- AuthController.java
- @angular/core
- org.springframework.boot.autoconfigure.SpringBootApplication
- Masari - Etat reel du projet realise
- tsconfig.app.json
- generate-dev-keys.sh
- com.saad:api-gateway
- com.saad:auth-service
- com.saad:pfa-backend
- NoteMatiereRequest.java
- NavbarComponent
- scripts
- ReleveNotesController.java
- list
- Masari — Engineering school orientation platform
- profileservice/config/SecurityConfig.java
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
- ReleveNotesParcoursIntegrationTest
- QuestionnaireComponent
- TokenService.java
- org.springframework.data.jpa.domain.Specification
- catalog-testing.ts
- devDependencies
- org.junit.jupiter.api.Test
- @angular/common
- catalog-service
- ReleveNotesControllerTest
- User
- EcoleControllerTest
- QuestionnaireServiceTest.java
- 5. Contrat d'API (base : `/catalog`)
- TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`
- RessourceIntrouvableException
- dependencies
- ReleveNotesService.java
- TokenServiceTest.java
- StudentProfileComponent
- tsconfig.spec.json
- app.routes.ts
- CatalogKind
- API
- .ecole
- karma.conf.js
- CatalogListComponent
- uuid
- ProfileControllerTest
- CatalogComparisonComponent
- catalogservice/support/DockerDisponibleCondition.java
- PasswordResetMailer
- .depuis
- AbstractPostgresTest
- ReleveNotesControllerTest.java
- Plan de réalisation du frontend catalogue Masari
- ComparaisonService
- .creer
- .obtenir
- .filiere
- 9. Étapes
- 4. Parcours et écrans
- ProfileParcoursIntegrationTest
- StudentProfileServiceTest
- 5. Contrat d'intégration API

## God Nodes (most connected - your core abstractions)
1. `@angular/core` - 43 edges
2. `EcoleIngenieur` - 40 edges
3. `Filiere` - 38 edges
4. `QuestionnaireComponent` - 36 edges
5. `StudentTranscriptsComponent` - 34 edges
6. `AuthService` - 31 edges
7. `ReleveNotesService` - 31 edges
8. `User` - 30 edges
9. `StatutEcole` - 29 edges
10. `@angular/common` - 25 edges

## Surprising Connections (you probably didn't know these)
- `Étape 4 : filtres, RF7` --references--> `CatalogueFilter`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/catalog-service/src/main/java/com/micro/service/catalogservice/dto/CatalogueFilter.java
- `10. Hypothèses à valider avec l'équipe` --references--> `EcoleIngenieur`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/catalog-service/src/main/java/com/micro/service/catalogservice/entity/EcoleIngenieur.java
- `Direction visuelle` --references--> `AppComponent`  [INFERRED]
  FRONTEND_CATALOGUE_PLAN.md → frontend/src/app/app.component.ts
- `7. Stratégie de tests (JUnit Jupiter, obligatoire)` --references--> `PasswordResetServiceTest`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/auth-service/src/test/java/com/saad/authservice/service/PasswordResetServiceTest.java
- `Étape 3 : lecture, RF6, RF8, RF9` --references--> `EcoleController`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/catalog-service/src/main/java/com/micro/service/catalogservice/controller/EcoleController.java

## Import Cycles
- None detected.

## Communities (97 total, 50 thin omitted)

### Community 1 - ".findByTokenHash"
Cohesion: 0.19
Nodes (3): AccessTokenTests, RefreshTokenTests, TokenServiceTest

### Community 2 - "PasswordResetServiceTest"
Cohesion: 0.19
Nodes (4): PasswordResetTokenRepository, UserRepository, PasswordResetService, PasswordResetServiceTest

### Community 3 - "AuthController"
Cohesion: 0.14
Nodes (6): AuthController, UserDto, AuthResponse, MessageResponse, 7. Stratégie de tests (JUnit Jupiter, obligatoire), Étape 1 : fondations

### Community 4 - "options"
Cohesion: 0.05
Nodes (45): build, serve, test, builder, configurations, defaultConfiguration, options, development (+37 more)

### Community 5 - "StudentTranscriptsComponent"
Cohesion: 0.11
Nodes (5): MatiereBac, ReleveNotes, TypeEvaluation, LigneNote, StudentTranscriptsComponent

### Community 6 - "package.json"
Cohesion: 0.08
Nodes (22): name, private, version, QuestionnaireDraft, QuestionnaireService, @angular/animations, @angular/cdk, @angular/cli (+14 more)

### Community 7 - "compilerOptions"
Cohesion: 0.08
Nodes (23): angularCompilerOptions, enableI18nLegacyMessageIdFormat, strictInjectionParameters, strictInputAccessModifiers, strictTemplates, compileOnSave, compilerOptions, declaration (+15 more)

### Community 8 - "AuthController.java"
Cohesion: 0.10
Nodes (7): Provider, GOOGLE, LOCAL, Role, ADMIN, STUDENT, RoleRequest

### Community 9 - "@angular/core"
Cohesion: 0.14
Nodes (6): ChatbotComponent, HeroComponent, HomeComponent, StatsComponent, StepsComponent, @angular/core

### Community 10 - "org.springframework.boot.autoconfigure.SpringBootApplication"
Cohesion: 0.10
Nodes (9): ApiGatewayApplication, AuthServiceApplication, CatalogServiceApplication, ConfigServiceApplication, EurekaServiceApplication, ProfileServiceApplication, RecommendationServiceApplication, PfaBackendApplication (+1 more)

### Community 11 - "Masari - Etat reel du projet realise"
Cohesion: 0.08
Nodes (25): Application Angular, Architecture du backend, Authentification et autorisations, Avec Docker Compose, Backend, Catalogue des ecoles et filieres, Ce qui a ete realise, Demarrage rapide (+17 more)

### Community 15 - "tsconfig.app.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 20 - "NoteMatiereRequest.java"
Cohesion: 0.12
Nodes (5): ForgotPasswordRequest, GoogleRequest, LoginRequest, RegisterRequest, ResetPasswordRequest

### Community 22 - "scripts"
Cohesion: 0.33
Nodes (6): scripts, build, ng, start, test, watch

### Community 23 - "ReleveNotesController.java"
Cohesion: 0.07
Nodes (17): JwksController, EcoleController, FiliereController, GlobalExceptionHandler, GlobalExceptionHandlerTest, CatalogueBacController, ProfileController, ReleveNotesController (+9 more)

### Community 30 - "list"
Cohesion: 0.06
Nodes (27): PageableFactory, CatalogueFilter, ComparaisonEcolesResponse, ComparaisonFilieresResponse, CritereAdmissionDto, EcoleDetail, EcoleResume, FiliereAvecFormations (+19 more)

### Community 31 - "Masari — Engineering school orientation platform"
Cohesion: 0.09
Nodes (22): Accounts and access (`auth-service`), API overview, Architecture, Backend, Configuration, Features, Frontend, Getting started (Docker) (+14 more)

### Community 32 - "profileservice/config/SecurityConfig.java"
Cohesion: 0.13
Nodes (5): SecurityConfig, OpenApiConfig, OpenApiConfig, SecurityConfig, SecurityConfig

### Community 33 - "google-sign-in-button.component.ts"
Cohesion: 0.12
Nodes (8): GoogleCredentialResponse, GoogleIdentityServices, GoogleSignInButtonComponent, initialize(), Window, LoginComponent, RegisterComponent, @angular/forms

### Community 34 - "Masari – Page d'accueil (Angular 18)"
Cohesion: 0.40
Nodes (4): Connexion Google, Lancer le projet, Masari – Page d'accueil (Angular 18), Structure

### Community 35 - "catalog.models.ts"
Cohesion: 0.19
Nodes (11): CritereComparaison, CatalogFilters, CritereAdmission, EcoleDetail, EcoleResume, FiliereAvecFormations, FiliereDetail, FiliereResume (+3 more)

### Community 45 - "ReleveNotesParcoursIntegrationTest"
Cohesion: 0.21
Nodes (3): ReleveNotesRepository, ReleveNotesParcoursIntegrationTest, ReleveNotesServiceTest

### Community 46 - "QuestionnaireComponent"
Cohesion: 0.10
Nodes (9): minArrayLength(), QuestionnaireComponent, domaines, QUESTIONNAIRE_STEPS, QuestionnaireField, QuestionnaireFieldKind, QuestionnaireOption, QuestionnaireStep (+1 more)

### Community 48 - "org.springframework.data.jpa.domain.Specification"
Cohesion: 0.07
Nodes (9): FiliereResume, EcoleService, FiliereService, EcoleSpecifications, FiliereSpecifications, FiliereControllerTest, EcoleSpecificationsTest, FiliereSpecificationsTest (+1 more)

### Community 49 - "catalog-testing.ts"
Cohesion: 0.22
Nodes (12): setup(), setup(), setup(), Formation, ActivatedRouteStubOptions, createActivatedRouteStub(), ecoleDetail(), ecoleResume() (+4 more)

### Community 50 - "devDependencies"
Cohesion: 0.18
Nodes (11): devDependencies, @angular/cli, @angular/compiler-cli, @angular-devkit/build-angular, @angular/platform-browser-dynamic, jasmine-core, karma, karma-chrome-launcher (+3 more)

### Community 51 - "org.junit.jupiter.api.Test"
Cohesion: 0.09
Nodes (10): ApiGatewayApplicationTests, AuthServiceApplicationTests, SecurityConfigTest, CatalogParcoursIntegrationTest, ConfigServiceApplicationTests, EurekaServiceApplicationTests, ProfileServiceApplicationTests, RecommendationServiceApplicationTests (+2 more)

### Community 52 - "@angular/common"
Cohesion: 0.11
Nodes (15): fr, FiliereBac, NiveauBac, NoteMatiere, ReleveNotesService, ResumeAcademique, ChampProfil, TYPES_BAC (+7 more)

### Community 53 - "catalog-service"
Cohesion: 0.18
Nodes (8): catalog-service, Configuration, Documentation interactive, Données de démonstration, Démarrage local, Organisation des packages, Stack, Tests et couverture

### Community 55 - "User"
Cohesion: 0.23
Nodes (3): PasswordResetToken, RefreshToken, User

### Community 57 - "QuestionnaireServiceTest.java"
Cohesion: 0.21
Nodes (6): FiliereServiceTest, QuestionnaireSubmissionResponse, QuestionnaireSubmission, QuestionnaireSubmissionRepository, QuestionnaireService, QuestionnaireServiceTest

### Community 58 - "5. Contrat d'API (base : `/catalog`)"
Cohesion: 0.40
Nodes (5): 5. Contrat d'API (base : `/catalog`), DTO (des `record` Java, dans le package `dto` ; **ne jamais exposer une entité**), Format des erreurs, Pagination et tri, Règles de la comparaison (RF10)

### Community 59 - "TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`"
Cohesion: 0.29
Nodes (7): 10. Hypothèses à valider avec l'équipe, 1. Contexte, 2. Exigences à réaliser, 3. Règles de travail (obligatoires), 6. Bonnes pratiques à respecter, 8. Hors périmètre (ne pas faire), TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`

### Community 61 - "dependencies"
Cohesion: 0.15
Nodes (13): dependencies, @angular/animations, @angular/cdk, @angular/common, @angular/compiler, @angular/core, @angular/forms, @angular/material (+5 more)

### Community 62 - "ReleveNotesService.java"
Cohesion: 0.05
Nodes (32): CatalogueBacProperties, FiliereProperties, MatiereProperties, CatalogueBacService, CategorieMatiere, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE (+24 more)

### Community 65 - "tsconfig.spec.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 66 - "app.routes.ts"
Cohesion: 0.09
Nodes (16): 6. Structure Angular suggérée, AdminComponent, AppComponent, routes, adminGuard(), authGuard(), authInterceptor(), AuthResponse (+8 more)

### Community 67 - "CatalogKind"
Cohesion: 0.20
Nodes (3): CatalogDetailComponent, CatalogKind, ComparisonSelectionService

### Community 68 - "API"
Cohesion: 0.40
Nodes (5): API, Comparaison (RF10), Erreurs, Exemples, Pagination et tri

### Community 70 - "karma.conf.js"
Cohesion: 0.29
Nodes (3): browserBinary, fs, path

### Community 78 - "uuid"
Cohesion: 0.24
Nodes (4): EcoleRepository, FiliereRepository, StudentProfileRepository, Étape 2 : repositories, DTO et mapping

### Community 86 - "Plan de réalisation du frontend catalogue Masari"
Cohesion: 0.22
Nodes (9): 1. Objectif, 3. Alignement avec le design existant, 7. Critères d'acceptation frontend, 8. Ordre conseillé d'implémentation, 9. Références du dépôt, Direction visuelle, Palette et règles à reprendre, Plan de réalisation du frontend catalogue Masari (+1 more)

### Community 87 - "ComparaisonService"
Cohesion: 0.16
Nodes (3): ComparaisonInvalideException, ComparaisonService, ComparaisonServiceTest

### Community 90 - ".filiere"
Cohesion: 0.29
Nodes (7): 2. Etat actuel du projet, A réaliser côté frontend, Déjà disponible, Limites du modèle actuel, Filtres (RF7), combinés en ET, tous optionnels, 4. Modèle de données (déjà créé : lis le code, ne le recrée pas), Filtres (RF7), identiques pour `/ecoles` et `/filieres`, combinés en **ET**, tous optionnels

### Community 92 - "9. Étapes"
Cohesion: 0.29
Nodes (7): 9. Étapes, Étape 0 : prérequis, Étape 4 : filtres, RF7, Étape 5 : comparaison, RF10, Étape 6 : intégration et couverture, Étape 7 : DevOps (CI et conteneur), Étape 8 : clôture

### Community 93 - "4. Parcours et écrans"
Cohesion: 0.33
Nodes (6): 4. Parcours et écrans, A. Catalogue des écoles, B. Catalogue des filières, C. Fiche école, D. Fiche filière, E. Comparaison

### Community 96 - "5. Contrat d'intégration API"
Cohesion: 0.50
Nodes (4): 5. Contrat d'intégration API, Erreurs et états réseau, Forme des réponses à typer côté Angular, Paramètres de liste

## Knowledge Gaps
- **45 isolated node(s):** `@angular/animations`, `@angular/compiler`, `tslib`, `zone.js`, `@angular-devkit/build-angular` (+40 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 448 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **50 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Étape 5 : comparaison, RF10` connect `9. Étapes` to `CatalogKind`, `ComparaisonService`?**
  _High betweenness centrality (0.267) - this node is a cross-community bridge._
- **What connects `@angular/animations`, `@angular/compiler`, `tslib` to the rest of the system?**
  _45 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AuthService` be split into smaller, more focused modules?**
  _Cohesion score 0.11052631578947368 - nodes in this community are weakly interconnected._
- **Why does `ComparaisonService` connect `ComparaisonService` to `uuid`, `org.springframework.data.jpa.domain.Specification`, `ReleveNotesController.java`, `list`, `EcoleControllerTest`, `9. Étapes`, `ReleveNotesService.java`?**
  _High betweenness centrality (0.258) - this node is a cross-community bridge._
- **Should `AuthController` be split into smaller, more focused modules?**
  _Cohesion score 0.13763440860215054 - nodes in this community are weakly interconnected._
- **Why does `CatalogKind` connect `CatalogKind` to `CatalogComparisonComponent`, `catalog-testing.ts`, `catalog.models.ts`, `CatalogListComponent`?**
  _High betweenness centrality (0.192) - this node is a cross-community bridge._
- **Should `options` be split into smaller, more focused modules?**
  _Cohesion score 0.050241545893719805 - nodes in this community are weakly interconnected._