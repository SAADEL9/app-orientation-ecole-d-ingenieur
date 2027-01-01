# Graph Report - pfa  (2027-01-01)

## Corpus Check
- 455 files · ~220,593 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 80 file(s) not represented in the graph (top: (none) 43, .properties 18, .cmd 9)

## Summary
- 3941 nodes · 12162 edges · 182 communities (118 shown, 64 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 867 edges (avg confidence: 0.88)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `b9643ccb`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- chat
- create_app
- PasswordResetServiceTest
- AuthController
- options
- StudentTranscriptsComponent
- package.json
- compilerOptions
- AuthController.java
- CategorieMatiereCode
- org.springframework.boot.autoconfigure.SpringBootApplication
- Masari - Etat reel du projet realise
- tsconfig.app.json
- generate-dev-keys.sh
- com.saad:api-gateway
- com.saad:auth-service
- com.saad:pfa-backend
- VilleCode
- AuthService
- AdminEcolesComponent
- RecommandationServiceTest.java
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
- AbstractPostgresTest
- home.component.ts
- admin-catalogue.service.ts
- org.junit.jupiter.api.Test
- .construire
- API
- ReleveNotesParcoursIntegrationTest
- CoachService
- ReponsesQuestionnaire
- eval_utils.py
- lombok.RequiredArgsConstructor
- TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`
- auth.service.ts
- dependencies
- authservice/service/StatistiquesServiceTest.java
- rag.py
- StudentProfileComponent
- tsconfig.spec.json
- AdminCatalogueService
- .depuis
- recommendation-testing.ts
- .ecole
- karma.conf.js
- org.springframework.web.bind.annotation.GetMapping
- ReleveNotes
- FiliereBacDto
- prompts.py
- ReleveNotesService
- Journal des étapes franchies
- FeignConfigTest
- test_health_docs.py
- AuthControllerAdminTest.java
- Plan de réalisation du frontend catalogue Masari
- com.fasterxml.jackson.annotation.JsonCreator
- org.springframework.http.ProblemDetail
- .findWithFilieresById
- org.springframework.transaction.annotation.Transactional
- CatalogParcoursIntegrationTest.java
- ClientsContratTest
- UserRepository
- admin_e2e.py
- UserAdminServiceTest
- TokenServiceTest.java
- EcoleAdminControllerTest
- app.routes.ts
- QdrantVectorStore
- EcoleIngenieur
- Coach IA — service RAG (Masari)
- 5. Coach IA
- 8. Infrastructure et qualité
- User stories – Plateforme d'orientation vers les écoles d'ingénieurs
- Document fictif — EFIT, filière Génie Logiciel
- Ponderation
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
- FormationAdminServiceTest
- AdminStatistiquesComponent
- RecommandationServiceTest
- RecommandationControllerTest
- CatalogListComponent
- PonderationRequest
- AuthControllerAdminTest
- ReleveNotesService.java
- @angular/core
- ReponsesQuestionnaire.java
- ReleveNotesControllerTest
- TypeBacCode
- QuestionnaireControllerTest
- PointsAttentionEvaluatorTest
- MetierCode
- ReleveNotesDto
- FiliereReferenceDto
- DomaineCode
- optional
- RecommandationControllerTest.java
- Masari — Engineering school orientation platform
- Azure deployment with Terraform — runbook
- MatiereCode
- ProfilDto
- recommendation-list.component.ts
- conftest.py
- WeightPanelComponent
- Recommandations d'orientation — US14 à US17
- 7. Découpage pas à pas
- ReleveNotesController.java
- ProblemDetail
- Features
- MoteurRecommandationTest.java
- FormationAdminControllerTest
- recommendation-service
- CatalogComparisonComponent
- smoke-test.sh script
- IdentiteJwtTest
- AdminCatalogueIntegrationTest
- .alternance
- Tests E2E
- CatalogDetailComponent
- ProfileParcoursIntegrationTest
- CatalogueBacProperties
- StudentProfile
- Role
- recommendation.models.ts
- StatistiquesCatalogueControllerTest
- 9. Étapes
- google-sign-in-button.component.ts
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

## Communities (182 total, 64 thin omitted)

### Community 0 - "chat"
Cohesion: 0.11
Nodes (39): RecommendationResult, chat(), import_document(), parse_sse(), reindex_document(), sse_sources(), stream_text(), auth() (+31 more)

### Community 1 - "create_app"
Cohesion: 0.07
Nodes (19): OllamaEmbedder, content_hash(), DocumentExtractionError, extract_text(), normalize_filter_value(), split_passages(), _split_sentences(), UnsupportedDocumentType (+11 more)

### Community 3 - "AuthController"
Cohesion: 0.13
Nodes (6): AuthController, UserDto, AuthResponse, MessageResponse, RegisterRequest, ResetPasswordRequest

### Community 4 - "options"
Cohesion: 0.05
Nodes (45): build, serve, test, builder, configurations, defaultConfiguration, options, development (+37 more)

### Community 5 - "StudentTranscriptsComponent"
Cohesion: 0.07
Nodes (12): FiliereBac, MatiereBac, NiveauBac, NoteMatiere, ReleveNotes, ReleveNotesService, ResumeAcademique, TypeEvaluation (+4 more)

### Community 6 - "package.json"
Cohesion: 0.06
Nodes (27): name, private, scripts, build, ng, start, test, watch (+19 more)

### Community 7 - "compilerOptions"
Cohesion: 0.08
Nodes (23): angularCompilerOptions, enableI18nLegacyMessageIdFormat, strictInjectionParameters, strictInputAccessModifiers, strictTemplates, compileOnSave, compilerOptions, declaration (+15 more)

### Community 9 - "CategorieMatiereCode"
Cohesion: 0.17
Nodes (11): CategorieMatiereCode, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES, MATHEMATIQUES, PHYSIQUE_CHIMIE, SCIENCES_AGRONOMIQUES (+3 more)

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
Cohesion: 0.12
Nodes (13): VilleCode, AGADIR, CASABLANCA, EL_JADIDA, FES, KENITRA, MARRAKECH, MEKNES (+5 more)

### Community 21 - "AuthService"
Cohesion: 0.04
Nodes (15): AppComponent, routes, authInterceptor(), AuthService, ProfileComponent, FooterComponent, fr, NavbarComponent (+7 more)

### Community 22 - "AdminEcolesComponent"
Cohesion: 0.12
Nodes (10): EcoleAdmin, EcoleAdminRequest, AdminEcolesComponent, FormulaireEcole, formulaireVide(), creer(), page(), saisir() (+2 more)

### Community 23 - "RecommandationServiceTest.java"
Cohesion: 0.14
Nodes (7): EcoleDto, MatiereForteDto, MoyenneCategorieDto, ResumeAcademiqueDto, StatutEcoleCode, PRIVE, PUBLIC

### Community 30 - "Filiere.java"
Cohesion: 0.22
Nodes (3): CritereAdmission, Formation, PonderationUtilisateur

### Community 31 - "4. Files to add when implementing"
Cohesion: 0.08
Nodes (23): 1. Decisions, 2. How it runs, 3. Security tests, 4.10 `deploy/smoke-test.sh`, 4.1 `.github/workflows/ci.yml`, 4.2 `.github/workflows/deploy.yml`, 4.3 `.github/workflows/dast.yml`, 4.4 `.github/scripts/install-tool.sh` (+15 more)

### Community 32 - "org.springframework.context.annotation.Bean"
Cohesion: 0.12
Nodes (7): SecurityConfig, OpenApiConfig, SecurityConfig, OpenApiConfig, SecurityConfig, ResilienceConfig, SecurityConfig

### Community 33 - "list"
Cohesion: 0.09
Nodes (26): StatistiquesServiceTest, ComparaisonEcolesResponse, ComparaisonFilieresResponse, CritereAdmissionDto, EcoleDetail, EcoleResume, FiliereAvecFormations, FiliereDetail (+18 more)

### Community 34 - "Masari – Page d'accueil (Angular 18)"
Cohesion: 0.40
Nodes (4): Connexion Google, Lancer le projet, Masari – Page d'accueil (Angular 18), Structure

### Community 35 - "io.swagger.v3.oas.annotations.Operation"
Cohesion: 0.15
Nodes (4): FormationAdminController, PonderationController, QuestionnaireController, RecommandationController

### Community 37 - "3. Découpage pas à pas"
Cohesion: 0.13
Nodes (14): Provider, GOOGLE, LOCAL, 3. Découpage pas à pas, Étape 0 — Cadrage, validation du plan et branche de travail, Étape 10 — US34 frontend : tableau de bord statistiques, Étape 11 — Intégration de bout en bout, documentation et CI, Étape 12 — Durcissement, revue finale et clôture (+6 more)

### Community 45 - "AdminFiliereDetailComponent"
Cohesion: 0.12
Nodes (5): FormationAdmin, AdminFiliereDetailComponent, critereVide(), formationVide(), CritereAdmission

### Community 46 - "QuestionnaireComponent"
Cohesion: 0.07
Nodes (21): minArrayLength(), QuestionnaireComponent, ACTIVITES, ALTERNANCES, APRES_DIPLOME, BUDGETS, DOMAINES, MATIERES (+13 more)

### Community 47 - "User"
Cohesion: 0.15
Nodes (6): RefreshToken, User, TokenService, AccessTokenTests, RefreshTokenTests, TokenServiceTest

### Community 48 - "AbstractPostgresTest"
Cohesion: 0.17
Nodes (3): DockerDisponibleCondition, AbstractPostgresTest, DockerDisponibleCondition

### Community 49 - "home.component.ts"
Cohesion: 0.12
Nodes (6): HeroComponent, HomeComponent, SchoolsPreviewComponent, StatsComponent, StepsComponent, 1.3 État existant réutilisé

### Community 50 - "admin-catalogue.service.ts"
Cohesion: 0.05
Nodes (37): CritereAdmissionAdminRequest, FiliereAdmin, FiliereAdminDetail, FiliereAdminRequest, FormationAdminRequest, AdminDocumentsComponent, ecole(), ChampErreur (+29 more)

### Community 51 - "org.junit.jupiter.api.Test"
Cohesion: 0.03
Nodes (15): ApiGatewayApplicationTests, AuthServiceApplicationTests, SecurityConfigTest, CatalogParcoursIntegrationTest, FiliereAdminControllerTest, PageableFactoryTest, GlobalExceptionHandlerTest, ConfigServiceApplicationTests (+7 more)

### Community 52 - ".construire"
Cohesion: 0.17
Nodes (9): Contrat questionnaire — version 2, Contraintes, Domaine, Objectifs, SousScoresTest, ReponsesTestBuilder, 2. Contrat canonique du questionnaire, 3.2 Sous-scores (0–100) (+1 more)

### Community 53 - "API"
Cohesion: 0.12
Nodes (16): Administration (US30, US34), API, catalog-service, Comparaison (RF10), Configuration, Documentation interactive, Données de démonstration, Démarrage local (+8 more)

### Community 54 - "ReleveNotesParcoursIntegrationTest"
Cohesion: 0.23
Nodes (3): ReleveNotesRepository, ReleveNotesParcoursIntegrationTest, ReleveNotesServiceTest

### Community 55 - "CoachService"
Cohesion: 0.09
Nodes (20): LLMMessage, build_query_vocabulary(), ChatPlan, CoachService, correct_query_typos(), replace(), find_school_filter(), _fold_token() (+12 more)

### Community 56 - "ReponsesQuestionnaire"
Cohesion: 0.11
Nodes (8): ReponsesQuestionnaire, TypeEcoleCode, LES_DEUX, PRIVE, PUBLIC, Resultat, SousScoreContraintes, CoherenceQuestionnaireValidator

### Community 57 - "eval_utils.py"
Cohesion: 0.09
Nodes (21): get_settings(), Settings, build_chat_llm(), OllamaChatLLM, OpenRouterChatLLM, build_retrieval_query(), ChatHistoryMessage, evaluate_threshold() (+13 more)

### Community 58 - "lombok.RequiredArgsConstructor"
Cohesion: 0.27
Nodes (9): StatistiquesController, EcoleAdminController, FiliereAdminController, StatistiquesCatalogueController, SecurityTestAdminController, CatalogueBacController, ProfileController, ReleveNotesController (+1 more)

### Community 59 - "TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`"
Cohesion: 0.12
Nodes (14): 10. Hypothèses à valider avec l'équipe, 1. Contexte, 2. Exigences à réaliser, 3. Règles de travail (obligatoires), 4. Modèle de données (déjà créé : lis le code, ne le recrée pas), 5. Contrat d'API (base : `/catalog`), 6. Bonnes pratiques à respecter, 8. Hors périmètre (ne pas faire) (+6 more)

### Community 60 - "auth.service.ts"
Cohesion: 0.08
Nodes (18): AuthResponse, GoogleConfig, UtilisateursQuery, ChatbotComponent, ChatMessage, CoachAnswerPipe, escapeHtml(), ESCAPES (+10 more)

### Community 61 - "dependencies"
Cohesion: 0.08
Nodes (24): dependencies, @angular/animations, @angular/cdk, @angular/common, @angular/compiler, @angular/core, @angular/forms, @angular/material (+16 more)

### Community 62 - "authservice/service/StatistiquesServiceTest.java"
Cohesion: 0.17
Nodes (6): StatistiquesUtilisateursDto, StatistiquesService, StatistiquesRecommandationDto, PonderationUtilisateurRepository, StatistiquesService, StatistiquesControllerTest

### Community 63 - "rag.py"
Cohesion: 0.06
Nodes (16): AuthError, get_current_principal(), get_verifier(), JwtVerifier, Principal, require_admin(), Embedder, ChatLLM (+8 more)

### Community 65 - "tsconfig.spec.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 68 - "recommendation-testing.ts"
Cohesion: 0.20
Nodes (13): conditionsAcces(), critereNonEvaluable(), critereScore(), derniereSoumission(), ecoleRecommandee(), formationRecommandee(), pointAttention(), ponderation() (+5 more)

### Community 69 - ".ecole"
Cohesion: 0.07
Nodes (6): ComparaisonInvalideException, FiliereMapper, EcoleMapperTest, FiliereMapperTest, ComparaisonServiceTest, FiliereServiceTest

### Community 70 - "karma.conf.js"
Cohesion: 0.29
Nodes (3): browserBinary, fs, path

### Community 77 - "org.springframework.web.bind.annotation.GetMapping"
Cohesion: 0.13
Nodes (5): JwksController, EcoleController, FiliereController, SecurityTestPublicController, Étape 3 : lecture, RF6, RF8, RF9

### Community 78 - "ReleveNotes"
Cohesion: 0.18
Nodes (3): NoteMatiere, ReleveNotes, ReleveNotesMapper

### Community 79 - "FiliereBacDto"
Cohesion: 0.21
Nodes (6): CatalogueBacService, NiveauBac, DEUXIEME_BAC, PREMIERE_BAC, FiliereBacDto, MatiereBacDto

### Community 80 - "prompts.py"
Cohesion: 0.19
Nodes (10): build_refusal(), build_system_prompt(), _format_list(), _format_number(), format_passages(), format_recommendation_answer(), is_refusal_answer(), _normalize_french() (+2 more)

### Community 81 - "ReleveNotesService"
Cohesion: 0.27
Nodes (3): NoteMatiereRequest, ReleveNotesRequest, ReleveNotesService

### Community 82 - "Journal des étapes franchies"
Cohesion: 0.10
Nodes (7): QuestionnaireSubmission, QuestionnaireAbsentException, QuestionnaireSubmissionRepository, QuestionnaireService, QuestionnaireServiceTest, StatistiquesServiceTest, Journal des étapes franchies

### Community 83 - "FeignConfigTest"
Cohesion: 0.26
Nodes (3): Configuration, FeignConfig, FeignConfigTest

### Community 86 - "Plan de réalisation du frontend catalogue Masari"
Cohesion: 0.09
Nodes (22): 1. Objectif, 2. Etat actuel du projet, 3. Alignement avec le design existant, 4. Parcours et écrans, 5. Contrat d'intégration API, 7. Critères d'acceptation frontend, 8. Ordre conseillé d'implémentation, 9. Références du dépôt (+14 more)

### Community 87 - "com.fasterxml.jackson.annotation.JsonCreator"
Cohesion: 0.07
Nodes (14): ActiviteCode, ANALYSER, CONSTRUIRE, EXPERIMENTER, ORGANISER, PROGRAMMER, ApresDiplomeCode, EMPLOI (+6 more)

### Community 88 - "org.springframework.http.ProblemDetail"
Cohesion: 0.12
Nodes (4): AuthExceptionHandler, GlobalExceptionHandler, GlobalExceptionHandler, PonderationInvalideException

### Community 90 - "org.springframework.transaction.annotation.Transactional"
Cohesion: 0.09
Nodes (17): RepartitionDomaine, RepartitionVille, StatistiquesCatalogueDto, ConflitCatalogueException, EcoleMapper, EcoleRepository, RepartitionVille, FiliereRepository (+9 more)

### Community 91 - "CatalogParcoursIntegrationTest.java"
Cohesion: 0.23
Nodes (7): CatalogServiceApplicationTests, EcoleRepositoryTest, FiliereRepositoryTest, StatistiquesCatalogueIntegrationTest, AbstractPostgresTest, CatalogTestData, ProfileServiceApplicationTests

### Community 93 - "UserRepository"
Cohesion: 0.10
Nodes (6): PasswordResetToken, PasswordResetTokenRepository, RefreshTokenRepository, UserRepository, PasswordResetMailer, PasswordResetService

### Community 94 - "admin_e2e.py"
Cohesion: 0.09
Nodes (10): ClientApi, code_probleme(), corps_route(), est_date_iso(), main(), parser_arguments(), prefixes_docker(), psql() (+2 more)

### Community 95 - "UserAdminServiceTest"
Cohesion: 0.17
Nodes (3): UserAdminService, Executable, UserAdminServiceTest

### Community 98 - "app.routes.ts"
Cohesion: 0.07
Nodes (16): 6. Structure Angular suggérée, ADMIN_ROUTES, AdminShellComponent, EnfantTestComponent, HoteTestComponent, adminGuard(), authGuard(), EtatAuth (+8 more)

### Community 100 - "EcoleIngenieur"
Cohesion: 0.12
Nodes (6): EcoleIngenieur, Filiere, EcoleSpecifications, FiliereSpecifications, EcoleSpecificationsTest, FiliereSpecificationsTest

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

### Community 106 - "Ponderation"
Cohesion: 0.16
Nodes (3): PoidsEffectifs, Ponderation, PonderationControllerTest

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
Nodes (7): CritereDto, Resultat, SousScoreAcademique, Couverture, FamillesFortes, Seuil, SousScoreAcademiqueTest

### Community 112 - "FiliereAdminService"
Cohesion: 0.18
Nodes (4): FiliereAdminRequest, DemandeInvalideException, FiliereAdminService, FiliereAdminServiceTest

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
Nodes (3): Resultat, SousScoreAlternance, Alternance

### Community 124 - "RecommendationListComponent"
Cohesion: 0.12
Nodes (4): RecommendationListComponent, DomaineCode, GravitePointAttention, RecommandationFiliere

### Community 125 - "FormationAdminServiceTest"
Cohesion: 0.16
Nodes (4): CritereAdmissionRequest, FormationAdminRequest, FormationAdminService, FormationAdminServiceTest

### Community 126 - "AdminStatistiquesComponent"
Cohesion: 0.09
Nodes (14): AdminStatistiquesComponent, LigneRepartition, bloc(), element(), normaliser(), texte(), texteDe(), AdminStatistiquesService (+6 more)

### Community 128 - "RecommandationControllerTest"
Cohesion: 0.12
Nodes (4): PonderationDto, RecommandationResponse, PaginationInvalideException, RecommandationControllerTest

### Community 130 - "PonderationRequest"
Cohesion: 0.16
Nodes (3): PonderationRequest, PonderationService, PonderationServiceTest

### Community 131 - "AuthControllerAdminTest"
Cohesion: 0.12
Nodes (3): AuthControllerAdminTest, 7. Stratégie de tests (JUnit Jupiter, obligatoire), Étape 1 : fondations

### Community 132 - "ReleveNotesService.java"
Cohesion: 0.11
Nodes (14): CategorieMatiere, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES, MATHEMATIQUES, PHYSIQUE_CHIMIE, SCIENCES_AGRONOMIQUES (+6 more)

### Community 133 - "@angular/core"
Cohesion: 0.07
Nodes (36): AdminRagService, DocumentRag, DocumentRagUpload, DashboardTestComponent, url(), CritereComparaison, setup(), setup() (+28 more)

### Community 135 - "ReponsesQuestionnaire.java"
Cohesion: 0.09
Nodes (5): ForgotPasswordRequest, GoogleRequest, LoginRequest, StatutRequest, CoherenceQuestionnaire

### Community 137 - "TypeBacCode"
Cohesion: 0.15
Nodes (9): TypeBacCode, AUTRE, ECONOMIE, PC, SM_A, SM_B, STE, STM (+1 more)

### Community 140 - "MetierCode"
Cohesion: 0.15
Nodes (10): MetierCode, CIVIL, CYBER, DATA_SCIENTIST, DEVELOPPEUR, ENERGIE, INCONNU, INDUSTRIEL (+2 more)

### Community 141 - "ReleveNotesDto"
Cohesion: 0.22
Nodes (6): TypeEvaluation, CONTROLE_CONTINU, EXAMEN_NATIONAL, EXAMEN_REGIONAL, NoteMatiereDto, ReleveNotesDto

### Community 142 - "FiliereReferenceDto"
Cohesion: 0.08
Nodes (17): FiliereReferenceDto, FormationDto, ConditionsAccesDto, FormationRecommandeeDto, PointAttentionDto, RecommandationFiliereDto, CritereScore, CritereNonEvaluable (+9 more)

### Community 143 - "DomaineCode"
Cohesion: 0.07
Nodes (17): DomaineCode, BIOMEDICAL, CYBER, DATA, DEV, ELECTRIQUE, ENERGIE, GENIE_CIVIL (+9 more)

### Community 144 - "optional"
Cohesion: 0.06
Nodes (7): PageableFactory, CatalogueFilter, ParametreInvalideException, CritereAdmissionRepository, EcoleControllerTest, FiliereControllerTest, EcoleServiceTest

### Community 145 - "RecommandationControllerTest.java"
Cohesion: 0.15
Nodes (3): API, DerniereSoumissionResponse, QuestionnaireSubmissionResponse

### Community 146 - "Masari — Engineering school orientation platform"
Cohesion: 0.09
Nodes (21): API overview, Architecture, Backend, Configuration, End-to-end administration (stack requise), Error codes, Frontend, Getting started (Docker) (+13 more)

### Community 147 - "Azure deployment with Terraform — runbook"
Cohesion: 0.12
Nodes (16): 0. Prerequisites, 10. Day-2 operations, 1. Repository files, 2. Prepare the deploy SSH key, 3. Configure and apply Terraform, 4. Point DNS at the VM, 5. Prepare the VM, 6. Configure GitHub (+8 more)

### Community 148 - "MatiereCode"
Cohesion: 0.18
Nodes (8): MatiereCode, CHIMIE, INFORMATIQUE, LANGUES, MATHS, PHYSIQUE, SCIENCES_INGENIEUR, SVT

### Community 150 - "ProfilDto"
Cohesion: 0.08
Nodes (12): CatalogueClient, CatalogueClientFallbackFactory, ProfilDto, ProfilClient, ProfilClientFallbackFactory, ProfilClient, CatalogueIndisponibleException, RecommandationService (+4 more)

### Community 151 - "recommendation-list.component.ts"
Cohesion: 0.23
Nodes (9): DerniereSoumission, Ponderation, PONDERATION_DEFAUTS, PonderationDetail, RecommandationResponse, RecommendationService, AxePonderation, DefinitionAxe (+1 more)

### Community 152 - "conftest.py"
Cohesion: 0.10
Nodes (11): ctx(), FakeLLM, HashingEmbedder, make_pdf(), make_settings(), make_token(), rsa_keys(), test_import_accepts_txt_and_pdf() (+3 more)

### Community 153 - "WeightPanelComponent"
Cohesion: 0.17
Nodes (3): extrairePoids(), sommePoids(), WeightPanelComponent

### Community 154 - "Recommandations d'orientation — US14 à US17"
Cohesion: 0.13
Nodes (14): 10. Commandes utiles, 11. Journal d'avancement, 1.1 Où vit la logique, 1.2 Décisions structurantes (et pourquoi), 1. Décisions d'architecture, 5.1 Existant, à faire évoluer, 5.2 Pondérations (US17), 5.3 Classement (US14 / US15 / US16) (+6 more)

### Community 155 - "7. Découpage pas à pas"
Cohesion: 0.22
Nodes (9): 7. Découpage pas à pas, Étape 0 — Cadrage et gel du contrat, Étape 10 — Frontend : panneau de pondérations (US17), Étape 11 — Frontend : conditions d'accès, points d'attention, boucle questionnaire, Étape 12 — Durcissement, documentation, vérification de bout en bout, Étape 1 — Catalogue : domaines, alternance, endpoint de référence, Étape 4 — Moteur de score (US15), Étape 5 — Pondérations utilisateur (US17) (+1 more)

### Community 157 - "ProblemDetail"
Cohesion: 0.12
Nodes (17): ProblemDetail, Erreurs (`ProblemDetail`, RFC 9457), 0. Décisions à valider (étape 0), 1.1 Où vit la logique, 1.2 Règles structurantes, 1. Décisions d'architecture, 2.1 US30 — Administration du catalogue (`catalog-service`), 2.2 US33 — Utilisateurs et rôles (`auth-service`) (+9 more)

### Community 158 - "Features"
Cohesion: 0.25
Nodes (8): Accounts and access (`auth-service`), Administration (`/admin`, `ADMIN` role), Features, Orientation questionnaire (Angular), Recommendations (`recommendation-service`), Scaffolding, School and program catalog (`catalog-service`), Student profile and transcripts (`profile-service`)

### Community 159 - "MoteurRecommandationTest.java"
Cohesion: 0.14
Nodes (10): AlternanceCode, NON, OUI, PEU_IMPORTE, BudgetCode, DE_30K_A_60K, DE_60K_A_90K, MOINS_30K (+2 more)

### Community 161 - "recommendation-service"
Cohesion: 0.18
Nodes (10): Démarrage local, Logs, Moteur de score, Points d'attention, Pondérations, recommendation-service, Score final et tri, Sous-scores (0–100) (+2 more)

### Community 164 - "smoke-test.sh script"
Cohesion: 0.46
Nodes (6): rollback(), remote-deploy.sh script, bad(), check(), ok(), smoke-test.sh script

### Community 167 - ".alternance"
Cohesion: 0.33
Nodes (5): 3.1 Axes et poids par défaut, 3.3 Score final et classement, 3.4 Explicabilité (US15), 3. Modèle de score (US15), Weights

### Community 168 - "Tests E2E"
Cohesion: 0.29
Nodes (6): Ce que couvre le scénario, Lancer le test, Mise à jour, Options, Prérequis, Tests E2E

### Community 171 - "CatalogueBacProperties"
Cohesion: 0.60
Nodes (3): CatalogueBacProperties, FiliereProperties, MatiereProperties

### Community 172 - "StudentProfile"
Cohesion: 0.12
Nodes (8): StudentProfileDto, StudentProfileRequest, StudentProfile, StudentProfileMapper, StudentProfileRepository, StudentProfileService, ProfileControllerTest, StudentProfileServiceTest

### Community 173 - "Role"
Cohesion: 0.15
Nodes (7): Role, ADMIN, STUDENT, RoleRequest, UserSpecifications, UserSpecificationsTest, Étape 8 — US34 backend : statistiques utilisateurs et catalogue

### Community 175 - "recommendation.models.ts"
Cohesion: 0.13
Nodes (12): RFC-9457, CODE_QUESTIONNAIRE_ABSENT, ConditionsAcces, corpsProbleme(), CritereNonEvaluable, CritereScore, EcoleRecommandee, extraireChamps() (+4 more)

### Community 179 - "9. Étapes"
Cohesion: 0.29
Nodes (7): 9. Étapes, Étape 0 : prérequis, Étape 4 : filtres, RF7, Étape 5 : comparaison, RF10, Étape 6 : intégration et couverture, Étape 7 : DevOps (CI et conteneur), Étape 8 : clôture

### Community 181 - "google-sign-in-button.component.ts"
Cohesion: 0.21
Nodes (5): GoogleCredentialResponse, GoogleIdentityServices, GoogleSignInButtonComponent, initialize(), Window

### Community 188 - "Administration des utilisateurs (US33)"
Cohesion: 0.29
Nodes (6): Administration des utilisateurs (US33), Auth service keys, Endpoints, Exemples via la gateway, Garde-fous, Recherche, filtre et pagination

## Knowledge Gaps
- **141 isolated node(s):** `@angular/animations`, `@angular/compiler`, `tslib`, `zone.js`, `@angular-devkit/build-angular` (+136 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1006 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **64 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Journal des étapes franchies` connect `Journal des étapes franchies` to `AuthController`, `AuthService`, `AdminEcolesComponent`, `ProblemDetail`, `FormationAdminControllerTest`, `AdminCatalogueIntegrationTest`, `AdminFiliereDetailComponent`, `admin-catalogue.service.ts`, `org.junit.jupiter.api.Test`, `authservice/service/StatistiquesServiceTest.java`, `AdminCatalogueService`, `.findWithFilieresById`, `org.springframework.transaction.annotation.Transactional`, `EcoleAdminControllerTest`, `app.routes.ts`, `FiliereAdminService`, `AdminUtilisateursComponent`, `FormationAdminServiceTest`, `AdminStatistiquesComponent`?**
  _High betweenness centrality (0.291) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `EcoleIngenieur` (e.g. with `.filiere()` and `10. Hypothèses à valider avec l'équipe`) actually correct?**
  _`EcoleIngenieur` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `@angular/animations`, `@angular/compiler`, `tslib` to the rest of the system?**
  _141 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `chat` be split into smaller, more focused modules?**
  _Cohesion score 0.1080389144905274 - nodes in this community are weakly interconnected._
- **Why does `AuthService` connect `AuthService` to `app.routes.ts`, `AdminCatalogueService`, `@angular/core`, `home.component.ts`, `Journal des étapes franchies`, `AdminUtilisateursComponent`, `google-sign-in-button.component.ts`, `auth.service.ts`?**
  _High betweenness centrality (0.098) - this node is a cross-community bridge._
- **Should `create_app` be split into smaller, more focused modules?**
  _Cohesion score 0.06956521739130435 - nodes in this community are weakly interconnected._
- **Why does `ProblemDetail` connect `ProblemDetail` to `app.routes.ts`, `AuthControllerAdminTest`, `3. Découpage pas à pas`, `recommendation.models.ts`, `RecommandationControllerTest.java`, `Journal des étapes franchies`, `Masari — Engineering school orientation platform`, `.construire`, `API`, `recommendation-list.component.ts`, `Recommandations d'orientation — US14 à US17`, `TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service``, `Administration des utilisateurs (US33)`?**
  _High betweenness centrality (0.066) - this node is a cross-community bridge._