# Graph Report - pfa  (2026-12-14)

## Corpus Check
- 221 files · ~55,572 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 67 file(s) not represented in the graph (top: (none) 37, .properties 18, .cmd 9)

## Summary
- 1501 nodes · 4209 edges · 91 communities (48 shown, 43 thin omitted)
- Extraction: 96% EXTRACTED · 4% INFERRED · 0% AMBIGUOUS · INFERRED: 182 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `3cd0023f`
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
- .dto
- tsconfig.app.json
- generate-dev-keys.sh
- com.saad:api-gateway
- com.saad:auth-service
- com.saad:pfa-backend
- NoteMatiereRequest.java
- @angular/router
- scripts
- ReleveNotesController.java
- EcoleIngenieur.java
- Masari — Engineering school orientation platform
- profileservice/config/SecurityConfig.java
- google-sign-in-button.component.ts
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
- ReleveNotes
- QuestionnaireComponent
- EcoleRepositoryTest.java
- Filiere
- EcoleIngenieur
- devDependencies
- org.junit.jupiter.api.Test
- student-transcripts.component.ts
- catalog-service
- ReleveNotesControllerTest
- EcoleControllerTest
- FiliereServiceTest.java
- list
- TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`
- FiliereControllerTest
- dependencies
- ReleveNotesService
- TokenServiceTest.java
- StudentProfileComponent
- tsconfig.spec.json
- app.routes.ts
- ReleveNotesDto
- API
- .ecole
- GlobalExceptionHandler
- EcoleRepository
- ComparaisonService.java
- ReleveNotesService.java
- AbstractPostgresTest
- PasswordResetService
- .depuis
- TypeEvaluation
- ReleveNotesControllerTest.java
- NiveauBac
- .comparerEcoles
- .creer
- CategorieMatiere

## God Nodes (most connected - your core abstractions)
1. `EcoleIngenieur` - 40 edges
2. `Filiere` - 38 edges
3. `QuestionnaireComponent` - 36 edges
4. `StudentTranscriptsComponent` - 34 edges
5. `@angular/core` - 33 edges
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
- `Étape 1 : fondations` --references--> `GlobalExceptionHandler`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/catalog-service/src/main/java/com/micro/service/catalogservice/exception/GlobalExceptionHandler.java

## Import Cycles
- None detected.

## Communities (91 total, 43 thin omitted)

### Community 0 - "AuthService"
Cohesion: 0.09
Nodes (5): AppComponent, routes, authInterceptor(), AuthService, initAuth()

### Community 1 - "User"
Cohesion: 0.14
Nodes (7): RefreshToken, User, RefreshTokenRepository, TokenService, AccessTokenTests, RefreshTokenTests, TokenServiceTest

### Community 2 - "PasswordResetServiceTest"
Cohesion: 0.21
Nodes (3): PasswordResetToken, PasswordResetTokenRepository, PasswordResetServiceTest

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
Cohesion: 0.19
Nodes (6): HeroComponent, HomeComponent, StatsComponent, StepsComponent, @angular/core, @angular/platform-browser-dynamic

### Community 10 - "org.springframework.boot.autoconfigure.SpringBootApplication"
Cohesion: 0.10
Nodes (9): ApiGatewayApplication, AuthServiceApplication, CatalogServiceApplication, ConfigServiceApplication, EurekaServiceApplication, ProfileServiceApplication, RecommendationServiceApplication, PfaBackendApplication (+1 more)

### Community 11 - ".dto"
Cohesion: 0.21
Nodes (4): UserDto, AuthResponse, 7. Stratégie de tests (JUnit Jupiter, obligatoire), Étape 1 : fondations

### Community 15 - "tsconfig.app.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 20 - "NoteMatiereRequest.java"
Cohesion: 0.14
Nodes (5): ForgotPasswordRequest, GoogleRequest, LoginRequest, RegisterRequest, ResetPasswordRequest

### Community 21 - "@angular/router"
Cohesion: 0.15
Nodes (5): ChatbotComponent, FooterComponent, fr, NavbarComponent, @angular/router

### Community 22 - "scripts"
Cohesion: 0.33
Nodes (6): scripts, build, ng, start, test, watch

### Community 23 - "ReleveNotesController.java"
Cohesion: 0.10
Nodes (14): JwksController, EcoleController, FiliereController, ComparaisonService, EcoleService, FiliereService, CatalogueBacController, ProfileController (+6 more)

### Community 30 - "EcoleIngenieur.java"
Cohesion: 0.17
Nodes (4): CritereAdmission, Formation, StudentProfile, QuestionnaireSubmission

### Community 31 - "Masari — Engineering school orientation platform"
Cohesion: 0.09
Nodes (22): Accounts and access (`auth-service`), API overview, Architecture, Backend, Configuration, Features, Frontend, Getting started (Docker) (+14 more)

### Community 32 - "profileservice/config/SecurityConfig.java"
Cohesion: 0.14
Nodes (5): SecurityConfig, OpenApiConfig, OpenApiConfig, SecurityConfig, SecurityConfig

### Community 33 - "google-sign-in-button.component.ts"
Cohesion: 0.15
Nodes (7): GoogleCredentialResponse, GoogleIdentityServices, GoogleSignInButtonComponent, initialize(), Window, LoginComponent, @angular/forms

### Community 34 - "Masari – Page d'accueil (Angular 18)"
Cohesion: 0.40
Nodes (4): Connexion Google, Lancer le projet, Masari – Page d'accueil (Angular 18), Structure

### Community 45 - "ReleveNotes"
Cohesion: 0.20
Nodes (4): ReleveNotes, ReleveNotesRepository, ReleveNotesParcoursIntegrationTest, ReleveNotesServiceTest

### Community 46 - "QuestionnaireComponent"
Cohesion: 0.10
Nodes (9): minArrayLength(), QuestionnaireComponent, domaines, QUESTIONNAIRE_STEPS, QuestionnaireField, QuestionnaireFieldKind, QuestionnaireOption, QuestionnaireStep (+1 more)

### Community 47 - "EcoleRepositoryTest.java"
Cohesion: 0.32
Nodes (4): CatalogServiceApplicationTests, EcoleRepositoryTest, FiliereRepositoryTest, AbstractPostgresTest

### Community 48 - "Filiere"
Cohesion: 0.19
Nodes (3): Filiere, FiliereSpecifications, FiliereSpecificationsTest

### Community 49 - "EcoleIngenieur"
Cohesion: 0.27
Nodes (3): EcoleIngenieur, EcoleSpecifications, EcoleSpecificationsTest

### Community 50 - "devDependencies"
Cohesion: 0.18
Nodes (11): devDependencies, @angular/cli, @angular/compiler-cli, @angular-devkit/build-angular, @angular/platform-browser-dynamic, jasmine-core, karma, karma-chrome-launcher (+3 more)

### Community 51 - "org.junit.jupiter.api.Test"
Cohesion: 0.10
Nodes (9): ApiGatewayApplicationTests, AuthServiceApplicationTests, SecurityConfigTest, CatalogParcoursIntegrationTest, ConfigServiceApplicationTests, EurekaServiceApplicationTests, RecommendationServiceApplicationTests, PfaBackendApplicationTests (+1 more)

### Community 52 - "student-transcripts.component.ts"
Cohesion: 0.11
Nodes (13): FiliereBac, NiveauBac, NoteMatiere, ReleveNotesService, ResumeAcademique, ChampProfil, TYPES_BAC, StudentProfile (+5 more)

### Community 53 - "catalog-service"
Cohesion: 0.22
Nodes (8): catalog-service, Configuration, Documentation interactive, Données de démonstration, Démarrage local, Organisation des packages, Stack, Tests et couverture

### Community 57 - "FiliereServiceTest.java"
Cohesion: 0.13
Nodes (5): PageableFactory, CatalogueFilter, ParametreInvalideException, EcoleServiceTest, FiliereServiceTest

### Community 58 - "list"
Cohesion: 0.14
Nodes (18): ComparaisonEcolesResponse, ComparaisonFilieresResponse, CritereAdmissionDto, EcoleDetail, EcoleResume, FiliereAvecFormations, FiliereDetail, FiliereResume (+10 more)

### Community 59 - "TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`"
Cohesion: 0.12
Nodes (15): 10. Hypothèses à valider avec l'équipe, 1. Contexte, 2. Exigences à réaliser, 3. Règles de travail (obligatoires), 4. Modèle de données (déjà créé : lis le code, ne le recrée pas), 6. Bonnes pratiques à respecter, 8. Hors périmètre (ne pas faire), 9. Étapes (+7 more)

