# Graph Report - pfa  (2026-12-29)

## Corpus Check
- 446 files · ~210,963 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 80 file(s) not represented in the graph (top: (none) 43, .properties 18, .cmd 9)

## Summary
- 3841 nodes · 11883 edges · 190 communities (118 shown, 72 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 846 edges (avg confidence: 0.87)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `e148a532`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- import_document
- org.junit.jupiter.api.extension.ExtendWith
- UserRepository
- User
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
- EcoleIngenieur
- @angular/core
- AdminEcolesComponent
- io.swagger.v3.oas.annotations.Operation
- Filiere.java
- 4. Files to add when implementing
- org.springframework.context.annotation.Bean
- GoogleSignInButtonComponent
- Masari – Page d'accueil (Angular 18)
- @angular/common
- AGENTS.md
- Administration des utilisateurs (US33)
- GoogleConfig.java
- com.micro.service:catalog-service
- com.micro.service:config-service
- com.micro.service:eureka-service
- com.micro.service:profile-service
- com.micro.service:recommendation-service
- com.micro.service:tracking-service
- ReleveNotesServiceTest
- QuestionnaireComponent
- TokenService.java
- Filiere
- ScoreFiliere
- AdminFiliereDetailComponent
- org.junit.jupiter.api.Test
- .construire
- catalog-service
- ReleveNotesControllerTest
- rag.py
- AdminCatalogueService
- eval_utils.py
- ClientsContratTest
- TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`
- AuthService
- dependencies
- CategorieMatiere
- main.py
- StudentProfileComponent
- tsconfig.spec.json
- Journal des étapes franchies
- ReleveNotesService
- FiliereBacDto
- .ecole
- karma.conf.js
- VilleCode
- auth.py
- ProfileControllerTest
- RecommendationListComponent
- devDependencies
- 3. Découpage pas à pas
- ParametreInvalideException
- student-transcripts.component.ts
- RecommandationControllerTest.java
- Plan de réalisation du frontend catalogue Masari
- com.fasterxml.jackson.annotation.JsonCreator
- org.springframework.http.ProblemDetail
- .findWithFilieresById
- DomaineFiliere
- EcoleRepository
- WeightPanelComponent
- 4. Parcours et écrans
- admin_e2e.py
- UserAdminServiceTest
- TokenServiceTest.java
- weight-panel.component.ts
- .depuis
- QdrantVectorStore
- CategorieMatiereCode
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
- ResumeAcademiqueDto
- FiliereAdminControllerTest
- 1. Comptes et accès
- 3. Profil et questionnaire
- 4. Recommandation
- AdminUtilisateursComponent
- .ecoleComplete
- install-tool.sh
- coach-ia
- MoteurRecommandationTest
- lombok.RequiredArgsConstructor
- org.springframework.transaction.annotation.Transactional
- AdminStatistiquesComponent
- RecommandationServiceTest
- RecommandationControllerTest
- 7. Découpage pas à pas
- PonderationRequest
- AuthControllerAdminTest
- .calculer
- CatalogListComponent
- list
- Features
- recommendation.models.ts
- QuestionnaireControllerTest
- PointsAttentionEvaluatorTest
- Ponderation
- recommendation-service
- ReponsesQuestionnaire
- PonderationControllerTest
- Role
- Masari — Engineering school orientation platform
- Azure deployment with Terraform — runbook
- 5. Contrats d'API
- StudentProfileService
- admin-filieres.component.spec.ts
- CatalogDetailComponent
- conftest.py
- admin-filiere-detail.component.spec.ts
- ProblemDetail
- EcoleControllerTest
- FormationAdminControllerTest
- Administration — US30, US33, US34
- CatalogComparisonComponent
- ComparaisonService
- MatiereCode
- weight-panel.component.spec.ts
- CoherenceQuestionnaire
- TypeEvaluation
- smoke-test.sh script
- FeignConfigTest
- catalogservice/support/DockerDisponibleCondition.java
- StatistiquesControllerTest
- Tests E2E
- NavbarComponent
- CatalogueClient
- profileservice/config/OpenApiConfig.java
- DomaineCode
- SecurityConfigTest
- RecommendationApiError
- API
- Ce qui a ete realise
- 9. Étapes
- 5. Contrat d'API (base : `/catalog`)
- RegisterComponent
- StudentProfileServiceTest
- .toDetail
- Technologies utilisees
- 2. Etat actuel du projet
- authGuard
- Etat d'avancement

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
- `1.2 Règles structurantes` --references--> `ProblemDetail`  [INFERRED]
  README_ADMINISTRATION.md → frontend/src/app/recommendation/recommendation.models.ts

## Import Cycles
- None detected.

## Communities (190 total, 72 thin omitted)

### Community 0 - "import_document"
Cohesion: 0.11
Nodes (35): chat(), import_document(), make_pdf(), parse_sse(), reindex_document(), sse_sources(), stream_text(), auth() (+27 more)

### Community 1 - "org.junit.jupiter.api.extension.ExtendWith"
Cohesion: 0.11
Nodes (6): StatistiquesServiceTest, RepartitionDomaine, RepartitionVille, StatistiquesCatalogueDto, CatalogueClientFallbackFactoryTest, ProfilClientFallbackFactoryTest

### Community 2 - "UserRepository"
Cohesion: 0.12
Nodes (6): PasswordResetToken, PasswordResetTokenRepository, UserRepository, PasswordResetMailer, PasswordResetService, PasswordResetServiceTest

### Community 3 - "User"
Cohesion: 0.12
Nodes (8): AuthController, User, ForgotPasswordRequest, GoogleRequest, LoginRequest, MessageResponse, RegisterRequest, ResetPasswordRequest

### Community 4 - "options"
Cohesion: 0.05
Nodes (45): build, serve, test, builder, configurations, defaultConfiguration, options, development (+37 more)

### Community 5 - "StudentTranscriptsComponent"
Cohesion: 0.11
Nodes (5): MatiereBac, ReleveNotes, TypeEvaluation, LigneNote, StudentTranscriptsComponent

### Community 6 - "package.json"
Cohesion: 0.10
Nodes (19): name, private, version, @angular/animations, @angular/cdk, @angular/cli, @angular/compiler, @angular/compiler-cli (+11 more)

### Community 7 - "compilerOptions"
Cohesion: 0.08
Nodes (23): angularCompilerOptions, enableI18nLegacyMessageIdFormat, strictInjectionParameters, strictInputAccessModifiers, strictTemplates, compileOnSave, compilerOptions, declaration (+15 more)

### Community 9 - "home.component.ts"
Cohesion: 0.10
Nodes (9): HeroComponent, HomeComponent, SchoolsPreviewComponent, StatsComponent, StepsComponent, 1.1 Où vit la logique, 1.2 Règles structurantes, 1.3 État existant réutilisé (+1 more)

### Community 10 - "org.springframework.boot.autoconfigure.SpringBootApplication"
Cohesion: 0.10
Nodes (9): ApiGatewayApplication, AuthServiceApplication, CatalogServiceApplication, ConfigServiceApplication, EurekaServiceApplication, ProfileServiceApplication, RecommendationServiceApplication, PfaBackendApplication (+1 more)

### Community 11 - "Masari - Etat reel du projet realise"
Cohesion: 0.18
Nodes (10): Architecture du backend, Avec Docker Compose, Demarrage rapide, Masari - Etat reel du projet realise, Organisation du depot, Points d'attention pour la suite, Presentation, Resume (+2 more)

### Community 15 - "tsconfig.app.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 20 - "EcoleIngenieur"
Cohesion: 0.11
Nodes (17): CatalogueFilter, ComparaisonEcolesResponse, ComparaisonFilieresResponse, CritereAdmissionDto, EcoleDetail, EcoleResume, FiliereAvecFormations, FiliereDetail (+9 more)

### Community 21 - "@angular/core"
Cohesion: 0.06
Nodes (30): AppComponent, routes, adminGuard(), EtatAuth, studentGuard(), authInterceptor(), AuthResponse, GoogleConfig (+22 more)

### Community 22 - "AdminEcolesComponent"
Cohesion: 0.12
Nodes (10): EcoleAdmin, EcoleAdminRequest, AdminEcolesComponent, FormulaireEcole, formulaireVide(), creer(), page(), saisir() (+2 more)

### Community 23 - "io.swagger.v3.oas.annotations.Operation"
Cohesion: 0.09
Nodes (9): StatistiquesUtilisateursDto, EcoleController, FiliereController, SecurityTestPublicController, ReleveNotesController, ResumeAcademiqueDto, IdentiteJwtTest, RecommandationController (+1 more)

### Community 30 - "Filiere.java"
Cohesion: 0.20
Nodes (3): StudentProfile, PonderationUtilisateur, QuestionnaireSubmission

### Community 31 - "4. Files to add when implementing"
Cohesion: 0.08
Nodes (23): 1. Decisions, 2. How it runs, 3. Security tests, 4.10 `deploy/smoke-test.sh`, 4.1 `.github/workflows/ci.yml`, 4.2 `.github/workflows/deploy.yml`, 4.3 `.github/workflows/dast.yml`, 4.4 `.github/scripts/install-tool.sh` (+15 more)

### Community 32 - "org.springframework.context.annotation.Bean"
Cohesion: 0.17
Nodes (4): SecurityConfig, SecurityConfig, SecurityConfig, SecurityConfig

### Community 34 - "Masari – Page d'accueil (Angular 18)"
Cohesion: 0.40
Nodes (4): Connexion Google, Lancer le projet, Masari – Page d'accueil (Angular 18), Structure

### Community 35 - "@angular/common"
Cohesion: 0.09
Nodes (28): url(), CritereComparaison, setup(), setup(), setup(), CatalogFilters, CatalogKind, EcoleDetail (+20 more)

### Community 37 - "Administration des utilisateurs (US33)"
Cohesion: 0.29
Nodes (6): Administration des utilisateurs (US33), Auth service keys, Endpoints, Exemples via la gateway, Garde-fous, Recherche, filtre et pagination

### Community 46 - "QuestionnaireComponent"
Cohesion: 0.07
Nodes (21): minArrayLength(), QuestionnaireComponent, ACTIVITES, ALTERNANCES, APRES_DIPLOME, BUDGETS, DOMAINES, MATIERES (+13 more)

### Community 47 - "TokenService.java"
Cohesion: 0.11
Nodes (6): RefreshToken, RefreshTokenRepository, TokenService, AccessTokenTests, RefreshTokenTests, TokenServiceTest

### Community 48 - "Filiere"
Cohesion: 0.07
Nodes (9): Filiere, FiliereMapper, EcoleService, EcoleSpecifications, FiliereSpecifications, FiliereControllerTest, EcoleServiceTest, EcoleSpecificationsTest (+1 more)

### Community 49 - "ScoreFiliere"
Cohesion: 0.10
Nodes (10): CritereScore, CritereNonEvaluable, MoteurRecommandation, PoidsEffectifs, ScoreFiliere, Resultat, 1.1 Où vit la logique, 1.2 Décisions structurantes (et pourquoi) (+2 more)

### Community 50 - "AdminFiliereDetailComponent"
Cohesion: 0.05
Nodes (27): CritereAdmissionAdminRequest, FiliereAdmin, FiliereAdminDetail, FiliereAdminRequest, FormationAdmin, FormationAdminRequest, ChampErreur, codeErreurAdmin() (+19 more)

### Community 51 - "org.junit.jupiter.api.Test"
Cohesion: 0.05
Nodes (14): ApiGatewayApplicationTests, AuthServiceApplicationTests, SecurityConfigTest, StatistiquesControllerTest, CatalogParcoursIntegrationTest, EcoleAdminControllerTest, PageableFactoryTest, GlobalExceptionHandlerTest (+6 more)

### Community 52 - ".construire"
Cohesion: 0.16
Nodes (10): Contrat questionnaire — version 2, Resultat, SousScoreDomaine, Contraintes, Domaine, Objectifs, SousScoresTest, 2. Contrat canonique du questionnaire (+2 more)

### Community 53 - "catalog-service"
Cohesion: 0.22
Nodes (9): Administration (US30, US34), catalog-service, Configuration, Documentation interactive, Données de démonstration, Démarrage local, Organisation des packages, Stack (+1 more)

### Community 55 - "rag.py"
Cohesion: 0.07
Nodes (23): content_hash(), extract_text(), normalize_filter_value(), split_passages(), _split_sentences(), build_refusal(), build_system_prompt(), format_passages() (+15 more)

### Community 56 - "AdminCatalogueService"
Cohesion: 0.08
Nodes (6): AdminCatalogueService, ADMIN_ROUTES, AdminShellComponent, EnfantTestComponent, HoteTestComponent, Étape 4 — US30 frontend : shell admin et écran écoles

### Community 57 - "eval_utils.py"
Cohesion: 0.11
Nodes (19): get_settings(), Settings, build_retrieval_query(), ChatFilters, ChatHistoryMessage, ChatRequest, evaluate_threshold(), main() (+11 more)

### Community 59 - "TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`"
Cohesion: 0.18
Nodes (8): 10. Hypothèses à valider avec l'équipe, 1. Contexte, 2. Exigences à réaliser, 3. Règles de travail (obligatoires), 4. Modèle de données (déjà créé : lis le code, ne le recrée pas), 6. Bonnes pratiques à respecter, 8. Hors périmètre (ne pas faire), TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`

### Community 60 - "AuthService"
Cohesion: 0.06
Nodes (12): AuthService, ChatbotComponent, ChatMessage, buildHistory(), ChatHistoryMessage, CoachService, CoachSource, CoachStreamHandlers (+4 more)

### Community 61 - "dependencies"
Cohesion: 0.15
Nodes (13): dependencies, @angular/animations, @angular/cdk, @angular/common, @angular/compiler, @angular/core, @angular/forms, @angular/material (+5 more)

### Community 62 - "CategorieMatiere"
Cohesion: 0.14
Nodes (13): CategorieMatiere, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES, MATHEMATIQUES, PHYSIQUE_CHIMIE, SCIENCES_AGRONOMIQUES (+5 more)

### Community 63 - "main.py"
Cohesion: 0.06
Nodes (20): Embedder, OllamaEmbedder, DocumentExtractionError, UnsupportedDocumentType, ChatLLM, LLMMessage, OllamaChatLLM, create_app() (+12 more)

### Community 65 - "tsconfig.spec.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 66 - "Journal des étapes franchies"
Cohesion: 0.16
Nodes (5): QuestionnaireSubmissionRepository, QuestionnaireService, QuestionnaireServiceTest, StatistiquesServiceTest, Journal des étapes franchies

### Community 67 - "ReleveNotesService"
Cohesion: 0.18
Nodes (6): NoteMatiereDto, ReleveNotesDto, NoteMatiere, ReleveNotes, ReleveNotesMapper, ReleveNotesService

### Community 68 - "FiliereBacDto"
Cohesion: 0.17
Nodes (9): CatalogueBacProperties, FiliereProperties, MatiereProperties, CatalogueBacService, NiveauBac, DEUXIEME_BAC, PREMIERE_BAC, FiliereBacDto (+1 more)

### Community 70 - "karma.conf.js"
Cohesion: 0.29
Nodes (3): browserBinary, fs, path

### Community 77 - "VilleCode"
Cohesion: 0.09
Nodes (15): VilleCode, AGADIR, CASABLANCA, EL_JADIDA, FES, KENITRA, MARRAKECH, MEKNES (+7 more)

### Community 78 - "auth.py"
Cohesion: 0.16
Nodes (6): AuthError, get_current_principal(), get_verifier(), JwtVerifier, Principal, require_admin()

### Community 80 - "RecommendationListComponent"
Cohesion: 0.13
Nodes (3): RecommendationListComponent, DomaineCode, GravitePointAttention

### Community 81 - "devDependencies"
Cohesion: 0.11
Nodes (17): devDependencies, @angular/cli, @angular/compiler-cli, @angular-devkit/build-angular, @angular/platform-browser-dynamic, jasmine-core, karma, karma-chrome-launcher (+9 more)

### Community 82 - "3. Découpage pas à pas"
Cohesion: 0.14
Nodes (13): Provider, GOOGLE, LOCAL, 3. Découpage pas à pas, Étape 0 — Cadrage, validation du plan et branche de travail, Étape 10 — US34 frontend : tableau de bord statistiques, Étape 11 — Intégration de bout en bout, documentation et CI, Étape 12 — Durcissement, revue finale et clôture (+5 more)

### Community 84 - "student-transcripts.component.ts"
Cohesion: 0.18
Nodes (7): FiliereBac, NiveauBac, NoteMatiere, ReleveNotesService, ResumeAcademique, ANNEES, CODE_PAR_TYPE_BAC

### Community 85 - "RecommandationControllerTest.java"
Cohesion: 0.17
Nodes (3): StatistiquesCatalogueControllerTest, StudentProfileRepository, CatalogueIndisponibleTest

### Community 86 - "Plan de réalisation du frontend catalogue Masari"
Cohesion: 0.17
Nodes (12): 1. Objectif, 3. Alignement avec le design existant, 5. Contrat d'intégration API, 7. Critères d'acceptation frontend, 8. Ordre conseillé d'implémentation, 9. Références du dépôt, Direction visuelle, Erreurs et états réseau (+4 more)

### Community 87 - "com.fasterxml.jackson.annotation.JsonCreator"
Cohesion: 0.04
Nodes (33): ActiviteCode, ANALYSER, CONSTRUIRE, EXPERIMENTER, ORGANISER, PROGRAMMER, ApresDiplomeCode, EMPLOI (+25 more)

### Community 88 - "org.springframework.http.ProblemDetail"
Cohesion: 0.13
Nodes (3): AuthExceptionHandler, GlobalExceptionHandler, GlobalExceptionHandler

### Community 89 - ".findWithFilieresById"
Cohesion: 0.27
Nodes (3): EcoleAdminRequest, EcoleAdminService, EcoleAdminServiceTest

### Community 90 - "DomaineFiliere"
Cohesion: 0.07
Nodes (15): DomaineFiliere, BIOMEDICAL, CYBER, DATA, DEV, ELECTRIQUE, ENERGIE, GENIE_CIVIL (+7 more)

### Community 91 - "EcoleRepository"
Cohesion: 0.11
Nodes (11): EcoleRepository, AdminCatalogueIntegrationTest, CatalogServiceApplicationTests, EcoleRepositoryTest, FiliereRepositoryTest, StatistiquesCatalogueIntegrationTest, AbstractPostgresTest, CatalogTestData (+3 more)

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
Cohesion: 0.11
Nodes (6): UserDto, AuthResponse, StatutRequest, UserAdminService, Executable, UserAdminServiceTest

### Community 96 - "TokenServiceTest.java"
Cohesion: 0.12
Nodes (3): JwtConfig, RsaKeyProperties, JwksController

### Community 97 - "weight-panel.component.ts"
Cohesion: 0.26
Nodes (7): Ponderation, PonderationDetail, RecommandationResponse, RecommendationService, AxePonderation, DefinitionAxe, Étape 8 — Frontend : modèles et service

### Community 100 - "CategorieMatiereCode"
Cohesion: 0.13
Nodes (12): CategorieMatiereCode, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES, MATHEMATIQUES, PHYSIQUE_CHIMIE, SCIENCES_AGRONOMIQUES (+4 more)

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
Cohesion: 0.06
Nodes (11): PointAttentionDto, GenerateurExplication, Gravite, ATTENTION, BLOQUANT, INFO, PointAttention, PointsAttentionEvaluator (+3 more)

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

### Community 111 - "ResumeAcademiqueDto"
Cohesion: 0.13
Nodes (6): MatiereForteDto, ResumeAcademiqueDto, SousScoreAcademique, Couverture, FamillesFortes, SousScoreAcademiqueTest

### Community 112 - "FiliereAdminControllerTest"
Cohesion: 0.13
Nodes (3): FiliereAdminRequest, FiliereAdminControllerTest, FiliereAdminServiceTest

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
Cohesion: 0.16
Nodes (13): StatistiquesController, EcoleAdminController, FiliereAdminController, FormationAdminController, StatistiquesCatalogueController, SecurityTestAdminController, CatalogueBacController, ProfileController (+5 more)

### Community 125 - "org.springframework.transaction.annotation.Transactional"
Cohesion: 0.08
Nodes (17): CritereAdmissionRequest, FormationAdminRequest, CritereAdmission, Formation, DemandeInvalideException, CritereAdmissionRepository, FiliereRepository, FormationRepository (+9 more)

### Community 126 - "AdminStatistiquesComponent"
Cohesion: 0.11
Nodes (13): AdminStatistiquesComponent, bloc(), element(), normaliser(), texte(), texteDe(), AdminStatistiquesService, RepartitionDomaine (+5 more)

### Community 127 - "RecommandationServiceTest"
Cohesion: 0.15
Nodes (3): FiliereReferenceDto, ReponsesQuestionnaireTest, RecommandationServiceTest

### Community 128 - "RecommandationControllerTest"
Cohesion: 0.12
Nodes (3): PaginationInvalideException, QuestionnaireAbsentException, RecommandationControllerTest

### Community 129 - "7. Découpage pas à pas"
Cohesion: 0.10
Nodes (21): Pondérations, 10. Commandes utiles, 11. Journal d'avancement, 3.1 Axes et poids par défaut, 3.3 Score final et classement, 3.4 Explicabilité (US15), 3. Modèle de score (US15), 6. Évolutions du catalogue (+13 more)

### Community 130 - "PonderationRequest"
Cohesion: 0.12
Nodes (9): PonderationDto, PonderationRequest, RecommandationResponse, PonderationInvalideException, PonderationUtilisateurRepository, PonderationService, RecommandationService, StatistiquesService (+1 more)

### Community 136 - "Features"
Cohesion: 0.25
Nodes (8): Accounts and access (`auth-service`), Administration (`/admin`, `ADMIN` role), Features, Orientation questionnaire (Angular), Recommendations (`recommendation-service`), Scaffolding, School and program catalog (`catalog-service`), Student profile and transcripts (`profile-service`)

### Community 137 - "recommendation.models.ts"
Cohesion: 0.15
Nodes (20): RFC-9457, CODE_QUESTIONNAIRE_ABSENT, ConditionsAcces, CritereNonEvaluable, CritereScore, DerniereSoumission, EcoleRecommandee, FormationRecommandee (+12 more)

### Community 141 - "recommendation-service"
Cohesion: 0.20
Nodes (9): Démarrage local, Logs, Moteur de score, Points d'attention, recommendation-service, Score final et tri, Sous-scores (0–100), Stack (+1 more)

### Community 142 - "ReponsesQuestionnaire"
Cohesion: 0.07
Nodes (27): CritereDto, EcoleDto, FormationDto, ProfilDto, StatutEcoleCode, PRIVE, PUBLIC, AlternanceCode (+19 more)

### Community 145 - "Role"
Cohesion: 0.11
Nodes (8): Role, ADMIN, STUDENT, RoleRequest, StatistiquesService, UserSpecifications, UserSpecificationsTest, Étape 8 — US34 backend : statistiques utilisateurs et catalogue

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
Cohesion: 0.35
Nodes (4): StudentProfileDto, StudentProfileRequest, StudentProfileMapper, StudentProfileService

### Community 150 - "admin-filieres.component.spec.ts"
Cohesion: 0.29
Nodes (8): ecole(), cocher(), creer(), detail(), filiere(), page(), saisir(), stable()

### Community 152 - "conftest.py"
Cohesion: 0.14
Nodes (6): ctx(), FakeLLM, HashingEmbedder, make_settings(), make_token(), rsa_keys()

### Community 153 - "admin-filiere-detail.component.spec.ts"
Cohesion: 0.29
Nodes (7): cocher(), creer(), detail(), formation(), recharger(), saisir(), stable()

### Community 154 - "ProblemDetail"
Cohesion: 0.20
Nodes (9): ProblemDetail, Erreurs (`ProblemDetail`, RFC 9457), Étape 2 — US30 backend : CRUD écoles, Error codes, Questionnaire contract (version 2), Recommendations, Response shape, 7. Stratégie de tests (JUnit Jupiter, obligatoire) (+1 more)

### Community 157 - "Administration — US30, US33, US34"
Cohesion: 0.18
Nodes (10): 0. Décisions à valider (étape 0), 2.2 US33 — Utilisateurs et rôles (`auth-service`), 2.3 US34 — Statistiques (`ADMIN`), 2.4 Codes HTTP et format d'erreur, 2. Contrats d'API, 4. Stratégie de tests, 5. Risques et parades, 6. Commandes utiles (+2 more)

### Community 160 - "MatiereCode"
Cohesion: 0.18
Nodes (8): MatiereCode, CHIMIE, INFORMATIQUE, LANGUES, MATHS, PHYSIQUE, SCIENCES_INGENIEUR, SVT

### Community 161 - "weight-panel.component.spec.ts"
Cohesion: 0.29
Nodes (5): critereNonEvaluable(), derniereSoumission(), ponderation(), ponderationDetail(), recommandationResponse()

### Community 163 - "TypeEvaluation"
Cohesion: 0.22
Nodes (6): TypeEvaluation, CONTROLE_CONTINU, EXAMEN_NATIONAL, EXAMEN_REGIONAL, NoteMatiereRequest, ReleveNotesRequest

### Community 164 - "smoke-test.sh script"
Cohesion: 0.46
Nodes (6): rollback(), remote-deploy.sh script, bad(), check(), ok(), smoke-test.sh script

### Community 165 - "FeignConfigTest"
Cohesion: 0.26
Nodes (3): Configuration, FeignConfig, FeignConfigTest

### Community 167 - "StatistiquesControllerTest"
Cohesion: 0.25
Nodes (5): API, DerniereSoumissionResponse, QuestionnaireSubmissionResponse, StatistiquesRecommandationDto, StatistiquesControllerTest

### Community 168 - "Tests E2E"
Cohesion: 0.29
Nodes (6): Ce que couvre le scénario, Lancer le test, Mise à jour, Options, Prérequis, Tests E2E

### Community 170 - "CatalogueClient"
Cohesion: 0.11
Nodes (8): CatalogueClient, CatalogueClientFallbackFactory, ProfilClient, ProfilClientFallbackFactory, ProfilClient, ResilienceConfig, CatalogueIndisponibleException, SondeCatalogueController

### Community 172 - "DomaineCode"
Cohesion: 0.09
Nodes (14): DomaineCode, BIOMEDICAL, CYBER, DATA, DEV, ELECTRIQUE, ENERGIE, GENIE_CIVIL (+6 more)

### Community 174 - "RecommendationApiError"
Cohesion: 0.29
Nodes (3): corpsProbleme(), extraireChamps(), RecommendationApiError

### Community 175 - "API"
Cohesion: 0.29
Nodes (7): API, Comparaison (RF10), Erreurs, Exemples, Filtres (RF7), combinés en ET, tous optionnels, Pagination et tri, Référentiel pour la recommandation

### Community 176 - "Ce qui a ete realise"
Cohesion: 0.29
Nodes (7): Application Angular, Authentification et autorisations, Catalogue des ecoles et filieres, Ce qui a ete realise, Infrastructure et execution, Profil academique et releves de notes, Questionnaire d'orientation

### Community 177 - "9. Étapes"
Cohesion: 0.29
Nodes (7): 9. Étapes, Étape 0 : prérequis, Étape 4 : filtres, RF7, Étape 5 : comparaison, RF10, Étape 6 : intégration et couverture, Étape 7 : DevOps (CI et conteneur), Étape 8 : clôture

### Community 179 - "5. Contrat d'API (base : `/catalog`)"
Cohesion: 0.33
Nodes (6): 5. Contrat d'API (base : `/catalog`), DTO (des `record` Java, dans le package `dto` ; **ne jamais exposer une entité**), Filtres (RF7), identiques pour `/ecoles` et `/filieres`, combinés en **ET**, tous optionnels, Format des erreurs, Pagination et tri, Règles de la comparaison (RF10)

### Community 183 - "Technologies utilisees"
Cohesion: 0.40
Nodes (5): Backend, DevOps, Frontend, Technologies utilisees, Tests

### Community 185 - "2. Etat actuel du projet"
Cohesion: 0.50
Nodes (4): 2. Etat actuel du projet, A réaliser côté frontend, Déjà disponible, Limites du modèle actuel

### Community 186 - "authGuard"
Cohesion: 0.50
Nodes (4): 6. Structure Angular suggérée, authGuard(), Catalogue dans l'application Angular, Étape 9 — Frontend : écran « Mes recommandations » (US14/US15)

### Community 189 - "Etat d'avancement"
Cohesion: 0.67
Nodes (3): Etat d'avancement, Fonctionnalites disponibles, Fonctionnalites restantes ou inachevees

## Knowledge Gaps
- **141 isolated node(s):** `@angular/animations`, `@angular/compiler`, `tslib`, `zone.js`, `@angular-devkit/build-angular` (+136 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 974 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **72 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Journal des étapes franchies` connect `Journal des étapes franchies` to `org.junit.jupiter.api.extension.ExtendWith`, `User`, `@angular/core`, `AdminEcolesComponent`, `io.swagger.v3.oas.annotations.Operation`, `ProblemDetail`, `FormationAdminControllerTest`, `Administration — US30, US33, US34`, `StatistiquesControllerTest`, `AdminFiliereDetailComponent`, `org.junit.jupiter.api.Test`, `AdminCatalogueService`, `AuthService`, `.findWithFilieresById`, `EcoleRepository`, `UserAdminServiceTest`, `FiliereAdminControllerTest`, `AdminUtilisateursComponent`, `org.springframework.transaction.annotation.Transactional`, `AdminStatistiquesComponent`?**
  _High betweenness centrality (0.276) - this node is a cross-community bridge._
- **What connects `@angular/animations`, `@angular/compiler`, `tslib` to the rest of the system?**
  _141 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `import_document` be split into smaller, more focused modules?**
  _Cohesion score 0.10519480519480519 - nodes in this community are weakly interconnected._
- **Why does `AuthService` connect `AuthService` to `Journal des étapes franchies`, `home.component.ts`, `AdminUtilisateursComponent`, `@angular/core`, `AdminCatalogueService`?**
  _High betweenness centrality (0.113) - this node is a cross-community bridge._
- **Should `org.junit.jupiter.api.extension.ExtendWith` be split into smaller, more focused modules?**
  _Cohesion score 0.10574712643678161 - nodes in this community are weakly interconnected._
- **Why does `ProblemDetail` connect `ProblemDetail` to `7. Découpage pas à pas`, `Journal des étapes franchies`, `weight-panel.component.ts`, `Administration des utilisateurs (US33)`, `StatistiquesControllerTest`, `recommendation.models.ts`, `home.component.ts`, `API`, `3. Découpage pas à pas`, `5. Contrat d'API (base : `/catalog`)`, `5. Contrats d'API`, `catalog-service`, `@angular/core`, `.construire`, `Administration — US30, US33, US34`?**
  _High betweenness centrality (0.053) - this node is a cross-community bridge._
- **Should `UserRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.12233285917496443 - nodes in this community are weakly interconnected._