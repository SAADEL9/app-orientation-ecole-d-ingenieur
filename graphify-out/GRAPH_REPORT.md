# Graph Report - pfa  (2026-12-31)

## Corpus Check
- 453 files · ~217,783 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 80 file(s) not represented in the graph (top: (none) 43, .properties 18, .cmd 9)

## Summary
- 3922 nodes · 12119 edges · 166 communities (106 shown, 60 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 864 edges (avg confidence: 0.88)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `c822a715`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- chat
- ingestion.py
- PasswordResetServiceTest
- UserRepository
- options
- StudentTranscriptsComponent
- package.json
- compilerOptions
- AuthController.java
- AdminFiliereDetailComponent
- org.springframework.boot.autoconfigure.SpringBootApplication
- Masari - Etat reel du projet realise
- tsconfig.app.json
- generate-dev-keys.sh
- com.saad:api-gateway
- com.saad:auth-service
- com.saad:pfa-backend
- DomaineFiliere
- @angular/core
- messageErreurAdmin
- io.swagger.v3.oas.annotations.Operation
- Filiere.java
- 4. Files to add when implementing
- org.springframework.context.annotation.Bean
- EcoleIngenieur
- Masari – Page d'accueil (Angular 18)
- SecurityTestPublicController
- AGENTS.md
- StatistiquesControllerTest
- GoogleConfig.java
- com.micro.service:catalog-service
- com.micro.service:config-service
- com.micro.service:eureka-service
- com.micro.service:profile-service
- com.micro.service:recommendation-service
- com.micro.service:tracking-service
- test_recommendations_greetings.py
- QuestionnaireComponent
- User
- EcoleSpecificationsTest
- PointAttention
- admin-catalogue.service.ts
- org.junit.jupiter.api.Test
- .construire
- API
- FiliereBacDto
- rag.py
- TypeEvaluation
- eval_utils.py
- lombok.RequiredArgsConstructor
- TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`
- AuthService
- dependencies
- ReleveNotesService.java
- main.py
- StudentProfileComponent
- tsconfig.spec.json
- devDependencies
- .depuis
- rxjs
- .ecole
- karma.conf.js
- StudentProfileServiceTest
- RecommandationResponse
- ProfileControllerTest
- 5. Contrats d'API
- StatistiquesCatalogueControllerTest
- Ponderation
- .creer
- test_health_docs.py
- AuthControllerAdminTest.java
- Plan de réalisation du frontend catalogue Masari
- ReponsesQuestionnaire
- org.springframework.http.ProblemDetail
- .findWithFilieresById
- StatistiquesCatalogueDto
- org.springframework.test.context.ActiveProfiles
- 4. Parcours et écrans
- admin_e2e.py
- UserAdminServiceTest
- TokenServiceTest.java
- @angular/router
- QdrantVectorStore
- Filiere
- Coach IA — service RAG (Masari)
- 5. Coach IA
- 8. Infrastructure et qualité
- User stories – Plateforme d'orientation vers les écoles d'ingénieurs
- Document fictif — EFIT, filière Génie Logiciel
- 2. Catalogue
- 7. Back-office
- Document fictif — EFIT, filière Génie Civil
- Document fictif — IFTD, filière Data Science
- ResumeAcademiqueDto
- FiliereAdminServiceTest
- 1. Comptes et accès
- 3. Profil et questionnaire
- 4. Recommandation
- AdminUtilisateursComponent
- install-tool.sh
- coach-ia
- MoteurRecommandationTest
- FormationAdminServiceTest
- AdminStatistiquesComponent
- RecommandationServiceTest
- RecommandationControllerTest
- Recommendations
- PonderationRequest
- AuthControllerAdminTest
- GenerateurExplication
- catalog.models.ts
- ClientsContratTest.java
- ReponsesQuestionnaire.java
- ReleveNotesControllerTest
- Role
- QuestionnaireControllerTest
- PointsAttentionEvaluatorTest
- AbstractPostgresTest
- FiliereReferenceDto
- 9. Étapes
- PonderationControllerTest
- list
- Masari — Engineering school orientation platform
- Azure deployment with Terraform — runbook
- EcoleControllerTest
- CatalogueIndisponibleException
- conftest.py
- 7. Découpage pas à pas
- Journal des étapes franchies
- ProblemDetail
- Features
- FormationAdminControllerTest
- CoherenceQuestionnaire
- DomaineCode
- smoke-test.sh script
- ProfileParcoursIntegrationTest
- ReleveNotesService
- Tests E2E
- AdminCatalogueIntegrationTest
- EcoleAdminControllerTest
- org.springframework.transaction.annotation.Transactional
- TypeBacCode
- ReleveNotesParcoursIntegrationTest
- 3. Découpage pas à pas
- SecurityConfigTest
- PasswordResetMailer
- Administration des utilisateurs (US33)
- UserDto

## God Nodes (most connected - your core abstractions)
1. `@angular/core` - 76 edges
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

## Communities (166 total, 60 thin omitted)

### Community 0 - "chat"
Cohesion: 0.13
Nodes (35): chat(), import_document(), parse_sse(), reindex_document(), sse_sources(), stream_text(), auth(), test_admin_endpoints_require_admin_role() (+27 more)

### Community 1 - "ingestion.py"
Cohesion: 0.12
Nodes (8): content_hash(), DocumentExtractionError, extract_text(), normalize_filter_value(), split_passages(), _split_sentences(), UnsupportedDocumentType, utc_now_iso()

### Community 3 - "UserRepository"
Cohesion: 0.12
Nodes (9): AuthController, GoogleRequest, LoginRequest, MessageResponse, RegisterRequest, ResetPasswordRequest, UserRepository, PasswordResetService (+1 more)

### Community 4 - "options"
Cohesion: 0.05
Nodes (45): build, serve, test, builder, configurations, defaultConfiguration, options, development (+37 more)

### Community 5 - "StudentTranscriptsComponent"
Cohesion: 0.10
Nodes (6): MatiereBac, NiveauBac, ReleveNotes, TypeEvaluation, LigneNote, StudentTranscriptsComponent

### Community 6 - "package.json"
Cohesion: 0.08
Nodes (23): name, private, scripts, build, ng, start, test, watch (+15 more)

### Community 7 - "compilerOptions"
Cohesion: 0.08
Nodes (23): angularCompilerOptions, enableI18nLegacyMessageIdFormat, strictInjectionParameters, strictInputAccessModifiers, strictTemplates, compileOnSave, compilerOptions, declaration (+15 more)

### Community 8 - "AuthController.java"
Cohesion: 0.11
Nodes (6): UserMapper, Provider, GOOGLE, LOCAL, ErreurMetierException, Étape 6 — US33 backend : gestion des utilisateurs et des rôles

### Community 9 - "AdminFiliereDetailComponent"
Cohesion: 0.09
Nodes (12): FormationAdmin, AdminFiliereDetailComponent, critereVide(), formationVide(), cocher(), creer(), detail(), formation() (+4 more)

### Community 10 - "org.springframework.boot.autoconfigure.SpringBootApplication"
Cohesion: 0.10
Nodes (9): ApiGatewayApplication, AuthServiceApplication, CatalogServiceApplication, ConfigServiceApplication, EurekaServiceApplication, ProfileServiceApplication, RecommendationServiceApplication, PfaBackendApplication (+1 more)

### Community 11 - "Masari - Etat reel du projet realise"
Cohesion: 0.08
Nodes (25): Application Angular, Architecture du backend, Authentification et autorisations, Avec Docker Compose, Backend, Catalogue des ecoles et filieres, Ce qui a ete realise, Demarrage rapide (+17 more)

### Community 15 - "tsconfig.app.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 20 - "DomaineFiliere"
Cohesion: 0.09
Nodes (20): CritereAdmissionDto, FiliereAvecFormations, FiliereResume, FormationDto, CritereAdmission, DomaineFiliere, BIOMEDICAL, CYBER (+12 more)

### Community 21 - "@angular/core"
Cohesion: 0.04
Nodes (30): AdminDocumentsComponent, AdminRagService, DocumentRag, DocumentRagUpload, AppComponent, DashboardTestComponent, routes, authInterceptor() (+22 more)

### Community 22 - "messageErreurAdmin"
Cohesion: 0.09
Nodes (16): EcoleAdmin, EcoleAdminRequest, AdminEcolesComponent, FormulaireEcole, formulaireVide(), creer(), page(), saisir() (+8 more)

### Community 23 - "io.swagger.v3.oas.annotations.Operation"
Cohesion: 0.11
Nodes (4): EcoleController, FiliereController, ReleveNotesController, IdentiteJwtTest

### Community 30 - "Filiere.java"
Cohesion: 0.17
Nodes (3): StudentProfile, PonderationUtilisateur, QuestionnaireSubmission

### Community 31 - "4. Files to add when implementing"
Cohesion: 0.08
Nodes (23): 1. Decisions, 2. How it runs, 3. Security tests, 4.10 `deploy/smoke-test.sh`, 4.1 `.github/workflows/ci.yml`, 4.2 `.github/workflows/deploy.yml`, 4.3 `.github/workflows/dast.yml`, 4.4 `.github/scripts/install-tool.sh` (+15 more)

### Community 32 - "org.springframework.context.annotation.Bean"
Cohesion: 0.13
Nodes (6): SecurityConfig, OpenApiConfig, SecurityConfig, OpenApiConfig, SecurityConfig, SecurityConfig

### Community 33 - "EcoleIngenieur"
Cohesion: 0.10
Nodes (18): StatistiquesServiceTest, ComparaisonEcolesResponse, ComparaisonFilieresResponse, EcoleDetail, EcoleResume, FiliereDetail, EcoleIngenieur, StatutEcole (+10 more)

### Community 34 - "Masari – Page d'accueil (Angular 18)"
Cohesion: 0.40
Nodes (4): Connexion Google, Lancer le projet, Masari – Page d'accueil (Angular 18), Structure

### Community 45 - "test_recommendations_greetings.py"
Cohesion: 0.13
Nodes (9): QuestionnaireAbsentError, RecommendationAccessError, RecommendationClient, RecommendationProvider, RecommendationResult, RecommendationUnavailableError, test_recommendation_client_maps_errors(), test_recommendation_client_maps_responses_and_forwards_token() (+1 more)

### Community 46 - "QuestionnaireComponent"
Cohesion: 0.07
Nodes (21): minArrayLength(), QuestionnaireComponent, ACTIVITES, ALTERNANCES, APRES_DIPLOME, BUDGETS, DOMAINES, MATIERES (+13 more)

### Community 47 - "User"
Cohesion: 0.09
Nodes (8): PasswordResetToken, RefreshToken, User, RefreshTokenRepository, TokenService, AccessTokenTests, RefreshTokenTests, TokenServiceTest

### Community 49 - "PointAttention"
Cohesion: 0.10
Nodes (9): PointAttentionDto, Gravite, ATTENTION, BLOQUANT, INFO, PointAttention, PointsAttentionEvaluator, Resultat (+1 more)

### Community 50 - "admin-catalogue.service.ts"
Cohesion: 0.06
Nodes (26): AdminCatalogueService, CritereAdmissionAdminRequest, FiliereAdmin, FiliereAdminDetail, FiliereAdminRequest, FormationAdminRequest, ecole(), FormulaireCritere (+18 more)

### Community 51 - "org.junit.jupiter.api.Test"
Cohesion: 0.04
Nodes (12): ApiGatewayApplicationTests, SecurityConfigTest, CatalogParcoursIntegrationTest, FiliereAdminControllerTest, GlobalExceptionHandlerTest, ConfigServiceApplicationTests, EurekaServiceApplicationTests, SecurityConfigTest (+4 more)

### Community 52 - ".construire"
Cohesion: 0.15
Nodes (10): Contrat questionnaire — version 2, Resultat, SousScoreDomaine, Contraintes, Domaine, Objectifs, ReponsesTestBuilder, 2. Contrat canonique du questionnaire (+2 more)

### Community 53 - "API"
Cohesion: 0.13
Nodes (15): API, catalog-service, Comparaison (RF10), Configuration, Documentation interactive, Données de démonstration, Démarrage local, Erreurs (+7 more)

### Community 54 - "FiliereBacDto"
Cohesion: 0.22
Nodes (6): CatalogueBacService, NiveauBac, DEUXIEME_BAC, PREMIERE_BAC, FiliereBacDto, MatiereBacDto

### Community 55 - "rag.py"
Cohesion: 0.07
Nodes (30): Embedder, ChatLLM, LLMMessage, build_refusal(), build_system_prompt(), _format_list(), _format_number(), format_passages() (+22 more)

### Community 56 - "TypeEvaluation"
Cohesion: 0.16
Nodes (9): CatalogueBacProperties, FiliereProperties, MatiereProperties, TypeEvaluation, CONTROLE_CONTINU, EXAMEN_NATIONAL, EXAMEN_REGIONAL, NoteMatiereRequest (+1 more)

### Community 57 - "eval_utils.py"
Cohesion: 0.11
Nodes (19): get_settings(), Settings, OllamaEmbedder, _normalize_french(), ChatFilters, evaluate_threshold(), main(), source_list() (+11 more)

### Community 58 - "lombok.RequiredArgsConstructor"
Cohesion: 0.16
Nodes (14): StatistiquesController, EcoleAdminController, FiliereAdminController, FormationAdminController, StatistiquesCatalogueController, StatistiquesCatalogueService, SecurityTestAdminController, CatalogueBacController (+6 more)

### Community 59 - "TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`"
Cohesion: 0.12
Nodes (14): 10. Hypothèses à valider avec l'équipe, 1. Contexte, 2. Exigences à réaliser, 3. Règles de travail (obligatoires), 4. Modèle de données (déjà créé : lis le code, ne le recrée pas), 5. Contrat d'API (base : `/catalog`), 6. Bonnes pratiques à respecter, 8. Hors périmètre (ne pas faire) (+6 more)

### Community 60 - "AuthService"
Cohesion: 0.04
Nodes (29): Page, Confirmation, FiltreRole, bouton(), choisirRole(), configurer(), creer(), element() (+21 more)

### Community 61 - "dependencies"
Cohesion: 0.15
Nodes (13): dependencies, @angular/animations, @angular/cdk, @angular/common, @angular/compiler, @angular/core, @angular/forms, @angular/material (+5 more)

### Community 62 - "ReleveNotesService.java"
Cohesion: 0.13
Nodes (14): CategorieMatiere, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES, MATHEMATIQUES, PHYSIQUE_CHIMIE, SCIENCES_AGRONOMIQUES (+6 more)

### Community 63 - "main.py"
Cohesion: 0.06
Nodes (19): AuthError, get_current_principal(), get_verifier(), JwtVerifier, Principal, require_admin(), OllamaChatLLM, create_app() (+11 more)

### Community 65 - "tsconfig.spec.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 66 - "devDependencies"
Cohesion: 0.18
Nodes (11): devDependencies, @angular/cli, @angular/compiler-cli, @angular-devkit/build-angular, @angular/platform-browser-dynamic, jasmine-core, karma, karma-chrome-launcher (+3 more)

### Community 68 - "rxjs"
Cohesion: 0.05
Nodes (41): RFC-9457, RecommendationListComponent, element(), text(), CODE_QUESTIONNAIRE_ABSENT, ConditionsAcces, corpsProbleme(), CritereNonEvaluable (+33 more)

### Community 69 - ".ecole"
Cohesion: 0.08
Nodes (6): ComparaisonInvalideException, ComparaisonService, FiliereMapperTest, ComparaisonServiceTest, FiliereServiceTest, CatalogTestData

### Community 70 - "karma.conf.js"
Cohesion: 0.29
Nodes (3): browserBinary, fs, path

### Community 80 - "5. Contrats d'API"
Cohesion: 0.40
Nodes (5): 5.1 Existant, à faire évoluer, 5.2 Pondérations (US17), 5.3 Classement (US14 / US15 / US16), 5.4 Erreurs, 5. Contrats d'API

### Community 85 - "AuthControllerAdminTest.java"
Cohesion: 0.25
Nodes (3): StatistiquesControllerTest, StatistiquesCatalogueIntegrationTest, CatalogueIndisponibleTest

### Community 86 - "Plan de réalisation du frontend catalogue Masari"
Cohesion: 0.12
Nodes (16): 1. Objectif, 2. Etat actuel du projet, 3. Alignement avec le design existant, 5. Contrat d'intégration API, 7. Critères d'acceptation frontend, 8. Ordre conseillé d'implémentation, 9. Références du dépôt, A réaliser côté frontend (+8 more)

### Community 87 - "ReponsesQuestionnaire"
Cohesion: 0.04
Nodes (59): CritereDto, EcoleDto, ProfilDto, StatutEcoleCode, PRIVE, PUBLIC, ActiviteCode, ANALYSER (+51 more)

### Community 88 - "org.springframework.http.ProblemDetail"
Cohesion: 0.12
Nodes (4): AuthExceptionHandler, GlobalExceptionHandler, GlobalExceptionHandler, PonderationInvalideException

### Community 89 - ".findWithFilieresById"
Cohesion: 0.13
Nodes (3): EcoleAdminRequest, EcoleMapperTest, EcoleAdminServiceTest

### Community 90 - "StatistiquesCatalogueDto"
Cohesion: 0.13
Nodes (6): RepartitionDomaine, RepartitionVille, StatistiquesCatalogueDto, RepartitionVille, RepartitionDomaine, StatistiquesCatalogueServiceTest

### Community 91 - "org.springframework.test.context.ActiveProfiles"
Cohesion: 0.17
Nodes (6): PageableFactory, ParametreInvalideException, CatalogServiceApplicationTests, EcoleRepositoryTest, FiliereRepositoryTest, AbstractPostgresTest

### Community 93 - "4. Parcours et écrans"
Cohesion: 0.33
Nodes (6): 4. Parcours et écrans, A. Catalogue des écoles, B. Catalogue des filières, C. Fiche école, D. Fiche filière, E. Comparaison

### Community 94 - "admin_e2e.py"
Cohesion: 0.09
Nodes (10): ClientApi, code_probleme(), corps_route(), est_date_iso(), main(), parser_arguments(), prefixes_docker(), psql() (+2 more)

### Community 96 - "TokenServiceTest.java"
Cohesion: 0.13
Nodes (3): JwtConfig, RsaKeyProperties, JwksController

### Community 98 - "@angular/router"
Cohesion: 0.04
Nodes (27): 6. Structure Angular suggérée, ADMIN_ROUTES, AdminShellComponent, EnfantTestComponent, HoteTestComponent, adminGuard(), authGuard(), EtatAuth (+19 more)

### Community 100 - "Filiere"
Cohesion: 0.22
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
Cohesion: 0.07
Nodes (20): CategorieMatiereCode, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES, MATHEMATIQUES, PHYSIQUE_CHIMIE, SCIENCES_AGRONOMIQUES (+12 more)

### Community 112 - "FiliereAdminServiceTest"
Cohesion: 0.13
Nodes (3): FiliereAdminRequest, DemandeInvalideException, FiliereAdminServiceTest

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

### Community 125 - "FormationAdminServiceTest"
Cohesion: 0.16
Nodes (4): CritereAdmissionRequest, FormationAdminRequest, FormationAdminService, FormationAdminServiceTest

### Community 126 - "AdminStatistiquesComponent"
Cohesion: 0.09
Nodes (14): AdminStatistiquesComponent, LigneRepartition, bloc(), element(), normaliser(), texte(), texteDe(), AdminStatistiquesService (+6 more)

### Community 127 - "RecommandationServiceTest"
Cohesion: 0.18
Nodes (4): CatalogueClient, RecommandationService, SondeCatalogueController, RecommandationServiceTest

### Community 128 - "RecommandationControllerTest"
Cohesion: 0.12
Nodes (3): PaginationInvalideException, QuestionnaireAbsentException, RecommandationControllerTest

### Community 129 - "Recommendations"
Cohesion: 0.50
Nodes (4): Error codes, Questionnaire contract (version 2), Recommendations, Response shape

### Community 130 - "PonderationRequest"
Cohesion: 0.16
Nodes (3): PonderationRequest, PonderationService, PonderationServiceTest

### Community 131 - "AuthControllerAdminTest"
Cohesion: 0.12
Nodes (3): AuthControllerAdminTest, 7. Stratégie de tests (JUnit Jupiter, obligatoire), Étape 1 : fondations

### Community 132 - "GenerateurExplication"
Cohesion: 0.07
Nodes (5): GenerateurExplication, Resultat, SousScoreAlternance, Alternance, SousScoresTest

### Community 133 - "catalog.models.ts"
Cohesion: 0.05
Nodes (27): CatalogComparisonComponent, CritereComparaison, setup(), CatalogDetailComponent, setup(), CatalogListComponent, setup(), CatalogFilters (+19 more)

### Community 134 - "ClientsContratTest.java"
Cohesion: 0.06
Nodes (4): FeignConfig, ClientsContratTest, StubClient, FeignConfigTest

### Community 137 - "Role"
Cohesion: 0.13
Nodes (7): Role, ADMIN, STUDENT, RoleRequest, UserSpecifications, UserSpecificationsTest, Étape 8 — US34 backend : statistiques utilisateurs et catalogue

### Community 140 - "AbstractPostgresTest"
Cohesion: 0.14
Nodes (4): DockerDisponibleCondition, ProfileServiceApplicationTests, AbstractPostgresTest, DockerDisponibleCondition

### Community 142 - "FiliereReferenceDto"
Cohesion: 0.10
Nodes (10): FiliereReferenceDto, FormationDto, ProfilClient, ProfilClient, FormationRecommandeeDto, RecommandationFiliereDto, CritereScore, MoteurRecommandation (+2 more)

### Community 143 - "9. Étapes"
Cohesion: 0.29
Nodes (7): 9. Étapes, Étape 0 : prérequis, Étape 4 : filtres, RF7, Étape 5 : comparaison, RF10, Étape 6 : intégration et couverture, Étape 7 : DevOps (CI et conteneur), Étape 8 : clôture

### Community 145 - "list"
Cohesion: 0.08
Nodes (5): StatistiquesUtilisateursDto, API, DerniereSoumissionResponse, PonderationDto, QuestionnaireSubmissionResponse

### Community 146 - "Masari — Engineering school orientation platform"
Cohesion: 0.11
Nodes (17): API overview, Architecture, Backend, Configuration, End-to-end administration (stack requise), Frontend, Getting started (Docker), Infrastructure (+9 more)

### Community 147 - "Azure deployment with Terraform — runbook"
Cohesion: 0.12
Nodes (16): 0. Prerequisites, 10. Day-2 operations, 1. Repository files, 2. Prepare the deploy SSH key, 3. Configure and apply Terraform, 4. Point DNS at the VM, 5. Prepare the VM, 6. Configure GitHub (+8 more)

### Community 149 - "EcoleControllerTest"
Cohesion: 0.11
Nodes (3): CatalogueFilter, EcoleControllerTest, FiliereControllerTest

### Community 150 - "CatalogueIndisponibleException"
Cohesion: 0.14
Nodes (6): CatalogueClientFallbackFactory, ProfilClientFallbackFactory, ResilienceConfig, CatalogueIndisponibleException, CatalogueClientFallbackFactoryTest, ProfilClientFallbackFactoryTest

### Community 152 - "conftest.py"
Cohesion: 0.11
Nodes (11): ctx(), FakeLLM, HashingEmbedder, make_pdf(), make_settings(), make_token(), rsa_keys(), test_import_accepts_txt_and_pdf() (+3 more)

### Community 154 - "7. Découpage pas à pas"
Cohesion: 0.05
Nodes (39): conditionsAcces(), Conditions d'accès, Configuration, Démarrage local, Logs, Moteur de score, Points d'attention, Pondérations (+31 more)

### Community 155 - "Journal des étapes franchies"
Cohesion: 0.12
Nodes (8): AuthServiceApplicationTests, PonderationUtilisateurRepository, QuestionnaireSubmissionRepository, QuestionnaireService, QuestionnaireServiceTest, StatistiquesServiceTest, Journal des étapes franchies, Étape 9 — US34 backend : statistiques d'activité recommandation

### Community 157 - "ProblemDetail"
Cohesion: 0.12
Nodes (17): ProblemDetail, Administration (US30, US34), Erreurs (`ProblemDetail`, RFC 9457), 0. Décisions à valider (étape 0), 1.1 Où vit la logique, 1.2 Règles structurantes, 1. Décisions d'architecture, 2.1 US30 — Administration du catalogue (`catalog-service`) (+9 more)

### Community 159 - "Features"
Cohesion: 0.25
Nodes (8): Accounts and access (`auth-service`), Administration (`/admin`, `ADMIN` role), Features, Orientation questionnaire (Angular), Recommendations (`recommendation-service`), Scaffolding, School and program catalog (`catalog-service`), Student profile and transcripts (`profile-service`)

### Community 163 - "DomaineCode"
Cohesion: 0.06
Nodes (24): DomaineCode, BIOMEDICAL, CYBER, DATA, DEV, ELECTRIQUE, ENERGIE, GENIE_CIVIL (+16 more)

### Community 164 - "smoke-test.sh script"
Cohesion: 0.46
Nodes (6): rollback(), remote-deploy.sh script, bad(), check(), ok(), smoke-test.sh script

### Community 167 - "ReleveNotesService"
Cohesion: 0.17
Nodes (6): NoteMatiereDto, ReleveNotesDto, NoteMatiere, ReleveNotes, ReleveNotesMapper, ReleveNotesService

### Community 168 - "Tests E2E"
Cohesion: 0.29
Nodes (6): Ce que couvre le scénario, Lancer le test, Mise à jour, Options, Prérequis, Tests E2E

### Community 172 - "org.springframework.transaction.annotation.Transactional"
Cohesion: 0.14
Nodes (12): StatistiquesService, EcoleAdminService, EcoleService, FiliereAdminService, FiliereService, StudentProfileDto, StudentProfileRequest, StudentProfileMapper (+4 more)

### Community 176 - "TypeBacCode"
Cohesion: 0.17
Nodes (9): TypeBacCode, AUTRE, ECONOMIE, PC, SM_A, SM_B, STE, STM (+1 more)

### Community 177 - "ReleveNotesParcoursIntegrationTest"
Cohesion: 0.23
Nodes (3): ReleveNotesRepository, ReleveNotesParcoursIntegrationTest, ReleveNotesServiceTest

### Community 183 - "3. Découpage pas à pas"
Cohesion: 0.22
Nodes (9): 3. Découpage pas à pas, Étape 0 — Cadrage, validation du plan et branche de travail, Étape 10 — US34 frontend : tableau de bord statistiques, Étape 11 — Intégration de bout en bout, documentation et CI, Étape 12 — Durcissement, revue finale et clôture, Étape 1 — Socle sécurité de `catalog-service`, Étape 2 — US30 backend : CRUD écoles, Étape 5 — US30 frontend : filières, formations et admissions (+1 more)

### Community 188 - "Administration des utilisateurs (US33)"
Cohesion: 0.29
Nodes (6): Administration des utilisateurs (US33), Auth service keys, Endpoints, Exemples via la gateway, Garde-fous, Recherche, filtre et pagination

### Community 190 - "UserDto"
Cohesion: 0.21
Nodes (3): UserDto, AuthResponse, StatutRequest

## Knowledge Gaps
- **141 isolated node(s):** `@angular/animations`, `@angular/compiler`, `tslib`, `zone.js`, `@angular-devkit/build-angular` (+136 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1000 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **60 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Journal des étapes franchies` connect `Journal des étapes franchies` to `UserRepository`, `AdminFiliereDetailComponent`, `list`, `messageErreurAdmin`, `ProblemDetail`, `FormationAdminControllerTest`, `StatistiquesControllerTest`, `AdminCatalogueIntegrationTest`, `EcoleAdminControllerTest`, `admin-catalogue.service.ts`, `org.junit.jupiter.api.Test`, `lombok.RequiredArgsConstructor`, `AuthService`, `UserDto`, `.findWithFilieresById`, `StatistiquesCatalogueDto`, `@angular/router`, `FiliereAdminServiceTest`, `AdminUtilisateursComponent`, `FormationAdminServiceTest`, `AdminStatistiquesComponent`?**
  _High betweenness centrality (0.279) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `EcoleIngenieur` (e.g. with `.filiere()` and `10. Hypothèses à valider avec l'équipe`) actually correct?**
  _`EcoleIngenieur` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `@angular/animations`, `@angular/compiler`, `tslib` to the rest of the system?**
  _141 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `chat` be split into smaller, more focused modules?**
  _Cohesion score 0.125544267053701 - nodes in this community are weakly interconnected._
- **Why does `AuthService` connect `AuthService` to `@angular/router`, `Journal des étapes franchies`, `admin-catalogue.service.ts`, `@angular/core`?**
  _High betweenness centrality (0.081) - this node is a cross-community bridge._
- **Should `ingestion.py` be split into smaller, more focused modules?**
  _Cohesion score 0.12 - nodes in this community are weakly interconnected._
- **Why does `ProblemDetail` connect `ProblemDetail` to `Recommendations`, `@angular/router`, `AuthControllerAdminTest`, `rxjs`, `AuthController.java`, `TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service``, `5. Contrats d'API`, `list`, `.construire`, `API`, `3. Découpage pas à pas`, `7. Découpage pas à pas`, `Journal des étapes franchies`, `Administration des utilisateurs (US33)`?**
  _High betweenness centrality (0.064) - this node is a cross-community bridge._