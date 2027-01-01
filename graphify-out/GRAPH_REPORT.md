# Graph Report - pfa  (2027-01-01)

## Corpus Check
- 456 files · ~221,676 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 80 file(s) not represented in the graph (top: (none) 43, .properties 18, .cmd 9)

## Summary
- 3943 nodes · 12164 edges · 183 communities (113 shown, 70 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 867 edges (avg confidence: 0.88)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `4a05abec`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- chat
- ingestion.py
- UserRepository
- AuthController
- options
- StudentTranscriptsComponent
- package.json
- compilerOptions
- AuthController.java
- catalog-testing.ts
- org.springframework.boot.autoconfigure.SpringBootApplication
- Masari - Etat reel du projet realise
- tsconfig.app.json
- generate-dev-keys.sh
- com.saad:api-gateway
- com.saad:auth-service
- com.saad:pfa-backend
- VilleCode
- @angular/core
- messageErreurAdmin
- bigdecimal
- Filiere.java
- 4. Files to add when implementing
- org.springframework.context.annotation.Bean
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
- User
- catalogservice/support/DockerDisponibleCondition.java
- Filiere
- AdminFilieresComponent
- org.junit.jupiter.api.Test
- .construire
- API
- ReleveNotesServiceTest
- rag.py
- .evaluerContraintes
- eval_utils.py
- lombok.RequiredArgsConstructor
- TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`
- chatbot.component.ts
- dependencies
- Journal des étapes franchies
- main.py
- StudentProfileComponent
- tsconfig.spec.json
- AdminCatalogueService
- .depuis
- recommendation.models.ts
- .ecole
- karma.conf.js
- org.springframework.web.bind.annotation.GetMapping
- ReleveNotes
- ReleveNotesService
- .depart
- Ponderation
- QuestionnaireService
- RecommendationClient
- test_health_docs.py
- RecommandationControllerTest.java
- Plan de réalisation du frontend catalogue Masari
- com.fasterxml.jackson.annotation.JsonCreator
- org.springframework.http.ProblemDetail
- org.springframework.transaction.annotation.Transactional
- EcoleRepository
- StatutEcole
- ClientsContratTest.java
- .calculer
- admin_e2e.py
- UserAdminServiceTest
- TokenServiceTest.java
- EcoleAdminControllerTest
- admin.routes.ts
- QdrantVectorStore
- EcoleIngenieur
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
- FiliereAdminService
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
- ReponsesQuestionnaireTest.java
- PonderationRequest
- AuthControllerAdminTest
- ReleveNotesService.java
- admin-catalogue.service.ts
- QuestionnaireField
- ReponsesQuestionnaire.java
- ReleveNotesControllerTest
- questionnaire.config.ts
- QuestionnaireControllerTest
- PointsAttentionEvaluatorTest
- MetierCode
- UserDto
- RecommandationServiceTest.java
- DomaineCode
- EcoleControllerTest
- uuid
- Masari — Engineering school orientation platform
- Azure deployment with Terraform — runbook
- questionnaire.component.ts
- recommendation-list.component.spec.ts
- RecommandationService
- recommendation-list.component.ts
- conftest.py
- WeightPanelComponent
- 5. Contrats d'API
- 7. Découpage pas à pas
- ReleveNotesController.java
- Administration — US30, US33, US34
- ProblemDetail
- devDependencies
- FormationAdminControllerTest
- Recommandations d'orientation — US14 à US17
- ProfileControllerTest
- CatalogComparisonComponent
- smoke-test.sh script
- IdentiteJwtTest
- AdminCatalogueIntegrationTest.java
- CoherenceQuestionnaire
- Tests E2E
- CatalogDetailComponent
- org.springframework.boot.test.context.SpringBootTest
- CatalogueBacProperties
- StudentProfileService
- Role
- NavbarComponent
- RecommendationApiError
- scripts
- StatistiquesCatalogueControllerTest
- authGuard
- RegisterComponent
- GoogleSignInButtonComponent
- SecurityConfigTest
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

## Communities (183 total, 70 thin omitted)

### Community 0 - "chat"
Cohesion: 0.12
Nodes (36): RecommendationResult, chat(), import_document(), parse_sse(), reindex_document(), sse_sources(), stream_text(), auth() (+28 more)

### Community 1 - "ingestion.py"
Cohesion: 0.10
Nodes (13): content_hash(), DocumentExtractionError, extract_text(), split_passages(), _split_sentences(), UnsupportedDocumentType, get_coach(), import_document() (+5 more)

### Community 2 - "UserRepository"
Cohesion: 0.15
Nodes (5): PasswordResetTokenRepository, UserRepository, PasswordResetMailer, PasswordResetService, PasswordResetServiceTest

### Community 3 - "AuthController"
Cohesion: 0.17
Nodes (6): AuthController, GoogleRequest, LoginRequest, MessageResponse, RegisterRequest, ResetPasswordRequest

### Community 4 - "options"
Cohesion: 0.05
Nodes (45): build, serve, test, builder, configurations, defaultConfiguration, options, development (+37 more)

### Community 5 - "StudentTranscriptsComponent"
Cohesion: 0.07
Nodes (12): FiliereBac, MatiereBac, NiveauBac, NoteMatiere, ReleveNotes, ReleveNotesService, ResumeAcademique, TypeEvaluation (+4 more)

### Community 6 - "package.json"
Cohesion: 0.11
Nodes (17): name, private, version, @angular/animations, @angular/cli, @angular/compiler, @angular/compiler-cli, @angular-devkit/build-angular (+9 more)

### Community 7 - "compilerOptions"
Cohesion: 0.08
Nodes (23): angularCompilerOptions, enableI18nLegacyMessageIdFormat, strictInjectionParameters, strictInputAccessModifiers, strictTemplates, compileOnSave, compilerOptions, declaration (+15 more)

### Community 8 - "AuthController.java"
Cohesion: 0.11
Nodes (6): UserMapper, Provider, GOOGLE, LOCAL, ErreurMetierException, Étape 6 — US33 backend : gestion des utilisateurs et des rôles

### Community 9 - "catalog-testing.ts"
Cohesion: 0.12
Nodes (20): CritereAdmissionAdminRequest, cocher(), creer(), detail(), formation(), recharger(), saisir(), stable() (+12 more)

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
Cohesion: 0.10
Nodes (14): VilleCode, AGADIR, CASABLANCA, EL_JADIDA, FES, KENITRA, MARRAKECH, MEKNES (+6 more)

### Community 21 - "@angular/core"
Cohesion: 0.04
Nodes (37): AppComponent, DashboardTestComponent, routes, adminGuard(), EtatAuth, studentGuard(), authInterceptor(), AuthResponse (+29 more)

### Community 22 - "messageErreurAdmin"
Cohesion: 0.09
Nodes (16): EcoleAdmin, EcoleAdminRequest, AdminEcolesComponent, FormulaireEcole, formulaireVide(), creer(), page(), saisir() (+8 more)

### Community 23 - "bigdecimal"
Cohesion: 0.07
Nodes (26): CategorieMatiereCode, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES, MATHEMATIQUES, PHYSIQUE_CHIMIE, SCIENCES_AGRONOMIQUES (+18 more)

### Community 30 - "Filiere.java"
Cohesion: 0.17
Nodes (3): StudentProfile, PonderationUtilisateur, QuestionnaireSubmission

### Community 31 - "4. Files to add when implementing"
Cohesion: 0.08
Nodes (23): 1. Decisions, 2. How it runs, 3. Security tests, 4.10 `deploy/smoke-test.sh`, 4.1 `.github/workflows/ci.yml`, 4.2 `.github/workflows/deploy.yml`, 4.3 `.github/workflows/dast.yml`, 4.4 `.github/scripts/install-tool.sh` (+15 more)

### Community 32 - "org.springframework.context.annotation.Bean"
Cohesion: 0.12
Nodes (6): SecurityConfig, OpenApiConfig, SecurityConfig, OpenApiConfig, SecurityConfig, SecurityConfig

### Community 33 - "list"
Cohesion: 0.10
Nodes (23): StatistiquesServiceTest, ComparaisonEcolesResponse, ComparaisonFilieresResponse, EcoleDetail, EcoleResume, FiliereAvecFormations, FiliereDetail, FiliereResume (+15 more)

### Community 34 - "Masari – Page d'accueil (Angular 18)"
Cohesion: 0.40
Nodes (4): Connexion Google, Lancer le projet, Masari – Page d'accueil (Angular 18), Structure

### Community 37 - "3. Découpage pas à pas"
Cohesion: 0.20
Nodes (10): 3. Découpage pas à pas, Étape 0 — Cadrage, validation du plan et branche de travail, Étape 10 — US34 frontend : tableau de bord statistiques, Étape 11 — Intégration de bout en bout, documentation et CI, Étape 12 — Durcissement, revue finale et clôture, Étape 1 — Socle sécurité de `catalog-service`, Étape 3 — US30 backend : filières, formations et critères d'admission, Étape 5 — US30 frontend : filières, formations et admissions (+2 more)

### Community 45 - "AdminFiliereDetailComponent"
Cohesion: 0.11
Nodes (8): FormationAdmin, FormationAdminRequest, AdminFiliereDetailComponent, critereVide(), formationVide(), FormulaireCritere, FormulaireFormation, MATIERES_SUGGESTIONS

### Community 47 - "User"
Cohesion: 0.11
Nodes (8): PasswordResetToken, RefreshToken, User, RefreshTokenRepository, TokenService, AccessTokenTests, RefreshTokenTests, TokenServiceTest

### Community 49 - "Filiere"
Cohesion: 0.17
Nodes (4): Filiere, FiliereMapper, FiliereSpecifications, FiliereSpecificationsTest

### Community 50 - "AdminFilieresComponent"
Cohesion: 0.10
Nodes (15): FiliereAdmin, FiliereAdminDetail, FiliereAdminRequest, ecole(), AdminFilieresComponent, FormulaireFiliere, formulaireVide(), cocher() (+7 more)

### Community 51 - "org.junit.jupiter.api.Test"
Cohesion: 0.05
Nodes (7): SecurityConfigTest, CatalogParcoursIntegrationTest, FiliereAdminControllerTest, PageableFactoryTest, GlobalExceptionHandlerTest, StudentProfileServiceTest, SecurityConfigTest

### Community 52 - ".construire"
Cohesion: 0.37
Nodes (4): Contrat questionnaire — version 2, Contraintes, 2. Contrat canonique du questionnaire, Étape 2 — Questionnaire typé et versionné (socle US15)

### Community 53 - "API"
Cohesion: 0.11
Nodes (15): Administration (US30, US34), API, catalog-service, Configuration, Documentation interactive, Données de démonstration, Démarrage local, Erreurs (+7 more)

### Community 55 - "rag.py"
Cohesion: 0.07
Nodes (33): normalize_filter_value(), LLMMessage, build_refusal(), build_system_prompt(), _format_list(), _format_number(), format_passages(), format_recommendation_answer() (+25 more)

### Community 57 - "eval_utils.py"
Cohesion: 0.14
Nodes (17): get_settings(), Settings, build_retrieval_query(), evaluate_threshold(), main(), source_list(), build_service(), ingest_fixtures() (+9 more)

### Community 58 - "lombok.RequiredArgsConstructor"
Cohesion: 0.30
Nodes (11): StatistiquesController, StatistiquesService, EcoleAdminController, FiliereAdminController, StatistiquesCatalogueController, SecurityTestAdminController, CatalogueBacController, ProfileController (+3 more)

### Community 59 - "TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`"
Cohesion: 0.13
Nodes (15): 10. Hypothèses à valider avec l'équipe, 1. Contexte, 2. Exigences à réaliser, 3. Règles de travail (obligatoires), 4. Modèle de données (déjà créé : lis le code, ne le recrée pas), 6. Bonnes pratiques à respecter, 8. Hors périmètre (ne pas faire), 9. Étapes (+7 more)

### Community 60 - "chatbot.component.ts"
Cohesion: 0.09
Nodes (15): ChatbotComponent, ChatMessage, CoachAnswerPipe, escapeHtml(), ESCAPES, formatCoachAnswer(), inline(), buildHistory() (+7 more)

### Community 61 - "dependencies"
Cohesion: 0.15
Nodes (13): dependencies, @angular/animations, @angular/cdk, @angular/common, @angular/compiler, @angular/core, @angular/forms, @angular/material (+5 more)

### Community 62 - "Journal des étapes franchies"
Cohesion: 0.18
Nodes (6): PonderationUtilisateurRepository, QuestionnaireSubmissionRepository, StatistiquesService, StatistiquesServiceTest, 7. Journal d'avancement, Journal des étapes franchies

### Community 63 - "main.py"
Cohesion: 0.05
Nodes (19): AuthError, get_current_principal(), get_verifier(), JwtVerifier, Principal, require_admin(), Embedder, OllamaEmbedder (+11 more)

### Community 65 - "tsconfig.spec.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 68 - "recommendation.models.ts"
Cohesion: 0.16
Nodes (17): RFC-9457, CODE_QUESTIONNAIRE_ABSENT, ConditionsAcces, CritereNonEvaluable, CritereScore, DerniereSoumission, EcoleRecommandee, FormationRecommandee (+9 more)

### Community 69 - ".ecole"
Cohesion: 0.08
Nodes (5): ComparaisonInvalideException, ComparaisonService, EcoleMapperTest, FiliereMapperTest, ComparaisonServiceTest

### Community 70 - "karma.conf.js"
Cohesion: 0.29
Nodes (3): browserBinary, fs, path

### Community 77 - "org.springframework.web.bind.annotation.GetMapping"
Cohesion: 0.13
Nodes (6): JwksController, EcoleController, FiliereController, SecurityTestPublicController, RecommandationController, Étape 3 : lecture, RF6, RF8, RF9

### Community 78 - "ReleveNotes"
Cohesion: 0.22
Nodes (5): NoteMatiereDto, ReleveNotesDto, NoteMatiere, ReleveNotes, ReleveNotesMapper

### Community 79 - "ReleveNotesService"
Cohesion: 0.18
Nodes (7): CatalogueBacService, NiveauBac, DEUXIEME_BAC, PREMIERE_BAC, FiliereBacDto, MatiereBacDto, ReleveNotesService

### Community 80 - ".depart"
Cohesion: 0.23
Nodes (5): Resultat, SousScoreDomaine, Domaine, ReponsesTestBuilder, 3.2 Sous-scores (0–100)

### Community 81 - "Ponderation"
Cohesion: 0.18
Nodes (3): PoidsEffectifs, Ponderation, PonderationTest

### Community 83 - "RecommendationClient"
Cohesion: 0.13
Nodes (7): QuestionnaireAbsentError, RecommendationAccessError, RecommendationClient, RecommendationUnavailableError, test_recommendation_client_maps_errors(), test_recommendation_client_maps_responses_and_forwards_token(), handler()

### Community 86 - "Plan de réalisation du frontend catalogue Masari"
Cohesion: 0.09
Nodes (22): 1. Objectif, 2. Etat actuel du projet, 3. Alignement avec le design existant, 4. Parcours et écrans, 5. Contrat d'intégration API, 7. Critères d'acceptation frontend, 8. Ordre conseillé d'implémentation, 9. Références du dépôt (+14 more)

### Community 87 - "com.fasterxml.jackson.annotation.JsonCreator"
Cohesion: 0.06
Nodes (28): ActiviteCode, ANALYSER, CONSTRUIRE, EXPERIMENTER, ORGANISER, PROGRAMMER, AlternanceCode, NON (+20 more)

### Community 88 - "org.springframework.http.ProblemDetail"
Cohesion: 0.12
Nodes (4): AuthExceptionHandler, GlobalExceptionHandler, GlobalExceptionHandler, PonderationInvalideException

### Community 89 - "org.springframework.transaction.annotation.Transactional"
Cohesion: 0.16
Nodes (5): EcoleAdminRequest, ConflitCatalogueException, EcoleMapper, EcoleAdminService, EcoleAdminServiceTest

### Community 90 - "EcoleRepository"
Cohesion: 0.09
Nodes (11): RepartitionDomaine, RepartitionVille, StatistiquesCatalogueDto, EcoleRepository, RepartitionVille, FiliereRepository, RepartitionDomaine, FormationRepository (+3 more)

### Community 91 - "StatutEcole"
Cohesion: 0.15
Nodes (10): PageableFactory, StatutEcole, PRIVE, PUBLIC, ParametreInvalideException, CatalogServiceApplicationTests, EcoleRepositoryTest, FiliereRepositoryTest (+2 more)

### Community 92 - "ClientsContratTest.java"
Cohesion: 0.06
Nodes (5): Configuration, FeignConfig, ClientsContratTest, StubClient, FeignConfigTest

### Community 93 - ".calculer"
Cohesion: 0.19
Nodes (3): Resultat, SousScoreObjectifs, Objectifs

### Community 94 - "admin_e2e.py"
Cohesion: 0.09
Nodes (10): ClientApi, code_probleme(), corps_route(), est_date_iso(), main(), parser_arguments(), prefixes_docker(), psql() (+2 more)

### Community 98 - "admin.routes.ts"
Cohesion: 0.10
Nodes (8): AdminDocumentsComponent, AdminRagService, DocumentRag, DocumentRagUpload, ADMIN_ROUTES, AdminShellComponent, EnfantTestComponent, HoteTestComponent

### Community 100 - "EcoleIngenieur"
Cohesion: 0.25
Nodes (4): EcoleIngenieur, EcoleService, EcoleSpecifications, EcoleSpecificationsTest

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

### Community 112 - "FiliereAdminService"
Cohesion: 0.19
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

### Community 117 - ".calculer"
Cohesion: 0.16
Nodes (4): Resultat, SousScoreAlternance, Alternance, SousScoresTest

### Community 124 - "RecommendationListComponent"
Cohesion: 0.13
Nodes (3): RecommendationListComponent, DomaineCode, GravitePointAttention

### Community 125 - "FormationAdminService.java"
Cohesion: 0.10
Nodes (10): CritereAdmissionDto, CritereAdmissionRequest, FormationAdminRequest, FormationDto, CritereAdmission, Formation, DemandeInvalideException, CritereAdmissionRepository (+2 more)

### Community 126 - "AdminStatistiquesComponent"
Cohesion: 0.08
Nodes (17): AdminStatistiquesComponent, LigneRepartition, bloc(), element(), normaliser(), texte(), texteDe(), AdminStatistiquesService (+9 more)

### Community 128 - "RecommandationControllerTest"
Cohesion: 0.13
Nodes (3): PaginationInvalideException, QuestionnaireAbsentException, RecommandationControllerTest

### Community 130 - "PonderationRequest"
Cohesion: 0.16
Nodes (3): PonderationRequest, PonderationService, PonderationServiceTest

### Community 132 - "ReleveNotesService.java"
Cohesion: 0.08
Nodes (20): CategorieMatiere, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES, MATHEMATIQUES, PHYSIQUE_CHIMIE, SCIENCES_AGRONOMIQUES (+12 more)

### Community 133 - "admin-catalogue.service.ts"
Cohesion: 0.08
Nodes (15): CritereComparaison, CatalogListComponent, CatalogFilters, CatalogKind, CritereAdmission, EcoleDetail, EcoleResume, FiliereAvecFormations (+7 more)

### Community 137 - "questionnaire.config.ts"
Cohesion: 0.12
Nodes (16): ACTIVITES, ALTERNANCES, APRES_DIPLOME, BUDGETS, DOMAINES, MATIERES, METIERS, NIVEAUX (+8 more)

### Community 140 - "MetierCode"
Cohesion: 0.08
Nodes (19): MetierCode, CIVIL, CYBER, DATA_SCIENTIST, DEVELOPPEUR, ENERGIE, INCONNU, INDUSTRIEL (+11 more)

### Community 141 - "UserDto"
Cohesion: 0.19
Nodes (3): UserDto, AuthResponse, StatutRequest

### Community 142 - "RecommandationServiceTest.java"
Cohesion: 0.08
Nodes (20): EcoleDto, FiliereReferenceDto, FormationDto, ProfilDto, ConditionsAccesDto, FormationRecommandeeDto, PointAttentionDto, PonderationDto (+12 more)

### Community 143 - "DomaineCode"
Cohesion: 0.07
Nodes (13): DomaineCode, BIOMEDICAL, CYBER, DATA, DEV, ELECTRIQUE, ENERGIE, GENIE_CIVIL (+5 more)

### Community 144 - "EcoleControllerTest"
Cohesion: 0.08
Nodes (7): CatalogueFilter, FiliereService, EcoleControllerTest, FiliereControllerTest, EcoleServiceTest, FiliereServiceTest, Étape 1 — Catalogue : domaines, alternance, endpoint de référence

### Community 145 - "uuid"
Cohesion: 0.22
Nodes (5): API, DerniereSoumissionResponse, QuestionnaireSubmissionResponse, StatistiquesRecommandationDto, StatistiquesControllerTest

### Community 146 - "Masari — Engineering school orientation platform"
Cohesion: 0.08
Nodes (25): Accounts and access (`auth-service`), Administration (`/admin`, `ADMIN` role), API overview, Architecture, Backend, Configuration, End-to-end administration (stack requise), Features (+17 more)

### Community 147 - "Azure deployment with Terraform — runbook"
Cohesion: 0.11
Nodes (17): 0. Prerequisites, 10. Day-2 operations, 1. Repository files, 2. Prepare the deploy SSH key, 3. Configure and apply Terraform, 4. Point DNS at the VM, 5. Prepare the VM, 6. Configure GitHub (+9 more)

### Community 148 - "questionnaire.component.ts"
Cohesion: 0.16
Nodes (7): minArrayLength(), QUESTIONNAIRE_STEPS, QuestionnaireDraft, QuestionnaireService, @angular/cdk, @angular/material, @angular/platform-browser

### Community 149 - "recommendation-list.component.spec.ts"
Cohesion: 0.19
Nodes (12): url(), element(), setup(), text(), conditionsAcces(), critereScore(), ecoleRecommandee(), formationRecommandee() (+4 more)

### Community 150 - "RecommandationService"
Cohesion: 0.08
Nodes (9): CatalogueClient, CatalogueClientFallbackFactory, ProfilClient, ProfilClientFallbackFactory, ProfilClient, ResilienceConfig, CatalogueIndisponibleException, RecommandationService (+1 more)

### Community 151 - "recommendation-list.component.ts"
Cohesion: 0.27
Nodes (7): Ponderation, PonderationDetail, RecommandationResponse, RecommendationService, AxePonderation, DefinitionAxe, Étape 8 — Frontend : modèles et service

### Community 152 - "conftest.py"
Cohesion: 0.10
Nodes (11): ctx(), FakeLLM, HashingEmbedder, make_pdf(), make_settings(), make_token(), rsa_keys(), test_import_accepts_txt_and_pdf() (+3 more)

### Community 153 - "WeightPanelComponent"
Cohesion: 0.17
Nodes (3): extrairePoids(), sommePoids(), WeightPanelComponent

### Community 154 - "5. Contrats d'API"
Cohesion: 0.40
Nodes (5): 5.1 Existant, à faire évoluer, 5.2 Pondérations (US17), 5.3 Classement (US14 / US15 / US16), 5.4 Erreurs, 5. Contrats d'API

### Community 155 - "7. Découpage pas à pas"
Cohesion: 0.15
Nodes (11): CritereNonEvaluable, 7. Découpage pas à pas, Étape 0 — Cadrage et gel du contrat, Étape 10 — Frontend : panneau de pondérations (US17), Étape 11 — Frontend : conditions d'accès, points d'attention, boucle questionnaire, Étape 12 — Durcissement, documentation, vérification de bout en bout, Étape 3 — Clients Feign catalogue et profil, Étape 4 — Moteur de score (US15) (+3 more)

### Community 157 - "Administration — US30, US33, US34"
Cohesion: 0.14
Nodes (13): 0. Décisions à valider (étape 0), 1.1 Où vit la logique, 1.2 Règles structurantes, 1. Décisions d'architecture, 2.1 US30 — Administration du catalogue (`catalog-service`), 2.2 US33 — Utilisateurs et rôles (`auth-service`), 2.3 US34 — Statistiques (`ADMIN`), 2.4 Codes HTTP et format d'erreur (+5 more)

### Community 158 - "ProblemDetail"
Cohesion: 0.17
Nodes (11): ProblemDetail, Erreurs (`ProblemDetail`, RFC 9457), Étape 2 — US30 backend : CRUD écoles, 5. Contrat d'API (base : `/catalog`), 7. Stratégie de tests (JUnit Jupiter, obligatoire), DTO (des `record` Java, dans le package `dto` ; **ne jamais exposer une entité**), Filtres (RF7), identiques pour `/ecoles` et `/filieres`, combinés en **ET**, tous optionnels, Format des erreurs (+3 more)

### Community 159 - "devDependencies"
Cohesion: 0.18
Nodes (11): devDependencies, @angular/cli, @angular/compiler-cli, @angular-devkit/build-angular, @angular/platform-browser-dynamic, jasmine-core, karma, karma-chrome-launcher (+3 more)

### Community 161 - "Recommandations d'orientation — US14 à US17"
Cohesion: 0.07
Nodes (28): Démarrage local, Logs, Moteur de score, Points d'attention, Pondérations, recommendation-service, Score final et tri, Sous-scores (0–100) (+20 more)

### Community 164 - "smoke-test.sh script"
Cohesion: 0.46
Nodes (6): rollback(), remote-deploy.sh script, bad(), check(), ok(), smoke-test.sh script

### Community 168 - "Tests E2E"
Cohesion: 0.29
Nodes (6): Ce que couvre le scénario, Lancer le test, Mise à jour, Options, Prérequis, Tests E2E

### Community 170 - "org.springframework.boot.test.context.SpringBootTest"
Cohesion: 0.07
Nodes (13): ApiGatewayApplicationTests, AuthServiceApplicationTests, StatistiquesCatalogueIntegrationTest, ConfigServiceApplicationTests, EurekaServiceApplicationTests, StudentProfileRepository, ProfileParcoursIntegrationTest, ProfileServiceApplicationTests (+5 more)

### Community 171 - "CatalogueBacProperties"
Cohesion: 0.60
Nodes (3): CatalogueBacProperties, FiliereProperties, MatiereProperties

### Community 172 - "StudentProfileService"
Cohesion: 0.27
Nodes (4): StudentProfileDto, StudentProfileRequest, StudentProfileMapper, StudentProfileService

### Community 173 - "Role"
Cohesion: 0.09
Nodes (8): StatistiquesUtilisateursDto, Role, ADMIN, STUDENT, RoleRequest, UserSpecifications, UserSpecificationsTest, Étape 8 — US34 backend : statistiques utilisateurs et catalogue

### Community 175 - "RecommendationApiError"
Cohesion: 0.29
Nodes (3): corpsProbleme(), extraireChamps(), RecommendationApiError

### Community 176 - "scripts"
Cohesion: 0.33
Nodes (6): scripts, build, ng, start, test, watch

### Community 178 - "authGuard"
Cohesion: 0.50
Nodes (4): 6. Structure Angular suggérée, authGuard(), Catalogue dans l'application Angular, Étape 9 — Frontend : écran « Mes recommandations » (US14/US15)

### Community 188 - "Administration des utilisateurs (US33)"
Cohesion: 0.29
Nodes (6): Administration des utilisateurs (US33), Auth service keys, Endpoints, Exemples via la gateway, Garde-fous, Recherche, filtre et pagination

## Knowledge Gaps
- **141 isolated node(s):** `@angular/animations`, `@angular/compiler`, `tslib`, `zone.js`, `@angular-devkit/build-angular` (+136 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1007 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **70 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Journal des étapes franchies` connect `Journal des étapes franchies` to `AuthController`, `UserDto`, `uuid`, `@angular/core`, `messageErreurAdmin`, `ProblemDetail`, `FormationAdminControllerTest`, `AdminCatalogueIntegrationTest.java`, `org.springframework.boot.test.context.SpringBootTest`, `AdminFiliereDetailComponent`, `Role`, `AdminFilieresComponent`, `org.junit.jupiter.api.Test`, `AdminCatalogueService`, `org.springframework.transaction.annotation.Transactional`, `EcoleRepository`, `EcoleAdminControllerTest`, `admin.routes.ts`, `FiliereAdminService`, `AdminUtilisateursComponent`, `FormationAdminService.java`, `AdminStatistiquesComponent`?**
  _High betweenness centrality (0.287) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `EcoleIngenieur` (e.g. with `.filiere()` and `10. Hypothèses à valider avec l'équipe`) actually correct?**
  _`EcoleIngenieur` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `@angular/animations`, `@angular/compiler`, `tslib` to the rest of the system?**
  _141 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `chat` be split into smaller, more focused modules?**
  _Cohesion score 0.12406015037593984 - nodes in this community are weakly interconnected._
- **Why does `AuthService` connect `@angular/core` to `AdminCatalogueService`, `AdminUtilisateursComponent`, `Journal des étapes franchies`, `chatbot.component.ts`?**
  _High betweenness centrality (0.097) - this node is a cross-community bridge._
- **Should `ingestion.py` be split into smaller, more focused modules?**
  _Cohesion score 0.10483870967741936 - nodes in this community are weakly interconnected._
- **Why does `ProblemDetail` connect `ProblemDetail` to `Recommandations d'orientation — US14 à US17`, `recommendation.models.ts`, `AuthController.java`, `uuid`, `.construire`, `API`, `@angular/core`, `recommendation-list.component.ts`, `5. Contrats d'API`, `Administration des utilisateurs (US33)`, `Administration — US30, US33, US34`, `Journal des étapes franchies`?**
  _High betweenness centrality (0.058) - this node is a cross-community bridge._