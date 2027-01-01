# Graph Report - pfa  (2027-01-01)

## Corpus Check
- 455 files · ~219,336 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 80 file(s) not represented in the graph (top: (none) 43, .properties 18, .cmd 9)

## Summary
- 3933 nodes · 12140 edges · 186 communities (113 shown, 73 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 866 edges (avg confidence: 0.88)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `fca360cf`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- chat
- CoachService
- PasswordResetService
- AuthController
- options
- StudentTranscriptsComponent
- package.json
- compilerOptions
- AuthController.java
- ClientsContratTest.java
- org.springframework.boot.autoconfigure.SpringBootApplication
- Masari - Etat reel du projet realise
- tsconfig.app.json
- generate-dev-keys.sh
- com.saad:api-gateway
- com.saad:auth-service
- com.saad:pfa-backend
- VilleCode
- @angular/core
- AdminEcolesComponent
- org.springframework.security.oauth2.jwt.Jwt
- Filiere.java
- 4. Files to add when implementing
- SecurityConfig
- EcoleControllerTest.java
- Masari – Page d'accueil (Angular 18)
- io.swagger.v3.oas.annotations.Operation
- AGENTS.md
- 3. Découpage pas à pas
- GoogleConfig.java
- com.micro.service:catalog-service
- com.micro.service:config-service
- com.micro.service:eureka-service
- com.micro.service:profile-service
- com.micro.service:recommendation-service
- com.micro.service:tracking-service
- .construire
- QuestionnaireComponent
- RefreshToken
- AbstractPostgresTest
- AuthService
- AdminFiliereDetailComponent
- org.junit.jupiter.api.Test
- .depart
- API
- ReleveNotesService
- rag.py
- TypeEvaluation
- eval_utils.py
- lombok.RequiredArgsConstructor
- TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`
- chatbot.component.ts
- dependencies
- ReleveNotesService.java
- main.py
- StudentProfileComponent
- tsconfig.spec.json
- Journal des étapes franchies
- .depuis
- recommendation.models.ts
- .ecole
- karma.conf.js
- admin-documents.component.ts
- student-transcripts.component.ts
- org.springframework.context.annotation.Bean
- 5. Contrats d'API
- FiliereAdminControllerTest
- Ponderation
- FeignConfigTest
- test_access_control.py
- RecommandationControllerTest.java
- Plan de réalisation du frontend catalogue Masari
- com.fasterxml.jackson.annotation.JsonCreator
- org.springframework.http.ProblemDetail
- .findWithFilieresById
- org.springframework.transaction.annotation.Transactional
- CatalogParcoursIntegrationTest.java
- ClientsContratTest
- TokenService.java
- admin_e2e.py
- UserAdminServiceTest
- TokenServiceTest.java
- EcoleIngenieur
- RegisterComponent
- QdrantVectorStore
- Filiere
- Coach IA — service RAG (Masari)
- 5. Coach IA
- 8. Infrastructure et qualité
- User stories – Plateforme d'orientation vers les écoles d'ingénieurs
- Document fictif — EFIT, filière Génie Logiciel
- PonderationControllerTest
- 2. Catalogue
- 7. Back-office
- Document fictif — EFIT, filière Génie Civil
- Document fictif — IFTD, filière Data Science
- .calculer
- DomaineFiliere
- 1. Comptes et accès
- 3. Profil et questionnaire
- 4. Recommandation
- AdminUtilisateursComponent
- .calculer
- install-tool.sh
- coach-ia
- MoteurRecommandationTest
- RecommendationListComponent
- FormationAdminService.java
- AdminStatistiquesComponent
- RecommandationServiceTest
- RecommandationControllerTest
- org.springframework.context.annotation.Configuration
- PonderationRequest
- AuthControllerAdminTest
- DomaineCode
- catalog.models.ts
- ReponsesQuestionnaire.java
- ReleveNotesControllerTest
- UserRepository
- QuestionnaireControllerTest
- PointsAttentionEvaluatorTest
- User
- NavbarComponent
- list
- GenerateurExplication
- EcoleControllerTest
- uuid
- Masari — Engineering school orientation platform
- Azure deployment with Terraform — runbook
- CoherenceQuestionnaire
- FiliereControllerTest
- CatalogueClient
- recommendation-list.component.ts
- conftest.py
- WeightPanelComponent
- 7. Découpage pas à pas
- ReponsesQuestionnaireTest
- ReleveNotesController.java
- Administration — US30, US33, US34
- NiveauBac
- FormationAdminControllerTest
- AdminCatalogueIntegrationTest
- map
- CatalogComparisonComponent
- smoke-test.sh script
- ProblemDetail
- ProfileControllerTest
- RecommandationService
- Tests E2E
- CatalogDetailComponent
- .creer
- StudentProfileService
- .rechercher
- Features
- RecommendationApiError
- ErreurMetierException
- ReleveNotes
- PasswordResetMailer
- 9. Étapes
- 4. Parcours et écrans
- GoogleSignInButtonComponent
- ProfileParcoursIntegrationTest
- 5. Contrat d'API (base : `/catalog`)
- Administration des utilisateurs (US33)

## God Nodes (most connected - your core abstractions)
1. `@angular/core` - 77 edges
2. `EcoleIngenieur` - 53 edges
3. `ReponsesQuestionnaire` - 53 edges
4. `Filiere` - 52 edges
5. `AuthService` - 49 edges
6. `@angular/common` - 48 edges
7. `DomaineCode` - 47 edges
8. `EcoleRepository` - 44 edges
9. `GenerateurExplication` - 42 edges
10. `@angular/router` - 41 edges

## Surprising Connections (you probably didn't know these)
- `Direction visuelle` --references--> `AppComponent`  [INFERRED]
  FRONTEND_CATALOGUE_PLAN.md → frontend/src/app/app.component.ts
- `1.1 Où vit la logique` --references--> `adminGuard()`  [INFERRED]
  README_ADMINISTRATION.md → frontend/src/app/auth/auth.guard.ts
- `Administration (`/admin`, `ADMIN` role)` --references--> `adminGuard()`  [INFERRED]
  README.md → frontend/src/app/auth/auth.guard.ts
- `Garde-fous` --references--> `ProblemDetail`  [INFERRED]
  pfa-backend/auth-service/README.md → frontend/src/app/recommendation/recommendation.models.ts
- `Erreurs` --references--> `ProblemDetail`  [INFERRED]
  pfa-backend/catalog-service/README.md → frontend/src/app/recommendation/recommendation.models.ts

## Import Cycles
- None detected.

## Communities (186 total, 73 thin omitted)

### Community 0 - "chat"
Cohesion: 0.14
Nodes (30): RecommendationClient, RecommendationResult, chat(), import_document(), parse_sse(), sse_sources(), stream_text(), test_system_prompt_rules_and_document_injection_containment() (+22 more)

### Community 1 - "CoachService"
Cohesion: 0.11
Nodes (10): content_hash(), DocumentExtractionError, extract_text(), normalize_filter_value(), split_passages(), _split_sentences(), UnsupportedDocumentType, CoachService (+2 more)

### Community 2 - "PasswordResetService"
Cohesion: 0.20
Nodes (3): PasswordResetTokenRepository, PasswordResetService, PasswordResetServiceTest

### Community 3 - "AuthController"
Cohesion: 0.17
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
Cohesion: 0.12
Nodes (5): UserMapper, Provider, GOOGLE, LOCAL, Étape 6 — US33 backend : gestion des utilisateurs et des rôles

### Community 9 - "ClientsContratTest.java"
Cohesion: 0.08
Nodes (12): CategorieMatiereCode, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES, MATHEMATIQUES, PHYSIQUE_CHIMIE, SCIENCES_AGRONOMIQUES (+4 more)

### Community 10 - "org.springframework.boot.autoconfigure.SpringBootApplication"
Cohesion: 0.10
Nodes (9): ApiGatewayApplication, AuthServiceApplication, CatalogServiceApplication, ConfigServiceApplication, EurekaServiceApplication, ProfileServiceApplication, RecommendationServiceApplication, PfaBackendApplication (+1 more)

### Community 11 - "Masari - Etat reel du projet realise"
Cohesion: 0.08
Nodes (25): Application Angular, Architecture du backend, Authentification et autorisations, Avec Docker Compose, Backend, Catalogue des ecoles et filieres, Ce qui a ete realise, Demarrage rapide (+17 more)

### Community 15 - "tsconfig.app.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 20 - "VilleCode"
Cohesion: 0.08
Nodes (15): VilleCode, AGADIR, CASABLANCA, EL_JADIDA, FES, KENITRA, MARRAKECH, MEKNES (+7 more)

### Community 21 - "@angular/core"
Cohesion: 0.06
Nodes (30): AppComponent, DashboardTestComponent, routes, authInterceptor(), AuthResponse, GoogleConfig, UtilisateursQuery, ForgotPasswordComponent (+22 more)

### Community 22 - "AdminEcolesComponent"
Cohesion: 0.12
Nodes (10): EcoleAdmin, EcoleAdminRequest, AdminEcolesComponent, FormulaireEcole, formulaireVide(), creer(), page(), saisir() (+2 more)

### Community 23 - "org.springframework.security.oauth2.jwt.Jwt"
Cohesion: 0.12
Nodes (4): StatutRequest, ReleveNotesController, ReleveNotesDto, IdentiteJwtTest

### Community 30 - "Filiere.java"
Cohesion: 0.17
Nodes (3): CritereAdmission, StudentProfile, PonderationUtilisateur

### Community 31 - "4. Files to add when implementing"
Cohesion: 0.08
Nodes (23): 1. Decisions, 2. How it runs, 3. Security tests, 4.10 `deploy/smoke-test.sh`, 4.1 `.github/workflows/ci.yml`, 4.2 `.github/workflows/deploy.yml`, 4.3 `.github/workflows/dast.yml`, 4.4 `.github/scripts/install-tool.sh` (+15 more)

### Community 32 - "SecurityConfig"
Cohesion: 0.18
Nodes (4): SecurityConfig, SecurityConfig, SecurityConfig, SecurityConfig

### Community 33 - "EcoleControllerTest.java"
Cohesion: 0.12
Nodes (13): CatalogueFilter, ComparaisonEcolesResponse, ComparaisonFilieresResponse, EcoleDetail, EcoleResume, FiliereAvecFormations, FiliereDetail, FiliereResume (+5 more)

### Community 34 - "Masari – Page d'accueil (Angular 18)"
Cohesion: 0.40
Nodes (4): Connexion Google, Lancer le projet, Masari – Page d'accueil (Angular 18), Structure

### Community 35 - "io.swagger.v3.oas.annotations.Operation"
Cohesion: 0.18
Nodes (3): EcoleController, FiliereController, Étape 3 : lecture, RF6, RF8, RF9

### Community 37 - "3. Découpage pas à pas"
Cohesion: 0.20
Nodes (10): 3. Découpage pas à pas, Étape 0 — Cadrage, validation du plan et branche de travail, Étape 10 — US34 frontend : tableau de bord statistiques, Étape 11 — Intégration de bout en bout, documentation et CI, Étape 12 — Durcissement, revue finale et clôture, Étape 1 — Socle sécurité de `catalog-service`, Étape 2 — US30 backend : CRUD écoles, Étape 5 — US30 frontend : filières, formations et admissions (+2 more)

### Community 45 - ".construire"
Cohesion: 0.34
Nodes (5): Contrat questionnaire — version 2, Contraintes, ReponsesTestBuilder, 2. Contrat canonique du questionnaire, Étape 2 — Questionnaire typé et versionné (socle US15)

### Community 46 - "QuestionnaireComponent"
Cohesion: 0.07
Nodes (21): minArrayLength(), QuestionnaireComponent, ACTIVITES, ALTERNANCES, APRES_DIPLOME, BUDGETS, DOMAINES, MATIERES (+13 more)

### Community 47 - "RefreshToken"
Cohesion: 0.23
Nodes (4): RefreshToken, AccessTokenTests, RefreshTokenTests, TokenServiceTest

### Community 48 - "AbstractPostgresTest"
Cohesion: 0.14
Nodes (4): DockerDisponibleCondition, ProfileServiceApplicationTests, AbstractPostgresTest, DockerDisponibleCondition

### Community 49 - "AuthService"
Cohesion: 0.05
Nodes (8): AuthService, HeroComponent, HomeComponent, SchoolsPreviewComponent, StatsComponent, StepsComponent, initAuth(), 1.3 État existant réutilisé

### Community 50 - "AdminFiliereDetailComponent"
Cohesion: 0.04
Nodes (41): CritereAdmissionAdminRequest, FiliereAdmin, FiliereAdminDetail, FiliereAdminRequest, FormationAdmin, FormationAdminRequest, ecole(), ChampErreur (+33 more)

### Community 51 - "org.junit.jupiter.api.Test"
Cohesion: 0.04
Nodes (13): ApiGatewayApplicationTests, AuthServiceApplicationTests, SecurityConfigTest, CatalogParcoursIntegrationTest, EcoleAdminControllerTest, GlobalExceptionHandlerTest, ConfigServiceApplicationTests, EurekaServiceApplicationTests (+5 more)

### Community 52 - ".depart"
Cohesion: 0.19
Nodes (5): Resultat, SousScoreDomaine, Domaine, Objectifs, 3.2 Sous-scores (0–100)

### Community 53 - "API"
Cohesion: 0.12
Nodes (16): Administration (US30, US34), API, catalog-service, Comparaison (RF10), Configuration, Documentation interactive, Données de démonstration, Démarrage local (+8 more)

### Community 54 - "ReleveNotesService"
Cohesion: 0.22
Nodes (5): CatalogueBacService, FiliereBacDto, MatiereBacDto, NoteMatiere, ReleveNotesService

### Community 55 - "rag.py"
Cohesion: 0.05
Nodes (30): Embedder, ChatLLM, LLMMessage, build_refusal(), build_system_prompt(), _format_list(), _format_number(), format_passages() (+22 more)

### Community 56 - "TypeEvaluation"
Cohesion: 0.22
Nodes (6): TypeEvaluation, CONTROLE_CONTINU, EXAMEN_NATIONAL, EXAMEN_REGIONAL, NoteMatiereRequest, ReleveNotesRequest

### Community 57 - "eval_utils.py"
Cohesion: 0.11
Nodes (23): get_settings(), Settings, build_retrieval_query(), ChatFilters, ChatHistoryMessage, ChatRequest, DocumentInfo, ImportResponse (+15 more)

### Community 58 - "lombok.RequiredArgsConstructor"
Cohesion: 0.27
Nodes (13): StatistiquesController, EcoleAdminController, FiliereAdminController, FormationAdminController, StatistiquesCatalogueController, SecurityTestAdminController, CatalogueBacController, ProfileController (+5 more)

### Community 59 - "TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`"
Cohesion: 0.18
Nodes (8): 10. Hypothèses à valider avec l'équipe, 1. Contexte, 2. Exigences à réaliser, 3. Règles de travail (obligatoires), 4. Modèle de données (déjà créé : lis le code, ne le recrée pas), 6. Bonnes pratiques à respecter, 8. Hors périmètre (ne pas faire), TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`

### Community 60 - "chatbot.component.ts"
Cohesion: 0.09
Nodes (15): ChatbotComponent, ChatMessage, CoachAnswerPipe, escapeHtml(), ESCAPES, formatCoachAnswer(), inline(), buildHistory() (+7 more)

### Community 61 - "dependencies"
Cohesion: 0.08
Nodes (24): dependencies, @angular/animations, @angular/cdk, @angular/common, @angular/compiler, @angular/core, @angular/forms, @angular/material (+16 more)

### Community 62 - "ReleveNotesService.java"
Cohesion: 0.09
Nodes (16): CategorieMatiere, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES, MATHEMATIQUES, PHYSIQUE_CHIMIE, SCIENCES_AGRONOMIQUES (+8 more)

### Community 63 - "main.py"
Cohesion: 0.06
Nodes (19): AuthError, get_current_principal(), get_verifier(), JwtVerifier, Principal, require_admin(), OllamaEmbedder, OllamaChatLLM (+11 more)

### Community 65 - "tsconfig.spec.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 66 - "Journal des étapes franchies"
Cohesion: 0.06
Nodes (15): 6. Structure Angular suggérée, AdminCatalogueService, ADMIN_ROUTES, AdminShellComponent, EnfantTestComponent, HoteTestComponent, adminGuard(), authGuard() (+7 more)

### Community 68 - "recommendation.models.ts"
Cohesion: 0.14
Nodes (22): RFC-9457, CODE_QUESTIONNAIRE_ABSENT, ConditionsAcces, CritereNonEvaluable, CritereScore, DerniereSoumission, EcoleRecommandee, FormationRecommandee (+14 more)

### Community 69 - ".ecole"
Cohesion: 0.10
Nodes (6): EcoleMapperTest, FiliereMapperTest, ComparaisonServiceTest, FiliereServiceTest, CatalogTestData, Étape 3 — US30 backend : filières, formations et critères d'admission

### Community 70 - "karma.conf.js"
Cohesion: 0.29
Nodes (3): browserBinary, fs, path

### Community 77 - "admin-documents.component.ts"
Cohesion: 0.18
Nodes (4): AdminDocumentsComponent, AdminRagService, DocumentRag, DocumentRagUpload

### Community 78 - "student-transcripts.component.ts"
Cohesion: 0.16
Nodes (10): FiliereBac, MatiereBac, NiveauBac, NoteMatiere, ReleveNotesService, ResumeAcademique, TypeEvaluation, ANNEES (+2 more)

### Community 79 - "org.springframework.context.annotation.Bean"
Cohesion: 0.24
Nodes (3): CatalogueClientFallbackFactory, ProfilClientFallbackFactory, ResilienceConfig

### Community 80 - "5. Contrats d'API"
Cohesion: 0.40
Nodes (5): 5.1 Existant, à faire évoluer, 5.2 Pondérations (US17), 5.3 Classement (US14 / US15 / US16), 5.4 Erreurs, 5. Contrats d'API

### Community 82 - "Ponderation"
Cohesion: 0.20
Nodes (3): PoidsEffectifs, Ponderation, PonderationTest

### Community 84 - "test_access_control.py"
Cohesion: 0.17
Nodes (11): reindex_document(), auth(), test_admin_endpoints_require_admin_role(), test_chat_requires_authenticated_user(), test_invalid_tokens_rejected_on_admin_endpoints(), test_rs256_signature_expiry_issuer_and_algorithm_checks(), test_health_and_openapi_docs_available(), test_reindex_failure_keeps_previous_version() (+3 more)

### Community 85 - "RecommandationControllerTest.java"
Cohesion: 0.15
Nodes (5): StatistiquesControllerTest, SecurityConfigTest, StatistiquesCatalogueControllerTest, StatistiquesCatalogueIntegrationTest, StatistiquesControllerTest

### Community 86 - "Plan de réalisation du frontend catalogue Masari"
Cohesion: 0.12
Nodes (16): 1. Objectif, 2. Etat actuel du projet, 3. Alignement avec le design existant, 5. Contrat d'intégration API, 7. Critères d'acceptation frontend, 8. Ordre conseillé d'implémentation, 9. Références du dépôt, A réaliser côté frontend (+8 more)

### Community 87 - "com.fasterxml.jackson.annotation.JsonCreator"
Cohesion: 0.03
Nodes (55): ActiviteCode, ANALYSER, CONSTRUIRE, EXPERIMENTER, ORGANISER, PROGRAMMER, AlternanceCode, NON (+47 more)

### Community 88 - "org.springframework.http.ProblemDetail"
Cohesion: 0.14
Nodes (3): AuthExceptionHandler, GlobalExceptionHandler, GlobalExceptionHandler

### Community 89 - ".findWithFilieresById"
Cohesion: 0.18
Nodes (4): EcoleAdminRequest, ConflitCatalogueException, EcoleAdminService, EcoleAdminServiceTest

### Community 90 - "org.springframework.transaction.annotation.Transactional"
Cohesion: 0.14
Nodes (10): EcoleRepository, RepartitionVille, FiliereRepository, RepartitionDomaine, ComparaisonService, EcoleService, FiliereService, StatistiquesCatalogueService (+2 more)

### Community 91 - "CatalogParcoursIntegrationTest.java"
Cohesion: 0.15
Nodes (6): PageableFactory, ParametreInvalideException, CatalogServiceApplicationTests, EcoleRepositoryTest, FiliereRepositoryTest, AbstractPostgresTest

### Community 94 - "admin_e2e.py"
Cohesion: 0.09
Nodes (10): ClientApi, code_probleme(), corps_route(), est_date_iso(), main(), parser_arguments(), prefixes_docker(), psql() (+2 more)

### Community 95 - "UserAdminServiceTest"
Cohesion: 0.14
Nodes (5): UserDto, AuthResponse, UserAdminService, Executable, UserAdminServiceTest

### Community 96 - "TokenServiceTest.java"
Cohesion: 0.14
Nodes (3): JwtConfig, RsaKeyProperties, JwksController

### Community 97 - "EcoleIngenieur"
Cohesion: 0.23
Nodes (3): EcoleIngenieur, EcoleSpecifications, EcoleSpecificationsTest

### Community 100 - "Filiere"
Cohesion: 0.16
Nodes (4): Filiere, FiliereMapper, FiliereSpecifications, FiliereSpecificationsTest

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

### Community 112 - "DomaineFiliere"
Cohesion: 0.11
Nodes (15): FiliereAdminRequest, DomaineFiliere, BIOMEDICAL, CYBER, DATA, DEV, ELECTRIQUE, ENERGIE (+7 more)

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
Cohesion: 0.08
Nodes (15): Forme des réponses à typer côté Angular, Page, AdminUtilisateursComponent, Confirmation, FiltreRole, bouton(), choisirRole(), configurer() (+7 more)

### Community 117 - ".calculer"
Cohesion: 0.17
Nodes (4): Resultat, SousScoreAlternance, Alternance, SousScoresTest

### Community 123 - "MoteurRecommandationTest"
Cohesion: 0.12
Nodes (9): CritereScore, CritereNonEvaluable, MoteurRecommandation, ScoreFiliere, MoteurRecommandationTest, 1.1 Où vit la logique, 1.2 Décisions structurantes (et pourquoi), 1. Décisions d'architecture (+1 more)

### Community 124 - "RecommendationListComponent"
Cohesion: 0.13
Nodes (3): RecommendationListComponent, DomaineCode, GravitePointAttention

### Community 125 - "FormationAdminService.java"
Cohesion: 0.10
Nodes (10): CritereAdmissionDto, CritereAdmissionRequest, FormationAdminRequest, FormationDto, Formation, DemandeInvalideException, CritereAdmissionRepository, FormationRepository (+2 more)

### Community 126 - "AdminStatistiquesComponent"
Cohesion: 0.09
Nodes (14): AdminStatistiquesComponent, LigneRepartition, bloc(), element(), normaliser(), texte(), texteDe(), AdminStatistiquesService (+6 more)

### Community 128 - "RecommandationControllerTest"
Cohesion: 0.13
Nodes (3): CatalogueIndisponibleException, PaginationInvalideException, RecommandationControllerTest

### Community 130 - "PonderationRequest"
Cohesion: 0.17
Nodes (3): PonderationRequest, PonderationService, PonderationServiceTest

### Community 131 - "AuthControllerAdminTest"
Cohesion: 0.11
Nodes (5): Role, ADMIN, STUDENT, RoleRequest, AuthControllerAdminTest

### Community 132 - "DomaineCode"
Cohesion: 0.09
Nodes (14): DomaineCode, BIOMEDICAL, CYBER, DATA, DEV, ELECTRIQUE, ENERGIE, GENIE_CIVIL (+6 more)

### Community 133 - "catalog.models.ts"
Cohesion: 0.06
Nodes (28): url(), CritereComparaison, setup(), setup(), CatalogListComponent, setup(), CatalogFilters, CatalogKind (+20 more)

### Community 138 - "QuestionnaireControllerTest"
Cohesion: 0.10
Nodes (7): DerniereSoumissionResponse, QuestionnaireSubmissionResponse, QuestionnaireSubmission, QuestionnaireSubmissionRepository, QuestionnaireService, QuestionnaireControllerTest, QuestionnaireServiceTest

### Community 142 - "list"
Cohesion: 0.06
Nodes (24): CritereDto, EcoleDto, FiliereReferenceDto, FormationDto, MatiereForteDto, ProfilDto, ResumeAcademiqueDto, StatutEcoleCode (+16 more)

### Community 145 - "uuid"
Cohesion: 0.08
Nodes (10): StatistiquesUtilisateursDto, StatistiquesService, StatistiquesServiceTest, RepartitionDomaine, RepartitionVille, StatistiquesCatalogueDto, StudentProfileRepository, StatistiquesRecommandationDto (+2 more)

### Community 146 - "Masari — Engineering school orientation platform"
Cohesion: 0.11
Nodes (17): API overview, Architecture, Backend, Configuration, End-to-end administration (stack requise), Frontend, Getting started (Docker), Infrastructure (+9 more)

### Community 147 - "Azure deployment with Terraform — runbook"
Cohesion: 0.12
Nodes (16): 0. Prerequisites, 10. Day-2 operations, 1. Repository files, 2. Prepare the deploy SSH key, 3. Configure and apply Terraform, 4. Point DNS at the VM, 5. Prepare the VM, 6. Configure GitHub (+8 more)

### Community 150 - "CatalogueClient"
Cohesion: 0.10
Nodes (7): CatalogueClient, ProfilClient, ProfilClient, CatalogueClientFallbackFactoryTest, ProfilClientFallbackFactoryTest, CatalogueIndisponibleTest, SondeCatalogueController

### Community 151 - "recommendation-list.component.ts"
Cohesion: 0.27
Nodes (7): Ponderation, PonderationDetail, RecommandationResponse, RecommendationService, AxePonderation, DefinitionAxe, Étape 8 — Frontend : modèles et service

### Community 152 - "conftest.py"
Cohesion: 0.10
Nodes (11): ctx(), FakeLLM, HashingEmbedder, make_pdf(), make_settings(), make_token(), rsa_keys(), test_import_accepts_txt_and_pdf() (+3 more)

### Community 153 - "WeightPanelComponent"
Cohesion: 0.17
Nodes (3): extrairePoids(), sommePoids(), WeightPanelComponent

### Community 154 - "7. Découpage pas à pas"
Cohesion: 0.06
Nodes (34): conditionsAcces(), Conditions d'accès, Configuration, Démarrage local, Logs, Moteur de score, Points d'attention, Pondérations (+26 more)

### Community 157 - "Administration — US30, US33, US34"
Cohesion: 0.13
Nodes (14): 0. Décisions à valider (étape 0), 1.1 Où vit la logique, 1.2 Règles structurantes, 1. Décisions d'architecture, 2.1 US30 — Administration du catalogue (`catalog-service`), 2.2 US33 — Utilisateurs et rôles (`auth-service`), 2.3 US34 — Statistiques (`ADMIN`), 2.4 Codes HTTP et format d'erreur (+6 more)

### Community 159 - "NiveauBac"
Cohesion: 0.19
Nodes (6): CatalogueBacProperties, FiliereProperties, MatiereProperties, NiveauBac, DEUXIEME_BAC, PREMIERE_BAC

### Community 164 - "smoke-test.sh script"
Cohesion: 0.46
Nodes (6): rollback(), remote-deploy.sh script, bad(), check(), ok(), smoke-test.sh script

### Community 165 - "ProblemDetail"
Cohesion: 0.22
Nodes (9): ProblemDetail, API, Erreurs (`ProblemDetail`, RFC 9457), Error codes, Questionnaire contract (version 2), Recommendations, Response shape, 7. Stratégie de tests (JUnit Jupiter, obligatoire) (+1 more)

### Community 168 - "Tests E2E"
Cohesion: 0.29
Nodes (6): Ce que couvre le scénario, Lancer le test, Mise à jour, Options, Prérequis, Tests E2E

### Community 172 - "StudentProfileService"
Cohesion: 0.28
Nodes (4): StudentProfileDto, StudentProfileRequest, StudentProfileMapper, StudentProfileService

### Community 174 - "Features"
Cohesion: 0.25
Nodes (8): Accounts and access (`auth-service`), Administration (`/admin`, `ADMIN` role), Features, Orientation questionnaire (Angular), Recommendations (`recommendation-service`), Scaffolding, School and program catalog (`catalog-service`), Student profile and transcripts (`profile-service`)

### Community 175 - "RecommendationApiError"
Cohesion: 0.29
Nodes (3): corpsProbleme(), extraireChamps(), RecommendationApiError

### Community 177 - "ReleveNotes"
Cohesion: 0.20
Nodes (4): ReleveNotes, ReleveNotesRepository, ReleveNotesParcoursIntegrationTest, ReleveNotesServiceTest

### Community 179 - "9. Étapes"
Cohesion: 0.29
Nodes (7): 9. Étapes, Étape 0 : prérequis, Étape 4 : filtres, RF7, Étape 5 : comparaison, RF10, Étape 6 : intégration et couverture, Étape 7 : DevOps (CI et conteneur), Étape 8 : clôture

### Community 180 - "4. Parcours et écrans"
Cohesion: 0.33
Nodes (6): 4. Parcours et écrans, A. Catalogue des écoles, B. Catalogue des filières, C. Fiche école, D. Fiche filière, E. Comparaison

### Community 183 - "5. Contrat d'API (base : `/catalog`)"
Cohesion: 0.33
Nodes (6): 5. Contrat d'API (base : `/catalog`), DTO (des `record` Java, dans le package `dto` ; **ne jamais exposer une entité**), Filtres (RF7), identiques pour `/ecoles` et `/filieres`, combinés en **ET**, tous optionnels, Format des erreurs, Pagination et tri, Règles de la comparaison (RF10)

### Community 188 - "Administration des utilisateurs (US33)"
Cohesion: 0.29
Nodes (6): Administration des utilisateurs (US33), Auth service keys, Endpoints, Exemples via la gateway, Garde-fous, Recherche, filtre et pagination

## Knowledge Gaps
- **141 isolated node(s):** `@angular/animations`, `@angular/compiler`, `tslib`, `zone.js`, `@angular-devkit/build-angular` (+136 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1002 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **73 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Journal des étapes franchies` connect `Journal des étapes franchies` to `AuthController`, `QuestionnaireControllerTest`, `uuid`, `AdminEcolesComponent`, `Administration — US30, US33, US34`, `FormationAdminControllerTest`, `AdminCatalogueIntegrationTest`, `ProblemDetail`, `AuthService`, `AdminFiliereDetailComponent`, `org.junit.jupiter.api.Test`, `FiliereAdminControllerTest`, `.findWithFilieresById`, `org.springframework.transaction.annotation.Transactional`, `UserAdminServiceTest`, `DomaineFiliere`, `AdminUtilisateursComponent`, `FormationAdminService.java`, `AdminStatistiquesComponent`?**
  _High betweenness centrality (0.285) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `EcoleIngenieur` (e.g. with `.filiere()` and `10. Hypothèses à valider avec l'équipe`) actually correct?**
  _`EcoleIngenieur` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `@angular/animations`, `@angular/compiler`, `tslib` to the rest of the system?**
  _141 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `chat` be split into smaller, more focused modules?**
  _Cohesion score 0.13945578231292516 - nodes in this community are weakly interconnected._
- **Why does `AuthService` connect `AuthService` to `Journal des étapes franchies`, `AdminUtilisateursComponent`, `@angular/core`, `chatbot.component.ts`?**
  _High betweenness centrality (0.098) - this node is a cross-community bridge._
- **Should `CoachService` be split into smaller, more focused modules?**
  _Cohesion score 0.11397849462365592 - nodes in this community are weakly interconnected._
- **Why does `ProblemDetail` connect `ProblemDetail` to `Journal des étapes franchies`, `recommendation.models.ts`, `3. Découpage pas à pas`, `AuthController.java`, `.construire`, `5. Contrats d'API`, `API`, `recommendation-list.component.ts`, `5. Contrat d'API (base : `/catalog`)`, `7. Découpage pas à pas`, `Administration des utilisateurs (US33)`, `Administration — US30, US33, US34`?**
  _High betweenness centrality (0.060) - this node is a cross-community bridge._