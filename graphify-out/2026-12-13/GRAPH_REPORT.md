# Graph Report - pfa  (2026-12-05)

## Corpus Check
- 96 files · ~25,343 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 53 file(s) not represented in the graph (top: (none) 23, .properties 18, .cmd 9)

## Summary
- 631 nodes · 1185 edges · 45 communities (15 shown, 30 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 55 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `985affcd`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AuthService
- TokenServiceTest.java
- org.junit.jupiter.api.Test
- AuthController.java
- options
- app.routes.ts
- package.json
- compilerOptions
- GatewayController.java
- @angular/core
- org.springframework.boot.autoconfigure.SpringBootApplication
- SecurityConfig.java
- tsconfig.app.json
- generate-dev-keys.sh
- com.saad:api-gateway
- com.saad:auth-service
- com.saad:pfa-backend
- LoginComponent
- app.component.ts
- google-sign-in-button.component.ts
- ProfileComponent
- ResetPasswordComponent
- PFA — Run the project
- main.ts
- admin.component.ts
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

## God Nodes (most connected - your core abstractions)
1. `AuthService` - 30 edges
2. `User` - 30 edges
3. `AuthController` - 23 edges
4. `@angular/core` - 19 edges
5. `PasswordResetServiceTest` - 18 edges
6. `compilerOptions` - 17 edges
7. `PasswordResetService` - 17 edges
8. `RefreshToken` - 16 edges
9. `RefreshTokenRepository` - 15 edges
10. `TokenService` - 14 edges

## Surprising Connections (you probably didn't know these)
- `AuthController` --references--> `UserRepository`  [EXTRACTED]
  pfa-backend/auth-service/src/main/java/com/saad/authservice/controller/AuthController.java → pfa-backend/auth-service/src/main/java/com/saad/authservice/repository/UserRepository.java
- `AuthController` --references--> `PasswordResetService`  [EXTRACTED]
  pfa-backend/auth-service/src/main/java/com/saad/authservice/controller/AuthController.java → pfa-backend/auth-service/src/main/java/com/saad/authservice/service/PasswordResetService.java
- `AuthController` --references--> `TokenService`  [EXTRACTED]
  pfa-backend/auth-service/src/main/java/com/saad/authservice/controller/AuthController.java → pfa-backend/auth-service/src/main/java/com/saad/authservice/service/TokenService.java
- `AuthResponse` --references--> `UserDto`  [EXTRACTED]
  pfa-backend/auth-service/src/main/java/com/saad/authservice/records/AuthResponse.java → pfa-backend/auth-service/src/main/java/com/saad/authservice/dto/UserDto.java
- `PasswordResetTokenRepository` --references--> `PasswordResetToken`  [EXTRACTED]
  pfa-backend/auth-service/src/main/java/com/saad/authservice/repository/PasswordResetTokenRepository.java → pfa-backend/auth-service/src/main/java/com/saad/authservice/entities/PasswordResetToken.java

## Import Cycles
- None detected.

## Communities (45 total, 30 thin omitted)

### Community 1 - "TokenServiceTest.java"
Cohesion: 0.05
Nodes (12): PasswordResetToken, Provider, GOOGLE, LOCAL, RefreshToken, User, RefreshTokenRepository, UserRepository (+4 more)

### Community 2 - "org.junit.jupiter.api.Test"
Cohesion: 0.07
Nodes (13): ApiGatewayApplicationTests, PasswordResetTokenRepository, PasswordResetMailer, PasswordResetService, AuthServiceApplicationTests, PasswordResetServiceTest, CatalogServiceApplicationTests, ConfigServiceApplicationTests (+5 more)

### Community 3 - "AuthController.java"
Cohesion: 0.06
Nodes (13): AuthController, UserDto, Role, ADMIN, STUDENT, AuthResponse, ForgotPasswordRequest, GoogleRequest (+5 more)

### Community 4 - "options"
Cohesion: 0.05
Nodes (40): build, serve, builder, configurations, defaultConfiguration, options, development, production (+32 more)

### Community 5 - "app.routes.ts"
Cohesion: 0.26
Nodes (9): adminGuard(), authGuard(), AuthResponse, GoogleConfig, ForgotPasswordComponent, @angular/common, @angular/forms, @angular/router (+1 more)

### Community 6 - "package.json"
Cohesion: 0.06
Nodes (33): dependencies, @angular/animations, @angular/common, @angular/compiler, @angular/core, @angular/forms, @angular/platform-browser, @angular/router (+25 more)

### Community 7 - "compilerOptions"
Cohesion: 0.08
Nodes (23): angularCompilerOptions, enableI18nLegacyMessageIdFormat, strictInjectionParameters, strictInputAccessModifiers, strictTemplates, compileOnSave, compilerOptions, declaration (+15 more)

### Community 9 - "@angular/core"
Cohesion: 0.21
Nodes (5): HeroComponent, HomeComponent, StatsComponent, StepsComponent, @angular/core

### Community 10 - "org.springframework.boot.autoconfigure.SpringBootApplication"
Cohesion: 0.11
Nodes (9): ApiGatewayApplication, AuthServiceApplication, CatalogServiceApplication, ConfigServiceApplication, EurekaServiceApplication, ProfileServiceApplication, RecommendationServiceApplication, PfaBackendApplication (+1 more)

### Community 11 - "SecurityConfig.java"
Cohesion: 0.09
Nodes (5): JwtConfig, RsaKeyProperties, SecurityConfig, JwksController, SecurityConfigTest

### Community 15 - "tsconfig.app.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 22 - "google-sign-in-button.component.ts"
Cohesion: 0.21
Nodes (5): GoogleCredentialResponse, GoogleIdentityServices, GoogleSignInButtonComponent, initialize(), Window

### Community 31 - "PFA — Run the project"
Cohesion: 0.22
Nodes (8): Backend (per microservice), Frontend, One command (Docker), PFA — Run the project, Project layout, Requirements, Tests, Without Docker (local development)

### Community 32 - "main.ts"
Cohesion: 0.40
Nodes (3): AppComponent, routes, authInterceptor()

### Community 34 - "Masari – Page d'accueil (Angular 18)"
Cohesion: 0.40
Nodes (4): Connexion Google, Lancer le projet, Masari – Page d'accueil (Angular 18), Structure

## Knowledge Gaps
- **22 isolated node(s):** `@angular/animations`, `@angular/compiler`, `tslib`, `zone.js`, `@angular-devkit/build-angular` (+17 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 225 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **30 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `User` connect `TokenServiceTest.java` to `org.junit.jupiter.api.Test`, `AuthController.java`?**
  _High betweenness centrality (0.028) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `User` (e.g. with `.encodesExpectedClaimsAndExpiresInAccessMinutes()` and `.consume_validToken_returnsUserAndRevokes()`) actually correct?**
  _`User` has 3 INFERRED edges - model-reasoned connections that need verification._
- **What connects `@angular/animations`, `@angular/compiler`, `tslib` to the rest of the system?**
  _22 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AuthService` be split into smaller, more focused modules?**
  _Cohesion score 0.11052631578947368 - nodes in this community are weakly interconnected._
- **Why does `AuthController` connect `AuthController.java` to `TokenServiceTest.java`, `org.junit.jupiter.api.Test`?**
  _High betweenness centrality (0.017) - this node is a cross-community bridge._
- **Should `TokenServiceTest.java` be split into smaller, more focused modules?**
  _Cohesion score 0.05195968645016797 - nodes in this community are weakly interconnected._
- **Why does `AuthService` connect `AuthService` to `main.ts`, `admin.component.ts`, `app.routes.ts`, `app.component.ts`, `google-sign-in-button.component.ts`?**
  _High betweenness centrality (0.012) - this node is a cross-community bridge._