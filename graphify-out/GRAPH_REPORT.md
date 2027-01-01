# Graph Report - pfa  (2027-01-01)

## Corpus Check
- 457 files · ~223,364 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 80 file(s) not represented in the graph (top: (none) 43, .properties 18, .cmd 9)

## Summary
- 3955 nodes · 12179 edges · 184 communities (118 shown, 66 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 868 edges (avg confidence: 0.88)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `b9c544eb`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- chat
- ingestion.py
- PasswordResetServiceTest
- AuthController
- options
- StudentTranscriptsComponent
- TokenService.java
- compilerOptions
- AuthController.java
- ClientsContratTest
- org.springframework.boot.autoconfigure.SpringBootApplication
- Masari - Etat reel du projet realise
- tsconfig.app.json
- generate-dev-keys.sh
- com.saad:api-gateway
- com.saad:auth-service
- com.saad:pfa-backend
- User
- @angular/core
- AdminEcolesComponent
- RecommandationControllerTest.java
- Filiere.java
- 4. Files to add when implementing
- SecurityConfig
- list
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
- AdminFiliereDetailComponent
- QuestionnaireComponent
- RefreshToken
- AbstractPostgresTest
- org.springframework.data.jpa.domain.Specification
- AdminFilieresComponent
- org.junit.jupiter.api.Test
- .budget
- catalog-service
- ReleveNotesParcoursIntegrationTest
- rag.py
- home.component.ts
- eval_utils.py
- UserRepository
- TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`
- chatbot.component.ts
- dependencies
- authservice/service/StatistiquesService.java
- main.py
- StudentProfileComponent
- tsconfig.spec.json
- AdminCatalogueService
- FormationAdminService
- recommendation.models.ts
- .ecole
- karma.conf.js
- com.nimbusds.jose.jwk.RSAKey
- ReleveNotesService
- FiliereBacDto
- .construire
- Ponderation
- FeignConfigTest
- test_recommendations_greetings.py
- Masari DevOps guide
- QuestionnaireControllerTest.java
- Plan de réalisation du frontend catalogue Masari
- ReponsesQuestionnaire
- org.springframework.http.ProblemDetail
- EcoleDetail
- StatistiquesCatalogueDto
- .depuis
- coach-format.ts
- admin_e2e.py
- UserAdminServiceTest
- TokenServiceTest.java
- org.springframework.context.annotation.Configuration
- Journal des étapes franchies
- QdrantVectorStore
- Features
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
- FiliereAdminControllerTest
- 1. Comptes et accès
- 3. Profil et questionnaire
- 4. Recommandation
- AuthService
- .calculer
- install-tool.sh
- coach-ia
- MoteurRecommandationTest
- RecommendationListComponent
- FormationAdminServiceTest
- AdminStatistiquesComponent
- RecommandationServiceTest
- RecommandationControllerTest
- PonderationRequest
- AuthControllerAdminTest
- ReleveNotesService.java
- admin-catalogue.service.ts
- CatalogueClientFallbackFactoryTest.java
- ReleveNotesControllerTest
- .rechercher
- QuestionnaireControllerTest
- PointsAttentionEvaluatorTest
- MetierCode
- ErreurMetierException
- GenerateurExplication
- DomaineCode
- org.springframework.transaction.annotation.Transactional
- PasswordResetMailer
- Masari — Engineering school orientation platform
- Azure deployment with Terraform — runbook
- Ce qui a ete realise
- recommendation-list.component.spec.ts
- org.springframework.context.annotation.Bean
- weight-panel.component.ts
- conftest.py
- WeightPanelComponent
- 5. Contrats d'API
- 4. Parcours et écrans
- lombok.RequiredArgsConstructor
- Administration — US30, US33, US34
- ProblemDetail
- devDependencies
- FormationAdminControllerTest
- 7. Découpage pas à pas
- ProfileControllerTest
- CatalogComparisonComponent
- smoke-test.sh script
- API
- AdminCatalogueIntegrationTest
- CoherenceQuestionnaire
- Tests E2E
- CatalogDetailComponent
- 9. Étapes
- Technologies utilisees
- StudentProfileService
- instant
- student-transcripts.component.ts
- RecommendationApiError
- 2. Etat actuel du projet
- authGuard
- StatistiquesControllerTest
- Local development
- GoogleSignInButtonComponent
- Etat d'avancement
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
- `1.2 Règles structurantes` --references--> `ProblemDetail`  [INFERRED]
  README_ADMINISTRATION.md → frontend/src/app/recommendation/recommendation.models.ts

## Import Cycles
- None detected.

## Communities (184 total, 66 thin omitted)

### Community 0 - "chat"
Cohesion: 0.11
Nodes (36): chat(), import_document(), make_pdf(), parse_sse(), reindex_document(), sse_sources(), stream_text(), auth() (+28 more)

### Community 1 - "ingestion.py"
Cohesion: 0.12
Nodes (7): content_hash(), DocumentExtractionError, extract_text(), split_passages(), _split_sentences(), UnsupportedDocumentType, utc_now_iso()

### Community 3 - "AuthController"
Cohesion: 0.15
Nodes (7): AuthController, ForgotPasswordRequest, GoogleRequest, LoginRequest, MessageResponse, RegisterRequest, ResetPasswordRequest

### Community 4 - "options"
Cohesion: 0.05
Nodes (45): build, serve, test, builder, configurations, defaultConfiguration, options, development (+37 more)

### Community 5 - "StudentTranscriptsComponent"
Cohesion: 0.11
Nodes (5): MatiereBac, ReleveNotes, TypeEvaluation, LigneNote, StudentTranscriptsComponent

### Community 7 - "compilerOptions"
Cohesion: 0.08
Nodes (23): angularCompilerOptions, enableI18nLegacyMessageIdFormat, strictInjectionParameters, strictInputAccessModifiers, strictTemplates, compileOnSave, compilerOptions, declaration (+15 more)

### Community 8 - "AuthController.java"
Cohesion: 0.12
Nodes (5): UserMapper, Provider, GOOGLE, LOCAL, Étape 6 — US33 backend : gestion des utilisateurs et des rôles

### Community 10 - "org.springframework.boot.autoconfigure.SpringBootApplication"
Cohesion: 0.10
Nodes (9): ApiGatewayApplication, AuthServiceApplication, CatalogServiceApplication, ConfigServiceApplication, EurekaServiceApplication, ProfileServiceApplication, RecommendationServiceApplication, PfaBackendApplication (+1 more)

### Community 11 - "Masari - Etat reel du projet realise"
Cohesion: 0.18
Nodes (10): Architecture du backend, Avec Docker Compose, Demarrage rapide, Masari - Etat reel du projet realise, Organisation du depot, Points d'attention pour la suite, Presentation, Resume (+2 more)

### Community 15 - "tsconfig.app.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 20 - "User"
Cohesion: 0.23
Nodes (3): PasswordResetToken, User, AccessTokenTests

### Community 21 - "@angular/core"
Cohesion: 0.04
Nodes (42): name, private, version, EnfantTestComponent, HoteTestComponent, AppComponent, DashboardTestComponent, routes (+34 more)

### Community 22 - "AdminEcolesComponent"
Cohesion: 0.12
Nodes (7): EcoleAdmin, AdminEcolesComponent, formulaireVide(), creer(), page(), saisir(), stable()

### Community 23 - "RecommandationControllerTest.java"
Cohesion: 0.05
Nodes (32): CategorieMatiereCode, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES, MATHEMATIQUES, PHYSIQUE_CHIMIE, SCIENCES_AGRONOMIQUES (+24 more)

### Community 30 - "Filiere.java"
Cohesion: 0.16
Nodes (5): CritereAdmission, CritereAdmissionRepository, StudentProfile, PonderationUtilisateur, QuestionnaireSubmission

### Community 31 - "4. Files to add when implementing"
Cohesion: 0.08
Nodes (23): 1. Decisions, 2. How it runs, 3. Security tests, 4.10 `deploy/smoke-test.sh`, 4.1 `.github/workflows/ci.yml`, 4.2 `.github/workflows/deploy.yml`, 4.3 `.github/workflows/dast.yml`, 4.4 `.github/scripts/install-tool.sh` (+15 more)

### Community 32 - "SecurityConfig"
Cohesion: 0.20
Nodes (3): SecurityConfig, SecurityConfig, SecurityConfig

### Community 33 - "list"
Cohesion: 0.08
Nodes (31): CritereAdmissionDto, FiliereAvecFormations, FormationDto, DomaineFiliere, BIOMEDICAL, CYBER, DATA, DEV (+23 more)

### Community 34 - "Masari – Page d'accueil (Angular 18)"
Cohesion: 0.40
Nodes (4): Connexion Google, Lancer le projet, Masari – Page d'accueil (Angular 18), Structure

### Community 35 - "io.swagger.v3.oas.annotations.Operation"
Cohesion: 0.11
Nodes (5): SecurityTestPublicController, ReleveNotesController, ReleveNotesDto, ResumeAcademiqueDto, IdentiteJwtTest

### Community 37 - "3. Découpage pas à pas"
Cohesion: 0.22
Nodes (9): 3. Découpage pas à pas, Étape 0 — Cadrage, validation du plan et branche de travail, Étape 10 — US34 frontend : tableau de bord statistiques, Étape 11 — Intégration de bout en bout, documentation et CI, Étape 12 — Durcissement, revue finale et clôture, Étape 1 — Socle sécurité de `catalog-service`, Étape 5 — US30 frontend : filières, formations et admissions, Étape 7 — US33 frontend : écran utilisateurs et rôles (+1 more)

### Community 45 - "AdminFiliereDetailComponent"
Cohesion: 0.07
Nodes (20): FiliereAdminDetail, FormationAdmin, ChampErreur, codeErreurAdmin(), CorpsProbleme, messageErreurAdmin(), MESSAGES_CODE, messagesChamps() (+12 more)

### Community 46 - "QuestionnaireComponent"
Cohesion: 0.07
Nodes (21): minArrayLength(), QuestionnaireComponent, ACTIVITES, ALTERNANCES, APRES_DIPLOME, BUDGETS, DOMAINES, MATIERES (+13 more)

### Community 47 - "RefreshToken"
Cohesion: 0.29
Nodes (3): RefreshToken, RefreshTokenTests, TokenServiceTest

### Community 48 - "AbstractPostgresTest"
Cohesion: 0.17
Nodes (3): DockerDisponibleCondition, AbstractPostgresTest, DockerDisponibleCondition

### Community 49 - "org.springframework.data.jpa.domain.Specification"
Cohesion: 0.12
Nodes (4): EcoleSpecifications, FiliereSpecifications, EcoleSpecificationsTest, FiliereSpecificationsTest

### Community 50 - "AdminFilieresComponent"
Cohesion: 0.09
Nodes (17): FiliereAdmin, FiliereAdminRequest, ecole(), AdminFilieresComponent, FormulaireFiliere, formulaireVide(), cocher(), creer() (+9 more)

### Community 51 - "org.junit.jupiter.api.Test"
Cohesion: 0.04
Nodes (15): ApiGatewayApplicationTests, AuthServiceApplicationTests, SecurityConfigTest, CatalogParcoursIntegrationTest, SecurityConfigTest, EcoleAdminControllerTest, GlobalExceptionHandlerTest, ConfigServiceApplicationTests (+7 more)

### Community 53 - "catalog-service"
Cohesion: 0.17
Nodes (9): Administration (US30, US34), catalog-service, Configuration, Documentation interactive, Données de démonstration, Démarrage local, Organisation des packages, Stack (+1 more)

### Community 54 - "ReleveNotesParcoursIntegrationTest"
Cohesion: 0.19
Nodes (3): ReleveNotesRepository, ReleveNotesParcoursIntegrationTest, ReleveNotesServiceTest

### Community 55 - "rag.py"
Cohesion: 0.07
Nodes (34): normalize_filter_value(), ChatLLM, LLMMessage, build_refusal(), build_system_prompt(), _format_list(), _format_number(), format_passages() (+26 more)

### Community 56 - "home.component.ts"
Cohesion: 0.14
Nodes (4): HeroComponent, HomeComponent, SchoolsPreviewComponent, StepsComponent

### Community 57 - "eval_utils.py"
Cohesion: 0.09
Nodes (20): get_settings(), Settings, build_chat_llm(), OllamaChatLLM, OpenRouterChatLLM, build_retrieval_query(), evaluate_threshold(), main() (+12 more)

### Community 58 - "UserRepository"
Cohesion: 0.24
Nodes (4): PasswordResetTokenRepository, UserRepository, PasswordResetService, Étape 8 — US34 backend : statistiques utilisateurs et catalogue

### Community 59 - "TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`"
Cohesion: 0.14
Nodes (14): 10. Hypothèses à valider avec l'équipe, 1. Contexte, 2. Exigences à réaliser, 3. Règles de travail (obligatoires), 4. Modèle de données (déjà créé : lis le code, ne le recrée pas), 5. Contrat d'API (base : `/catalog`), 6. Bonnes pratiques à respecter, 8. Hors périmètre (ne pas faire) (+6 more)

### Community 60 - "chatbot.component.ts"
Cohesion: 0.12
Nodes (10): ChatbotComponent, ChatMessage, buildHistory(), ChatHistoryMessage, CoachService, CoachSource, CoachStreamHandlers, errorMessage() (+2 more)

### Community 61 - "dependencies"
Cohesion: 0.15
Nodes (13): dependencies, @angular/animations, @angular/cdk, @angular/common, @angular/compiler, @angular/core, @angular/forms, @angular/material (+5 more)

### Community 62 - "authservice/service/StatistiquesService.java"
Cohesion: 0.25
Nodes (3): StatistiquesUtilisateursDto, StatistiquesService, StatistiquesService

### Community 63 - "main.py"
Cohesion: 0.06
Nodes (20): AuthError, get_current_principal(), get_verifier(), JwtVerifier, Principal, require_admin(), Embedder, OllamaEmbedder (+12 more)

### Community 65 - "tsconfig.spec.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 67 - "FormationAdminService"
Cohesion: 0.25
Nodes (3): FormationAdminRequest, FormationAdminService, Étape 3 — US30 backend : filières, formations et critères d'admission

### Community 68 - "recommendation.models.ts"
Cohesion: 0.16
Nodes (17): RFC-9457, CODE_QUESTIONNAIRE_ABSENT, ConditionsAcces, CritereNonEvaluable, CritereScore, DerniereSoumission, EcoleRecommandee, FormationRecommandee (+9 more)

### Community 69 - ".ecole"
Cohesion: 0.07
Nodes (6): ComparaisonInvalideException, FiliereMapper, EcoleMapperTest, FiliereMapperTest, ComparaisonServiceTest, FiliereServiceTest

### Community 70 - "karma.conf.js"
Cohesion: 0.29
Nodes (3): browserBinary, fs, path

### Community 78 - "ReleveNotesService"
Cohesion: 0.16
Nodes (6): NoteMatiereRequest, ReleveNotesRequest, NoteMatiere, ReleveNotes, ReleveNotesMapper, ReleveNotesService

### Community 79 - "FiliereBacDto"
Cohesion: 0.11
Nodes (14): CatalogueBacProperties, FiliereProperties, MatiereProperties, CatalogueBacService, NiveauBac, DEUXIEME_BAC, PREMIERE_BAC, TypeEvaluation (+6 more)

### Community 80 - ".construire"
Cohesion: 0.18
Nodes (8): Contrat questionnaire — version 2, Resultat, SousScoreDomaine, Domaine, Objectifs, ReponsesTestBuilder, 2. Contrat canonique du questionnaire, 3.2 Sous-scores (0–100)

### Community 83 - "test_recommendations_greetings.py"
Cohesion: 0.12
Nodes (14): QuestionnaireAbsentError, RecommendationAccessError, RecommendationClient, RecommendationProvider, RecommendationResult, RecommendationUnavailableError, FakeRecommendationProvider, test_empty_recommendations_do_not_call_llm() (+6 more)

### Community 84 - "Masari DevOps guide"
Cohesion: 0.20
Nodes (10): Automatic and manual deployment, Automatic deployment, CI/CD at a glance, CI checks, Manual redeploy or rollback, Masari DevOps guide, OWASP ZAP, Prometheus and Grafana (+2 more)

### Community 85 - "QuestionnaireControllerTest.java"
Cohesion: 0.14
Nodes (6): StatistiquesCatalogueControllerTest, StatistiquesCatalogueIntegrationTest, ProfileServiceApplicationTests, DerniereSoumissionResponse, StatistiquesControllerTest, CatalogueIndisponibleTest

### Community 86 - "Plan de réalisation du frontend catalogue Masari"
Cohesion: 0.17
Nodes (12): 1. Objectif, 3. Alignement avec le design existant, 5. Contrat d'intégration API, 7. Critères d'acceptation frontend, 8. Ordre conseillé d'implémentation, 9. Références du dépôt, Direction visuelle, Erreurs et états réseau (+4 more)

### Community 87 - "ReponsesQuestionnaire"
Cohesion: 0.03
Nodes (60): ActiviteCode, ANALYSER, CONSTRUIRE, EXPERIMENTER, ORGANISER, PROGRAMMER, AlternanceCode, NON (+52 more)

### Community 88 - "org.springframework.http.ProblemDetail"
Cohesion: 0.11
Nodes (5): AuthExceptionHandler, GlobalExceptionHandler, CatalogueClientFallbackFactory, CatalogueIndisponibleException, GlobalExceptionHandler

### Community 89 - "EcoleDetail"
Cohesion: 0.12
Nodes (6): ComparaisonEcolesResponse, EcoleAdminRequest, EcoleDetail, EcoleMapper, EcoleAdminService, EcoleAdminServiceTest

### Community 90 - "StatistiquesCatalogueDto"
Cohesion: 0.11
Nodes (6): RepartitionDomaine, RepartitionVille, StatistiquesCatalogueDto, RepartitionVille, RepartitionDomaine, StatistiquesCatalogueServiceTest

### Community 91 - ".depuis"
Cohesion: 0.12
Nodes (4): PageableFactory, ParametreInvalideException, PageableFactoryTest, CatalogueFilterTest

### Community 93 - "coach-format.ts"
Cohesion: 0.33
Nodes (5): CoachAnswerPipe, escapeHtml(), ESCAPES, formatCoachAnswer(), inline()

### Community 94 - "admin_e2e.py"
Cohesion: 0.09
Nodes (10): ClientApi, code_probleme(), corps_route(), est_date_iso(), main(), parser_arguments(), prefixes_docker(), psql() (+2 more)

### Community 95 - "UserAdminServiceTest"
Cohesion: 0.10
Nodes (10): UserDto, Role, ADMIN, STUDENT, AuthResponse, RoleRequest, StatutRequest, UserAdminService (+2 more)

### Community 98 - "Journal des étapes franchies"
Cohesion: 0.09
Nodes (11): AdminDocumentsComponent, AdminRagService, DocumentRag, DocumentRagUpload, ADMIN_ROUTES, AdminShellComponent, adminGuard(), EtatAuth (+3 more)

### Community 100 - "Features"
Cohesion: 0.22
Nodes (9): Accounts and access (`auth-service`), Administration (`/admin`, `ADMIN` role), AI orientation coach (`coach-ia`), Features, Orientation questionnaire (Angular), Recommendations (`recommendation-service`), Scaffolding, School and program catalog (`catalog-service`) (+1 more)

### Community 101 - "Coach IA — service RAG (Masari)"
Cohesion: 0.22
Nodes (9): Authentification et rôles, Coach IA — service RAG (Masari), Démarrage avec Docker Compose, Ingestion et réindexation : détails, Périmètre, Structure, Tests, Variables d'environnement (+1 more)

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

### Community 112 - "FiliereAdminControllerTest"
Cohesion: 0.09
Nodes (6): FiliereAdminRequest, ConflitCatalogueException, DemandeInvalideException, FiliereAdminService, FiliereAdminControllerTest, FiliereAdminServiceTest

### Community 113 - "1. Comptes et accès"
Cohesion: 0.40
Nodes (5): 1. Comptes et accès, US01 – S'inscrire, US02 – Se connecter, US03 – Accès protégé par rôle, US04 – Réinitialiser le mot de passe

### Community 114 - "3. Profil et questionnaire"
Cohesion: 0.40
Nodes (5): 3. Profil et questionnaire, US10 – Gérer mon profil, US11 – Remplir le questionnaire d'orientation, US12 – Sauvegarder et reprendre le questionnaire, US13 – Modifier mes réponses

### Community 115 - "4. Recommandation"
Cohesion: 0.40
Nodes (5): 4. Recommandation, US14 – Obtenir une liste classée de filières, US15 – Comprendre le score de compatibilité, US16 – Voir conditions d'accès et points d'attention, US17 – Ajuster les pondérations

### Community 116 - "AuthService"
Cohesion: 0.04
Nodes (22): Forme des réponses à typer côté Angular, Page, AdminUtilisateursComponent, Confirmation, FiltreRole, bouton(), choisirRole(), configurer() (+14 more)

### Community 117 - ".calculer"
Cohesion: 0.17
Nodes (4): Resultat, SousScoreAlternance, Alternance, SousScoresTest

### Community 123 - "MoteurRecommandationTest"
Cohesion: 0.12
Nodes (9): CritereNonEvaluable, MoteurRecommandation, PoidsEffectifs, ScoreFiliere, MoteurRecommandationTest, 1.1 Où vit la logique, 1.2 Décisions structurantes (et pourquoi), 1. Décisions d'architecture (+1 more)

### Community 124 - "RecommendationListComponent"
Cohesion: 0.13
Nodes (3): RecommendationListComponent, DomaineCode, GravitePointAttention

### Community 126 - "AdminStatistiquesComponent"
Cohesion: 0.09
Nodes (14): AdminStatistiquesComponent, LigneRepartition, bloc(), element(), normaliser(), texte(), texteDe(), AdminStatistiquesService (+6 more)

### Community 127 - "RecommandationServiceTest"
Cohesion: 0.12
Nodes (5): CatalogueClient, FiliereReferenceDto, ReponsesQuestionnaireTest, SondeCatalogueController, RecommandationServiceTest

### Community 128 - "RecommandationControllerTest"
Cohesion: 0.11
Nodes (4): PaginationInvalideException, QuestionnaireAbsentException, RecommandationService, RecommandationControllerTest

### Community 130 - "PonderationRequest"
Cohesion: 0.15
Nodes (3): PonderationRequest, PonderationService, PonderationServiceTest

### Community 132 - "ReleveNotesService.java"
Cohesion: 0.12
Nodes (13): CategorieMatiere, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES, MATHEMATIQUES, PHYSIQUE_CHIMIE, SCIENCES_AGRONOMIQUES (+5 more)

### Community 133 - "admin-catalogue.service.ts"
Cohesion: 0.06
Nodes (32): CritereAdmissionAdminRequest, EcoleAdminRequest, FormationAdminRequest, FormulaireEcole, formation(), CritereComparaison, setup(), setup() (+24 more)

### Community 138 - "QuestionnaireControllerTest"
Cohesion: 0.09
Nodes (5): QuestionnaireSubmissionRepository, QuestionnaireService, QuestionnaireControllerTest, QuestionnaireServiceTest, StatistiquesServiceTest

### Community 140 - "MetierCode"
Cohesion: 0.15
Nodes (10): MetierCode, CIVIL, CYBER, DATA_SCIENTIST, DEVELOPPEUR, ENERGIE, INCONNU, INDUSTRIEL (+2 more)

### Community 142 - "GenerateurExplication"
Cohesion: 0.08
Nodes (10): PointAttentionDto, GenerateurExplication, Gravite, ATTENTION, BLOQUANT, INFO, PointAttention, PointsAttentionEvaluator (+2 more)

### Community 143 - "DomaineCode"
Cohesion: 0.09
Nodes (14): DomaineCode, BIOMEDICAL, CYBER, DATA, DEV, ELECTRIQUE, ENERGIE, GENIE_CIVIL (+6 more)

### Community 144 - "org.springframework.transaction.annotation.Transactional"
Cohesion: 0.10
Nodes (13): EcoleController, FiliereController, CatalogueFilter, ComparaisonFilieresResponse, EcoleResume, FiliereDetail, FiliereResume, ComparaisonService (+5 more)

### Community 146 - "Masari — Engineering school orientation platform"
Cohesion: 0.15
Nodes (13): API overview, Architecture, Configuration, End-to-end administration (stack requise), Getting started (Docker), Knowledge graph, Masari — Engineering school orientation platform, Password reset, end to end (+5 more)

### Community 147 - "Azure deployment with Terraform — runbook"
Cohesion: 0.12
Nodes (17): 0. Prerequisites, 10. Day-2 operations, 1. Repository files, 2. Prepare the deploy SSH key, 3. Configure and apply Terraform, 4. Point DNS at the VM, 5. Prepare the VM, 6. Configure GitHub (+9 more)

### Community 148 - "Ce qui a ete realise"
Cohesion: 0.29
Nodes (7): Application Angular, Authentification et autorisations, Catalogue des ecoles et filieres, Ce qui a ete realise, Infrastructure et execution, Profil academique et releves de notes, Questionnaire d'orientation

### Community 149 - "recommendation-list.component.spec.ts"
Cohesion: 0.27
Nodes (9): url(), element(), setup(), text(), critereScore(), ecoleRecommandee(), formationRecommandee(), pointAttention() (+1 more)

### Community 151 - "weight-panel.component.ts"
Cohesion: 0.26
Nodes (7): Ponderation, PonderationDetail, RecommandationResponse, RecommendationService, AxePonderation, DefinitionAxe, Étape 8 — Frontend : modèles et service

### Community 152 - "conftest.py"
Cohesion: 0.12
Nodes (6): ctx(), FakeLLM, HashingEmbedder, make_settings(), make_token(), rsa_keys()

### Community 153 - "WeightPanelComponent"
Cohesion: 0.17
Nodes (3): extrairePoids(), sommePoids(), WeightPanelComponent

### Community 154 - "5. Contrats d'API"
Cohesion: 0.40
Nodes (5): 5.1 Existant, à faire évoluer, 5.2 Pondérations (US17), 5.3 Classement (US14 / US15 / US16), 5.4 Erreurs, 5. Contrats d'API

### Community 155 - "4. Parcours et écrans"
Cohesion: 0.33
Nodes (6): 4. Parcours et écrans, A. Catalogue des écoles, B. Catalogue des filières, C. Fiche école, D. Fiche filière, E. Comparaison

### Community 156 - "lombok.RequiredArgsConstructor"
Cohesion: 0.16
Nodes (15): StatistiquesController, EcoleAdminController, FiliereAdminController, FormationAdminController, StatistiquesCatalogueController, StatistiquesCatalogueService, SecurityTestAdminController, CatalogueBacController (+7 more)

### Community 157 - "Administration — US30, US33, US34"
Cohesion: 0.13
Nodes (14): 0. Décisions à valider (étape 0), 1.1 Où vit la logique, 1.2 Règles structurantes, 1. Décisions d'architecture, 2.1 US30 — Administration du catalogue (`catalog-service`), 2.2 US33 — Utilisateurs et rôles (`auth-service`), 2.3 US34 — Statistiques (`ADMIN`), 2.4 Codes HTTP et format d'erreur (+6 more)

### Community 158 - "ProblemDetail"
Cohesion: 0.15
Nodes (12): ProblemDetail, API, Comparaison (RF10), Erreurs, Exemples, Filtres (RF7), combinés en ET, tous optionnels, Pagination et tri, Référentiel pour la recommandation (+4 more)

### Community 159 - "devDependencies"
Cohesion: 0.11
Nodes (17): devDependencies, @angular/cli, @angular/compiler-cli, @angular-devkit/build-angular, @angular/platform-browser-dynamic, jasmine-core, karma, karma-chrome-launcher (+9 more)

### Community 161 - "7. Découpage pas à pas"
Cohesion: 0.05
Nodes (38): conditionsAcces(), Conditions d'accès, Configuration, Démarrage local, Logs, Moteur de score, Points d'attention, Pondérations (+30 more)

### Community 164 - "smoke-test.sh script"
Cohesion: 0.46
Nodes (6): rollback(), remote-deploy.sh script, bad(), check(), ok(), smoke-test.sh script

### Community 165 - "API"
Cohesion: 0.33
Nodes (6): API, `GET /health`, `POST /admin/documents/import` — rôle `ADMIN`, `POST /admin/documents/reindex` — rôle `ADMIN`, `POST /chat` — utilisateur authentifié, Prompt système et garde-fous

### Community 168 - "Tests E2E"
Cohesion: 0.29
Nodes (6): Ce que couvre le scénario, Lancer le test, Mise à jour, Options, Prérequis, Tests E2E

### Community 170 - "9. Étapes"
Cohesion: 0.33
Nodes (6): 9. Étapes, Étape 0 : prérequis, Étape 4 : filtres, RF7, Étape 6 : intégration et couverture, Étape 7 : DevOps (CI et conteneur), Étape 8 : clôture

### Community 171 - "Technologies utilisees"
Cohesion: 0.40
Nodes (5): Backend, DevOps, Frontend, Technologies utilisees, Tests

### Community 172 - "StudentProfileService"
Cohesion: 0.35
Nodes (4): StudentProfileDto, StudentProfileRequest, StudentProfileMapper, StudentProfileService

### Community 173 - "instant"
Cohesion: 0.10
Nodes (7): StatistiquesServiceTest, EcoleServiceTest, StudentProfileRepository, API, QuestionnaireSubmissionResponse, StatistiquesRecommandationDto, PonderationUtilisateurRepository

### Community 174 - "student-transcripts.component.ts"
Cohesion: 0.08
Nodes (14): fr, NavbarComponent, FiliereBac, NiveauBac, NoteMatiere, ReleveNotesService, ResumeAcademique, ChampProfil (+6 more)

### Community 175 - "RecommendationApiError"
Cohesion: 0.29
Nodes (3): corpsProbleme(), extraireChamps(), RecommendationApiError

### Community 177 - "2. Etat actuel du projet"
Cohesion: 0.50
Nodes (4): 2. Etat actuel du projet, A réaliser côté frontend, Déjà disponible, Limites du modèle actuel

### Community 178 - "authGuard"
Cohesion: 0.50
Nodes (4): 6. Structure Angular suggérée, authGuard(), Catalogue dans l'application Angular, Étape 9 — Frontend : écran « Mes recommandations » (US14/US15)

### Community 180 - "Local development"
Cohesion: 0.50
Nodes (4): Backend, Frontend, Infrastructure, Local development

### Community 182 - "Etat d'avancement"
Cohesion: 0.67
Nodes (3): Etat d'avancement, Fonctionnalites disponibles, Fonctionnalites restantes ou inachevees

### Community 188 - "Administration des utilisateurs (US33)"
Cohesion: 0.29
Nodes (6): Administration des utilisateurs (US33), Auth service keys, Endpoints, Exemples via la gateway, Garde-fous, Recherche, filtre et pagination

## Knowledge Gaps
- **141 isolated node(s):** `@angular/animations`, `@angular/compiler`, `tslib`, `zone.js`, `@angular-devkit/build-angular` (+136 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1012 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **66 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Journal des étapes franchies` connect `Journal des étapes franchies` to `AuthController`, `QuestionnaireControllerTest`, `AdminEcolesComponent`, `lombok.RequiredArgsConstructor`, `Administration — US30, US33, US34`, `ProblemDetail`, `FormationAdminControllerTest`, `AdminCatalogueIntegrationTest`, `AdminFiliereDetailComponent`, `instant`, `AdminFilieresComponent`, `org.junit.jupiter.api.Test`, `authservice/service/StatistiquesService.java`, `AdminCatalogueService`, `EcoleDetail`, `StatistiquesCatalogueDto`, `UserAdminServiceTest`, `FiliereAdminControllerTest`, `AuthService`, `FormationAdminServiceTest`, `AdminStatistiquesComponent`?**
  _High betweenness centrality (0.292) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `EcoleIngenieur` (e.g. with `.filiere()` and `10. Hypothèses à valider avec l'équipe`) actually correct?**
  _`EcoleIngenieur` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `@angular/animations`, `@angular/compiler`, `tslib` to the rest of the system?**
  _141 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `chat` be split into smaller, more focused modules?**
  _Cohesion score 0.10584415584415584 - nodes in this community are weakly interconnected._
- **Why does `AuthService` connect `AuthService` to `Journal des étapes franchies`, `AdminCatalogueService`, `student-transcripts.component.ts`, `@angular/core`, `home.component.ts`, `chatbot.component.ts`?**
  _High betweenness centrality (0.098) - this node is a cross-community bridge._
- **Should `ingestion.py` be split into smaller, more focused modules?**
  _Cohesion score 0.12333333333333334 - nodes in this community are weakly interconnected._
- **Why does `studentGuard()` connect `Journal des étapes franchies` to `@angular/core`?**
  _High betweenness centrality (0.053) - this node is a cross-community bridge._