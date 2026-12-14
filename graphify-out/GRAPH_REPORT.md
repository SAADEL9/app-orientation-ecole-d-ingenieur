# Graph Report - pfa  (2026-12-14)

## Corpus Check
- 219 files · ~54,778 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 67 file(s) not represented in the graph (top: (none) 37, .properties 18, .cmd 9)

## Summary
- 1497 nodes · 4199 edges · 94 communities (40 shown, 54 thin omitted)
- Extraction: 96% EXTRACTED · 4% INFERRED · 0% AMBIGUOUS · INFERRED: 182 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `e87cb85f`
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
- Masari — Engineering school orientation platform
- TokenServiceTest.java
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
- ReleveNotesParcoursIntegrationTest
- QuestionnaireComponent
- assertthat
- Filiere
- EcoleIngenieur
- devDependencies
- org.springframework.boot.test.context.SpringBootTest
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
- PasswordResetToken
- StudentProfileComponent
- tsconfig.spec.json
- admin.component.ts
- ReleveNotes
- ProfileControllerTest
- .ecole
- GlobalExceptionHandler
- .dto
- ComparaisonService.java
- uuid
- catalogservice/support/DockerDisponibleCondition.java
- PasswordResetMailer
- org.junit.jupiter.api.Test
- AbstractPostgresTest
- ReleveNotesControllerTest.java
- org.springframework.test.context.ActiveProfiles
- .comparerEcoles
- .creer
- StudentProfileServiceTest
- ReleveNotesService.java
- API
- QuestionnaireService

## God Nodes (most connected - your core abstractions)
1. `EcoleIngenieur` - 40 edges
2. `Filiere` - 38 edges
3. `QuestionnaireComponent` - 36 edges
4. `StudentTranscriptsComponent` - 34 edges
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

## Communities (94 total, 54 thin omitted)

### Community 1 - "User"
Cohesion: 0.16
Nodes (7): RefreshToken, User, RefreshTokenRepository, TokenService, AccessTokenTests, RefreshTokenTests, TokenServiceTest

### Community 2 - "PasswordResetServiceTest"
Cohesion: 0.19
Nodes (4): PasswordResetTokenRepository, UserRepository, PasswordResetService, PasswordResetServiceTest

### Community 3 - "AuthController"
Cohesion: 0.18
Nodes (6): AuthController, GoogleRequest, LoginRequest, MessageResponse, RegisterRequest, ResetPasswordRequest

### Community 4 - "options"
Cohesion: 0.05
Nodes (45): build, serve, test, builder, configurations, defaultConfiguration, options, development (+37 more)

### Community 6 - "package.json"
Cohesion: 0.07
Nodes (25): name, private, scripts, build, ng, start, test, watch (+17 more)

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

### Community 15 - "tsconfig.app.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 20 - "NoteMatiereRequest.java"
Cohesion: 0.17
Nodes (3): ForgotPasswordRequest, NoteMatiereRequest, ReleveNotesRequest

### Community 21 - "app.component.ts"
Cohesion: 0.18
Nodes (3): AppComponent, FooterComponent, NavbarComponent

### Community 22 - "google-sign-in-button.component.ts"
Cohesion: 0.21
Nodes (5): GoogleCredentialResponse, GoogleIdentityServices, GoogleSignInButtonComponent, initialize(), Window

### Community 23 - "ReleveNotesController.java"
Cohesion: 0.08
Nodes (18): EcoleController, FiliereController, ComparaisonService, EcoleService, FiliereService, CatalogueBacController, ProfileController, ReleveNotesController (+10 more)

### Community 30 - "EcoleIngenieur.java"
Cohesion: 0.17
Nodes (4): CritereAdmission, Formation, StudentProfile, QuestionnaireSubmission

### Community 31 - "Masari — Engineering school orientation platform"
Cohesion: 0.09
Nodes (22): Accounts and access (`auth-service`), API overview, Architecture, Backend, Configuration, Features, Frontend, Getting started (Docker) (+14 more)

### Community 32 - "TokenServiceTest.java"
Cohesion: 0.07
Nodes (8): JwtConfig, RsaKeyProperties, SecurityConfig, JwksController, OpenApiConfig, OpenApiConfig, SecurityConfig, SecurityConfig

### Community 33 - "@angular/core"
Cohesion: 0.12
Nodes (17): routes, adminGuard(), authGuard(), authInterceptor(), AuthResponse, GoogleConfig, ForgotPasswordComponent, LoginComponent (+9 more)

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
Cohesion: 0.18
Nodes (4): Filiere, FiliereRepository, FiliereSpecifications, FiliereSpecificationsTest

### Community 49 - "EcoleIngenieur"
Cohesion: 0.21
Nodes (5): EcoleIngenieur, EcoleRepository, EcoleSpecifications, EcoleSpecificationsTest, Étape 2 : repositories, DTO et mapping

### Community 50 - "devDependencies"
Cohesion: 0.18
Nodes (11): devDependencies, @angular/cli, @angular/compiler-cli, @angular-devkit/build-angular, @angular/platform-browser-dynamic, jasmine-core, karma, karma-chrome-launcher (+3 more)

