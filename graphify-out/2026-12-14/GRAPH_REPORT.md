# Graph Report - pfa  (2026-12-14)

## Corpus Check
- 219 files · ~54,677 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 67 file(s) not represented in the graph (top: (none) 37, .properties 18, .cmd 9)

## Summary
- 1497 nodes · 4197 edges · 90 communities (41 shown, 49 thin omitted)
- Extraction: 96% EXTRACTED · 4% INFERRED · 0% AMBIGUOUS · INFERRED: 183 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `437b428c`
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
- TokenServiceTest.java
- tsconfig.app.json
- generate-dev-keys.sh
- com.saad:api-gateway
- com.saad:auth-service
- com.saad:pfa-backend
- NoteMatiereRequest.java
- NavbarComponent
- google-sign-in-button.component.ts
- ReleveNotesController.java
- list
- Masari — Engineering school orientation platform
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
- ReleveNotesParcoursIntegrationTest
- QuestionnaireComponent
- ReleveNotesService
- uuid
- devDependencies
- org.junit.jupiter.api.Test
- student-transcripts.component.ts
- catalog-service
- FiliereBacDto
- student-profile.component.ts
- RessourceIntrouvableException
- .depuis
- StatutEcole
- TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`
- FiliereControllerTest
- dependencies
- CatalogueBacService
- User
- StudentProfileComponent
- tsconfig.spec.json
- admin.component.ts
- NoteMatiereDto
- ProfileControllerTest
- .ecole
- .creer
- .dto
- catalogservice/support/DockerDisponibleCondition.java
- org.springframework.data.jpa.repository.JpaRepository
- ComparaisonService
- org.springframework.stereotype.Service
- EcoleControllerTest
- StudentProfileRepository
- scripts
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
- `Étape 1 : fondations` --references--> `GlobalExceptionHandler`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/catalog-service/src/main/java/com/micro/service/catalogservice/exception/GlobalExceptionHandler.java

## Import Cycles
- None detected.

## Communities (90 total, 49 thin omitted)

### Community 1 - "RefreshToken"
Cohesion: 0.21
Nodes (6): RefreshToken, RefreshTokenRepository, TokenService, AccessTokenTests, RefreshTokenTests, TokenServiceTest

### Community 3 - "AuthController"
Cohesion: 0.18
Nodes (6): AuthController, GoogleRequest, LoginRequest, MessageResponse, RegisterRequest, ResetPasswordRequest

### Community 4 - "options"
Cohesion: 0.05
Nodes (45): build, serve, test, builder, configurations, defaultConfiguration, options, development (+37 more)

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
Nodes (7): AppComponent, FooterComponent, HeroComponent, HomeComponent, StatsComponent, StepsComponent, @angular/core

### Community 10 - "org.springframework.boot.autoconfigure.SpringBootApplication"
Cohesion: 0.10
Nodes (9): ApiGatewayApplication, AuthServiceApplication, CatalogServiceApplication, ConfigServiceApplication, EurekaServiceApplication, ProfileServiceApplication, RecommendationServiceApplication, PfaBackendApplication (+1 more)

### Community 11 - "TokenServiceTest.java"
Cohesion: 0.05
Nodes (8): JwtConfig, RsaKeyProperties, SecurityConfig, JwksController, OpenApiConfig, OpenApiConfig, SecurityConfig, SecurityConfig

### Community 15 - "tsconfig.app.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 22 - "google-sign-in-button.component.ts"
Cohesion: 0.21
Nodes (5): GoogleCredentialResponse, GoogleIdentityServices, GoogleSignInButtonComponent, initialize(), Window

### Community 23 - "ReleveNotesController.java"
Cohesion: 0.10
Nodes (14): EcoleController, FiliereController, CatalogueFilter, EcoleService, CatalogueBacController, ProfileController, ReleveNotesController, ReleveNotesDto (+6 more)

### Community 30 - "list"
Cohesion: 0.06
Nodes (32): API, Comparaison (RF10), Erreurs, Exemples, Filtres (RF7), combinés en ET, tous optionnels, Pagination et tri, ComparaisonEcolesResponse, ComparaisonFilieresResponse (+24 more)

### Community 31 - "Masari — Engineering school orientation platform"
Cohesion: 0.09
Nodes (22): Accounts and access (`auth-service`), API overview, Architecture, Backend, Configuration, Features, Frontend, Getting started (Docker) (+14 more)

### Community 32 - "org.springframework.boot.test.context.SpringBootTest"
Cohesion: 0.19
Nodes (4): CatalogServiceApplicationTests, ProfileParcoursIntegrationTest, ProfileServiceApplicationTests, AbstractPostgresTest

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

### Community 48 - "uuid"
Cohesion: 0.15
Nodes (5): QuestionnaireSubmissionResponse, QuestionnaireSubmissionRepository, QuestionnaireService, QuestionnaireControllerTest, QuestionnaireServiceTest

### Community 50 - "devDependencies"
Cohesion: 0.18
Nodes (11): devDependencies, @angular/cli, @angular/compiler-cli, @angular-devkit/build-angular, @angular/platform-browser-dynamic, jasmine-core, karma, karma-chrome-launcher (+3 more)

### Community 51 - "org.junit.jupiter.api.Test"
Cohesion: 0.06
Nodes (10): ApiGatewayApplicationTests, AuthServiceApplicationTests, SecurityConfigTest, CatalogParcoursIntegrationTest, ConfigServiceApplicationTests, EurekaServiceApplicationTests, ReleveNotesControllerTest, RecommendationServiceApplicationTests (+2 more)

### Community 52 - "student-transcripts.component.ts"
Cohesion: 0.13
Nodes (10): fr, FiliereBac, MatiereBac, NiveauBac, NoteMatiere, ReleveNotesService, ResumeAcademique, TypeEvaluation (+2 more)

### Community 53 - "catalog-service"
Cohesion: 0.22
Nodes (8): catalog-service, Configuration, Documentation interactive, Données de démonstration, Démarrage local, Organisation des packages, Stack, Tests et couverture

### Community 54 - "FiliereBacDto"
Cohesion: 0.31
Nodes (4): NiveauBac, DEUXIEME_BAC, PREMIERE_BAC, FiliereBacDto

### Community 55 - "student-profile.component.ts"
Cohesion: 0.24
Nodes (5): ChampProfil, TYPES_BAC, StudentProfile, StudentProfilePayload, StudentProfileService

### Community 58 - "StatutEcole"
Cohesion: 0.09
Nodes (11): StatutEcole, PRIVE, PUBLIC, EcoleRepository, EcoleSpecifications, FiliereSpecifications, EcoleRepositoryTest, FiliereRepositoryTest (+3 more)

### Community 59 - "TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`"
Cohesion: 0.12
Nodes (16): 10. Hypothèses à valider avec l'équipe, 1. Contexte, 2. Exigences à réaliser, 3. Règles de travail (obligatoires), 4. Modèle de données (déjà créé : lis le code, ne le recrée pas), 6. Bonnes pratiques à respecter, 8. Hors périmètre (ne pas faire), 9. Étapes (+8 more)

