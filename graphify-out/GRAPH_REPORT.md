# Graph Report - pfa  (2026-12-24)

## Corpus Check
- 270 files · ~95,694 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 74 file(s) not represented in the graph (top: (none) 40, .properties 18, .cmd 9)

## Summary
- 2034 nodes · 5330 edges · 123 communities (70 shown, 53 thin omitted)
- Extraction: 96% EXTRACTED · 4% INFERRED · 0% AMBIGUOUS · INFERRED: 230 edges (avg confidence: 0.88)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `0b52ce09`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- conftest.py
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
- Masari - Etat reel du projet realise
- tsconfig.app.json
- generate-dev-keys.sh
- com.saad:api-gateway
- com.saad:auth-service
- com.saad:pfa-backend
- list
- NavbarComponent
- FiliereBacDto
- ReleveNotesController.java
- EcoleIngenieur.java
- Masari — Engineering school orientation platform
- profileservice/config/SecurityConfig.java
- google-sign-in-button.component.ts
- Masari – Page d'accueil (Angular 18)
- catalog.models.ts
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
- org.springframework.data.jpa.domain.Specification
- @angular/common
- devDependencies
- org.junit.jupiter.api.Test
- student-transcripts.component.ts
- catalog-service
- ReleveNotesControllerTest
- rag.py
- EcoleControllerTest
- eval_utils.py
- 5. Contrat d'API (base : `/catalog`)
- TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`
- CatalogueFilter
- dependencies
- ReleveNotesService.java
- main.py
- StudentProfileComponent
- tsconfig.spec.json
- AuthService
- CatalogKind
- ReleveNotesService
- .ecole
- karma.conf.js
- CatalogListComponent
- uuid
- ProfileControllerTest
- CatalogComparisonComponent
- AbstractPostgresTest
- PasswordResetMailer
- .depuis
- ReleveNotes
- EcoleControllerTest.java
- Plan de réalisation du frontend catalogue Masari
- .comparerEcoles
- .creer
- RessourceIntrouvableException
- .filiere
- EcoleIngenieur
- 9. Étapes
- 4. Parcours et écrans
- ReleveNotesDto
- CoachService
- TokenServiceTest.java
- NoteMatiereRequest.java
- create_app
- QdrantVectorStore
- llm.py
- Coach IA — service RAG (Masari)
- 5. Coach IA
- 8. Infrastructure et qualité
- User stories – Plateforme d'orientation vers les écoles d'ingénieurs
- Document fictif — EFIT, filière Génie Logiciel
- scripts
- 2. Catalogue
- 7. Back-office
- Document fictif — EFIT, filière Génie Civil
- Document fictif — IFTD, filière Data Science
- ProfileParcoursIntegrationTest
- API
- 1. Comptes et accès
- 3. Profil et questionnaire
- 4. Recommandation
- 5. Contrat d'intégration API
- NoteMatiereRequest
- install-tool.sh
- coach-ia

## God Nodes (most connected - your core abstractions)
1. `@angular/core` - 45 edges
2. `EcoleIngenieur` - 40 edges
3. `Filiere` - 38 edges
4. `QuestionnaireComponent` - 36 edges
5. `StudentTranscriptsComponent` - 34 edges
6. `AuthService` - 31 edges
7. `ReleveNotesService` - 31 edges
8. `User` - 30 edges
9. `StatutEcole` - 29 edges
10. `create_app()` - 27 edges

## Surprising Connections (you probably didn't know these)
- `Étape 4 : filtres, RF7` --references--> `CatalogueFilter`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/catalog-service/src/main/java/com/micro/service/catalogservice/dto/CatalogueFilter.java
- `10. Hypothèses à valider avec l'équipe` --references--> `EcoleIngenieur`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/catalog-service/src/main/java/com/micro/service/catalogservice/entity/EcoleIngenieur.java
- `Direction visuelle` --references--> `AppComponent`  [INFERRED]
  FRONTEND_CATALOGUE_PLAN.md → frontend/src/app/app.component.ts
- `7. Stratégie de tests (JUnit Jupiter, obligatoire)` --references--> `PasswordResetServiceTest`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/auth-service/src/test/java/com/saad/authservice/service/PasswordResetServiceTest.java
- `5. Contrat d'API (base : `/catalog`)` --references--> `ComparaisonEcolesResponse`  [INFERRED]
  TASKS_catalog_consultation.md → pfa-backend/catalog-service/src/main/java/com/micro/service/catalogservice/dto/ComparaisonEcolesResponse.java

## Import Cycles
- None detected.

## Communities (123 total, 53 thin omitted)

