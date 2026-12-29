# Graph Report - pfa  (2026-12-29)

## Corpus Check
- 446 files · ~211,434 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 80 file(s) not represented in the graph (top: (none) 43, .properties 18, .cmd 9)

## Summary
- 3849 nodes · 11891 edges · 168 communities (106 shown, 62 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 846 edges (avg confidence: 0.87)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `6f1d1eda`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- import_document
- org.springframework.web.bind.annotation.GetMapping
- PasswordResetService
- AuthController
- options
- StudentTranscriptsComponent
- package.json
- compilerOptions
- AuthController.java
- home.component.ts
- org.springframework.boot.autoconfigure.SpringBootApplication
- Masari - Etat reel du projet realise
- tsconfig.app.json
- generate-dev-keys.sh
- com.saad:api-gateway
- com.saad:auth-service
- com.saad:pfa-backend
- assertthat
- @angular/core
- AdminCatalogueService
- io.swagger.v3.oas.annotations.Operation
- Filiere
- 4. Files to add when implementing
- catalogservice/config/SecurityConfig.java
- GoogleSignInButtonComponent
- Masari – Page d'accueil (Angular 18)
- @angular/router
- AGENTS.md
- Administration des utilisateurs (US33)
- GoogleConfig.java
- com.micro.service:catalog-service
- com.micro.service:config-service
- com.micro.service:eureka-service
- com.micro.service:profile-service
- com.micro.service:recommendation-service
- com.micro.service:tracking-service
- ReleveNotes
- QuestionnaireComponent
- User
- EcoleIngenieur
- RecommandationServiceTest.java
- admin-catalogue.service.ts
- org.junit.jupiter.api.Test
- .construire
- API
- ReleveNotesControllerTest
- rag.py
- FiliereDetail
- eval_utils.py
- ClientsContratTest
- TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`
- coach.service.ts
- dependencies
- ReleveNotesService.java
- main.py
- StudentProfileComponent
- tsconfig.spec.json
- QuestionnaireService
- ReleveNotesController.java
- ReleveNotesService
- .ecole
- karma.conf.js
- .depart
- FormationAdminService
- ProfileControllerTest
- .calculer
- devDependencies
- 3. Découpage pas à pas
- ParametreInvalideException
- ProfileComponent
- RecommandationControllerTest.java
- Plan de réalisation du frontend catalogue Masari
- com.fasterxml.jackson.annotation.JsonCreator
- org.springframework.http.ProblemDetail
- .findWithFilieresById
- EcoleRepository
- org.springframework.transaction.annotation.Transactional
- ingestion.py
- 4. Parcours et écrans
- admin_e2e.py
- UserAdminServiceTest
- TokenServiceTest.java
- notblank
- .depuis
- QdrantVectorStore
- llm.py
- Coach IA — service RAG (Masari)
- 5. Coach IA
- 8. Infrastructure et qualité
- User stories – Plateforme d'orientation vers les écoles d'ingénieurs
- Document fictif — EFIT, filière Génie Logiciel
- GenerateurExplication
- 2. Catalogue
- 7. Back-office
- Document fictif — EFIT, filière Génie Civil
- Document fictif — IFTD, filière Data Science
- .calculer
- FiliereAdminControllerTest
- 1. Comptes et accès
- 3. Profil et questionnaire
- 4. Recommandation
- AdminUtilisateursComponent
- AdminFiliereDetailComponent
- install-tool.sh
- coach-ia
- MoteurRecommandationTest
- lombok.RequiredArgsConstructor
- FormationAdminServiceTest
- messageErreurAdmin
- RecommandationServiceTest
- RecommandationControllerTest
- 7. Découpage pas à pas
- PonderationRequest
- AuthControllerAdminTest
- .calculer
- .rechercher
- list
- Features
- recommendation.models.ts
- QuestionnaireControllerTest
- PointsAttentionEvaluatorTest
- Ponderation
- recommendation-service
- ReponsesQuestionnaire
- org.springframework.context.annotation.Bean
- PonderationControllerTest
- uuid
- Masari — Engineering school orientation platform
- Azure deployment with Terraform — runbook
- 5. Contrats d'API
- StudentProfileService
- IdentiteJwtTest
- CatalogDetailComponent
- conftest.py
- test_ingestion.py
- Recommendations
- EcoleControllerTest
- FormationAdminControllerTest
- ProblemDetail
- CoherenceQuestionnaire
- smoke-test.sh script
- FeignConfigTest
- catalogservice/support/DockerDisponibleCondition.java
- Tests E2E
- CatalogueClient
- org.springframework.context.annotation.Configuration
- DomaineCode
- 5. Contrat d'API (base : `/catalog`)
- RegisterComponent

## God Nodes (most connected - your core abstractions)
1. `@angular/core` - 71 edges
2. `ReponsesQuestionnaire` - 53 edges
3. `EcoleIngenieur` - 52 edges
4. `Filiere` - 51 edges
5. `AuthService` - 48 edges
6. `DomaineCode` - 47 edges
7. `@angular/common` - 44 edges
8. `EcoleRepository` - 44 edges
9. `GenerateurExplication` - 42 edges
10. `User` - 41 edges

## Surprising Connections (you probably didn't know these)
- `1.1 Où vit la logique` --references--> `adminGuard()`  [INFERRED]
  README_ADMINISTRATION.md → frontend/src/app/auth/auth.guard.ts
- `Administration (`/admin`, `ADMIN` role)` --references--> `adminGuard()`  [INFERRED]
  README.md → frontend/src/app/auth/auth.guard.ts
- `Garde-fous` --references--> `ProblemDetail`  [INFERRED]
  pfa-backend/auth-service/README.md → frontend/src/app/recommendation/recommendation.models.ts
- `Erreurs` --references--> `ProblemDetail`  [INFERRED]
  pfa-backend/catalog-service/README.md → frontend/src/app/recommendation/recommendation.models.ts
- `Error codes` --references--> `ProblemDetail`  [INFERRED]
  README.md → frontend/src/app/recommendation/recommendation.models.ts

## Import Cycles
- None detected.

## Communities (168 total, 62 thin omitted)

### Community 0 - "import_document"
Cohesion: 0.13
Nodes (30): chat(), import_document(), parse_sse(), reindex_document(), sse_sources(), stream_text(), auth(), test_admin_endpoints_require_admin_role() (+22 more)

### Community 1 - "org.springframework.web.bind.annotation.GetMapping"
Cohesion: 0.14
Nodes (3): SecurityTestPublicController, PonderationController, RecommandationController

### Community 2 - "PasswordResetService"
Cohesion: 0.15
Nodes (3): PasswordResetMailer, PasswordResetService, PasswordResetServiceTest

### Community 3 - "AuthController"
Cohesion: 0.16
Nodes (4): AuthController, ForgotPasswordRequest, MessageResponse, ResetPasswordRequest

### Community 4 - "options"
Cohesion: 0.05
Nodes (45): build, serve, test, builder, configurations, defaultConfiguration, options, development (+37 more)

### Community 5 - "StudentTranscriptsComponent"
Cohesion: 0.07
Nodes (12): FiliereBac, MatiereBac, NiveauBac, NoteMatiere, ReleveNotes, ReleveNotesService, ResumeAcademique, TypeEvaluation (+4 more)

### Community 6 - "package.json"
Cohesion: 0.07
Nodes (25): name, private, scripts, build, ng, start, test, watch (+17 more)

### Community 7 - "compilerOptions"
Cohesion: 0.08
Nodes (23): angularCompilerOptions, enableI18nLegacyMessageIdFormat, strictInjectionParameters, strictInputAccessModifiers, strictTemplates, compileOnSave, compilerOptions, declaration (+15 more)

### Community 8 - "AuthController.java"
Cohesion: 0.11
Nodes (6): UserMapper, Provider, GOOGLE, LOCAL, ErreurMetierException, Étape 6 — US33 backend : gestion des utilisateurs et des rôles

### Community 9 - "home.component.ts"
Cohesion: 0.12
Nodes (6): HeroComponent, HomeComponent, SchoolsPreviewComponent, StatsComponent, StepsComponent, 1.3 État existant réutilisé

### Community 10 - "org.springframework.boot.autoconfigure.SpringBootApplication"
Cohesion: 0.10
Nodes (9): ApiGatewayApplication, AuthServiceApplication, CatalogServiceApplication, ConfigServiceApplication, EurekaServiceApplication, ProfileServiceApplication, RecommendationServiceApplication, PfaBackendApplication (+1 more)

### Community 11 - "Masari - Etat reel du projet realise"
Cohesion: 0.08
Nodes (25): Application Angular, Architecture du backend, Authentification et autorisations, Avec Docker Compose, Backend, Catalogue des ecoles et filieres, Ce qui a ete realise, Demarrage rapide (+17 more)

### Community 15 - "tsconfig.app.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 20 - "assertthat"
Cohesion: 0.11
Nodes (15): CatalogueFilter, ComparaisonEcolesResponse, CritereAdmissionDto, EcoleDetail, EcoleResume, FiliereAvecFormations, FiliereResume, StatutEcole (+7 more)

### Community 21 - "@angular/core"
Cohesion: 0.04
Nodes (47): 6. Structure Angular suggérée, Page, Confirmation, FiltreRole, bouton(), choisirRole(), configurer(), creer() (+39 more)

### Community 22 - "AdminCatalogueService"
Cohesion: 0.05
Nodes (16): AdminCatalogueService, EcoleAdmin, EcoleAdminRequest, AdminEcolesComponent, FormulaireEcole, formulaireVide(), creer(), page() (+8 more)

### Community 23 - "io.swagger.v3.oas.annotations.Operation"
Cohesion: 0.18
Nodes (3): FormationAdminController, ReleveNotesController, ReleveNotesDto

### Community 30 - "Filiere"
Cohesion: 0.15
Nodes (7): CritereAdmission, Filiere, Formation, CritereAdmissionRepository, StudentProfile, PonderationUtilisateur, QuestionnaireSubmission

### Community 31 - "4. Files to add when implementing"
Cohesion: 0.08
Nodes (23): 1. Decisions, 2. How it runs, 3. Security tests, 4.10 `deploy/smoke-test.sh`, 4.1 `.github/workflows/ci.yml`, 4.2 `.github/workflows/deploy.yml`, 4.3 `.github/workflows/dast.yml`, 4.4 `.github/scripts/install-tool.sh` (+15 more)

### Community 34 - "Masari – Page d'accueil (Angular 18)"
Cohesion: 0.40
Nodes (4): Connexion Google, Lancer le projet, Masari – Page d'accueil (Angular 18), Structure

### Community 35 - "@angular/router"
Cohesion: 0.06
Nodes (28): CatalogComparisonComponent, CritereComparaison, setup(), setup(), CatalogListComponent, setup(), CatalogFilters, CatalogKind (+20 more)

### Community 37 - "Administration des utilisateurs (US33)"
Cohesion: 0.29
Nodes (6): Administration des utilisateurs (US33), Auth service keys, Endpoints, Exemples via la gateway, Garde-fous, Recherche, filtre et pagination

### Community 45 - "ReleveNotes"
Cohesion: 0.15
Nodes (5): NoteMatiere, ReleveNotes, ReleveNotesMapper, ReleveNotesRepository, ReleveNotesServiceTest

### Community 46 - "QuestionnaireComponent"
Cohesion: 0.07
Nodes (21): minArrayLength(), QuestionnaireComponent, ACTIVITES, ALTERNANCES, APRES_DIPLOME, BUDGETS, DOMAINES, MATIERES (+13 more)

### Community 47 - "User"
Cohesion: 0.12
Nodes (8): PasswordResetToken, RefreshToken, User, RefreshTokenRepository, TokenService, AccessTokenTests, RefreshTokenTests, TokenServiceTest

### Community 48 - "EcoleIngenieur"
Cohesion: 0.12
Nodes (6): EcoleIngenieur, EcoleMapper, EcoleSpecifications, FiliereSpecifications, EcoleSpecificationsTest, FiliereSpecificationsTest

### Community 49 - "RecommandationServiceTest.java"
Cohesion: 0.06
Nodes (28): CritereDto, EcoleDto, FiliereReferenceDto, FormationDto, ProfilDto, StatutEcoleCode, PRIVE, PUBLIC (+20 more)

### Community 50 - "admin-catalogue.service.ts"
Cohesion: 0.06
Nodes (30): CritereAdmissionAdminRequest, FiliereAdmin, FiliereAdminDetail, FiliereAdminRequest, FormationAdminRequest, ecole(), FormulaireCritere, FormulaireFormation (+22 more)

### Community 51 - "org.junit.jupiter.api.Test"
Cohesion: 0.04
Nodes (13): ApiGatewayApplicationTests, SecurityConfigTest, CatalogParcoursIntegrationTest, EcoleAdminControllerTest, PageableFactoryTest, GlobalExceptionHandlerTest, ConfigServiceApplicationTests, EurekaServiceApplicationTests (+5 more)

### Community 52 - ".construire"
Cohesion: 0.25
Nodes (5): Contrat questionnaire — version 2, Resultat, SousScoreDomaine, Domaine, 2. Contrat canonique du questionnaire

### Community 53 - "API"
Cohesion: 0.12
Nodes (16): Administration (US30, US34), API, catalog-service, Comparaison (RF10), Configuration, Documentation interactive, Données de démonstration, Démarrage local (+8 more)

### Community 55 - "rag.py"
Cohesion: 0.09
Nodes (25): normalize_filter_value(), ChatLLM, LLMMessage, build_refusal(), build_system_prompt(), format_passages(), is_refusal_answer(), _normalize_french() (+17 more)

### Community 56 - "FiliereDetail"
Cohesion: 0.19
Nodes (3): ComparaisonFilieresResponse, FiliereDetail, FiliereControllerTest

### Community 57 - "eval_utils.py"
Cohesion: 0.15
Nodes (16): get_settings(), Settings, build_retrieval_query(), evaluate_threshold(), main(), source_list(), build_service(), ingest_fixtures() (+8 more)

### Community 59 - "TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`"
Cohesion: 0.12
Nodes (14): 10. Hypothèses à valider avec l'équipe, 1. Contexte, 2. Exigences à réaliser, 3. Règles de travail (obligatoires), 4. Modèle de données (déjà créé : lis le code, ne le recrée pas), 6. Bonnes pratiques à respecter, 8. Hors périmètre (ne pas faire), 9. Étapes (+6 more)

### Community 60 - "coach.service.ts"
Cohesion: 0.07
Nodes (13): AppComponent, ChatbotComponent, ChatMessage, buildHistory(), ChatHistoryMessage, CoachService, CoachSource, CoachStreamHandlers (+5 more)

### Community 61 - "dependencies"
Cohesion: 0.15
Nodes (13): dependencies, @angular/animations, @angular/cdk, @angular/common, @angular/compiler, @angular/core, @angular/forms, @angular/material (+5 more)

### Community 62 - "ReleveNotesService.java"
Cohesion: 0.08
Nodes (21): CategorieMatiere, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES, MATHEMATIQUES, PHYSIQUE_CHIMIE, SCIENCES_AGRONOMIQUES (+13 more)

### Community 63 - "main.py"
Cohesion: 0.06
Nodes (18): AuthError, get_current_principal(), get_verifier(), JwtVerifier, Principal, require_admin(), Embedder, OllamaEmbedder (+10 more)

### Community 65 - "tsconfig.spec.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 68 - "ReleveNotesService"
Cohesion: 0.14
Nodes (10): CatalogueBacProperties, FiliereProperties, MatiereProperties, CatalogueBacService, NiveauBac, DEUXIEME_BAC, PREMIERE_BAC, FiliereBacDto (+2 more)

### Community 69 - ".ecole"
Cohesion: 0.06
Nodes (7): ComparaisonInvalideException, FiliereMapper, EcoleMapperTest, FiliereMapperTest, FiliereRepositoryTest, ComparaisonServiceTest, CatalogTestData

### Community 70 - "karma.conf.js"
Cohesion: 0.29
Nodes (3): browserBinary, fs, path

### Community 77 - ".depart"
Cohesion: 0.34
Nodes (3): Contraintes, ReponsesTestBuilder, Étape 2 — Questionnaire typé et versionné (socle US15)

### Community 78 - "FormationAdminService"
Cohesion: 0.23
Nodes (3): FormationAdminRequest, FormationDto, FormationAdminService

### Community 80 - ".calculer"
Cohesion: 0.27
Nodes (3): Resultat, SousScoreObjectifs, Objectifs

### Community 81 - "devDependencies"
Cohesion: 0.18
Nodes (11): devDependencies, @angular/cli, @angular/compiler-cli, @angular-devkit/build-angular, @angular/platform-browser-dynamic, jasmine-core, karma, karma-chrome-launcher (+3 more)

### Community 82 - "3. Découpage pas à pas"
Cohesion: 0.22
Nodes (9): 3. Découpage pas à pas, Étape 0 — Cadrage, validation du plan et branche de travail, Étape 10 — US34 frontend : tableau de bord statistiques, Étape 11 — Intégration de bout en bout, documentation et CI, Étape 12 — Durcissement, revue finale et clôture, Étape 1 — Socle sécurité de `catalog-service`, Étape 3 — US30 backend : filières, formations et critères d'admission, Étape 5 — US30 frontend : filières, formations et admissions (+1 more)

### Community 85 - "RecommandationControllerTest.java"
Cohesion: 0.17
Nodes (7): StatistiquesControllerTest, SecurityConfig, SecurityConfigTest, StatistiquesCatalogueControllerTest, SecurityConfig, StatistiquesControllerTest, CatalogueIndisponibleTest

### Community 86 - "Plan de réalisation du frontend catalogue Masari"
Cohesion: 0.12
Nodes (16): 1. Objectif, 2. Etat actuel du projet, 3. Alignement avec le design existant, 5. Contrat d'intégration API, 7. Critères d'acceptation frontend, 8. Ordre conseillé d'implémentation, 9. Références du dépôt, A réaliser côté frontend (+8 more)

### Community 87 - "com.fasterxml.jackson.annotation.JsonCreator"
Cohesion: 0.04
Nodes (33): ActiviteCode, ANALYSER, CONSTRUIRE, EXPERIMENTER, ORGANISER, PROGRAMMER, ApresDiplomeCode, EMPLOI (+25 more)

### Community 88 - "org.springframework.http.ProblemDetail"
Cohesion: 0.13
Nodes (4): AuthExceptionHandler, GlobalExceptionHandler, GlobalExceptionHandler, PonderationInvalideException

### Community 89 - ".findWithFilieresById"
Cohesion: 0.14
Nodes (4): EcoleAdminRequest, ConflitCatalogueException, EcoleAdminService, EcoleAdminServiceTest

### Community 90 - "EcoleRepository"
Cohesion: 0.07
Nodes (24): RepartitionDomaine, RepartitionVille, StatistiquesCatalogueDto, DomaineFiliere, BIOMEDICAL, CYBER, DATA, DEV (+16 more)

### Community 91 - "org.springframework.transaction.annotation.Transactional"
Cohesion: 0.10
Nodes (11): AuthServiceApplicationTests, AdminCatalogueIntegrationTest, CatalogServiceApplicationTests, EcoleRepositoryTest, StatistiquesCatalogueIntegrationTest, AbstractPostgresTest, StudentProfileRepository, ProfileParcoursIntegrationTest (+3 more)

### Community 92 - "ingestion.py"
Cohesion: 0.12
Nodes (8): content_hash(), DocumentExtractionError, extract_text(), split_passages(), _split_sentences(), UnsupportedDocumentType, DocumentFields, utc_now_iso()

### Community 93 - "4. Parcours et écrans"
Cohesion: 0.33
Nodes (6): 4. Parcours et écrans, A. Catalogue des écoles, B. Catalogue des filières, C. Fiche école, D. Fiche filière, E. Comparaison

### Community 94 - "admin_e2e.py"
Cohesion: 0.09
Nodes (10): ClientApi, code_probleme(), corps_route(), est_date_iso(), main(), parser_arguments(), prefixes_docker(), psql() (+2 more)

### Community 95 - "UserAdminServiceTest"
Cohesion: 0.13
Nodes (5): UserDto, AuthResponse, UserAdminService, Executable, UserAdminServiceTest

### Community 96 - "TokenServiceTest.java"
Cohesion: 0.09
Nodes (3): JwtConfig, RsaKeyProperties, JwksController

### Community 97 - "notblank"
Cohesion: 0.10
Nodes (5): GoogleRequest, LoginRequest, RegisterRequest, RoleRequest, StatutRequest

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

### Community 106 - "GenerateurExplication"
Cohesion: 0.08
Nodes (3): GenerateurExplication, Resultat, SousScoreContraintes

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

### Community 111 - ".calculer"
Cohesion: 0.11
Nodes (6): Resultat, SousScoreAcademique, Couverture, FamillesFortes, Seuil, SousScoreAcademiqueTest

### Community 112 - "FiliereAdminControllerTest"
Cohesion: 0.13
Nodes (4): FiliereAdminRequest, FiliereAdminService, FiliereAdminControllerTest, FiliereAdminServiceTest

### Community 113 - "1. Comptes et accès"
Cohesion: 0.40
Nodes (5): 1. Comptes et accès, US01 – S'inscrire, US02 – Se connecter, US03 – Accès protégé par rôle, US04 – Réinitialiser le mot de passe

### Community 114 - "3. Profil et questionnaire"
Cohesion: 0.40
Nodes (5): 3. Profil et questionnaire, US10 – Gérer mon profil, US11 – Remplir le questionnaire d'orientation, US12 – Sauvegarder et reprendre le questionnaire, US13 – Modifier mes réponses

### Community 115 - "4. Recommandation"
Cohesion: 0.40
Nodes (5): 4. Recommandation, US14 – Obtenir une liste classée de filières, US15 – Comprendre le score de compatibilité, US16 – Voir conditions d'accès et points d'attention, US17 – Ajuster les pondérations

### Community 116 - "AdminUtilisateursComponent"
Cohesion: 0.12
Nodes (3): Forme des réponses à typer côté Angular, AdminUtilisateursComponent, User

### Community 117 - "AdminFiliereDetailComponent"
Cohesion: 0.13
Nodes (5): FormationAdmin, AdminFiliereDetailComponent, critereVide(), formationVide(), CritereAdmission

### Community 124 - "lombok.RequiredArgsConstructor"
Cohesion: 0.23
Nodes (15): StatistiquesController, EcoleAdminController, EcoleController, FiliereAdminController, FiliereController, StatistiquesCatalogueController, ComparaisonService, EcoleService (+7 more)

### Community 125 - "FormationAdminServiceTest"
Cohesion: 0.17
Nodes (3): CritereAdmissionRequest, DemandeInvalideException, FormationAdminServiceTest

### Community 126 - "messageErreurAdmin"
Cohesion: 0.08
Nodes (20): ChampErreur, codeErreurAdmin(), CorpsProbleme, messageErreurAdmin(), MESSAGES_CODE, messagesChamps(), AdminStatistiquesComponent, LigneRepartition (+12 more)

### Community 128 - "RecommandationControllerTest"
Cohesion: 0.12
Nodes (3): PaginationInvalideException, QuestionnaireAbsentException, RecommandationControllerTest

### Community 129 - "7. Découpage pas à pas"
Cohesion: 0.08
Nodes (26): Pondérations, 10. Commandes utiles, 11. Journal d'avancement, 1.1 Où vit la logique, 1.2 Décisions structurantes (et pourquoi), 1. Décisions d'architecture, 3.1 Axes et poids par défaut, 3.2 Sous-scores (0–100) (+18 more)

### Community 130 - "PonderationRequest"
Cohesion: 0.17
Nodes (3): PonderationRequest, PonderationService, PonderationServiceTest

### Community 131 - "AuthControllerAdminTest"
Cohesion: 0.12
Nodes (3): AuthControllerAdminTest, 7. Stratégie de tests (JUnit Jupiter, obligatoire), Étape 1 : fondations

### Community 132 - ".calculer"
Cohesion: 0.17
Nodes (4): Resultat, SousScoreAlternance, Alternance, SousScoresTest

### Community 135 - "list"
Cohesion: 0.08
Nodes (14): CategorieMatiereCode, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES, MATHEMATIQUES, PHYSIQUE_CHIMIE, SCIENCES_AGRONOMIQUES (+6 more)

### Community 136 - "Features"
Cohesion: 0.25
Nodes (8): Accounts and access (`auth-service`), Administration (`/admin`, `ADMIN` role), Features, Orientation questionnaire (Angular), Recommendations (`recommendation-service`), Scaffolding, School and program catalog (`catalog-service`), Student profile and transcripts (`profile-service`)

### Community 137 - "recommendation.models.ts"
Cohesion: 0.05
Nodes (41): RFC-9457, RecommendationListComponent, element(), text(), CODE_QUESTIONNAIRE_ABSENT, ConditionsAcces, corpsProbleme(), CritereNonEvaluable (+33 more)

### Community 141 - "recommendation-service"
Cohesion: 0.18
Nodes (10): Conditions d'accès, Démarrage local, Logs, Moteur de score, Points d'attention, recommendation-service, Score final et tri, Sous-scores (0–100) (+2 more)

### Community 142 - "ReponsesQuestionnaire"
Cohesion: 0.05
Nodes (37): AlternanceCode, NON, OUI, PEU_IMPORTE, BudgetCode, DE_30K_A_60K, DE_60K_A_90K, MOINS_30K (+29 more)

### Community 145 - "uuid"
Cohesion: 0.06
Nodes (17): StatistiquesUtilisateursDto, Role, ADMIN, STUDENT, PasswordResetTokenRepository, UserRepository, StatistiquesService, StatistiquesServiceTest (+9 more)

### Community 146 - "Masari — Engineering school orientation platform"
Cohesion: 0.11
Nodes (17): API overview, Architecture, Backend, Configuration, End-to-end administration (stack requise), Frontend, Getting started (Docker), Infrastructure (+9 more)

### Community 147 - "Azure deployment with Terraform — runbook"
Cohesion: 0.12
Nodes (16): 0. Prerequisites, 10. Day-2 operations, 1. Repository files, 2. Prepare the deploy SSH key, 3. Configure and apply Terraform, 4. Point DNS at the VM, 5. Prepare the VM, 6. Configure GitHub (+8 more)

### Community 148 - "5. Contrats d'API"
Cohesion: 0.40
Nodes (5): 5.1 Existant, à faire évoluer, 5.2 Pondérations (US17), 5.3 Classement (US14 / US15 / US16), 5.4 Erreurs, 5. Contrats d'API

### Community 149 - "StudentProfileService"
Cohesion: 0.30
Nodes (4): StudentProfileDto, StudentProfileRequest, StudentProfileMapper, StudentProfileService

### Community 152 - "conftest.py"
Cohesion: 0.13
Nodes (6): ctx(), FakeLLM, HashingEmbedder, make_settings(), make_token(), rsa_keys()

### Community 153 - "test_ingestion.py"
Cohesion: 0.36
Nodes (5): make_pdf(), test_import_accepts_txt_and_pdf(), test_import_identical_content_twice_adds_no_passages(), test_import_markdown_stores_passages_with_metadata(), test_import_rejects_unsupported_empty_corrupt_and_oversized()

### Community 154 - "Recommendations"
Cohesion: 0.50
Nodes (4): Error codes, Questionnaire contract (version 2), Recommendations, Response shape

### Community 157 - "ProblemDetail"
Cohesion: 0.12
Nodes (18): ProblemDetail, API, Erreurs (`ProblemDetail`, RFC 9457), 0. Décisions à valider (étape 0), 1.1 Où vit la logique, 1.2 Règles structurantes, 1. Décisions d'architecture, 2.1 US30 — Administration du catalogue (`catalog-service`) (+10 more)

### Community 164 - "smoke-test.sh script"
Cohesion: 0.46
Nodes (6): rollback(), remote-deploy.sh script, bad(), check(), ok(), smoke-test.sh script

### Community 165 - "FeignConfigTest"
Cohesion: 0.26
Nodes (3): Configuration, FeignConfig, FeignConfigTest

### Community 168 - "Tests E2E"
Cohesion: 0.29
Nodes (6): Ce que couvre le scénario, Lancer le test, Mise à jour, Options, Prérequis, Tests E2E

### Community 170 - "CatalogueClient"
Cohesion: 0.10
Nodes (7): CatalogueClient, CatalogueClientFallbackFactory, ProfilClient, ProfilClientFallbackFactory, ProfilClient, CatalogueIndisponibleException, SondeCatalogueController

### Community 172 - "DomaineCode"
Cohesion: 0.08
Nodes (12): DomaineCode, BIOMEDICAL, CYBER, DATA, DEV, ELECTRIQUE, ENERGIE, GENIE_CIVIL (+4 more)

### Community 179 - "5. Contrat d'API (base : `/catalog`)"
Cohesion: 0.33
Nodes (6): 5. Contrat d'API (base : `/catalog`), DTO (des `record` Java, dans le package `dto` ; **ne jamais exposer une entité**), Filtres (RF7), identiques pour `/ecoles` et `/filieres`, combinés en **ET**, tous optionnels, Format des erreurs, Pagination et tri, Règles de la comparaison (RF10)

## Knowledge Gaps
- **141 isolated node(s):** `@angular/animations`, `@angular/compiler`, `tslib`, `zone.js`, `@angular-devkit/build-angular` (+136 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 982 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **62 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Journal des étapes franchies` connect `uuid` to `AuthController`, `FiliereAdminControllerTest`, `admin-catalogue.service.ts`, `org.junit.jupiter.api.Test`, `AdminUtilisateursComponent`, `AdminFiliereDetailComponent`, `AdminCatalogueService`, `@angular/core`, `FormationAdminServiceTest`, `.findWithFilieresById`, `EcoleRepository`, `org.springframework.transaction.annotation.Transactional`, `FormationAdminControllerTest`, `ProblemDetail`, `messageErreurAdmin`, `UserAdminServiceTest`?**
  _High betweenness centrality (0.273) - this node is a cross-community bridge._
- **What connects `@angular/animations`, `@angular/compiler`, `tslib` to the rest of the system?**
  _141 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `import_document` be split into smaller, more focused modules?**
  _Cohesion score 0.12943262411347517 - nodes in this community are weakly interconnected._
- **Why does `AuthService` connect `@angular/core` to `home.component.ts`, `uuid`, `coach.service.ts`, `AdminCatalogueService`?**
  _High betweenness centrality (0.110) - this node is a cross-community bridge._
- **Should `org.springframework.web.bind.annotation.GetMapping` be split into smaller, more focused modules?**
  _Cohesion score 0.14130434782608695 - nodes in this community are weakly interconnected._
- **Why does `studentGuard()` connect `@angular/core` to `uuid`?**
  _High betweenness centrality (0.053) - this node is a cross-community bridge._
- **Should `PasswordResetService` be split into smaller, more focused modules?**
  _Cohesion score 0.14623655913978495 - nodes in this community are weakly interconnected._