### Community 51 - "org.springframework.boot.test.context.SpringBootTest"
Cohesion: 0.12
Nodes (7): ApiGatewayApplicationTests, AuthServiceApplicationTests, ConfigServiceApplicationTests, EurekaServiceApplicationTests, RecommendationServiceApplicationTests, PfaBackendApplicationTests, TrackingServiceApplicationTests

### Community 52 - "student-transcripts.component.ts"
Cohesion: 0.10
Nodes (16): fr, FiliereBac, MatiereBac, NiveauBac, NoteMatiere, ReleveNotesService, ResumeAcademique, TypeEvaluation (+8 more)

### Community 53 - "catalog-service"
Cohesion: 0.22
Nodes (8): catalog-service, Configuration, Documentation interactive, Données de démonstration, Démarrage local, Organisation des packages, Stack, Tests et couverture

### Community 57 - "FiliereServiceTest.java"
Cohesion: 0.12
Nodes (6): PageableFactory, CatalogueFilter, ParametreInvalideException, RessourceIntrouvableException, EcoleServiceTest, FiliereServiceTest

### Community 58 - "list"
Cohesion: 0.12
Nodes (20): ComparaisonEcolesResponse, ComparaisonFilieresResponse, CritereAdmissionDto, EcoleDetail, EcoleResume, FiliereAvecFormations, FiliereDetail, FiliereResume (+12 more)

### Community 59 - "TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`"
Cohesion: 0.12
Nodes (15): 10. Hypothèses à valider avec l'équipe, 1. Contexte, 2. Exigences à réaliser, 3. Règles de travail (obligatoires), 4. Modèle de données (déjà créé : lis le code, ne le recrée pas), 6. Bonnes pratiques à respecter, 8. Hors périmètre (ne pas faire), 9. Étapes (+7 more)

### Community 61 - "dependencies"
Cohesion: 0.15
Nodes (13): dependencies, @angular/animations, @angular/cdk, @angular/common, @angular/compiler, @angular/core, @angular/forms, @angular/material (+5 more)

### Community 62 - "ReleveNotesService"
Cohesion: 0.13
Nodes (7): CatalogueBacService, NiveauBac, DEUXIEME_BAC, PREMIERE_BAC, FiliereBacDto, MatiereBacDto, ReleveNotesService

### Community 65 - "tsconfig.spec.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 67 - "ReleveNotes"
Cohesion: 0.24
Nodes (3): NoteMatiere, ReleveNotes, ReleveNotesMapper

### Community 69 - ".ecole"
Cohesion: 0.12
Nodes (3): EcoleMapperTest, FiliereMapperTest, FiliereRepositoryTest

### Community 78 - ".dto"
Cohesion: 0.21
Nodes (4): UserDto, AuthResponse, 7. Stratégie de tests (JUnit Jupiter, obligatoire), Étape 1 : fondations

### Community 83 - "org.junit.jupiter.api.Test"
Cohesion: 0.14
Nodes (3): SecurityConfigTest, CatalogParcoursIntegrationTest, CatalogueFilterTest

### Community 86 - "org.springframework.test.context.ActiveProfiles"
Cohesion: 0.27
Nodes (3): CatalogServiceApplicationTests, ProfileParcoursIntegrationTest, ProfileServiceApplicationTests

### Community 91 - "ReleveNotesService.java"
Cohesion: 0.07
Nodes (23): CatalogueBacProperties, FiliereProperties, MatiereProperties, CategorieMatiere, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES (+15 more)

### Community 92 - "API"
Cohesion: 0.33
Nodes (6): API, Comparaison (RF10), Erreurs, Exemples, Filtres (RF7), combinés en ET, tous optionnels, Pagination et tri

## Knowledge Gaps
- **45 isolated node(s):** `@angular/animations`, `@angular/compiler`, `tslib`, `zone.js`, `@angular-devkit/build-angular` (+40 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 388 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **54 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `User` connect `User` to `TokenServiceTest.java`, `PasswordResetServiceTest`, `AuthController`, `AuthController.java`, `TokenService.java`, `.dto`, `uuid`, `ReleveNotesServiceTest.java`, `EcoleIngenieur.java`, `PasswordResetToken`?**
  _High betweenness centrality (0.022) - this node is a cross-community bridge._
- **What connects `@angular/animations`, `@angular/compiler`, `tslib` to the rest of the system?**
  _45 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AuthService` be split into smaller, more focused modules?**
  _Cohesion score 0.11052631578947368 - nodes in this community are weakly interconnected._
- **Why does `@angular/core` connect `@angular/core` to `admin.component.ts`, `package.json`, `home.component.ts`, `student-transcripts.component.ts`, `app.component.ts`, `google-sign-in-button.component.ts`?**
  _High betweenness centrality (0.014) - this node is a cross-community bridge._
- **Should `options` be split into smaller, more focused modules?**
  _Cohesion score 0.050241545893719805 - nodes in this community are weakly interconnected._
- **Why does `API` connect `API` to `list`, `catalog-service`?**
  _High betweenness centrality (0.012) - this node is a cross-community bridge._
- **Should `StudentTranscriptsComponent` be split into smaller, more focused modules?**
  _Cohesion score 0.11895161290322581 - nodes in this community are weakly interconnected._