### Community 0 - "conftest.py"
Cohesion: 0.07
Nodes (39): chat(), ctx(), FakeLLM, HashingEmbedder, import_document(), make_pdf(), make_settings(), make_token() (+31 more)

### Community 1 - "User"
Cohesion: 0.14
Nodes (7): RefreshToken, User, RefreshTokenRepository, TokenService, AccessTokenTests, RefreshTokenTests, TokenServiceTest

### Community 2 - "PasswordResetServiceTest"
Cohesion: 0.17
Nodes (4): PasswordResetTokenRepository, UserRepository, PasswordResetService, PasswordResetServiceTest

### Community 3 - "AuthController"
Cohesion: 0.14
Nodes (6): AuthController, UserDto, AuthResponse, MessageResponse, 7. Stratégie de tests (JUnit Jupiter, obligatoire), Étape 1 : fondations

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
Cohesion: 0.10
Nodes (9): ChatbotComponent, FooterComponent, HeroComponent, HomeComponent, SchoolsPreviewComponent, StatsComponent, StepsComponent, @angular/core (+1 more)

### Community 10 - "org.springframework.boot.autoconfigure.SpringBootApplication"
Cohesion: 0.10
Nodes (9): ApiGatewayApplication, AuthServiceApplication, CatalogServiceApplication, ConfigServiceApplication, EurekaServiceApplication, ProfileServiceApplication, RecommendationServiceApplication, PfaBackendApplication (+1 more)

### Community 11 - "Masari - Etat reel du projet realise"
Cohesion: 0.08
Nodes (25): Application Angular, Architecture du backend, Authentification et autorisations, Avec Docker Compose, Backend, Catalogue des ecoles et filieres, Ce qui a ete realise, Demarrage rapide (+17 more)

### Community 15 - "tsconfig.app.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 20 - "list"
Cohesion: 0.12
Nodes (11): ComparaisonEcolesResponse, CritereAdmissionDto, EcoleDetail, EcoleResume, FiliereAvecFormations, FiliereDetail, FiliereResume, FormationDto (+3 more)

### Community 22 - "FiliereBacDto"
Cohesion: 0.15
Nodes (8): CatalogueBacProperties, FiliereProperties, MatiereProperties, CatalogueBacService, NiveauBac, DEUXIEME_BAC, PREMIERE_BAC, FiliereBacDto

### Community 23 - "ReleveNotesController.java"
Cohesion: 0.05
Nodes (22): EcoleController, FiliereController, PageableFactory, GlobalExceptionHandler, ParametreInvalideException, ComparaisonService, EcoleService, FiliereService (+14 more)

### Community 30 - "EcoleIngenieur.java"
Cohesion: 0.14
Nodes (6): CritereAdmission, Formation, StudentProfile, StudentProfileMapper, StudentProfileRepository, QuestionnaireSubmission

### Community 31 - "Masari — Engineering school orientation platform"
Cohesion: 0.04
Nodes (47): 1. Decisions, 2. How it runs, 3. Security tests, 4.10 `deploy/smoke-test.sh`, 4.1 `.github/workflows/ci.yml`, 4.2 `.github/workflows/deploy.yml`, 4.3 `.github/workflows/dast.yml`, 4.4 `.github/scripts/install-tool.sh` (+39 more)

### Community 32 - "profileservice/config/SecurityConfig.java"
Cohesion: 0.13
Nodes (5): SecurityConfig, OpenApiConfig, OpenApiConfig, SecurityConfig, SecurityConfig

### Community 33 - "google-sign-in-button.component.ts"
Cohesion: 0.12
Nodes (8): GoogleCredentialResponse, GoogleIdentityServices, GoogleSignInButtonComponent, initialize(), Window, LoginComponent, RegisterComponent, @angular/forms

### Community 34 - "Masari – Page d'accueil (Angular 18)"
Cohesion: 0.40
Nodes (4): Connexion Google, Lancer le projet, Masari – Page d'accueil (Angular 18), Structure

### Community 35 - "catalog.models.ts"
Cohesion: 0.18
Nodes (11): CritereComparaison, CatalogFilters, CritereAdmission, EcoleDetail, EcoleResume, FiliereAvecFormations, FiliereDetail, FiliereResume (+3 more)

### Community 45 - "ReleveNotesParcoursIntegrationTest"
Cohesion: 0.21
Nodes (3): ReleveNotesRepository, ReleveNotesParcoursIntegrationTest, ReleveNotesServiceTest

### Community 46 - "QuestionnaireComponent"
Cohesion: 0.10
Nodes (9): minArrayLength(), QuestionnaireComponent, domaines, QUESTIONNAIRE_STEPS, QuestionnaireField, QuestionnaireFieldKind, QuestionnaireOption, QuestionnaireStep (+1 more)