### Community 61 - "dependencies"
Cohesion: 0.15
Nodes (13): dependencies, @angular/animations, @angular/cdk, @angular/common, @angular/compiler, @angular/core, @angular/forms, @angular/material (+5 more)

### Community 65 - "tsconfig.spec.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 66 - "app.routes.ts"
Cohesion: 0.12
Nodes (9): AdminComponent, adminGuard(), authGuard(), AuthResponse, GoogleConfig, User, ForgotPasswordComponent, ProfileComponent (+1 more)

### Community 67 - "ReleveNotesDto"
Cohesion: 0.24
Nodes (3): NoteMatiereDto, ReleveNotesDto, ReleveNotesMapper

### Community 68 - "API"
Cohesion: 0.33
Nodes (6): API, Comparaison (RF10), Erreurs, Exemples, Filtres (RF7), combinés en ET, tous optionnels, Pagination et tri

### Community 69 - ".ecole"
Cohesion: 0.13
Nodes (3): EcoleMapperTest, FiliereMapperTest, CatalogTestData

### Community 78 - "EcoleRepository"
Cohesion: 0.31
Nodes (3): EcoleRepository, FiliereRepository, Étape 2 : repositories, DTO et mapping

### Community 79 - "ComparaisonService.java"
Cohesion: 0.12
Nodes (3): RessourceIntrouvableException, EcoleMapper, FiliereMapper

