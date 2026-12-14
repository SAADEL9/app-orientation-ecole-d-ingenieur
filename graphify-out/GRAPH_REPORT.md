# Graph Report - pfa  (2026-12-14)

## Corpus Check
- 210 files · ~52,781 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 67 file(s) not represented in the graph (top: (none) 37, .properties 18, .cmd 9)

## Summary
- 1448 nodes · 4017 edges · 85 communities (37 shown, 48 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 181 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `741071dc`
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
- NoteMatiereRequest.java
- main.ts
- google-sign-in-button.component.ts
- ReleveNotesController.java
- Filiere
- PFA — Run the project
- org.springframework.boot.test.context.SpringBootTest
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
- ReleveNotesServiceTest
- QuestionnaireComponent
- ReleveNotesService
- FiliereBacDto
- devDependencies
- ReleveNotesParcoursIntegrationTest
- student-transcripts.component.ts
- catalog-service
- NiveauBac
- student-profile.component.ts
- org.junit.jupiter.api.Test
- .depuis
- ProfileParcoursIntegrationTest
- TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`
- FiliereControllerTest
- dependencies
- NoteMatiereRequest
- ReleveNotesControllerTest
- StudentProfileComponent
- tsconfig.spec.json
- admin.component.ts
- ReleveNotesDto
- ProfileControllerTest
- .comparerEcoles
- EcoleIngenieur
- PasswordResetMailer
- EcoleControllerTest
- TypeEvaluation
- list
- TokenService.java
- RessourceIntrouvableException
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
- `Étape 1 : fondations` --references--> `GlobalExceptionHandler`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/catalog-service/src/main/java/com/micro/service/catalogservice/exception/GlobalExceptionHandler.java

## Import Cycles
- None detected.

## Communities (85 total, 48 thin omitted)

### Community 1 - "User"
Cohesion: 0.15
Nodes (7): RefreshToken, User, RefreshTokenRepository, TokenService, AccessTokenTests, RefreshTokenTests, TokenServiceTest

### Community 2 - "PasswordResetServiceTest"
Cohesion: 0.18
Nodes (4): PasswordResetTokenRepository, UserRepository, PasswordResetService, PasswordResetServiceTest

### Community 3 - "AuthController"
Cohesion: 0.14
Nodes (6): AuthController, UserDto, AuthResponse, MessageResponse, 7. Stratégie de tests (JUnit Jupiter, obligatoire), Étape 1 : fondations

### Community 4 - "options"
Cohesion: 0.05
Nodes (45): build, serve, test, builder, configurations, defaultConfiguration, options, development (+37 more)

### Community 5 - "StudentTranscriptsComponent"
Cohesion: 0.12
Nodes (3): ReleveNotes, TypeEvaluation, StudentTranscriptsComponent

### Community 6 - "package.json"
Cohesion: 0.07
Nodes (25): name, private, scripts, build, ng, start, test, watch (+17 more)

### Community 7 - "compilerOptions"
Cohesion: 0.08
Nodes (23): angularCompilerOptions, enableI18nLegacyMessageIdFormat, strictInjectionParameters, strictInputAccessModifiers, strictTemplates, compileOnSave, compilerOptions, declaration (+15 more)

### Community 8 - "AuthController.java"
Cohesion: 0.14
Nodes (3): Provider, GOOGLE, LOCAL

### Community 9 - "@angular/core"
Cohesion: 0.21
Nodes (5): HeroComponent, HomeComponent, StatsComponent, StepsComponent, @angular/core

### Community 10 - "org.springframework.boot.autoconfigure.SpringBootApplication"
Cohesion: 0.10
Nodes (9): ApiGatewayApplication, AuthServiceApplication, CatalogServiceApplication, ConfigServiceApplication, EurekaServiceApplication, ProfileServiceApplication, RecommendationServiceApplication, PfaBackendApplication (+1 more)

### Community 11 - "TokenServiceTest.java"
Cohesion: 0.06
Nodes (11): JwtConfig, RsaKeyProperties, SecurityConfig, JwksController, Role, ADMIN, STUDENT, RoleRequest (+3 more)

### Community 15 - "tsconfig.app.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 20 - "NoteMatiereRequest.java"
Cohesion: 0.14
Nodes (5): ForgotPasswordRequest, GoogleRequest, LoginRequest, RegisterRequest, ResetPasswordRequest

### Community 21 - "main.ts"
Cohesion: 0.14
Nodes (6): AppComponent, routes, authInterceptor(), FooterComponent, NavbarComponent, @angular/platform-browser

### Community 22 - "google-sign-in-button.component.ts"
Cohesion: 0.21
Nodes (5): GoogleCredentialResponse, GoogleIdentityServices, GoogleSignInButtonComponent, initialize(), Window

### Community 23 - "ReleveNotesController.java"
Cohesion: 0.08
Nodes (16): EcoleController, FiliereController, ComparaisonService, EcoleService, FiliereService, CatalogueBacController, ProfileController, ReleveNotesController (+8 more)

### Community 30 - "Filiere"
Cohesion: 0.10
Nodes (8): CritereAdmission, Filiere, Formation, FiliereMapper, FiliereMapperTest, NoteMatiere, ReleveNotes, StudentProfile

### Community 31 - "PFA — Run the project"
Cohesion: 0.18
Nodes (10): Backend (per microservice), Frontend, One command (Docker), PFA — Run the project, Project layout, Requirements, Same flow with curl, Test password reset (US04) (+2 more)

### Community 32 - "org.springframework.boot.test.context.SpringBootTest"
Cohesion: 0.07
Nodes (11): ApiGatewayApplicationTests, AuthServiceApplicationTests, DockerDisponibleCondition, ConfigServiceApplicationTests, EurekaServiceApplicationTests, ProfileServiceApplicationTests, AbstractPostgresTest, DockerDisponibleCondition (+3 more)

### Community 33 - "app.routes.ts"
Cohesion: 0.15
Nodes (12): adminGuard(), authGuard(), AuthResponse, GoogleConfig, ForgotPasswordComponent, LoginComponent, ProfileComponent, ResetPasswordComponent (+4 more)

### Community 34 - "Masari – Page d'accueil (Angular 18)"
Cohesion: 0.40
Nodes (4): Connexion Google, Lancer le projet, Masari – Page d'accueil (Angular 18), Structure

### Community 46 - "QuestionnaireComponent"
Cohesion: 0.08
Nodes (11): minArrayLength(), QuestionnaireComponent, domaines, QUESTIONNAIRE_STEPS, QuestionnaireField, QuestionnaireFieldKind, QuestionnaireOption, QuestionnaireStep (+3 more)

### Community 49 - "FiliereBacDto"
Cohesion: 0.26
Nodes (3): CatalogueBacService, FiliereBacDto, MatiereBacDto

### Community 50 - "devDependencies"
Cohesion: 0.18
Nodes (11): devDependencies, @angular/cli, @angular/compiler-cli, @angular-devkit/build-angular, @angular/platform-browser-dynamic, jasmine-core, karma, karma-chrome-launcher (+3 more)

### Community 52 - "student-transcripts.component.ts"
Cohesion: 0.15
Nodes (9): fr, FiliereBac, MatiereBac, NiveauBac, NoteMatiere, ReleveNotesService, ResumeAcademique, ANNEES (+1 more)

### Community 53 - "catalog-service"
Cohesion: 0.22
Nodes (8): catalog-service, Configuration, Documentation interactive, Données de démonstration, Démarrage local, Organisation des packages, Stack, Tests et couverture

### Community 54 - "NiveauBac"
Cohesion: 0.40
Nodes (3): NiveauBac, DEUXIEME_BAC, PREMIERE_BAC

### Community 55 - "student-profile.component.ts"
Cohesion: 0.24
Nodes (4): ChampProfil, TYPES_BAC, StudentProfilePayload, StudentProfileService

### Community 56 - "org.junit.jupiter.api.Test"
Cohesion: 0.16
Nodes (3): SecurityConfigTest, CatalogParcoursIntegrationTest, PageableFactoryTest

### Community 59 - "TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`"
Cohesion: 0.08
Nodes (18): GlobalExceptionHandler, GlobalExceptionHandlerTest, 10. Hypothèses à valider avec l'équipe, 1. Contexte, 2. Exigences à réaliser, 3. Règles de travail (obligatoires), 4. Modèle de données (déjà créé : lis le code, ne le recrée pas), 6. Bonnes pratiques à respecter (+10 more)

### Community 61 - "dependencies"
Cohesion: 0.15
Nodes (13): dependencies, @angular/animations, @angular/cdk, @angular/common, @angular/compiler, @angular/core, @angular/forms, @angular/material (+5 more)

### Community 65 - "tsconfig.spec.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 67 - "ReleveNotesDto"
Cohesion: 0.29
Nodes (3): NoteMatiereDto, ReleveNotesDto, ReleveNotesMapper

### Community 79 - "EcoleIngenieur"
Cohesion: 0.06
Nodes (14): PageableFactory, EcoleIngenieur, ParametreInvalideException, EcoleMapper, EcoleRepository, EcoleSpecifications, FiliereSpecifications, CatalogServiceApplicationTests (+6 more)

### Community 84 - "TypeEvaluation"
Cohesion: 0.25
Nodes (7): CatalogueBacProperties, FiliereProperties, MatiereProperties, TypeEvaluation, CONTROLE_CONTINU, EXAMEN_NATIONAL, EXAMEN_REGIONAL

### Community 85 - "list"
Cohesion: 0.05
Nodes (30): API, Comparaison (RF10), Erreurs, Exemples, Filtres (RF7), combinés en ET, tous optionnels, Pagination et tri, CatalogueFilter, ComparaisonEcolesResponse (+22 more)

### Community 91 - "ReleveNotesService.java"
Cohesion: 0.14
Nodes (14): CategorieMatiere, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES, MATHEMATIQUES, PHYSIQUE_CHIMIE, SCIENCES_AGRONOMIQUES (+6 more)

## Knowledge Gaps
- **45 isolated node(s):** `@angular/animations`, `@angular/compiler`, `tslib`, `zone.js`, `@angular-devkit/build-angular` (+40 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 373 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **48 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `User` connect `User` to `PasswordResetServiceTest`, `AuthController`, `AuthController.java`, `TokenServiceTest.java`, `list`, `TokenService.java`, `Filiere`?**
  _High betweenness centrality (0.020) - this node is a cross-community bridge._
- **What connects `@angular/animations`, `@angular/compiler`, `tslib` to the rest of the system?**
  _45 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AuthService` be split into smaller, more focused modules?**
  _Cohesion score 0.11052631578947368 - nodes in this community are weakly interconnected._
- **Why does `EcoleIngenieur` connect `EcoleIngenieur` to `.comparerEcoles`, `.ecole`, `list`, `RessourceIntrouvableException`, `TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service``, `Filiere`?**
  _High betweenness centrality (0.018) - this node is a cross-community bridge._
- **Should `AuthController` be split into smaller, more focused modules?**
  _Cohesion score 0.13763440860215054 - nodes in this community are weakly interconnected._
- **Why does `@angular/core` connect `@angular/core` to `app.routes.ts`, `admin.component.ts`, `package.json`, `QuestionnaireComponent`, `student-transcripts.component.ts`, `main.ts`, `google-sign-in-button.component.ts`, `student-profile.component.ts`?**
  _High betweenness centrality (0.016) - this node is a cross-community bridge._
- **Should `options` be split into smaller, more focused modules?**
  _Cohesion score 0.050241545893719805 - nodes in this community are weakly interconnected._