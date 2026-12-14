# Graph Report - pfa  (2026-12-13)

## Corpus Check
- 206 files · ~49,144 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 67 file(s) not represented in the graph (top: (none) 37, .properties 18, .cmd 9)

## Summary
- 1389 nodes · 3874 edges · 87 communities (39 shown, 48 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 181 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `0d3fab69`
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
- home.component.ts
- org.springframework.boot.autoconfigure.SpringBootApplication
- profileservice/config/SecurityConfig.java
- tsconfig.app.json
- generate-dev-keys.sh
- com.saad:api-gateway
- com.saad:auth-service
- com.saad:pfa-backend
- NoteMatiereRequest.java
- main.ts
- google-sign-in-button.component.ts
- ReleveNotesController.java
- EcoleIngenieur.java
- PFA — Run the project
- org.junit.jupiter.api.Test
- @angular/core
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
- ReleveNotesServiceTest.java
- ReleveNotesService
- .ecole
- ReleveNotesDto
- student-profile.component.ts
- student-transcripts.component.ts
- API
- AbstractPostgresTest
- ProfileControllerTest
- .creer
- RessourceIntrouvableException
- list
- TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`
- FiliereControllerTest
- dependencies
- devDependencies
- ReleveNotesControllerTest
- StudentProfileComponent
- tsconfig.spec.json
- admin.component.ts
- .depuis
- TokenServiceTest.java
- .comparerEcoles
- FiliereServiceTest.java
- EcoleRepository
- EcoleIngenieur
- ReleveNotesService.java
- Filiere
- PasswordResetMailer
- EcoleControllerTest
- ProfileParcoursIntegrationTest
- uuid
- CategorieMatiere

## God Nodes (most connected - your core abstractions)
1. `EcoleIngenieur` - 40 edges
2. `Filiere` - 38 edges
3. `StudentTranscriptsComponent` - 31 edges
4. `ReleveNotesService` - 31 edges
5. `AuthService` - 30 edges
6. `User` - 30 edges
7. `StatutEcole` - 29 edges
8. `@angular/core` - 28 edges
9. `ReleveNotes` - 25 edges
10. `AuthController` - 23 edges

## Surprising Connections (you probably didn't know these)
- `Étape 4 : filtres, RF7` --references--> `CatalogueFilter`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/catalog-service/src/main/java/com/micro/service/catalogservice/dto/CatalogueFilter.java
- `10. Hypothèses à valider avec l'équipe` --references--> `EcoleIngenieur`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/catalog-service/src/main/java/com/micro/service/catalogservice/entity/EcoleIngenieur.java
- `Étape 5 : comparaison, RF10` --references--> `ComparaisonService`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/catalog-service/src/main/java/com/micro/service/catalogservice/service/ComparaisonService.java
- `7. Stratégie de tests (JUnit Jupiter, obligatoire)` --references--> `PasswordResetServiceTest`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/auth-service/src/test/java/com/saad/authservice/service/PasswordResetServiceTest.java
- `5. Contrat d'API (base : `/catalog`)` --references--> `ComparaisonEcolesResponse`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/catalog-service/src/main/java/com/micro/service/catalogservice/dto/ComparaisonEcolesResponse.java

## Import Cycles
- None detected.

## Communities (87 total, 48 thin omitted)

### Community 1 - "User"
Cohesion: 0.11
Nodes (8): PasswordResetToken, RefreshToken, User, RefreshTokenRepository, TokenService, AccessTokenTests, RefreshTokenTests, TokenServiceTest

### Community 2 - "PasswordResetServiceTest"
Cohesion: 0.18
Nodes (4): PasswordResetTokenRepository, UserRepository, PasswordResetService, PasswordResetServiceTest

### Community 3 - "AuthController"
Cohesion: 0.18
Nodes (6): AuthController, GoogleRequest, LoginRequest, MessageResponse, RegisterRequest, ResetPasswordRequest

### Community 4 - "options"
Cohesion: 0.05
Nodes (45): build, serve, test, builder, configurations, defaultConfiguration, options, development (+37 more)

### Community 6 - "package.json"
Cohesion: 0.08
Nodes (23): name, private, scripts, build, ng, start, test, watch (+15 more)

### Community 7 - "compilerOptions"
Cohesion: 0.08
Nodes (23): angularCompilerOptions, enableI18nLegacyMessageIdFormat, strictInjectionParameters, strictInputAccessModifiers, strictTemplates, compileOnSave, compilerOptions, declaration (+15 more)

### Community 8 - "AuthController.java"
Cohesion: 0.10
Nodes (7): Provider, GOOGLE, LOCAL, Role, ADMIN, STUDENT, RoleRequest

### Community 9 - "home.component.ts"
Cohesion: 0.19
Nodes (4): HeroComponent, HomeComponent, StatsComponent, StepsComponent

### Community 10 - "org.springframework.boot.autoconfigure.SpringBootApplication"
Cohesion: 0.10
Nodes (9): ApiGatewayApplication, AuthServiceApplication, CatalogServiceApplication, ConfigServiceApplication, EurekaServiceApplication, ProfileServiceApplication, RecommendationServiceApplication, PfaBackendApplication (+1 more)

### Community 11 - "profileservice/config/SecurityConfig.java"
Cohesion: 0.14
Nodes (4): SecurityConfig, OpenApiConfig, OpenApiConfig, SecurityConfig

### Community 15 - "tsconfig.app.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 21 - "main.ts"
Cohesion: 0.14
Nodes (6): AppComponent, routes, authInterceptor(), FooterComponent, NavbarComponent, @angular/platform-browser

### Community 22 - "google-sign-in-button.component.ts"
Cohesion: 0.21
Nodes (5): GoogleCredentialResponse, GoogleIdentityServices, GoogleSignInButtonComponent, initialize(), Window

### Community 23 - "ReleveNotesController.java"
Cohesion: 0.12
Nodes (11): EcoleController, FiliereController, ComparaisonService, EcoleService, FiliereService, CatalogueBacController, ProfileController, ReleveNotesController (+3 more)

### Community 31 - "PFA — Run the project"
Cohesion: 0.18
Nodes (10): Backend (per microservice), Frontend, One command (Docker), PFA — Run the project, Project layout, Requirements, Same flow with curl, Test password reset (US04) (+2 more)

### Community 32 - "org.junit.jupiter.api.Test"
Cohesion: 0.10
Nodes (9): ApiGatewayApplicationTests, AuthServiceApplicationTests, SecurityConfigTest, CatalogParcoursIntegrationTest, ConfigServiceApplicationTests, EurekaServiceApplicationTests, RecommendationServiceApplicationTests, PfaBackendApplicationTests (+1 more)

### Community 33 - "@angular/core"
Cohesion: 0.15
Nodes (13): adminGuard(), authGuard(), AuthResponse, GoogleConfig, ForgotPasswordComponent, LoginComponent, ProfileComponent, ResetPasswordComponent (+5 more)

### Community 34 - "Masari – Page d'accueil (Angular 18)"
Cohesion: 0.40
Nodes (4): Connexion Google, Lancer le projet, Masari – Page d'accueil (Angular 18), Structure

### Community 45 - "ReleveNotesServiceTest.java"
Cohesion: 0.19
Nodes (4): ReleveNotes, ReleveNotesRepository, ReleveNotesParcoursIntegrationTest, ReleveNotesServiceTest

### Community 47 - "ReleveNotesService"
Cohesion: 0.24
Nodes (3): NoteMatiere, ReleveNotesMapper, ReleveNotesService

### Community 49 - "ReleveNotesDto"
Cohesion: 0.16
Nodes (6): TypeEvaluation, CONTROLE_CONTINU, EXAMEN_NATIONAL, EXAMEN_REGIONAL, NoteMatiereDto, ReleveNotesDto

### Community 51 - "student-profile.component.ts"
Cohesion: 0.20
Nodes (6): fr, ChampProfil, TYPES_BAC, StudentProfile, StudentProfilePayload, StudentProfileService

### Community 52 - "student-transcripts.component.ts"
Cohesion: 0.15
Nodes (11): FiliereBac, MatiereBac, NiveauBac, NoteMatiere, ReleveNotes, ReleveNotesService, ResumeAcademique, TypeEvaluation (+3 more)

### Community 53 - "API"
Cohesion: 0.13
Nodes (14): API, catalog-service, Comparaison (RF10), Configuration, Documentation interactive, Données de démonstration, Démarrage local, Erreurs (+6 more)

### Community 54 - "AbstractPostgresTest"
Cohesion: 0.14
Nodes (4): DockerDisponibleCondition, ProfileServiceApplicationTests, AbstractPostgresTest, DockerDisponibleCondition

### Community 56 - ".creer"
Cohesion: 0.10
Nodes (5): PageableFactory, GlobalExceptionHandler, ParametreInvalideException, PageableFactoryTest, GlobalExceptionHandlerTest

### Community 58 - "list"
Cohesion: 0.12
Nodes (11): ComparaisonEcolesResponse, ComparaisonFilieresResponse, CritereAdmissionDto, EcoleDetail, EcoleResume, FiliereAvecFormations, FiliereDetail, FiliereResume (+3 more)

### Community 59 - "TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`"
Cohesion: 0.07
Nodes (26): UserDto, AuthResponse, 10. Hypothèses à valider avec l'équipe, 1. Contexte, 2. Exigences à réaliser, 3. Règles de travail (obligatoires), 4. Modèle de données (déjà créé : lis le code, ne le recrée pas), 5. Contrat d'API (base : `/catalog`) (+18 more)

### Community 61 - "dependencies"
Cohesion: 0.18
Nodes (11): dependencies, @angular/animations, @angular/common, @angular/compiler, @angular/core, @angular/forms, @angular/platform-browser, @angular/router (+3 more)

### Community 62 - "devDependencies"
Cohesion: 0.18
Nodes (11): devDependencies, @angular/cli, @angular/compiler-cli, @angular-devkit/build-angular, @angular/platform-browser-dynamic, jasmine-core, karma, karma-chrome-launcher (+3 more)

### Community 65 - "tsconfig.spec.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 68 - "TokenServiceTest.java"
Cohesion: 0.13
Nodes (3): JwtConfig, RsaKeyProperties, JwksController

### Community 77 - "FiliereServiceTest.java"
Cohesion: 0.14
Nodes (6): CatalogueFilter, StatutEcole, PRIVE, PUBLIC, EcoleServiceTest, FiliereServiceTest

### Community 78 - "EcoleRepository"
Cohesion: 0.24
Nodes (6): EcoleRepository, CatalogServiceApplicationTests, EcoleRepositoryTest, FiliereRepositoryTest, AbstractPostgresTest, CatalogTestData

### Community 79 - "EcoleIngenieur"
Cohesion: 0.27
Nodes (3): EcoleIngenieur, EcoleSpecifications, EcoleSpecificationsTest

### Community 80 - "ReleveNotesService.java"
Cohesion: 0.12
Nodes (8): CatalogueBacService, NiveauBac, DEUXIEME_BAC, PREMIERE_BAC, FiliereBacDto, MatiereBacDto, NoteMatiereRequest, ReleveNotesRequest

### Community 81 - "Filiere"
Cohesion: 0.16
Nodes (4): Filiere, FiliereRepository, FiliereSpecifications, FiliereSpecificationsTest

### Community 85 - "uuid"
Cohesion: 0.15
Nodes (7): StudentProfileDto, StudentProfileRequest, StudentProfile, StudentProfileMapper, StudentProfileRepository, StudentProfileService, StudentProfileServiceTest

### Community 91 - "CategorieMatiere"
Cohesion: 0.11
Nodes (17): CatalogueBacProperties, FiliereProperties, MatiereProperties, CategorieMatiere, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES (+9 more)

## Knowledge Gaps
- **45 isolated node(s):** `@angular/animations`, `@angular/compiler`, `tslib`, `zone.js`, `@angular-devkit/build-angular` (+40 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 355 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **48 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `API` connect `API` to `list`?**
  _High betweenness centrality (0.013) - this node is a cross-community bridge._
- **What connects `@angular/animations`, `@angular/compiler`, `tslib` to the rest of the system?**
  _45 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AuthService` be split into smaller, more focused modules?**
  _Cohesion score 0.11052631578947368 - nodes in this community are weakly interconnected._
- **Why does `EcoleIngenieur` connect `EcoleIngenieur` to `.comparerEcoles`, `FiliereServiceTest.java`, `EcoleRepository`, `EcoleControllerTest.java`, `.ecole`, `Filiere`, `RessourceIntrouvableException`, `list`, `TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service``, `EcoleIngenieur.java`?**
  _High betweenness centrality (0.013) - this node is a cross-community bridge._
- **Should `User` be split into smaller, more focused modules?**
  _Cohesion score 0.11282051282051282 - nodes in this community are weakly interconnected._
- **Why does `User` connect `User` to `PasswordResetServiceTest`, `AuthController`, `TokenServiceTest.java`, `AuthController.java`, `TokenService.java`, `uuid`, `TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service``, `EcoleIngenieur.java`?**
  _High betweenness centrality (0.013) - this node is a cross-community bridge._
- **Should `options` be split into smaller, more focused modules?**
  _Cohesion score 0.050241545893719805 - nodes in this community are weakly interconnected._