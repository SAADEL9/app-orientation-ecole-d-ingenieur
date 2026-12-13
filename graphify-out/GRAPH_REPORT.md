# Graph Report - pfa  (2026-12-13)

## Corpus Check
- 178 files · ~40,692 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 67 file(s) not represented in the graph (top: (none) 37, .properties 18, .cmd 9)

## Summary
- 1177 nodes · 3113 edges · 77 communities (31 shown, 46 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 160 edges (avg confidence: 0.87)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `62be08e7`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AuthService
- RefreshToken
- PasswordResetServiceTest
- AuthController
- options
- auth.service.ts
- package.json
- compilerOptions
- AuthController.java
- @angular/core
- org.springframework.boot.autoconfigure.SpringBootApplication
- JwtConfig.java
- tsconfig.app.json
- generate-dev-keys.sh
- com.saad:api-gateway
- com.saad:auth-service
- com.saad:pfa-backend
- EcoleIngenieur
- main.ts
- GoogleSignInButtonComponent
- EcoleController.java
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
- org.springframework.data.jpa.domain.Specification
- .creer
- TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`
- .ecole
- .comparerEcoles
- StudentProfileRequest.java
- student-profile.component.ts
- API
- org.junit.jupiter.api.extension.ExtendWith
- ProfileControllerTest
- RsaKeyProperties
- .ecoleComplete
- EcoleRepository
- catalogservice/support/DockerDisponibleCondition.java
- RessourceIntrouvableException
- dependencies
- devDependencies
- User
- StudentProfileComponent
- tsconfig.spec.json
- PasswordResetMailer
- .depuis
- ProfileParcoursIntegrationTest
- EcoleMapperTest

## God Nodes (most connected - your core abstractions)
1. `EcoleIngenieur` - 40 edges
2. `Filiere` - 38 edges
3. `AuthService` - 30 edges
4. `User` - 30 edges
5. `StatutEcole` - 29 edges
6. `@angular/core` - 24 edges
7. `AuthController` - 23 edges
8. `CatalogueFilter` - 23 edges
9. `EcoleRepository` - 23 edges
10. `EcoleControllerTest` - 22 edges

## Surprising Connections (you probably didn't know these)
- `10. Hypothèses à valider avec l'équipe` --references--> `EcoleIngenieur`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/catalog-service/src/main/java/com/micro/service/catalogservice/entity/EcoleIngenieur.java
- `7. Stratégie de tests (JUnit Jupiter, obligatoire)` --references--> `PasswordResetServiceTest`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/auth-service/src/test/java/com/saad/authservice/service/PasswordResetServiceTest.java
- `Étape 4 : filtres, RF7` --references--> `CatalogueFilter`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/catalog-service/src/main/java/com/micro/service/catalogservice/dto/CatalogueFilter.java
- `5. Contrat d'API (base : `/catalog`)` --references--> `ComparaisonEcolesResponse`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/catalog-service/src/main/java/com/micro/service/catalogservice/dto/ComparaisonEcolesResponse.java
- `5. Contrat d'API (base : `/catalog`)` --references--> `ComparaisonFilieresResponse`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/catalog-service/src/main/java/com/micro/service/catalogservice/dto/ComparaisonFilieresResponse.java

## Import Cycles
- None detected.

## Communities (77 total, 46 thin omitted)

### Community 1 - "RefreshToken"
Cohesion: 0.22
Nodes (4): RefreshToken, RefreshTokenRepository, TokenService, RefreshTokenTests

### Community 2 - "PasswordResetServiceTest"
Cohesion: 0.16
Nodes (5): PasswordResetToken, PasswordResetTokenRepository, UserRepository, PasswordResetService, PasswordResetServiceTest

### Community 4 - "options"
Cohesion: 0.05
Nodes (45): build, serve, test, builder, configurations, defaultConfiguration, options, development (+37 more)

### Community 5 - "auth.service.ts"
Cohesion: 0.26
Nodes (9): AuthResponse, GoogleConfig, GoogleCredentialResponse, GoogleIdentityServices, Window, @angular/common, @angular/forms, @angular/router (+1 more)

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
Cohesion: 0.11
Nodes (9): ApiGatewayApplication, AuthServiceApplication, CatalogServiceApplication, ConfigServiceApplication, EurekaServiceApplication, ProfileServiceApplication, RecommendationServiceApplication, PfaBackendApplication (+1 more)

### Community 11 - "JwtConfig.java"
Cohesion: 0.08
Nodes (6): JwtConfig, SecurityConfig, JwksController, OpenApiConfig, OpenApiConfig, SecurityConfig

### Community 15 - "tsconfig.app.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 20 - "EcoleIngenieur"
Cohesion: 0.06
Nodes (20): ComparaisonEcolesResponse, ComparaisonFilieresResponse, CritereAdmissionDto, EcoleDetail, EcoleResume, FiliereAvecFormations, FiliereDetail, FiliereResume (+12 more)

### Community 21 - "main.ts"
Cohesion: 0.14
Nodes (6): AppComponent, routes, authInterceptor(), FooterComponent, NavbarComponent, @angular/platform-browser

### Community 23 - "EcoleController.java"
Cohesion: 0.06
Nodes (19): EcoleController, FiliereController, CatalogueFilter, ComparaisonService, EcoleService, FiliereService, EcoleControllerTest, FiliereControllerTest (+11 more)

### Community 30 - "EcoleIngenieur.java"
Cohesion: 0.10
Nodes (9): CritereAdmission, Formation, StudentProfileDto, StudentProfileRequest, StudentProfile, StudentProfileMapper, StudentProfileRepository, StudentProfileService (+1 more)

### Community 31 - "PFA — Run the project"
Cohesion: 0.18
Nodes (10): Backend (per microservice), Frontend, One command (Docker), PFA — Run the project, Project layout, Requirements, Same flow with curl, Test password reset (US04) (+2 more)

### Community 32 - "org.junit.jupiter.api.Test"
Cohesion: 0.09
Nodes (9): ApiGatewayApplicationTests, AuthServiceApplicationTests, SecurityConfigTest, CatalogParcoursIntegrationTest, ConfigServiceApplicationTests, EurekaServiceApplicationTests, RecommendationServiceApplicationTests, PfaBackendApplicationTests (+1 more)

### Community 33 - "app.routes.ts"
Cohesion: 0.11
Nodes (8): AdminComponent, adminGuard(), authGuard(), User, ForgotPasswordComponent, LoginComponent, ProfileComponent, ResetPasswordComponent

### Community 34 - "Masari – Page d'accueil (Angular 18)"
Cohesion: 0.40
Nodes (4): Connexion Google, Lancer le projet, Masari – Page d'accueil (Angular 18), Structure

### Community 45 - "org.springframework.data.jpa.domain.Specification"
Cohesion: 0.13
Nodes (4): EcoleSpecifications, FiliereSpecifications, EcoleSpecificationsTest, FiliereSpecificationsTest

### Community 46 - ".creer"
Cohesion: 0.10
Nodes (5): PageableFactory, GlobalExceptionHandler, ParametreInvalideException, PageableFactoryTest, GlobalExceptionHandlerTest

### Community 47 - "TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`"
Cohesion: 0.09
Nodes (18): UserDto, AuthResponse, 10. Hypothèses à valider avec l'équipe, 1. Contexte, 2. Exigences à réaliser, 3. Règles de travail (obligatoires), 4. Modèle de données (déjà créé : lis le code, ne le recrée pas), 5. Contrat d'API (base : `/catalog`) (+10 more)

### Community 48 - ".ecole"
Cohesion: 0.19
Nodes (3): FiliereMapperTest, FiliereServiceTest, CatalogTestData

### Community 51 - "StudentProfileRequest.java"
Cohesion: 0.14
Nodes (5): ForgotPasswordRequest, GoogleRequest, LoginRequest, RegisterRequest, ResetPasswordRequest

### Community 52 - "student-profile.component.ts"
Cohesion: 0.21
Nodes (5): fr, ChampProfil, StudentProfile, StudentProfilePayload, StudentProfileService

### Community 53 - "API"
Cohesion: 0.13
Nodes (14): API, catalog-service, Comparaison (RF10), Configuration, Documentation interactive, Données de démonstration, Démarrage local, Erreurs (+6 more)

### Community 56 - "RsaKeyProperties"
Cohesion: 0.23
Nodes (3): RsaKeyProperties, AccessTokenTests, TokenServiceTest

### Community 58 - "EcoleRepository"
Cohesion: 0.30
Nodes (3): EcoleRepository, FiliereRepository, Étape 2 : repositories, DTO et mapping

### Community 61 - "dependencies"
Cohesion: 0.18
Nodes (11): dependencies, @angular/animations, @angular/common, @angular/compiler, @angular/core, @angular/forms, @angular/platform-browser, @angular/router (+3 more)

### Community 62 - "devDependencies"
Cohesion: 0.18
Nodes (11): devDependencies, @angular/cli, @angular/compiler-cli, @angular-devkit/build-angular, @angular/platform-browser-dynamic, jasmine-core, karma, karma-chrome-launcher (+3 more)

### Community 65 - "tsconfig.spec.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

## Knowledge Gaps
- **30 isolated node(s):** `@angular/animations`, `@angular/compiler`, `tslib`, `zone.js`, `@angular-devkit/build-angular` (+25 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 312 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **46 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AbstractPostgresTest` connect `EcoleIngenieur` to `org.junit.jupiter.api.Test`, `catalogservice/support/DockerDisponibleCondition.java`, `org.springframework.data.jpa.domain.Specification`, `org.junit.jupiter.api.extension.ExtendWith`?**
  _High betweenness centrality (0.026) - this node is a cross-community bridge._
- **What connects `@angular/animations`, `@angular/compiler`, `tslib` to the rest of the system?**
  _30 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AuthService` be split into smaller, more focused modules?**
  _Cohesion score 0.11052631578947368 - nodes in this community are weakly interconnected._
- **Why does `User` connect `User` to `RefreshToken`, `PasswordResetServiceTest`, `AuthController`, `AuthController.java`, `TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service``, `TokenServiceTest.java`, `EcoleIngenieur`, `RsaKeyProperties`, `EcoleIngenieur.java`?**
  _High betweenness centrality (0.025) - this node is a cross-community bridge._
- **Should `options` be split into smaller, more focused modules?**
  _Cohesion score 0.050241545893719805 - nodes in this community are weakly interconnected._
- **Why does `DockerDisponibleCondition` connect `catalogservice/support/DockerDisponibleCondition.java` to `EcoleIngenieur`?**
  _High betweenness centrality (0.016) - this node is a cross-community bridge._
- **Should `package.json` be split into smaller, more focused modules?**
  _Cohesion score 0.08 - nodes in this community are weakly interconnected._