### Community 80 - "ReleveNotesService.java"
Cohesion: 0.24
Nodes (3): CatalogueBacService, FiliereBacDto, MatiereBacDto

### Community 81 - "AbstractPostgresTest"
Cohesion: 0.14
Nodes (4): DockerDisponibleCondition, ProfileServiceApplicationTests, AbstractPostgresTest, DockerDisponibleCondition

### Community 82 - "PasswordResetService"
Cohesion: 0.16
Nodes (3): UserRepository, PasswordResetMailer, PasswordResetService

### Community 84 - "TypeEvaluation"
Cohesion: 0.22
Nodes (6): TypeEvaluation, CONTROLE_CONTINU, EXAMEN_NATIONAL, EXAMEN_REGIONAL, NoteMatiereRequest, ReleveNotesRequest

### Community 85 - "ReleveNotesControllerTest.java"
Cohesion: 0.05
Nodes (13): StudentProfileDto, StudentProfileRequest, StudentProfileMapper, StudentProfileRepository, StudentProfileService, ProfileControllerTest, ProfileParcoursIntegrationTest, StudentProfileServiceTest (+5 more)

### Community 86 - "NiveauBac"
Cohesion: 0.19
Nodes (6): CatalogueBacProperties, FiliereProperties, MatiereProperties, NiveauBac, DEUXIEME_BAC, PREMIERE_BAC

### Community 91 - "CategorieMatiere"
Cohesion: 0.13
Nodes (14): CategorieMatiere, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES, MATHEMATIQUES, PHYSIQUE_CHIMIE, SCIENCES_AGRONOMIQUES (+6 more)

## Knowledge Gaps
- **45 isolated node(s):** `@angular/animations`, `@angular/compiler`, `tslib`, `zone.js`, `@angular-devkit/build-angular` (+40 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 389 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **43 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `CategorieMatiere` connect `CategorieMatiere` to `ReleveNotesDto`, `ReleveNotesService.java`, `TypeEvaluation`, `ReleveNotesControllerTest.java`, `NiveauBac`, `ReleveNotesService`, `EcoleIngenieur.java`?**
  _High betweenness centrality (0.020) - this node is a cross-community bridge._
- **What connects `@angular/animations`, `@angular/compiler`, `tslib` to the rest of the system?**
  _45 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AuthService` be split into smaller, more focused modules?**
  _Cohesion score 0.09230769230769231 - nodes in this community are weakly interconnected._
- **Why does `User` connect `User` to `PasswordResetServiceTest`, `AuthController`, `AuthController.java`, `.dto`, `EcoleRepository`, `PasswordResetService`, `ReleveNotesControllerTest.java`, `User.java`, `EcoleIngenieur.java`, `TokenServiceTest.java`?**
  _High betweenness centrality (0.018) - this node is a cross-community bridge._
- **Should `User` be split into smaller, more focused modules?**
  _Cohesion score 0.1431451612903226 - nodes in this community are weakly interconnected._
- **Why does `AuthController` connect `AuthController` to `AuthController.java`, `User`, `PasswordResetService`, `.dto`?**
  _High betweenness centrality (0.017) - this node is a cross-community bridge._
- **Should `options` be split into smaller, more focused modules?**
  _Cohesion score 0.050241545893719805 - nodes in this community are weakly interconnected._