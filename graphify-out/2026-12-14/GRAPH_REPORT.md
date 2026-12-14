# Graph Report - pfa  (2026-12-14)

## Corpus Check
- 219 files · ~54,643 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 67 file(s) not represented in the graph (top: (none) 37, .properties 18, .cmd 9)

## Summary
- 1495 nodes · 4194 edges · 84 communities (40 shown, 44 thin omitted)
- Extraction: 96% EXTRACTED · 4% INFERRED · 0% AMBIGUOUS · INFERRED: 182 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `437b428c`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AuthService
- User
- PasswordResetServiceTest
- AuthController
- options
- StudentTranscriptsComponent
- package.json
- compilerOptions
- AuthController.java
- @angular/core
- org.springframework.boot.autoconfigure.SpringBootApplication
- TokenServiceTest.java
- tsconfig.app.json
- generate-dev-keys.sh
- com.saad:api-gateway
- com.saad:auth-service
- com.saad:pfa-backend
- TypeEvaluation
- app.component.ts
- google-sign-in-button.component.ts
- ReleveNotesController.java
- EcoleIngenieur.java
- Masari — Engineering school orientation platform
- profileservice/config/SecurityConfig.java
- app.routes.ts
- Masari – Page d'accueil (Angular 18)
- RegisterComponent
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
- ReleveNotesService
- Filiere
- EcoleIngenieur
- devDependencies
- org.springframework.boot.test.context.SpringBootTest
- student-transcripts.component.ts
- catalog-service
- ReleveNotesControllerTest
- student-profile.component.ts
- CatalogueFilter
- FiliereServiceTest.java
- TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`
- FiliereControllerTest
- dependencies
- FiliereBacDto
- PasswordResetToken
- StudentProfileComponent
- tsconfig.spec.json
- admin.component.ts
- NoteMatiereDto
- ProfileControllerTest
- .ecole
- GlobalExceptionHandler
- PasswordResetService
- PasswordResetMailer
- org.junit.jupiter.api.Test
- list
- .toDetail
- CatalogueBacProperties
- ReleveNotesService.java

## God Nodes (most connected - your core abstractions)
1. `EcoleIngenieur` - 40 edges
2. `Filiere` - 38 edges
3. `QuestionnaireComponent` - 36 edges
4. `StudentTranscriptsComponent` - 33 edges
5. `@angular/core` - 31 edges
6. `ReleveNotesService` - 31 edges
7. `AuthService` - 30 edges
8. `User` - 30 edges
9. `StatutEcole` - 29 edges
10. `ReleveNotes` - 25 edges

## Surprising Connections (you probably didn't know these)
- `Étape 4 : filtres, RF7` --references--> `CatalogueFilter`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/catalog-service/src/main/java/com/micro/service/catalogservice/dto/CatalogueFilter.java
- `10. Hypothèses à valider avec l'équipe` --references--> `EcoleIngenieur`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/catalog-service/src/main/java/com/micro/service/catalogservice/entity/EcoleIngenieur.java
- `Étape 5 : comparaison, RF10` --references--> `ComparaisonService`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/catalog-service/src/main/java/com/micro/service/catalogservice/service/ComparaisonService.java
- `7. Stratégie de tests (JUnit Jupiter, obligatoire)` --references--> `PasswordResetServiceTest`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/auth-service/src/test/java/com/saad/authservice/service/PasswordResetServiceTest.java
- `5. Contrat d'API (base : `/catalog`)` --references--> `EcoleDetail`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/catalog-service/src/main/java/com/micro/service/catalogservice/dto/EcoleDetail.java

## Import Cycles
- None detected.

## Communities (84 total, 44 thin omitted)

### Community 1 - "User"
Cohesion: 0.14
Nodes (7): RefreshToken, User, RefreshTokenRepository, TokenService, AccessTokenTests, RefreshTokenTests, TokenServiceTest

### Community 3 - "AuthController"
Cohesion: 0.11
Nodes (10): AuthController, UserDto, AuthResponse, GoogleRequest, LoginRequest, MessageResponse, RegisterRequest, ResetPasswordRequest (+2 more)

### Community 4 - "options"
Cohesion: 0.05
Nodes (45): build, serve, test, builder, configurations, defaultConfiguration, options, development (+37 more)

### Community 6 - "package.json"
Cohesion: 0.07
Nodes (27): name, private, scripts, build, ng, start, test, watch (+19 more)

### Community 7 - "compilerOptions"
Cohesion: 0.08
Nodes (23): angularCompilerOptions, enableI18nLegacyMessageIdFormat, strictInjectionParameters, strictInputAccessModifiers, strictTemplates, compileOnSave, compilerOptions, declaration (+15 more)

