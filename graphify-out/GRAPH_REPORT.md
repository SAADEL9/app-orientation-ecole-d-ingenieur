# Graph Report - pfa  (2026-12-04)

## Corpus Check
- Corpus is ~14,145 words - fits in a single context window. You may not need a graph.

## Summary
- 440 nodes · 761 edges · 20 communities (11 shown, 9 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 47 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Angular frontend auth
- JWT signing keys
- Tests & JPA entities
- Google OAuth + Spring web
- Angular build config
- JPA repositories + entities
- npm dependencies
- TypeScript config
- API gateway controller
- Angular feature components
- Spring Boot apps
- Spring Security config
- TS app config
- dev key generation
- maven module api-gateway
- maven module auth-service
- maven module pfa-backend

## God Nodes (most connected - your core abstractions)
1. `User` - 38 edges
2. `RefreshToken` - 24 edges
3. `AuthService` - 22 edges
4. `AuthController` - 18 edges
5. `compilerOptions` - 17 edges
6. `@angular/core` - 16 edges
7. `TokenService` - 14 edges
8. `RefreshTokenTests` - 11 edges
9. `options` - 10 edges
10. `@angular/router` - 10 edges

## Surprising Connections (you probably didn't know these)
- `RefreshToken` --references--> `User`  [EXTRACTED]
  pfa-backend/auth-service/src/main/java/com/saad/authservice/entities/RefreshToken.java → pfa-backend/auth-service/src/main/java/com/saad/authservice/entities/User.java
- `RefreshTokenRepository` --references--> `RefreshToken`  [EXTRACTED]
  pfa-backend/auth-service/src/main/java/com/saad/authservice/repository/RefreshTokenRepository.java → pfa-backend/auth-service/src/main/java/com/saad/authservice/entities/RefreshToken.java
- `UserRepository` --references--> `User`  [EXTRACTED]
  pfa-backend/auth-service/src/main/java/com/saad/authservice/repository/UserRepository.java → pfa-backend/auth-service/src/main/java/com/saad/authservice/entities/User.java
- `TokenService` --references--> `RefreshTokenRepository`  [EXTRACTED]
  pfa-backend/auth-service/src/main/java/com/saad/authservice/service/TokenService.java → pfa-backend/auth-service/src/main/java/com/saad/authservice/repository/RefreshTokenRepository.java
- `RefreshTokenTests` --references--> `RefreshTokenRepository`  [EXTRACTED]
  pfa-backend/auth-service/src/test/java/com/saad/authservice/service/TokenServiceTest.java → pfa-backend/auth-service/src/main/java/com/saad/authservice/repository/RefreshTokenRepository.java

## Import Cycles
- None detected.

## Communities (20 total, 9 thin omitted)

### Community 0 - "Angular frontend auth"
Cohesion: 0.06
Nodes (24): AppComponent, routes, authGuard(), authInterceptor(), AuthResponse, AuthService, GoogleConfig, User (+16 more)

### Community 1 - "JWT signing keys"
Cohesion: 0.06
Nodes (3): JwtConfig, RsaKeyProperties, JwksController

### Community 2 - "Tests & JPA entities"
Cohesion: 0.10
Nodes (7): ApiGatewayApplicationTests, RefreshToken, AuthServiceApplicationTests, AccessTokenTests, RefreshTokenTests, TokenServiceTest, PfaBackendApplicationTests

### Community 3 - "Google OAuth + Spring web"
Cohesion: 0.09
Nodes (9): AuthController, AuthResponse, GoogleConfig, GoogleRequest, LoginRequest, RegisterRequest, UserDto, UserRepository (+1 more)

### Community 4 - "Angular build config"
Cohesion: 0.05
Nodes (40): build, serve, builder, configurations, defaultConfiguration, options, development, production (+32 more)

### Community 5 - "JPA repositories + entities"
Cohesion: 0.07
Nodes (8): Provider, GOOGLE, LOCAL, Role, ADMIN, STUDENT, User, RefreshTokenRepository

### Community 6 - "npm dependencies"
Cohesion: 0.06
Nodes (33): dependencies, @angular/animations, @angular/common, @angular/compiler, @angular/core, @angular/forms, @angular/platform-browser, @angular/router (+25 more)

### Community 7 - "TypeScript config"
Cohesion: 0.08
Nodes (23): angularCompilerOptions, enableI18nLegacyMessageIdFormat, strictInjectionParameters, strictInputAccessModifiers, strictTemplates, compileOnSave, compilerOptions, declaration (+15 more)

### Community 9 - "Angular feature components"
Cohesion: 0.19
Nodes (4): HeroComponent, HomeComponent, StatsComponent, StepsComponent

### Community 10 - "Spring Boot apps"
Cohesion: 0.27
Nodes (3): ApiGatewayApplication, AuthServiceApplication, PfaBackendApplication

### Community 15 - "TS app config"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

## Knowledge Gaps
- **16 isolated node(s):** `@angular/animations`, `@angular/compiler`, `tslib`, `zone.js`, `@angular-devkit/build-angular` (+11 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 191 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **9 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `User` connect `JPA repositories + entities` to `JWT signing keys`, `Tests & JPA entities`, `Google OAuth + Spring web`?**
  _High betweenness centrality (0.066) - this node is a cross-community bridge._
- **What connects `@angular/animations`, `@angular/compiler`, `tslib` to the rest of the system?**
  _16 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Angular frontend auth` be split into smaller, more focused modules?**
  _Cohesion score 0.05662862159789289 - nodes in this community are weakly interconnected._
- **Why does `RefreshToken` connect `Tests & JPA entities` to `JWT signing keys`, `JPA repositories + entities`?**
  _High betweenness centrality (0.025) - this node is a cross-community bridge._
- **Should `JWT signing keys` be split into smaller, more focused modules?**
  _Cohesion score 0.06464646464646465 - nodes in this community are weakly interconnected._
- **Why does `@angular/core` connect `Angular frontend auth` to `Angular feature components`, `npm dependencies`?**
  _High betweenness centrality (0.020) - this node is a cross-community bridge._
- **Should `Tests & JPA entities` be split into smaller, more focused modules?**
  _Cohesion score 0.10101010101010101 - nodes in this community are weakly interconnected._