### Community 60 - "FiliereControllerTest"
Cohesion: 0.15
Nodes (4): FiliereRepository, FiliereService, FiliereControllerTest, FiliereServiceTest

### Community 61 - "dependencies"
Cohesion: 0.15
Nodes (13): dependencies, @angular/animations, @angular/cdk, @angular/common, @angular/compiler, @angular/core, @angular/forms, @angular/material (+5 more)

### Community 62 - "CatalogueBacService"
Cohesion: 0.17
Nodes (6): CatalogueBacService, TypeEvaluation, CONTROLE_CONTINU, EXAMEN_NATIONAL, EXAMEN_REGIONAL, MatiereBacDto

### Community 65 - "tsconfig.spec.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 68 - "ProfileControllerTest"
Cohesion: 0.20
Nodes (3): StudentProfileDto, StudentProfileService, ProfileControllerTest

### Community 77 - ".creer"
Cohesion: 0.10
Nodes (5): PageableFactory, GlobalExceptionHandler, ParametreInvalideException, PageableFactoryTest, GlobalExceptionHandlerTest

### Community 78 - ".dto"
Cohesion: 0.21
Nodes (4): UserDto, AuthResponse, 7. Stratégie de tests (JUnit Jupiter, obligatoire), Étape 1 : fondations

### Community 81 - "ComparaisonService"
Cohesion: 0.19
Nodes (3): ComparaisonInvalideException, ComparaisonService, ComparaisonServiceTest

### Community 82 - "org.springframework.stereotype.Service"
Cohesion: 0.19
Nodes (3): UserRepository, PasswordResetMailer, PasswordResetService

### Community 84 - "StudentProfileRepository"
Cohesion: 0.31
Nodes (3): StudentProfileRequest, StudentProfileRepository, StudentProfileServiceTest

### Community 86 - "scripts"
Cohesion: 0.33
Nodes (6): scripts, build, ng, start, test, watch

### Community 88 - "CatalogueBacProperties"
Cohesion: 0.60
Nodes (3): CatalogueBacProperties, FiliereProperties, MatiereProperties

### Community 91 - "ReleveNotesService.java"
Cohesion: 0.13
Nodes (13): CategorieMatiere, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES, MATHEMATIQUES, PHYSIQUE_CHIMIE, SCIENCES_AGRONOMIQUES (+5 more)

## Knowledge Gaps
- **45 isolated node(s):** `@angular/animations`, `@angular/compiler`, `tslib`, `zone.js`, `@angular-devkit/build-angular` (+40 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 390 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **49 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `User` connect `User` to `RefreshToken`, `PasswordResetServiceTest`, `AuthController`, `AuthController.java`, `TokenServiceTest.java`, `.dto`, `org.springframework.data.jpa.repository.JpaRepository`, `FiliereServiceTest.java`, `org.springframework.stereotype.Service`, `list`?**
  _High betweenness centrality (0.021) - this node is a cross-community bridge._
- **What connects `@angular/animations`, `@angular/compiler`, `tslib` to the rest of the system?**
  _45 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AuthService` be split into smaller, more focused modules?**
  _Cohesion score 0.11052631578947368 - nodes in this community are weakly interconnected._
- **Why does `EcoleIngenieur` connect `list` to `.ecole`, `org.springframework.data.jpa.repository.JpaRepository`, `FiliereServiceTest.java`, `EcoleControllerTest.java`, `.toDetail`, `RessourceIntrouvableException`, `StatutEcole`, `TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service``?**
  _High betweenness centrality (0.016) - this node is a cross-community bridge._
- **Should `options` be split into smaller, more focused modules?**
  _Cohesion score 0.050241545893719805 - nodes in this community are weakly interconnected._
- **Why does `@angular/core` connect `@angular/core` to `app.routes.ts`, `admin.component.ts`, `package.json`, `student-transcripts.component.ts`, `google-sign-in-button.component.ts`, `student-profile.component.ts`?**
  _High betweenness centrality (0.014) - this node is a cross-community bridge._
- **Should `StudentTranscriptsComponent` be split into smaller, more focused modules?**
  _Cohesion score 0.12873563218390804 - nodes in this community are weakly interconnected._