### Community 48 - "org.springframework.data.jpa.domain.Specification"
Cohesion: 0.12
Nodes (4): EcoleSpecifications, FiliereSpecifications, EcoleSpecificationsTest, FiliereSpecificationsTest

### Community 49 - "@angular/common"
Cohesion: 0.22
Nodes (13): setup(), setup(), setup(), Formation, ActivatedRouteStubOptions, createActivatedRouteStub(), ecoleDetail(), ecoleResume() (+5 more)

### Community 50 - "devDependencies"
Cohesion: 0.18
Nodes (11): devDependencies, @angular/cli, @angular/compiler-cli, @angular-devkit/build-angular, @angular/platform-browser-dynamic, jasmine-core, karma, karma-chrome-launcher (+3 more)

### Community 51 - "org.junit.jupiter.api.Test"
Cohesion: 0.09
Nodes (9): ApiGatewayApplicationTests, AuthServiceApplicationTests, SecurityConfigTest, CatalogParcoursIntegrationTest, ConfigServiceApplicationTests, EurekaServiceApplicationTests, RecommendationServiceApplicationTests, PfaBackendApplicationTests (+1 more)

### Community 52 - "student-transcripts.component.ts"
Cohesion: 0.10
Nodes (17): fr, FiliereBac, MatiereBac, NiveauBac, NoteMatiere, ReleveNotesService, ResumeAcademique, TypeEvaluation (+9 more)

### Community 53 - "catalog-service"
Cohesion: 0.18
Nodes (8): catalog-service, Configuration, Documentation interactive, Données de démonstration, Démarrage local, Organisation des packages, Stack, Tests et couverture

### Community 55 - "rag.py"
Cohesion: 0.11
Nodes (18): normalize_filter_value(), build_refusal(), build_system_prompt(), format_passages(), is_refusal_answer(), _normalize_french(), build_retrieval_query(), _build_user_content() (+10 more)

### Community 57 - "eval_utils.py"
Cohesion: 0.15
Nodes (16): get_settings(), Settings, evaluate_threshold(), main(), source_list(), build_service(), ingest_fixtures(), is_refusal() (+8 more)

### Community 58 - "5. Contrat d'API (base : `/catalog`)"
Cohesion: 0.40
Nodes (5): 5. Contrat d'API (base : `/catalog`), DTO (des `record` Java, dans le package `dto` ; **ne jamais exposer une entité**), Format des erreurs, Pagination et tri, Règles de la comparaison (RF10)

### Community 59 - "TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`"
Cohesion: 0.29
Nodes (7): 10. Hypothèses à valider avec l'équipe, 1. Contexte, 2. Exigences à réaliser, 3. Règles de travail (obligatoires), 6. Bonnes pratiques à respecter, 8. Hors périmètre (ne pas faire), TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`

### Community 61 - "dependencies"
Cohesion: 0.15
Nodes (13): dependencies, @angular/animations, @angular/cdk, @angular/common, @angular/compiler, @angular/core, @angular/forms, @angular/material (+5 more)

### Community 62 - "ReleveNotesService.java"
Cohesion: 0.13
Nodes (14): CategorieMatiere, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES, MATHEMATIQUES, PHYSIQUE_CHIMIE, SCIENCES_AGRONOMIQUES (+6 more)

### Community 63 - "main.py"
Cohesion: 0.11
Nodes (6): AuthError, get_current_principal(), get_verifier(), JwtVerifier, Principal, require_admin()

### Community 65 - "tsconfig.spec.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 66 - "AuthService"
Cohesion: 0.06
Nodes (16): 6. Structure Angular suggérée, AdminComponent, AppComponent, routes, adminGuard(), authGuard(), authInterceptor(), AuthResponse (+8 more)

### Community 67 - "CatalogKind"
Cohesion: 0.20
Nodes (3): CatalogDetailComponent, CatalogKind, ComparisonSelectionService

### Community 70 - "karma.conf.js"
Cohesion: 0.29
Nodes (3): browserBinary, fs, path

### Community 78 - "uuid"
Cohesion: 0.09
Nodes (8): PasswordResetToken, FiliereRepository, EcoleServiceTest, FiliereServiceTest, QuestionnaireSubmissionResponse, QuestionnaireSubmissionRepository, QuestionnaireServiceTest, Étape 2 : repositories, DTO et mapping

### Community 81 - "AbstractPostgresTest"
Cohesion: 0.14
Nodes (4): DockerDisponibleCondition, ProfileServiceApplicationTests, AbstractPostgresTest, DockerDisponibleCondition