### Community 8 - "AuthController.java"
Cohesion: 0.10
Nodes (7): Provider, GOOGLE, LOCAL, Role, ADMIN, STUDENT, RoleRequest

### Community 9 - "@angular/core"
Cohesion: 0.17
Nodes (6): HeroComponent, HomeComponent, StatsComponent, StepsComponent, @angular/core, @angular/platform-browser-dynamic

### Community 10 - "org.springframework.boot.autoconfigure.SpringBootApplication"
Cohesion: 0.10
Nodes (9): ApiGatewayApplication, AuthServiceApplication, CatalogServiceApplication, ConfigServiceApplication, EurekaServiceApplication, ProfileServiceApplication, RecommendationServiceApplication, PfaBackendApplication (+1 more)

### Community 15 - "tsconfig.app.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 20 - "TypeEvaluation"
Cohesion: 0.22
Nodes (6): TypeEvaluation, CONTROLE_CONTINU, EXAMEN_NATIONAL, EXAMEN_REGIONAL, NoteMatiereRequest, ReleveNotesRequest

### Community 21 - "app.component.ts"
Cohesion: 0.18
Nodes (3): AppComponent, FooterComponent, NavbarComponent

### Community 22 - "google-sign-in-button.component.ts"
Cohesion: 0.21
Nodes (5): GoogleCredentialResponse, GoogleIdentityServices, GoogleSignInButtonComponent, initialize(), Window

### Community 23 - "ReleveNotesController.java"
Cohesion: 0.09
Nodes (16): JwksController, EcoleController, FiliereController, ComparaisonService, EcoleService, FiliereService, CatalogueBacController, ProfileController (+8 more)

### Community 30 - "EcoleIngenieur.java"
Cohesion: 0.09
Nodes (11): CritereAdmission, Formation, StudentProfileDto, NoteMatiere, ReleveNotes, StudentProfile, StudentProfileMapper, StudentProfileRepository (+3 more)

### Community 31 - "Masari — Engineering school orientation platform"
Cohesion: 0.09
Nodes (22): Accounts and access (`auth-service`), API overview, Architecture, Backend, Configuration, Features, Frontend, Getting started (Docker) (+14 more)

### Community 32 - "profileservice/config/SecurityConfig.java"
Cohesion: 0.13
Nodes (5): SecurityConfig, OpenApiConfig, OpenApiConfig, SecurityConfig, SecurityConfig

### Community 33 - "app.routes.ts"
Cohesion: 0.14
Nodes (14): routes, adminGuard(), authGuard(), authInterceptor(), AuthResponse, GoogleConfig, ForgotPasswordComponent, LoginComponent (+6 more)

### Community 34 - "Masari – Page d'accueil (Angular 18)"
Cohesion: 0.40
Nodes (4): Connexion Google, Lancer le projet, Masari – Page d'accueil (Angular 18), Structure

### Community 45 - "ReleveNotesParcoursIntegrationTest"
Cohesion: 0.21
Nodes (3): ReleveNotesRepository, ReleveNotesParcoursIntegrationTest, ReleveNotesServiceTest

### Community 46 - "QuestionnaireComponent"
Cohesion: 0.10
Nodes (9): minArrayLength(), QuestionnaireComponent, domaines, QUESTIONNAIRE_STEPS, QuestionnaireField, QuestionnaireFieldKind, QuestionnaireOption, QuestionnaireStep (+1 more)

### Community 48 - "Filiere"
Cohesion: 0.13
Nodes (3): Filiere, FiliereMapper, FiliereSpecifications

### Community 49 - "EcoleIngenieur"
Cohesion: 0.25
Nodes (3): EcoleIngenieur, EcoleSpecifications, EcoleSpecificationsTest

### Community 50 - "devDependencies"
Cohesion: 0.18
Nodes (11): devDependencies, @angular/cli, @angular/compiler-cli, @angular-devkit/build-angular, @angular/platform-browser-dynamic, jasmine-core, karma, karma-chrome-launcher (+3 more)

### Community 51 - "org.springframework.boot.test.context.SpringBootTest"
Cohesion: 0.06
Nodes (14): ApiGatewayApplicationTests, AuthServiceApplicationTests, CatalogServiceApplicationTests, AbstractPostgresTest, DockerDisponibleCondition, ConfigServiceApplicationTests, EurekaServiceApplicationTests, ProfileParcoursIntegrationTest (+6 more)

### Community 52 - "student-transcripts.component.ts"
Cohesion: 0.16
Nodes (9): FiliereBac, MatiereBac, NiveauBac, NoteMatiere, ReleveNotes, ReleveNotesService, ResumeAcademique, ANNEES (+1 more)

### Community 53 - "catalog-service"
Cohesion: 0.22
Nodes (8): catalog-service, Configuration, Documentation interactive, Données de démonstration, Démarrage local, Organisation des packages, Stack, Tests et couverture

