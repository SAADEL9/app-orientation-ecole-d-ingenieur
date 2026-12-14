# Graph Report - pfa  (2026-12-14)

## Corpus Check
- 206 files · ~49,201 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 67 file(s) not represented in the graph (top: (none) 37, .properties 18, .cmd 9)

## Summary
- 1390 nodes · 3882 edges · 93 communities (41 shown, 52 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 181 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `0d3fab69`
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
- @angular/core
- org.springframework.boot.autoconfigure.SpringBootApplication
- profileservice/config/SecurityConfig.java
- tsconfig.app.json
- generate-dev-keys.sh
- com.saad:api-gateway
- com.saad:auth-service
- com.saad:pfa-backend
- NoteMatiereRequest.java
- app.component.ts
- google-sign-in-button.component.ts
- ReleveNotesController.java
- EcoleIngenieur.java
- PFA — Run the project
- org.junit.jupiter.api.Test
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
- ReleveNotes
- ReleveNotesService
- EcoleRepository
- TypeEvaluation
- ReleveNotesService.java
- student-transcripts.component.ts
- catalog-service
- org.springframework.test.context.ActiveProfiles
- ProfileControllerTest
- GlobalExceptionHandler
- RessourceIntrouvableException
- list
- CatalogueFilter
- FiliereControllerTest
- dependencies
- devDependencies
- ReleveNotesControllerTest
- StudentProfileComponent
- tsconfig.spec.json
- admin.component.ts
- EcoleControllerTest.java
- org.springframework.context.annotation.Bean
- .comparerEcoles
- StatutEcole
- EcoleIngenieur
- FiliereBacDto
- Filiere
- org.springframework.stereotype.Service
- EcoleControllerTest
- ProfileParcoursIntegrationTest
- org.springframework.transaction.annotation.Transactional
- User
- FiliereMapper
- catalogservice/support/DockerDisponibleCondition.java
- .creer
- FiliereRepository
- CategorieMatiere
- ReleveNotesParcoursIntegrationTest

## God Nodes (most connected - your core abstractions)
1. `EcoleIngenieur` - 40 edges
2. `Filiere` - 38 edges
3. `StudentTranscriptsComponent` - 33 edges
4. `ReleveNotesService` - 31 edges
5. `AuthService` - 30 edges
6. `User` - 30 edges
7. `StatutEcole` - 29 edges
8. `@angular/core` - 28 edges
9. `ReleveNotes` - 25 edges
10. `AuthController` - 23 edges

## Surprising Connections (you probably didn't know these)
- `10. Hypothèses à valider avec l'équipe` --references--> `EcoleIngenieur`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/catalog-service/src/main/java/com/micro/service/catalogservice/entity/EcoleIngenieur.java
- `Étape 5 : comparaison, RF10` --references--> `ComparaisonService`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/catalog-service/src/main/java/com/micro/service/catalogservice/service/ComparaisonService.java
- `7. Stratégie de tests (JUnit Jupiter, obligatoire)` --references--> `PasswordResetServiceTest`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/auth-service/src/test/java/com/saad/authservice/service/PasswordResetServiceTest.java
- `Étape 4 : filtres, RF7` --references--> `CatalogueFilter`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/catalog-service/src/main/java/com/micro/service/catalogservice/dto/CatalogueFilter.java
- `5. Contrat d'API (base : `/catalog`)` --references--> `FiliereDetail`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/catalog-service/src/main/java/com/micro/service/catalogservice/dto/FiliereDetail.java

## Import Cycles
- None detected.

## Communities (93 total, 52 thin omitted)

### Community 0 - "AuthService"
Cohesion: 0.10
Nodes (5): routes, authInterceptor(), AuthService, initAuth(), @angular/platform-browser

### Community 1 - "RefreshToken"
Cohesion: 0.18
Nodes (6): RefreshToken, RefreshTokenRepository, TokenService, AccessTokenTests, RefreshTokenTests, TokenServiceTest

### Community 3 - "AuthController"
Cohesion: 0.15
Nodes (6): AuthController, UserDto, AuthResponse, MessageResponse, 7. Stratégie de tests (JUnit Jupiter, obligatoire), Étape 1 : fondations

### Community 4 - "options"
Cohesion: 0.05
Nodes (45): build, serve, test, builder, configurations, defaultConfiguration, options, development (+37 more)

### Community 5 - "StudentTranscriptsComponent"
Cohesion: 0.11
Nodes (4): MatiereBac, ReleveNotes, TypeEvaluation, StudentTranscriptsComponent

### Community 6 - "package.json"
Cohesion: 0.08
Nodes (23): name, private, scripts, build, ng, start, test, watch (+15 more)

### Community 7 - "compilerOptions"
Cohesion: 0.08
Nodes (23): angularCompilerOptions, enableI18nLegacyMessageIdFormat, strictInjectionParameters, strictInputAccessModifiers, strictTemplates, compileOnSave, compilerOptions, declaration (+15 more)

### Community 8 - "AuthController.java"
Cohesion: 0.10
Nodes (7): Provider, GOOGLE, LOCAL, Role, ADMIN, STUDENT, RoleRequest

### Community 9 - "@angular/core"
Cohesion: 0.21
Nodes (5): HeroComponent, HomeComponent, StatsComponent, StepsComponent, @angular/core

### Community 10 - "org.springframework.boot.autoconfigure.SpringBootApplication"
Cohesion: 0.10
Nodes (9): ApiGatewayApplication, AuthServiceApplication, CatalogServiceApplication, ConfigServiceApplication, EurekaServiceApplication, ProfileServiceApplication, RecommendationServiceApplication, PfaBackendApplication (+1 more)

### Community 11 - "profileservice/config/SecurityConfig.java"
Cohesion: 0.15
Nodes (4): SecurityConfig, OpenApiConfig, OpenApiConfig, SecurityConfig

### Community 15 - "tsconfig.app.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 20 - "NoteMatiereRequest.java"
Cohesion: 0.13
Nodes (5): ForgotPasswordRequest, GoogleRequest, LoginRequest, RegisterRequest, ResetPasswordRequest

### Community 21 - "app.component.ts"
Cohesion: 0.18
Nodes (3): AppComponent, FooterComponent, NavbarComponent

### Community 22 - "google-sign-in-button.component.ts"
Cohesion: 0.21
Nodes (5): GoogleCredentialResponse, GoogleIdentityServices, GoogleSignInButtonComponent, initialize(), Window

### Community 23 - "ReleveNotesController.java"
Cohesion: 0.10
Nodes (12): JwksController, EcoleController, FiliereController, ComparaisonService, EcoleService, FiliereService, CatalogueBacController, ProfileController (+4 more)

### Community 30 - "EcoleIngenieur.java"
Cohesion: 0.17
Nodes (3): CritereAdmission, Formation, StudentProfile

### Community 31 - "PFA — Run the project"
Cohesion: 0.18
Nodes (10): Backend (per microservice), Frontend, One command (Docker), PFA — Run the project, Project layout, Requirements, Same flow with curl, Test password reset (US04) (+2 more)

### Community 32 - "org.junit.jupiter.api.Test"
Cohesion: 0.10
Nodes (9): ApiGatewayApplicationTests, AuthServiceApplicationTests, SecurityConfigTest, CatalogParcoursIntegrationTest, ConfigServiceApplicationTests, EurekaServiceApplicationTests, RecommendationServiceApplicationTests, PfaBackendApplicationTests (+1 more)

### Community 33 - "app.routes.ts"
Cohesion: 0.15
Nodes (11): adminGuard(), authGuard(), AuthResponse, GoogleConfig, ForgotPasswordComponent, LoginComponent, ProfileComponent, ResetPasswordComponent (+3 more)

### Community 34 - "Masari – Page d'accueil (Angular 18)"
Cohesion: 0.40
Nodes (4): Connexion Google, Lancer le projet, Masari – Page d'accueil (Angular 18), Structure

### Community 45 - "ReleveNotes"
Cohesion: 0.28
Nodes (3): ReleveNotes, ReleveNotesRepository, ReleveNotesServiceTest

### Community 47 - "ReleveNotesService"
Cohesion: 0.16
Nodes (5): NoteMatiereDto, ReleveNotesDto, NoteMatiere, ReleveNotesMapper, ReleveNotesService

### Community 48 - "EcoleRepository"
Cohesion: 0.16
Nodes (3): EcoleRepository, FiliereMapperTest, EcoleRepositoryTest

### Community 49 - "TypeEvaluation"
Cohesion: 0.22
Nodes (7): CatalogueBacProperties, FiliereProperties, MatiereProperties, TypeEvaluation, CONTROLE_CONTINU, EXAMEN_NATIONAL, EXAMEN_REGIONAL

### Community 52 - "student-transcripts.component.ts"
Cohesion: 0.11
Nodes (14): fr, FiliereBac, NiveauBac, NoteMatiere, ReleveNotesService, ResumeAcademique, ChampProfil, TYPES_BAC (+6 more)

### Community 53 - "catalog-service"
Cohesion: 0.22
Nodes (8): catalog-service, Configuration, Documentation interactive, Données de démonstration, Démarrage local, Organisation des packages, Stack, Tests et couverture

### Community 54 - "org.springframework.test.context.ActiveProfiles"
Cohesion: 0.22
Nodes (4): CatalogServiceApplicationTests, AbstractPostgresTest, ProfileServiceApplicationTests, AbstractPostgresTest

### Community 58 - "list"
Cohesion: 0.12
Nodes (16): API, Comparaison (RF10), Erreurs, Exemples, Filtres (RF7), combinés en ET, tous optionnels, Pagination et tri, ComparaisonEcolesResponse, ComparaisonFilieresResponse (+8 more)

### Community 59 - "CatalogueFilter"
Cohesion: 0.07
Nodes (20): PageableFactory, CatalogueFilter, ParametreInvalideException, CatalogueFilterTest, 10. Hypothèses à valider avec l'équipe, 1. Contexte, 2. Exigences à réaliser, 3. Règles de travail (obligatoires) (+12 more)

### Community 61 - "dependencies"
Cohesion: 0.18
Nodes (11): dependencies, @angular/animations, @angular/common, @angular/compiler, @angular/core, @angular/forms, @angular/platform-browser, @angular/router (+3 more)

### Community 62 - "devDependencies"
Cohesion: 0.18
Nodes (11): devDependencies, @angular/cli, @angular/compiler-cli, @angular-devkit/build-angular, @angular/platform-browser-dynamic, jasmine-core, karma, karma-chrome-launcher (+3 more)

### Community 65 - "tsconfig.spec.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 67 - "EcoleControllerTest.java"
Cohesion: 0.25
Nodes (6): CritereAdmissionDto, EcoleResume, FiliereAvecFormations, FiliereDetail, FiliereResume, FormationDto

### Community 78 - "StatutEcole"
Cohesion: 0.29
Nodes (5): StatutEcole, PRIVE, PUBLIC, FiliereRepositoryTest, CatalogTestData

### Community 79 - "EcoleIngenieur"
Cohesion: 0.19
Nodes (3): EcoleIngenieur, EcoleSpecifications, EcoleSpecificationsTest

### Community 80 - "FiliereBacDto"
Cohesion: 0.20
Nodes (6): CatalogueBacService, NiveauBac, DEUXIEME_BAC, PREMIERE_BAC, FiliereBacDto, MatiereBacDto

### Community 81 - "Filiere"
Cohesion: 0.24
Nodes (3): Filiere, FiliereSpecifications, FiliereSpecificationsTest

### Community 82 - "org.springframework.stereotype.Service"
Cohesion: 0.16
Nodes (4): PasswordResetTokenRepository, UserRepository, PasswordResetMailer, PasswordResetService

### Community 85 - "org.springframework.transaction.annotation.Transactional"
Cohesion: 0.18
Nodes (6): StudentProfileDto, StudentProfileRequest, StudentProfileMapper, StudentProfileRepository, StudentProfileService, StudentProfileServiceTest

### Community 91 - "CategorieMatiere"
Cohesion: 0.14
Nodes (14): CategorieMatiere, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES, MATHEMATIQUES, PHYSIQUE_CHIMIE, SCIENCES_AGRONOMIQUES (+6 more)

## Knowledge Gaps
- **45 isolated node(s):** `@angular/animations`, `@angular/compiler`, `tslib`, `zone.js`, `@angular-devkit/build-angular` (+40 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 354 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **52 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`` connect `CatalogueFilter` to `list`, `AuthController`?**
  _High betweenness centrality (0.018) - this node is a cross-community bridge._
- **What connects `@angular/animations`, `@angular/compiler`, `tslib` to the rest of the system?**
  _45 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AuthService` be split into smaller, more focused modules?**
  _Cohesion score 0.09666666666666666 - nodes in this community are weakly interconnected._
- **Why does `User` connect `User` to `RefreshToken`, `PasswordResetServiceTest`, `AuthController`, `AuthController.java`, `org.springframework.stereotype.Service`, `TokenServiceTest.java`, `EcoleIngenieur.java`?**
  _High betweenness centrality (0.016) - this node is a cross-community bridge._
- **Should `AuthController` be split into smaller, more focused modules?**
  _Cohesion score 0.1477832512315271 - nodes in this community are weakly interconnected._
- **Why does `Role` connect `AuthController.java` to `TokenServiceTest.java`, `User`?**
  _High betweenness centrality (0.014) - this node is a cross-community bridge._
- **Should `options` be split into smaller, more focused modules?**
  _Cohesion score 0.050241545893719805 - nodes in this community are weakly interconnected._