### Community 84 - "ReleveNotes"
Cohesion: 0.27
Nodes (3): NoteMatiere, ReleveNotes, ReleveNotesMapper

### Community 86 - "Plan de réalisation du frontend catalogue Masari"
Cohesion: 0.22
Nodes (9): 1. Objectif, 3. Alignement avec le design existant, 7. Critères d'acceptation frontend, 8. Ordre conseillé d'implémentation, 9. Références du dépôt, Direction visuelle, Palette et règles à reprendre, Plan de réalisation du frontend catalogue Masari (+1 more)

### Community 87 - ".comparerEcoles"
Cohesion: 0.16
Nodes (3): ComparaisonFilieresResponse, ComparaisonInvalideException, ComparaisonServiceTest

### Community 90 - ".filiere"
Cohesion: 0.29
Nodes (7): 2. Etat actuel du projet, A réaliser côté frontend, Déjà disponible, Limites du modèle actuel, Filtres (RF7), combinés en ET, tous optionnels, 4. Modèle de données (déjà créé : lis le code, ne le recrée pas), Filtres (RF7), identiques pour `/ecoles` et `/filieres`, combinés en **ET**, tous optionnels

### Community 91 - "EcoleIngenieur"
Cohesion: 0.19
Nodes (10): EcoleIngenieur, StatutEcole, PRIVE, PUBLIC, EcoleRepository, CatalogServiceApplicationTests, EcoleRepositoryTest, FiliereRepositoryTest (+2 more)

### Community 92 - "9. Étapes"
Cohesion: 0.29
Nodes (7): 9. Étapes, Étape 0 : prérequis, Étape 4 : filtres, RF7, Étape 5 : comparaison, RF10, Étape 6 : intégration et couverture, Étape 7 : DevOps (CI et conteneur), Étape 8 : clôture

### Community 93 - "4. Parcours et écrans"
Cohesion: 0.33
Nodes (6): 4. Parcours et écrans, A. Catalogue des écoles, B. Catalogue des filières, C. Fiche école, D. Fiche filière, E. Comparaison

### Community 94 - "ReleveNotesDto"
Cohesion: 0.19
Nodes (7): TypeEvaluation, CONTROLE_CONTINU, EXAMEN_NATIONAL, EXAMEN_REGIONAL, MatiereBacDto, NoteMatiereDto, ReleveNotesDto

### Community 95 - "CoachService"
Cohesion: 0.12
Nodes (9): content_hash(), DocumentExtractionError, extract_text(), split_passages(), _split_sentences(), UnsupportedDocumentType, CoachService, DocumentFields (+1 more)

### Community 96 - "TokenServiceTest.java"
Cohesion: 0.13
Nodes (3): JwtConfig, RsaKeyProperties, JwksController

### Community 97 - "NoteMatiereRequest.java"
Cohesion: 0.12
Nodes (5): ForgotPasswordRequest, GoogleRequest, LoginRequest, RegisterRequest, ResetPasswordRequest

### Community 98 - "create_app"
Cohesion: 0.12
Nodes (11): OllamaEmbedder, create_app(), chat(), event_stream(), get_coach(), import_document(), reindex_document(), encode_sse() (+3 more)

### Community 100 - "llm.py"
Cohesion: 0.13
Nodes (4): Embedder, ChatLLM, LLMMessage, OllamaChatLLM

### Community 101 - "Coach IA — service RAG (Masari)"
Cohesion: 0.12
Nodes (15): API, Authentification et rôles, Coach IA — service RAG (Masari), Démarrage avec Docker Compose, `GET /health`, Ingestion et réindexation : détails, `POST /admin/documents/import` — rôle `ADMIN`, `POST /admin/documents/reindex` — rôle `ADMIN` (+7 more)

### Community 102 - "5. Coach IA"
Cohesion: 0.22
Nodes (9): 5. Coach IA, US18 – Dialoguer avec le coach en français, US19 – Obtenir des réponses avec sources, US20 – Coach honnête sur ses limites, US21 – Avertissement aide à la décision, US22 – Réponses personnalisées, US23 – Cas d'usage du coach, US24 – Historique des conversations (+1 more)

### Community 103 - "8. Infrastructure et qualité"
Cohesion: 0.25
Nodes (8): 8. Infrastructure et qualité, US35 – Documentation d'API OpenAPI, US36 – Évaluation du coach, US37 – Tests de bout en bout, US38 – Supervision, US39 – Saisie des écoles et filières, US40 – Rédaction du rapport, US41 – Documentation et démonstration