### Community 55 - "student-profile.component.ts"
Cohesion: 0.21
Nodes (5): fr, ChampProfil, TYPES_BAC, StudentProfilePayload, StudentProfileService

### Community 57 - "CatalogueFilter"
Cohesion: 0.12
Nodes (4): PageableFactory, CatalogueFilter, ParametreInvalideException, CatalogueFilterTest

### Community 58 - "FiliereServiceTest.java"
Cohesion: 0.15
Nodes (13): EcoleDetail, EcoleResume, FiliereAvecFormations, FiliereResume, StatutEcole, PRIVE, PUBLIC, EcoleRepository (+5 more)

### Community 59 - "TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`"
Cohesion: 0.12
Nodes (16): 10. Hypothèses à valider avec l'équipe, 1. Contexte, 2. Exigences à réaliser, 3. Règles de travail (obligatoires), 4. Modèle de données (déjà créé : lis le code, ne le recrée pas), 6. Bonnes pratiques à respecter, 8. Hors périmètre (ne pas faire), 9. Étapes (+8 more)

### Community 60 - "FiliereControllerTest"
Cohesion: 0.09
Nodes (3): ComparaisonInvalideException, RessourceIntrouvableException, FiliereControllerTest

### Community 61 - "dependencies"
Cohesion: 0.15
Nodes (13): dependencies, @angular/animations, @angular/cdk, @angular/common, @angular/compiler, @angular/core, @angular/forms, @angular/material (+5 more)

### Community 62 - "FiliereBacDto"
Cohesion: 0.17
Nodes (6): CatalogueBacService, NiveauBac, DEUXIEME_BAC, PREMIERE_BAC, FiliereBacDto, MatiereBacDto

### Community 65 - "tsconfig.spec.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 69 - ".ecole"
Cohesion: 0.16
Nodes (3): FiliereMapperTest, ComparaisonServiceTest, FiliereServiceTest

### Community 80 - "PasswordResetService"
Cohesion: 0.15
Nodes (3): PasswordResetTokenRepository, UserRepository, PasswordResetService

### Community 83 - "org.junit.jupiter.api.Test"
Cohesion: 0.08
Nodes (5): SecurityConfigTest, CatalogParcoursIntegrationTest, EcoleControllerTest, PageableFactoryTest, EcoleServiceTest

### Community 85 - "list"
Cohesion: 0.05
Nodes (23): ForgotPasswordRequest, API, Comparaison (RF10), Erreurs, Exemples, Filtres (RF7), combinés en ET, tous optionnels, Pagination et tri, ComparaisonEcolesResponse (+15 more)

### Community 88 - "CatalogueBacProperties"
Cohesion: 0.60
Nodes (3): CatalogueBacProperties, FiliereProperties, MatiereProperties

### Community 91 - "ReleveNotesService.java"
Cohesion: 0.14
Nodes (14): CategorieMatiere, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES, MATHEMATIQUES, PHYSIQUE_CHIMIE, SCIENCES_AGRONOMIQUES (+6 more)

## Knowledge Gaps
- **45 isolated node(s):** `@angular/animations`, `@angular/compiler`, `tslib`, `zone.js`, `@angular-devkit/build-angular` (+40 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 388 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **44 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `User` connect `User` to `PasswordResetServiceTest`, `AuthController`, `AuthController.java`, `TokenServiceTest.java`, `PasswordResetService`, `list`, `EcoleIngenieur.java`, `PasswordResetToken`?**
  _High betweenness centrality (0.021) - this node is a cross-community bridge._
- **What connects `@angular/animations`, `@angular/compiler`, `tslib` to the rest of the system?**
  _45 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AuthService` be split into smaller, more focused modules?**
  _Cohesion score 0.11052631578947368 - nodes in this community are weakly interconnected._
- **Why does `EcoleIngenieur` connect `EcoleIngenieur` to `.ecole`, `Filiere`, `PasswordResetService`, `org.junit.jupiter.api.Test`, `list`, `.toDetail`, `FiliereServiceTest.java`, `TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service``, `EcoleIngenieur.java`?**
  _High betweenness centrality (0.015) - this node is a cross-community bridge._
- **Should `User` be split into smaller, more focused modules?**
  _Cohesion score 0.14112903225806453 - nodes in this community are weakly interconnected._
- **Why does `@angular/core` connect `@angular/core` to `app.routes.ts`, `admin.component.ts`, `package.json`, `student-transcripts.component.ts`, `app.component.ts`, `google-sign-in-button.component.ts`, `student-profile.component.ts`?**
  _High betweenness centrality (0.014) - this node is a cross-community bridge._
- **Should `AuthController` be split into smaller, more focused modules?**
  _Cohesion score 0.10510510510510511 - nodes in this community are weakly interconnected._