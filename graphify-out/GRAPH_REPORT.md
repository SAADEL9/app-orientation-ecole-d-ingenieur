# Graph Report - pfa  (2026-12-30)

## Corpus Check
- 451 files · ~214,653 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 80 file(s) not represented in the graph (top: (none) 43, .properties 18, .cmd 9)

## Summary
- 3868 nodes · 11942 edges · 196 communities (128 shown, 68 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 846 edges (avg confidence: 0.87)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `28bf2b14`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- import_document
- FiliereDetail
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
- list
- @angular/core
- AdminEcolesComponent
- io.swagger.v3.oas.annotations.Operation
- Filiere.java
- 4. Files to add when implementing
- org.springframework.context.annotation.Bean
- GoogleSignInButtonComponent
- Masari – Page d'accueil (Angular 18)
- bigdecimal
- AGENTS.md
- Administration des utilisateurs (US33)
- GoogleConfig.java
- com.micro.service:catalog-service
- com.micro.service:config-service
- com.micro.service:eureka-service
- com.micro.service:profile-service
- com.micro.service:recommendation-service
- com.micro.service:tracking-service
- admin.routes.ts
- QuestionnaireComponent
- User
- EcoleIngenieur
- RecommandationServiceTest.java
- admin-catalogue.service.ts
- org.junit.jupiter.api.Test
- .construire
- catalog-service
- SecurityTestPublicController
- rag.py
- AdminFiliereDetailComponent
- eval_utils.py
- ingestion.py
- TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`
- coach.service.ts
- dependencies
- ReleveNotesService.java
- main.py
- StudentProfileComponent
- tsconfig.spec.json
- QuestionnaireService
- Ponderation
- recommendation.models.ts
- .ecole
- karma.conf.js
- VilleCode
- DomaineFiliere
- ProfileControllerTest
- RecommendationListComponent
- EcoleController.java
- 3. Découpage pas à pas
- .creer
- ProfileParcoursIntegrationTest
- RecommandationControllerTest.java
- Plan de réalisation du frontend catalogue Masari
- com.fasterxml.jackson.annotation.JsonCreator
- org.springframework.http.ProblemDetail
- .findWithFilieresById
- uuid
- CatalogParcoursIntegrationTest.java
- WeightPanelComponent
- 4. Parcours et écrans
- admin_e2e.py
- UserAdminServiceTest
- TokenServiceTest.java
- RecommendationApiError
- AuthService
- QdrantVectorStore
- Filiere
- Coach IA — service RAG (Masari)
- 5. Coach IA
- 8. Infrastructure et qualité
- User stories – Plateforme d'orientation vers les écoles d'ingénieurs
- Document fictif — EFIT, filière Génie Logiciel
- .calculer
- 2. Catalogue
- 7. Back-office
- Document fictif — EFIT, filière Génie Civil
- Document fictif — IFTD, filière Data Science
- .calculer
- FiliereAdminService
- 1. Comptes et accès
- 3. Profil et questionnaire
- 4. Recommandation
- AdminUtilisateursComponent
- .setRole
- install-tool.sh
- coach-ia
- MoteurRecommandationTest
- lombok.RequiredArgsConstructor
- FormationAdminService.java
- AdminStatistiquesComponent
- RecommandationServiceTest
- RecommandationControllerTest
- 7. Découpage pas à pas
- PonderationRequest
- AuthControllerAdminTest
- GenerateurExplication
- catalog.models.ts
- FeignConfig.java
- ReponsesQuestionnaire.java
- ReleveNotesControllerTest
- catalog-testing.ts
- QuestionnaireControllerTest
- PointsAttentionEvaluatorTest
- devDependencies
- recommendation-list.component.ts
- RecommandationService
- DomaineCode
- PonderationControllerTest
- org.springframework.transaction.annotation.Transactional
- Masari — Engineering school orientation platform
- Azure deployment with Terraform — runbook
- NavbarComponent
- StudentProfileService
- TokenService.java
- Features
- conftest.py
- org.springframework.boot.test.context.SpringBootTest
- ProblemDetail
- .calculer
- FiliereBacDto
- Administration — US30, US33, US34
- CatalogComparisonComponent
- llm.py
- FormationAdminControllerTest
- IdentiteJwtTest.java
- CoherenceQuestionnaire
- FiliereAdminControllerTest
- smoke-test.sh script
- .rechercher
- AbstractPostgresTest
- ReleveNotesDto
- Tests E2E
- test_ingestion.py
- CatalogueClientFallbackFactoryTest.java
- ConflitCatalogueException
- ReleveNotesService
- MetierCode
- .reponsesValides
- recommendation-list.component.spec.ts
- TypeEvaluation
- ReleveNotesServiceTest
- recommendation-service
- .calculer
- profileservice/config/OpenApiConfig.java
- ReleveNotesParcoursIntegrationTest
- API
- Ce qui a ete realise
- scripts
- 5. Contrat d'API (base : `/catalog`)
- CatalogueBacProperties
- Recommendations
- Technologies utilisees
- 5. Contrats d'API
- 2. Etat actuel du projet
- authGuard
- RegisterComponent
- Etat d'avancement
- test.ts

## God Nodes (most connected - your core abstractions)
1. `@angular/core` - 76 edges
2. `ReponsesQuestionnaire` - 53 edges
3. `EcoleIngenieur` - 52 edges
4. `Filiere` - 51 edges
5. `@angular/common` - 48 edges
6. `AuthService` - 48 edges
7. `DomaineCode` - 47 edges
8. `EcoleRepository` - 44 edges
9. `GenerateurExplication` - 42 edges
10. `User` - 41 edges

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

## Communities (196 total, 68 thin omitted)

### Community 0 - "import_document"
Cohesion: 0.13
Nodes (30): chat(), import_document(), parse_sse(), reindex_document(), sse_sources(), stream_text(), auth(), test_admin_endpoints_require_admin_role() (+22 more)

### Community 1 - "FiliereDetail"
Cohesion: 0.13
Nodes (9): ComparaisonEcolesResponse, ComparaisonFilieresResponse, CritereAdmissionDto, EcoleDetail, EcoleResume, FiliereAvecFormations, FiliereDetail, FormationDto (+1 more)

### Community 2 - "PasswordResetService"
Cohesion: 0.15
Nodes (4): PasswordResetTokenRepository, PasswordResetMailer, PasswordResetService, PasswordResetServiceTest

### Community 3 - "AuthController"
Cohesion: 0.16
Nodes (6): AuthController, GoogleRequest, LoginRequest, MessageResponse, RegisterRequest, ResetPasswordRequest

### Community 4 - "options"
Cohesion: 0.05
Nodes (45): build, serve, test, builder, configurations, defaultConfiguration, options, development (+37 more)

### Community 5 - "StudentTranscriptsComponent"
Cohesion: 0.07
Nodes (12): FiliereBac, MatiereBac, NiveauBac, NoteMatiere, ReleveNotes, ReleveNotesService, ResumeAcademique, TypeEvaluation (+4 more)

### Community 6 - "package.json"
Cohesion: 0.11
Nodes (18): name, private, version, @angular/animations, @angular/cdk, @angular/cli, @angular/compiler, @angular/compiler-cli (+10 more)

### Community 7 - "compilerOptions"
Cohesion: 0.08
Nodes (23): angularCompilerOptions, enableI18nLegacyMessageIdFormat, strictInjectionParameters, strictInputAccessModifiers, strictTemplates, compileOnSave, compilerOptions, declaration (+15 more)

### Community 8 - "AuthController.java"
Cohesion: 0.12
Nodes (5): UserMapper, Provider, GOOGLE, LOCAL, Étape 6 — US33 backend : gestion des utilisateurs et des rôles

### Community 9 - "home.component.ts"
Cohesion: 0.12
Nodes (6): HeroComponent, HomeComponent, SchoolsPreviewComponent, StatsComponent, StepsComponent, 1.3 État existant réutilisé

### Community 10 - "org.springframework.boot.autoconfigure.SpringBootApplication"
Cohesion: 0.10
Nodes (9): ApiGatewayApplication, AuthServiceApplication, CatalogServiceApplication, ConfigServiceApplication, EurekaServiceApplication, ProfileServiceApplication, RecommendationServiceApplication, PfaBackendApplication (+1 more)

### Community 11 - "Masari - Etat reel du projet realise"
Cohesion: 0.18
Nodes (10): Architecture du backend, Avec Docker Compose, Demarrage rapide, Masari - Etat reel du projet realise, Organisation du depot, Points d'attention pour la suite, Presentation, Resume (+2 more)

### Community 15 - "tsconfig.app.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 20 - "list"
Cohesion: 0.15
Nodes (5): StatutEcole, PRIVE, PUBLIC, RessourceIntrouvableException, EcoleServiceTest

### Community 21 - "@angular/core"
Cohesion: 0.06
Nodes (30): AppComponent, DashboardTestComponent, routes, authInterceptor(), AuthResponse, GoogleConfig, UtilisateursQuery, ForgotPasswordComponent (+22 more)

### Community 22 - "AdminEcolesComponent"
Cohesion: 0.12
Nodes (10): EcoleAdmin, EcoleAdminRequest, AdminEcolesComponent, FormulaireEcole, formulaireVide(), creer(), page(), saisir() (+2 more)

### Community 23 - "io.swagger.v3.oas.annotations.Operation"
Cohesion: 0.13
Nodes (3): FormationAdminController, ReleveNotesController, ResumeAcademiqueDto

### Community 30 - "Filiere.java"
Cohesion: 0.16
Nodes (6): CritereAdmission, Formation, NoteMatiere, ReleveNotes, StudentProfile, PonderationUtilisateur

### Community 31 - "4. Files to add when implementing"
Cohesion: 0.08
Nodes (23): 1. Decisions, 2. How it runs, 3. Security tests, 4.10 `deploy/smoke-test.sh`, 4.1 `.github/workflows/ci.yml`, 4.2 `.github/workflows/deploy.yml`, 4.3 `.github/workflows/dast.yml`, 4.4 `.github/scripts/install-tool.sh` (+15 more)

### Community 32 - "org.springframework.context.annotation.Bean"
Cohesion: 0.15
Nodes (5): SecurityConfig, SecurityConfig, SecurityConfig, ResilienceConfig, SecurityConfig

### Community 34 - "Masari – Page d'accueil (Angular 18)"
Cohesion: 0.40
Nodes (4): Connexion Google, Lancer le projet, Masari – Page d'accueil (Angular 18), Structure

### Community 35 - "bigdecimal"
Cohesion: 0.07
Nodes (22): CategorieMatiereCode, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES, MATHEMATIQUES, PHYSIQUE_CHIMIE, SCIENCES_AGRONOMIQUES (+14 more)

### Community 37 - "Administration des utilisateurs (US33)"
Cohesion: 0.29
Nodes (6): Administration des utilisateurs (US33), Auth service keys, Endpoints, Exemples via la gateway, Garde-fous, Recherche, filtre et pagination

### Community 45 - "admin.routes.ts"
Cohesion: 0.10
Nodes (8): AdminDocumentsComponent, AdminRagService, DocumentRag, DocumentRagUpload, ADMIN_ROUTES, AdminShellComponent, EnfantTestComponent, HoteTestComponent

### Community 46 - "QuestionnaireComponent"
Cohesion: 0.07
Nodes (21): minArrayLength(), QuestionnaireComponent, ACTIVITES, ALTERNANCES, APRES_DIPLOME, BUDGETS, DOMAINES, MATIERES (+13 more)

### Community 47 - "User"
Cohesion: 0.15
Nodes (7): RefreshToken, User, RefreshTokenRepository, TokenService, AccessTokenTests, RefreshTokenTests, TokenServiceTest

### Community 48 - "EcoleIngenieur"
Cohesion: 0.17
Nodes (4): EcoleIngenieur, EcoleSpecifications, EcoleMapperTest, EcoleSpecificationsTest

### Community 49 - "RecommandationServiceTest.java"
Cohesion: 0.07
Nodes (25): EcoleDto, FiliereReferenceDto, FormationDto, ProfilDto, StatutEcoleCode, PRIVE, PUBLIC, ConditionsAccesDto (+17 more)

### Community 50 - "admin-catalogue.service.ts"
Cohesion: 0.05
Nodes (26): AdminCatalogueService, CritereAdmissionAdminRequest, FiliereAdmin, FiliereAdminDetail, FiliereAdminRequest, FormationAdminRequest, ecole(), critereVide() (+18 more)

### Community 51 - "org.junit.jupiter.api.Test"
Cohesion: 0.06
Nodes (6): SecurityConfigTest, CatalogParcoursIntegrationTest, SecurityConfigTest, EcoleAdminControllerTest, GlobalExceptionHandlerTest, SecurityConfigTest

### Community 52 - ".construire"
Cohesion: 0.20
Nodes (6): Resultat, SousScoreDomaine, Domaine, Objectifs, ReponsesTestBuilder, 2. Contrat canonique du questionnaire

### Community 53 - "catalog-service"
Cohesion: 0.22
Nodes (9): Administration (US30, US34), catalog-service, Configuration, Documentation interactive, Données de démonstration, Démarrage local, Organisation des packages, Stack (+1 more)

### Community 55 - "rag.py"
Cohesion: 0.09
Nodes (25): normalize_filter_value(), ChatLLM, LLMMessage, build_refusal(), build_system_prompt(), format_passages(), is_refusal_answer(), _normalize_french() (+17 more)

### Community 56 - "AdminFiliereDetailComponent"
Cohesion: 0.10
Nodes (10): FormationAdmin, ChampErreur, codeErreurAdmin(), CorpsProbleme, messageErreurAdmin(), MESSAGES_CODE, messagesChamps(), AdminFiliereDetailComponent (+2 more)

### Community 57 - "eval_utils.py"
Cohesion: 0.15
Nodes (16): get_settings(), Settings, build_retrieval_query(), evaluate_threshold(), main(), source_list(), build_service(), ingest_fixtures() (+8 more)

### Community 58 - "ingestion.py"
Cohesion: 0.12
Nodes (8): content_hash(), DocumentExtractionError, extract_text(), split_passages(), _split_sentences(), UnsupportedDocumentType, DocumentFields, utc_now_iso()

### Community 59 - "TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`"
Cohesion: 0.18
Nodes (8): 10. Hypothèses à valider avec l'équipe, 1. Contexte, 2. Exigences à réaliser, 3. Règles de travail (obligatoires), 4. Modèle de données (déjà créé : lis le code, ne le recrée pas), 6. Bonnes pratiques à respecter, 8. Hors périmètre (ne pas faire), TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`

### Community 60 - "coach.service.ts"
Cohesion: 0.12
Nodes (10): ChatbotComponent, ChatMessage, buildHistory(), ChatHistoryMessage, CoachService, CoachSource, CoachStreamHandlers, errorMessage() (+2 more)

### Community 61 - "dependencies"
Cohesion: 0.15
Nodes (13): dependencies, @angular/animations, @angular/cdk, @angular/common, @angular/compiler, @angular/core, @angular/forms, @angular/material (+5 more)

### Community 62 - "ReleveNotesService.java"
Cohesion: 0.13
Nodes (13): CategorieMatiere, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES, MATHEMATIQUES, PHYSIQUE_CHIMIE, SCIENCES_AGRONOMIQUES (+5 more)

### Community 63 - "main.py"
Cohesion: 0.06
Nodes (18): AuthError, get_current_principal(), get_verifier(), JwtVerifier, Principal, require_admin(), Embedder, OllamaEmbedder (+10 more)

### Community 65 - "tsconfig.spec.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 66 - "QuestionnaireService"
Cohesion: 0.16
Nodes (3): QuestionnaireSubmission, QuestionnaireService, QuestionnaireServiceTest

### Community 67 - "Ponderation"
Cohesion: 0.18
Nodes (3): PoidsEffectifs, Ponderation, PonderationTest

### Community 68 - "recommendation.models.ts"
Cohesion: 0.16
Nodes (17): RFC-9457, CODE_QUESTIONNAIRE_ABSENT, ConditionsAcces, CritereNonEvaluable, CritereScore, DerniereSoumission, EcoleRecommandee, FormationRecommandee (+9 more)

### Community 69 - ".ecole"
Cohesion: 0.10
Nodes (5): ComparaisonInvalideException, FiliereMapperTest, ComparaisonServiceTest, FiliereServiceTest, CatalogTestData

### Community 70 - "karma.conf.js"
Cohesion: 0.29
Nodes (3): browserBinary, fs, path

### Community 77 - "VilleCode"
Cohesion: 0.09
Nodes (15): VilleCode, AGADIR, CASABLANCA, EL_JADIDA, FES, KENITRA, MARRAKECH, MEKNES (+7 more)

### Community 78 - "DomaineFiliere"
Cohesion: 0.10
Nodes (13): DomaineFiliere, BIOMEDICAL, CYBER, DATA, DEV, ELECTRIQUE, ENERGIE, GENIE_CIVIL (+5 more)

### Community 80 - "RecommendationListComponent"
Cohesion: 0.13
Nodes (3): RecommendationListComponent, DomaineCode, GravitePointAttention

### Community 81 - "EcoleController.java"
Cohesion: 0.12
Nodes (17): EcoleController, FiliereController, CatalogueFilter, FiliereResume, ComparaisonService, EcoleService, FiliereService, EcoleControllerTest (+9 more)

### Community 82 - "3. Découpage pas à pas"
Cohesion: 0.22
Nodes (9): 3. Découpage pas à pas, Étape 0 — Cadrage, validation du plan et branche de travail, Étape 10 — US34 frontend : tableau de bord statistiques, Étape 11 — Intégration de bout en bout, documentation et CI, Étape 12 — Durcissement, revue finale et clôture, Étape 1 — Socle sécurité de `catalog-service`, Étape 3 — US30 backend : filières, formations et critères d'admission, Étape 5 — US30 frontend : filières, formations et admissions (+1 more)

### Community 83 - ".creer"
Cohesion: 0.11
Nodes (4): PageableFactory, ParametreInvalideException, PageableFactoryTest, CatalogueFilterTest

### Community 85 - "RecommandationControllerTest.java"
Cohesion: 0.22
Nodes (3): StatistiquesControllerTest, StatistiquesCatalogueIntegrationTest, PonderationDto

### Community 86 - "Plan de réalisation du frontend catalogue Masari"
Cohesion: 0.17
Nodes (12): 1. Objectif, 3. Alignement avec le design existant, 5. Contrat d'intégration API, 7. Critères d'acceptation frontend, 8. Ordre conseillé d'implémentation, 9. Références du dépôt, Direction visuelle, Erreurs et états réseau (+4 more)

### Community 87 - "com.fasterxml.jackson.annotation.JsonCreator"
Cohesion: 0.04
Nodes (37): ActiviteCode, ANALYSER, CONSTRUIRE, EXPERIMENTER, ORGANISER, PROGRAMMER, AlternanceCode, NON (+29 more)

### Community 88 - "org.springframework.http.ProblemDetail"
Cohesion: 0.08
Nodes (8): AuthExceptionHandler, ErreurMetierException, GlobalExceptionHandler, CatalogueClientFallbackFactory, ProfilClientFallbackFactory, CatalogueIndisponibleException, GlobalExceptionHandler, PonderationInvalideException

### Community 89 - ".findWithFilieresById"
Cohesion: 0.17
Nodes (3): EcoleAdminRequest, EcoleAdminService, EcoleAdminServiceTest

### Community 90 - "uuid"
Cohesion: 0.08
Nodes (15): RepartitionDomaine, RepartitionVille, StatistiquesCatalogueDto, EcoleRepository, RepartitionVille, FiliereRepository, RepartitionDomaine, FormationRepository (+7 more)

### Community 91 - "CatalogParcoursIntegrationTest.java"
Cohesion: 0.17
Nodes (4): CatalogServiceApplicationTests, EcoleRepositoryTest, FiliereRepositoryTest, AbstractPostgresTest

### Community 92 - "WeightPanelComponent"
Cohesion: 0.18
Nodes (3): extrairePoids(), sommePoids(), WeightPanelComponent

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
Cohesion: 0.13
Nodes (3): JwtConfig, RsaKeyProperties, JwksController

### Community 97 - "RecommendationApiError"
Cohesion: 0.29
Nodes (3): corpsProbleme(), extraireChamps(), RecommendationApiError

### Community 98 - "AuthService"
Cohesion: 0.07
Nodes (7): adminGuard(), EtatAuth, studentGuard(), AuthService, initAuth(), Journal des étapes franchies, Administration

### Community 100 - "Filiere"
Cohesion: 0.27
Nodes (3): Filiere, FiliereSpecifications, FiliereSpecificationsTest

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

### Community 106 - ".calculer"
Cohesion: 0.16
Nodes (4): Resultat, SousScoreAlternance, Alternance, SousScoresTest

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
Cohesion: 0.12
Nodes (7): CritereDto, Resultat, SousScoreAcademique, Couverture, FamillesFortes, Seuil, SousScoreAcademiqueTest

### Community 112 - "FiliereAdminService"
Cohesion: 0.22
Nodes (3): FiliereAdminRequest, FiliereAdminService, FiliereAdminServiceTest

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

### Community 124 - "lombok.RequiredArgsConstructor"
Cohesion: 0.18
Nodes (13): StatistiquesController, EcoleAdminController, FiliereAdminController, StatistiquesCatalogueController, SecurityTestAdminController, CatalogueBacController, ProfileController, IdentiteJwt (+5 more)

### Community 125 - "FormationAdminService.java"
Cohesion: 0.11
Nodes (6): CritereAdmissionRequest, FormationAdminRequest, DemandeInvalideException, CritereAdmissionRepository, FormationAdminService, FormationAdminServiceTest

### Community 126 - "AdminStatistiquesComponent"
Cohesion: 0.09
Nodes (14): AdminStatistiquesComponent, LigneRepartition, bloc(), element(), normaliser(), texte(), texteDe(), AdminStatistiquesService (+6 more)

### Community 128 - "RecommandationControllerTest"
Cohesion: 0.12
Nodes (3): PaginationInvalideException, QuestionnaireAbsentException, RecommandationControllerTest

### Community 129 - "7. Découpage pas à pas"
Cohesion: 0.09
Nodes (22): 10. Commandes utiles, 11. Journal d'avancement, 1.1 Où vit la logique, 1.2 Décisions structurantes (et pourquoi), 1. Décisions d'architecture, 3.2 Sous-scores (0–100), 3.3 Score final et classement, 3.4 Explicabilité (US15) (+14 more)

### Community 130 - "PonderationRequest"
Cohesion: 0.16
Nodes (3): PonderationRequest, PonderationService, PonderationServiceTest

### Community 133 - "catalog.models.ts"
Cohesion: 0.07
Nodes (13): CritereComparaison, CatalogDetailComponent, CatalogListComponent, CatalogFilters, CatalogKind, EcoleDetail, EcoleResume, FiliereAvecFormations (+5 more)

### Community 134 - "FeignConfig.java"
Cohesion: 0.06
Nodes (6): AdminCatalogueIntegrationTest, Configuration, FeignConfig, ClientsContratTest, StubClient, FeignConfigTest

### Community 137 - "catalog-testing.ts"
Cohesion: 0.12
Nodes (20): cocher(), creer(), detail(), formation(), recharger(), saisir(), stable(), setup() (+12 more)

### Community 140 - "devDependencies"
Cohesion: 0.18
Nodes (11): devDependencies, @angular/cli, @angular/compiler-cli, @angular-devkit/build-angular, @angular/platform-browser-dynamic, jasmine-core, karma, karma-chrome-launcher (+3 more)

### Community 141 - "recommendation-list.component.ts"
Cohesion: 0.27
Nodes (7): Ponderation, PonderationDetail, RecommandationResponse, RecommendationService, AxePonderation, DefinitionAxe, Étape 8 — Frontend : modèles et service

### Community 142 - "RecommandationService"
Cohesion: 0.13
Nodes (6): CatalogueClient, ProfilClient, ProfilClient, RecommandationService, CatalogueIndisponibleTest, SondeCatalogueController

### Community 143 - "DomaineCode"
Cohesion: 0.08
Nodes (12): DomaineCode, BIOMEDICAL, CYBER, DATA, DEV, ELECTRIQUE, ENERGIE, GENIE_CIVIL (+4 more)

### Community 145 - "org.springframework.transaction.annotation.Transactional"
Cohesion: 0.07
Nodes (18): StatistiquesUtilisateursDto, Role, ADMIN, STUDENT, RoleRequest, UserRepository, StatistiquesService, StatistiquesServiceTest (+10 more)

### Community 146 - "Masari — Engineering school orientation platform"
Cohesion: 0.11
Nodes (17): API overview, Architecture, Backend, Configuration, End-to-end administration (stack requise), Frontend, Getting started (Docker), Infrastructure (+9 more)

### Community 147 - "Azure deployment with Terraform — runbook"
Cohesion: 0.12
Nodes (16): 0. Prerequisites, 10. Day-2 operations, 1. Repository files, 2. Prepare the deploy SSH key, 3. Configure and apply Terraform, 4. Point DNS at the VM, 5. Prepare the VM, 6. Configure GitHub (+8 more)

### Community 149 - "StudentProfileService"
Cohesion: 0.20
Nodes (5): StudentProfileDto, StudentProfileRequest, StudentProfileMapper, StudentProfileService, StudentProfileServiceTest

### Community 151 - "Features"
Cohesion: 0.25
Nodes (8): Accounts and access (`auth-service`), Administration (`/admin`, `ADMIN` role), Features, Orientation questionnaire (Angular), Recommendations (`recommendation-service`), Scaffolding, School and program catalog (`catalog-service`), Student profile and transcripts (`profile-service`)

### Community 152 - "conftest.py"
Cohesion: 0.13
Nodes (6): ctx(), FakeLLM, HashingEmbedder, make_settings(), make_token(), rsa_keys()

### Community 153 - "org.springframework.boot.test.context.SpringBootTest"
Cohesion: 0.12
Nodes (7): ApiGatewayApplicationTests, AuthServiceApplicationTests, ConfigServiceApplicationTests, EurekaServiceApplicationTests, RecommendationServiceApplicationTests, PfaBackendApplicationTests, TrackingServiceApplicationTests

### Community 154 - "ProblemDetail"
Cohesion: 0.22
Nodes (8): ProblemDetail, Erreurs (`ProblemDetail`, RFC 9457), 1.1 Où vit la logique, 1.2 Règles structurantes, 1. Décisions d'architecture, Étape 2 — US30 backend : CRUD écoles, 7. Stratégie de tests (JUnit Jupiter, obligatoire), Étape 1 : fondations

### Community 155 - ".calculer"
Cohesion: 0.39
Nodes (3): Contrat questionnaire — version 2, Contraintes, Étape 2 — Questionnaire typé et versionné (socle US15)

### Community 156 - "FiliereBacDto"
Cohesion: 0.23
Nodes (6): CatalogueBacService, NiveauBac, DEUXIEME_BAC, PREMIERE_BAC, FiliereBacDto, MatiereBacDto

### Community 157 - "Administration — US30, US33, US34"
Cohesion: 0.17
Nodes (11): 0. Décisions à valider (étape 0), 2.1 US30 — Administration du catalogue (`catalog-service`), 2.2 US33 — Utilisateurs et rôles (`auth-service`), 2.3 US34 — Statistiques (`ADMIN`), 2.4 Codes HTTP et format d'erreur, 2. Contrats d'API, 4. Stratégie de tests, 5. Risques et parades (+3 more)

### Community 164 - "smoke-test.sh script"
Cohesion: 0.46
Nodes (6): rollback(), remote-deploy.sh script, bad(), check(), ok(), smoke-test.sh script

### Community 166 - "AbstractPostgresTest"
Cohesion: 0.14
Nodes (4): DockerDisponibleCondition, ProfileServiceApplicationTests, AbstractPostgresTest, DockerDisponibleCondition

### Community 167 - "ReleveNotesDto"
Cohesion: 0.27
Nodes (3): NoteMatiereDto, ReleveNotesDto, ReleveNotesMapper

### Community 168 - "Tests E2E"
Cohesion: 0.29
Nodes (6): Ce que couvre le scénario, Lancer le test, Mise à jour, Options, Prérequis, Tests E2E

### Community 169 - "test_ingestion.py"
Cohesion: 0.36
Nodes (5): make_pdf(), test_import_accepts_txt_and_pdf(), test_import_identical_content_twice_adds_no_passages(), test_import_markdown_stores_passages_with_metadata(), test_import_rejects_unsupported_empty_corrupt_and_oversized()

### Community 173 - "MetierCode"
Cohesion: 0.15
Nodes (10): MetierCode, CIVIL, CYBER, DATA_SCIENTIST, DEVELOPPEUR, ENERGIE, INCONNU, INDUSTRIEL (+2 more)

### Community 175 - "recommendation-list.component.spec.ts"
Cohesion: 0.21
Nodes (11): url(), element(), text(), conditionsAcces(), critereScore(), ecoleRecommandee(), formationRecommandee(), pointAttention() (+3 more)

### Community 176 - "TypeEvaluation"
Cohesion: 0.20
Nodes (6): TypeEvaluation, CONTROLE_CONTINU, EXAMEN_NATIONAL, EXAMEN_REGIONAL, NoteMatiereRequest, ReleveNotesRequest

### Community 178 - "recommendation-service"
Cohesion: 0.18
Nodes (10): Démarrage local, Logs, Moteur de score, Points d'attention, Pondérations, recommendation-service, Score final et tri, Sous-scores (0–100) (+2 more)

### Community 183 - "API"
Cohesion: 0.29
Nodes (7): API, Comparaison (RF10), Erreurs, Exemples, Filtres (RF7), combinés en ET, tous optionnels, Pagination et tri, Référentiel pour la recommandation

### Community 184 - "Ce qui a ete realise"
Cohesion: 0.29
Nodes (7): Application Angular, Authentification et autorisations, Catalogue des ecoles et filieres, Ce qui a ete realise, Infrastructure et execution, Profil academique et releves de notes, Questionnaire d'orientation

### Community 185 - "scripts"
Cohesion: 0.33
Nodes (6): scripts, build, ng, start, test, watch

### Community 186 - "5. Contrat d'API (base : `/catalog`)"
Cohesion: 0.33
Nodes (6): 5. Contrat d'API (base : `/catalog`), DTO (des `record` Java, dans le package `dto` ; **ne jamais exposer une entité**), Filtres (RF7), identiques pour `/ecoles` et `/filieres`, combinés en **ET**, tous optionnels, Format des erreurs, Pagination et tri, Règles de la comparaison (RF10)

### Community 187 - "CatalogueBacProperties"
Cohesion: 0.60
Nodes (3): CatalogueBacProperties, FiliereProperties, MatiereProperties

### Community 188 - "Recommendations"
Cohesion: 0.40
Nodes (5): Error codes, Questionnaire contract (version 2), Recommendations, Response shape, Weights

### Community 189 - "Technologies utilisees"
Cohesion: 0.40
Nodes (5): Backend, DevOps, Frontend, Technologies utilisees, Tests

### Community 190 - "5. Contrats d'API"
Cohesion: 0.40
Nodes (5): 5.1 Existant, à faire évoluer, 5.2 Pondérations (US17), 5.3 Classement (US14 / US15 / US16), 5.4 Erreurs, 5. Contrats d'API

### Community 191 - "2. Etat actuel du projet"
Cohesion: 0.50
Nodes (4): 2. Etat actuel du projet, A réaliser côté frontend, Déjà disponible, Limites du modèle actuel

### Community 192 - "authGuard"
Cohesion: 0.50
Nodes (4): 6. Structure Angular suggérée, authGuard(), Catalogue dans l'application Angular, Étape 9 — Frontend : écran « Mes recommandations » (US14/US15)

### Community 194 - "Etat d'avancement"
Cohesion: 0.67
Nodes (3): Etat d'avancement, Fonctionnalites disponibles, Fonctionnalites restantes ou inachevees

## Knowledge Gaps
- **141 isolated node(s):** `@angular/animations`, `@angular/compiler`, `tslib`, `zone.js`, `@angular-devkit/build-angular` (+136 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 985 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **68 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Journal des étapes franchies` connect `AuthService` to `AuthController`, `FeignConfig.java`, `org.springframework.transaction.annotation.Transactional`, `AdminEcolesComponent`, `org.springframework.boot.test.context.SpringBootTest`, `ProblemDetail`, `Administration — US30, US33, US34`, `FormationAdminControllerTest`, `FiliereAdminControllerTest`, `admin.routes.ts`, `admin-catalogue.service.ts`, `org.junit.jupiter.api.Test`, `AdminFiliereDetailComponent`, `.findWithFilieresById`, `uuid`, `UserAdminServiceTest`, `FiliereAdminService`, `AdminUtilisateursComponent`, `FormationAdminService.java`, `AdminStatistiquesComponent`?**
  _High betweenness centrality (0.271) - this node is a cross-community bridge._
- **What connects `@angular/animations`, `@angular/compiler`, `tslib` to the rest of the system?**
  _141 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `import_document` be split into smaller, more focused modules?**
  _Cohesion score 0.12943262411347517 - nodes in this community are weakly interconnected._
- **Why does `AuthService` connect `AuthService` to `home.component.ts`, `admin-catalogue.service.ts`, `AdminUtilisateursComponent`, `@angular/core`, `coach.service.ts`?**
  _High betweenness centrality (0.079) - this node is a cross-community bridge._
- **Should `FiliereDetail` be split into smaller, more focused modules?**
  _Cohesion score 0.12615384615384614 - nodes in this community are weakly interconnected._
- **Why does `studentGuard()` connect `AuthService` to `@angular/core`?**
  _High betweenness centrality (0.061) - this node is a cross-community bridge._
- **Should `PasswordResetService` be split into smaller, more focused modules?**
  _Cohesion score 0.14717741935483872 - nodes in this community are weakly interconnected._