### Community 104 - "User stories – Plateforme d'orientation vers les écoles d'ingénieurs"
Cohesion: 0.29
Nodes (6): 6. Suivi de candidature, US26 – Ajouter des favoris, US27 – Consulter le calendrier des échéances, US28 – Checklist des documents, US29 – Recevoir des rappels, User stories – Plateforme d'orientation vers les écoles d'ingénieurs

### Community 105 - "Document fictif — EFIT, filière Génie Logiciel"
Cohesion: 0.29
Nodes (6): Conditions d'admission et concours, Document fictif — EFIT, filière Génie Logiciel, Débouchés, Frais de scolarité, Préparation au concours, Présentation de l'école

### Community 106 - "scripts"
Cohesion: 0.33
Nodes (6): scripts, build, ng, start, test, watch

### Community 107 - "2. Catalogue"
Cohesion: 0.33
Nodes (6): 2. Catalogue, US05 – Consulter la liste des écoles, US06 – Filtrer les écoles, US07 – Voir la fiche d'une école, US08 – Voir la fiche d'une filière, US09 – Comparer des écoles ou filières

### Community 108 - "7. Back-office"
Cohesion: 0.33
Nodes (6): 7. Back-office, US30 – Gérer écoles, filières et admissions, US31 – Alimenter la base de connaissances du coach, US32 – Gérer le questionnaire, US33 – Gérer utilisateurs et rôles, US34 – Consulter les statistiques

### Community 109 - "Document fictif — EFIT, filière Génie Civil"
Cohesion: 0.33
Nodes (5): Admission, Document fictif — EFIT, filière Génie Civil, Débouchés, Frais de scolarité, Présentation

### Community 110 - "Document fictif — IFTD, filière Data Science"
Cohesion: 0.33
Nodes (5): Admission, Document fictif — IFTD, filière Data Science, Débouchés, Frais de scolarité, Présentation

### Community 112 - "API"
Cohesion: 0.40
Nodes (5): API, Comparaison (RF10), Erreurs, Exemples, Pagination et tri

### Community 113 - "1. Comptes et accès"
Cohesion: 0.40
Nodes (5): 1. Comptes et accès, US01 – S'inscrire, US02 – Se connecter, US03 – Accès protégé par rôle, US04 – Réinitialiser le mot de passe

### Community 114 - "3. Profil et questionnaire"
Cohesion: 0.40
Nodes (5): 3. Profil et questionnaire, US10 – Gérer mon profil, US11 – Remplir le questionnaire d'orientation, US12 – Sauvegarder et reprendre le questionnaire, US13 – Modifier mes réponses

### Community 115 - "4. Recommandation"
Cohesion: 0.40
Nodes (5): 4. Recommandation, US14 – Obtenir une liste classée de filières, US15 – Comprendre le score de compatibilité, US16 – Voir conditions d'accès et points d'attention, US17 – Ajuster les pondérations

### Community 116 - "5. Contrat d'intégration API"
Cohesion: 0.50
Nodes (4): 5. Contrat d'intégration API, Erreurs et états réseau, Forme des réponses à typer côté Angular, Paramètres de liste

## Knowledge Gaps
- **46 isolated node(s):** `@angular/animations`, `@angular/compiler`, `tslib`, `zone.js`, `@angular-devkit/build-angular` (+41 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 619 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **53 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Étape 5 : comparaison, RF10` connect `9. Étapes` to `CatalogKind`, `ReleveNotesController.java`?**
  _High betweenness centrality (0.236) - this node is a cross-community bridge._
- **What connects `@angular/animations`, `@angular/compiler`, `tslib` to the rest of the system?**
  _46 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `conftest.py` be split into smaller, more focused modules?**
  _Cohesion score 0.07243243243243243 - nodes in this community are weakly interconnected._
- **Why does `ComparaisonService` connect `ReleveNotesController.java` to `ReleveNotesService`, `uuid`, `9. Étapes`, `list`, `EcoleControllerTest.java`, `.comparerEcoles`, `EcoleControllerTest`, `RessourceIntrouvableException`, `EcoleIngenieur`, `CatalogueFilter`?**
  _High betweenness centrality (0.229) - this node is a cross-community bridge._
- **Should `User` be split into smaller, more focused modules?**
  _Cohesion score 0.13825757575757575 - nodes in this community are weakly interconnected._
- **Why does `CatalogKind` connect `CatalogKind` to `CatalogComparisonComponent`, `@angular/common`, `catalog.models.ts`, `CatalogListComponent`?**
  _High betweenness centrality (0.167) - this node is a cross-community bridge._
- **Should `AuthController` be split into smaller, more focused modules?**
  _Cohesion score 0.13763440860215054 - nodes in this community are weakly interconnected._