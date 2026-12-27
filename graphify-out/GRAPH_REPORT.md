# Graph Report - pfa  (2026-12-27)

## Corpus Check
- 446 files · ~190,584 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 80 file(s) not represented in the graph (top: (none) 43, .properties 18, .cmd 9)

## Summary
- 3824 nodes · 11840 edges · 178 communities (110 shown, 68 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 845 edges (avg confidence: 0.87)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `b1971ef9`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- conftest.py
- User
- PasswordResetServiceTest
- UserRepository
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
- app.component.ts
- CatalogueBacProperties
- Filiere.java
- 4. Files to add when implementing
- org.springframework.context.annotation.Bean
- google-sign-in-button.component.ts
- Masari – Page d'accueil (Angular 18)
- @angular/core
- AGENTS.md
- Administration des utilisateurs (US33)
- GoogleConfig.java
- com.micro.service:catalog-service
- com.micro.service:config-service
- com.micro.service:eureka-service
- com.micro.service:profile-service
- com.micro.service:recommendation-service
- com.micro.service:tracking-service
- ReleveNotesParcoursIntegrationTest
- QuestionnaireComponent
- TokenService.java
- Filiere
- RecommandationServiceTest.java
- admin-catalogue.service.ts
- org.junit.jupiter.api.Test
- student-transcripts.component.ts
- API
- ReleveNotesControllerTest
- rag.py
- EcoleControllerTest
- eval_utils.py
- FeignConfig.java
- TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`
- FiliereControllerTest
- dependencies
- ReleveNotesService.java
- main.py
- StudentProfileComponent
- tsconfig.spec.json
- AuthService
- CatalogKind
- org.springframework.transaction.annotation.Transactional
- .ecole
- karma.conf.js
- .construire
- uuid
- ProfileControllerTest
- CatalogComparisonComponent
- AbstractPostgresTest
- PasswordResetMailer
- .depuis
- ReleveNotes
- RecommandationControllerTest.java
- Plan de réalisation du frontend catalogue Masari
- com.fasterxml.jackson.annotation.JsonCreator
- org.springframework.http.ProblemDetail
- .findWithFilieresById
- DomaineFiliere
- EcoleRepository
- 9. Étapes
- 4. Parcours et écrans
- admin_e2e.py
- UserAdminServiceTest
- TokenServiceTest.java
- ReponsesQuestionnaire.java
- ReponsesQuestionnaire
- QdrantVectorStore
- llm.py
- Coach IA — service RAG (Masari)
- 5. Coach IA
- 8. Infrastructure et qualité
- User stories – Plateforme d'orientation vers les écoles d'ingénieurs
- Document fictif — EFIT, filière Génie Logiciel
- DomaineCode
- 2. Catalogue
- 7. Back-office
- Document fictif — EFIT, filière Génie Civil
- Document fictif — IFTD, filière Data Science
- .calculer
- FiliereAdminControllerTest
- 1. Comptes et accès
- 3. Profil et questionnaire
- 4. Recommandation
- auth.service.ts
- AdminFiliereDetailComponent
- install-tool.sh
- coach-ia
- MoteurRecommandationTest
- lombok.RequiredArgsConstructor
- FormationAdminServiceTest
- AdminStatistiquesComponent
- RecommandationServiceTest
- RecommandationControllerTest
- 7. Découpage pas à pas
- PonderationRequest
- AuthControllerAdminTest
- .calculer
- Role
- ReleveNotesController.java
- ClientsContratTest.java
- AdminEcolesComponent
- recommendation.models.ts
- QuestionnaireControllerTest
- PointsAttentionEvaluatorTest
- QuestionnaireService
- Ponderation
- EcoleIngenieur
- RecommendationListComponent
- PonderationControllerTest
- ReponsesQuestionnaireTest.java
- Masari — Engineering school orientation platform
- Azure deployment with Terraform — runbook
- recommendation-list.component.ts
- StudentProfileService
- WeightPanelComponent
- VilleCode
- ctx
- CatalogueIndisponibleException
- EcoleAdminControllerTest
- recommendation-list.component.spec.ts
- ProblemDetail
- Administration — US30, US33, US34
- admin-filieres.component.spec.ts
- MatiereCode
- org.junit.jupiter.api.extension.ExtendWith
- ParametreInvalideException
- CoherenceQuestionnaire
- 3. Découpage pas à pas
- smoke-test.sh script
- profileservice/config/OpenApiConfig.java
- Features
- Tests E2E
- RecommendationApiError
- .setRole
- SecurityConfigTest
- RegisterComponent
- IdentiteJwtTest
- Recommendations
- SecurityTestPublicController
- test_health_docs.py
- StatistiquesUtilisateursDto

## God Nodes (most connected - your core abstractions)
1. `@angular/core` - 71 edges
2. `ReponsesQuestionnaire` - 53 edges
3. `EcoleIngenieur` - 52 edges
4. `Filiere` - 51 edges
5. `DomaineCode` - 47 edges
6. `AuthService` - 46 edges
7. `@angular/common` - 44 edges
8. `EcoleRepository` - 44 edges
9. `GenerateurExplication` - 42 edges
10. `User` - 41 edges

## Surprising Connections (you probably didn't know these)
- `Administration (`/admin`, `ADMIN` role)` --references--> `adminGuard()`  [INFERRED]
  README.md → frontend/src/app/auth/auth.guard.ts
- `Garde-fous` --references--> `ProblemDetail`  [INFERRED]
  pfa-backend/auth-service/README.md → frontend/src/app/recommendation/recommendation.models.ts
- `Erreurs` --references--> `ProblemDetail`  [INFERRED]
  pfa-backend/catalog-service/README.md → frontend/src/app/recommendation/recommendation.models.ts
- `1.2 Règles structurantes` --references--> `ProblemDetail`  [INFERRED]
  README_ADMINISTRATION.md → frontend/src/app/recommendation/recommendation.models.ts
- `2.4 Codes HTTP et format d'erreur` --references--> `ProblemDetail`  [INFERRED]
  README_ADMINISTRATION.md → frontend/src/app/recommendation/recommendation.models.ts

## Import Cycles
- None detected.

## Communities (178 total, 68 thin omitted)

### Community 0 - "conftest.py"
Cohesion: 0.11
Nodes (33): chat(), import_document(), make_pdf(), make_settings(), parse_sse(), reindex_document(), sse_sources(), stream_text() (+25 more)

### Community 1 - "User"
Cohesion: 0.11
Nodes (10): RefreshToken, User, GoogleRequest, LoginRequest, RegisterRequest, RefreshTokenRepository, TokenService, AccessTokenTests (+2 more)

### Community 3 - "UserRepository"
Cohesion: 0.15
Nodes (7): AuthController, MessageResponse, ResetPasswordRequest, UserRepository, PasswordResetService, StatistiquesService, Étape 8 — US34 backend : statistiques utilisateurs et catalogue

### Community 4 - "options"
Cohesion: 0.05
Nodes (45): build, serve, test, builder, configurations, defaultConfiguration, options, development (+37 more)

### Community 5 - "StudentTranscriptsComponent"
Cohesion: 0.11
Nodes (5): MatiereBac, ReleveNotes, TypeEvaluation, LigneNote, StudentTranscriptsComponent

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
Cohesion: 0.13
Nodes (5): HeroComponent, HomeComponent, SchoolsPreviewComponent, StatsComponent, StepsComponent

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
Cohesion: 0.10
Nodes (17): CatalogueFilter, ComparaisonEcolesResponse, ComparaisonFilieresResponse, CritereAdmissionDto, EcoleDetail, EcoleResume, FiliereAvecFormations, FiliereDetail (+9 more)

### Community 21 - "app.component.ts"
Cohesion: 0.17
Nodes (3): AppComponent, FooterComponent, NavbarComponent

### Community 22 - "CatalogueBacProperties"
Cohesion: 0.60
Nodes (3): CatalogueBacProperties, FiliereProperties, MatiereProperties

### Community 30 - "Filiere.java"
Cohesion: 0.16
Nodes (4): CritereAdmission, Formation, StudentProfile, PonderationUtilisateur

### Community 31 - "4. Files to add when implementing"
Cohesion: 0.08
Nodes (23): 1. Decisions, 2. How it runs, 3. Security tests, 4.10 `deploy/smoke-test.sh`, 4.1 `.github/workflows/ci.yml`, 4.2 `.github/workflows/deploy.yml`, 4.3 `.github/workflows/dast.yml`, 4.4 `.github/scripts/install-tool.sh` (+15 more)

### Community 32 - "org.springframework.context.annotation.Bean"
Cohesion: 0.17
Nodes (4): SecurityConfig, SecurityConfig, SecurityConfig, SecurityConfig

### Community 33 - "google-sign-in-button.component.ts"
Cohesion: 0.21
Nodes (5): GoogleCredentialResponse, GoogleIdentityServices, GoogleSignInButtonComponent, initialize(), Window

### Community 34 - "Masari – Page d'accueil (Angular 18)"
Cohesion: 0.40
Nodes (4): Connexion Google, Lancer le projet, Masari – Page d'accueil (Angular 18), Structure

### Community 35 - "@angular/core"
Cohesion: 0.06
Nodes (36): routes, authInterceptor(), ForgotPasswordComponent, LoginComponent, ProfileComponent, ResetPasswordComponent, CritereComparaison, setup() (+28 more)

### Community 37 - "Administration des utilisateurs (US33)"
Cohesion: 0.29
Nodes (6): Administration des utilisateurs (US33), Auth service keys, Endpoints, Exemples via la gateway, Garde-fous, Recherche, filtre et pagination

### Community 45 - "ReleveNotesParcoursIntegrationTest"
Cohesion: 0.23
Nodes (3): ReleveNotesRepository, ReleveNotesParcoursIntegrationTest, ReleveNotesServiceTest

### Community 46 - "QuestionnaireComponent"
Cohesion: 0.07
Nodes (21): minArrayLength(), QuestionnaireComponent, ACTIVITES, ALTERNANCES, APRES_DIPLOME, BUDGETS, DOMAINES, MATIERES (+13 more)

### Community 48 - "Filiere"
Cohesion: 0.14
Nodes (4): Filiere, FiliereMapper, FiliereSpecifications, FiliereSpecificationsTest

### Community 49 - "RecommandationServiceTest.java"
Cohesion: 0.06
Nodes (29): CatalogueClient, CritereDto, EcoleDto, FiliereReferenceDto, FormationDto, MatiereForteDto, ProfilDto, ResumeAcademiqueDto (+21 more)

### Community 50 - "admin-catalogue.service.ts"
Cohesion: 0.05
Nodes (27): AdminCatalogueService, CritereAdmissionAdminRequest, EcoleAdminRequest, FiliereAdmin, FiliereAdminDetail, FiliereAdminRequest, FormationAdminRequest, FormulaireEcole (+19 more)

### Community 51 - "org.junit.jupiter.api.Test"
Cohesion: 0.04
Nodes (14): ApiGatewayApplicationTests, AuthServiceApplicationTests, SecurityConfigTest, CatalogParcoursIntegrationTest, FormationAdminControllerTest, PageableFactoryTest, GlobalExceptionHandlerTest, ConfigServiceApplicationTests (+6 more)

### Community 52 - "student-transcripts.component.ts"
Cohesion: 0.11
Nodes (13): fr, FiliereBac, NiveauBac, NoteMatiere, ReleveNotesService, ResumeAcademique, ChampProfil, TYPES_BAC (+5 more)

### Community 53 - "API"
Cohesion: 0.12
Nodes (16): Administration (US30, US34), API, catalog-service, Comparaison (RF10), Configuration, Documentation interactive, Données de démonstration, Démarrage local (+8 more)

### Community 55 - "rag.py"
Cohesion: 0.08
Nodes (24): content_hash(), extract_text(), normalize_filter_value(), split_passages(), _split_sentences(), LLMMessage, build_refusal(), build_system_prompt() (+16 more)

### Community 57 - "eval_utils.py"
Cohesion: 0.11
Nodes (18): get_settings(), Settings, OllamaEmbedder, ChatFilters, evaluate_threshold(), main(), source_list(), build_service() (+10 more)

### Community 58 - "FeignConfig.java"
Cohesion: 0.06
Nodes (14): Configuration, Démarrage local, Logs, Moteur de score, Points d'attention, recommendation-service, Score final et tri, Sous-scores (0–100) (+6 more)

### Community 59 - "TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`"
Cohesion: 0.12
Nodes (14): 10. Hypothèses à valider avec l'équipe, 1. Contexte, 2. Exigences à réaliser, 3. Règles de travail (obligatoires), 4. Modèle de données (déjà créé : lis le code, ne le recrée pas), 5. Contrat d'API (base : `/catalog`), 6. Bonnes pratiques à respecter, 8. Hors périmètre (ne pas faire) (+6 more)

### Community 61 - "dependencies"
Cohesion: 0.08
Nodes (24): dependencies, @angular/animations, @angular/cdk, @angular/common, @angular/compiler, @angular/core, @angular/forms, @angular/material (+16 more)

### Community 62 - "ReleveNotesService.java"
Cohesion: 0.12
Nodes (14): CategorieMatiere, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES, MATHEMATIQUES, PHYSIQUE_CHIMIE, SCIENCES_AGRONOMIQUES (+6 more)

### Community 63 - "main.py"
Cohesion: 0.07
Nodes (19): AuthError, get_current_principal(), get_verifier(), JwtVerifier, Principal, require_admin(), DocumentExtractionError, UnsupportedDocumentType (+11 more)

### Community 65 - "tsconfig.spec.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 66 - "AuthService"
Cohesion: 0.05
Nodes (19): 6. Structure Angular suggérée, ADMIN_ROUTES, AdminShellComponent, EnfantTestComponent, HoteTestComponent, adminGuard(), authGuard(), EtatAuth (+11 more)

### Community 67 - "CatalogKind"
Cohesion: 0.10
Nodes (4): CatalogDetailComponent, CatalogListComponent, CatalogKind, ComparisonSelectionService

### Community 68 - "org.springframework.transaction.annotation.Transactional"
Cohesion: 0.13
Nodes (9): CatalogueBacService, NiveauBac, DEUXIEME_BAC, PREMIERE_BAC, FiliereBacDto, MatiereBacDto, NoteMatiereRequest, ReleveNotesRequest (+1 more)

### Community 69 - ".ecole"
Cohesion: 0.11
Nodes (4): ComparaisonService, FiliereMapperTest, ComparaisonServiceTest, FiliereServiceTest

### Community 70 - "karma.conf.js"
Cohesion: 0.29
Nodes (3): browserBinary, fs, path

### Community 77 - ".construire"
Cohesion: 0.13
Nodes (11): Contrat questionnaire — version 2, Resultat, SousScoreDomaine, Contraintes, Domaine, Objectifs, SousScoresTest, ReponsesTestBuilder (+3 more)

### Community 78 - "uuid"
Cohesion: 0.11
Nodes (9): StatistiquesServiceTest, StudentProfileRepository, StatistiquesRecommandationDto, PonderationInvalideException, PonderationUtilisateurRepository, QuestionnaireSubmissionRepository, StatistiquesService, StatistiquesServiceTest (+1 more)

### Community 81 - "AbstractPostgresTest"
Cohesion: 0.17
Nodes (3): DockerDisponibleCondition, AbstractPostgresTest, DockerDisponibleCondition

### Community 84 - "ReleveNotes"
Cohesion: 0.15
Nodes (9): TypeEvaluation, CONTROLE_CONTINU, EXAMEN_NATIONAL, EXAMEN_REGIONAL, NoteMatiereDto, ReleveNotesDto, NoteMatiere, ReleveNotes (+1 more)

### Community 86 - "Plan de réalisation du frontend catalogue Masari"
Cohesion: 0.12
Nodes (16): 1. Objectif, 2. Etat actuel du projet, 3. Alignement avec le design existant, 5. Contrat d'intégration API, 7. Critères d'acceptation frontend, 8. Ordre conseillé d'implémentation, 9. Références du dépôt, A réaliser côté frontend (+8 more)

### Community 87 - "com.fasterxml.jackson.annotation.JsonCreator"
Cohesion: 0.04
Nodes (33): ActiviteCode, ANALYSER, CONSTRUIRE, EXPERIMENTER, ORGANISER, PROGRAMMER, ApresDiplomeCode, EMPLOI (+25 more)

### Community 88 - "org.springframework.http.ProblemDetail"
Cohesion: 0.12
Nodes (3): AuthExceptionHandler, GlobalExceptionHandler, GlobalExceptionHandler

### Community 89 - ".findWithFilieresById"
Cohesion: 0.12
Nodes (5): EcoleAdminRequest, EcoleAdminService, EcoleMapperTest, EcoleAdminServiceTest, EcoleServiceTest

### Community 90 - "DomaineFiliere"
Cohesion: 0.07
Nodes (23): RepartitionDomaine, RepartitionVille, StatistiquesCatalogueDto, DomaineFiliere, BIOMEDICAL, CYBER, DATA, DEV (+15 more)

### Community 91 - "EcoleRepository"
Cohesion: 0.11
Nodes (10): EcoleRepository, AdminCatalogueIntegrationTest, CatalogServiceApplicationTests, EcoleRepositoryTest, FiliereRepositoryTest, StatistiquesCatalogueIntegrationTest, AbstractPostgresTest, CatalogTestData (+2 more)

### Community 92 - "9. Étapes"
Cohesion: 0.29
Nodes (7): 9. Étapes, Étape 0 : prérequis, Étape 4 : filtres, RF7, Étape 5 : comparaison, RF10, Étape 6 : intégration et couverture, Étape 7 : DevOps (CI et conteneur), Étape 8 : clôture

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
Cohesion: 0.12
Nodes (3): JwtConfig, RsaKeyProperties, JwksController

### Community 98 - "ReponsesQuestionnaire"
Cohesion: 0.07
Nodes (16): BudgetCode, DE_30K_A_60K, DE_60K_A_90K, MOINS_30K, PLUS_90K, PointAttentionDto, ReponsesQuestionnaire, Gravite (+8 more)

### Community 100 - "llm.py"
Cohesion: 0.10
Nodes (3): Embedder, ChatLLM, OllamaChatLLM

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

### Community 106 - "DomaineCode"
Cohesion: 0.06
Nodes (15): DomaineCode, BIOMEDICAL, CYBER, DATA, DEV, ELECTRIQUE, ENERGIE, GENIE_CIVIL (+7 more)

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
Cohesion: 0.11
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

### Community 116 - "auth.service.ts"
Cohesion: 0.05
Nodes (28): Forme des réponses à typer côté Angular, Page, AdminUtilisateursComponent, Confirmation, FiltreRole, bouton(), choisirRole(), configurer() (+20 more)

### Community 117 - "AdminFiliereDetailComponent"
Cohesion: 0.09
Nodes (11): FormationAdmin, ChampErreur, codeErreurAdmin(), CorpsProbleme, messageErreurAdmin(), MESSAGES_CODE, messagesChamps(), AdminFiliereDetailComponent (+3 more)

### Community 124 - "lombok.RequiredArgsConstructor"
Cohesion: 0.18
Nodes (19): StatistiquesController, EcoleAdminController, EcoleController, FiliereAdminController, FiliereController, FormationAdminController, StatistiquesCatalogueController, EcoleService (+11 more)

### Community 125 - "FormationAdminServiceTest"
Cohesion: 0.13
Nodes (5): CritereAdmissionRequest, FormationAdminRequest, CritereAdmissionRepository, FormationAdminService, FormationAdminServiceTest

### Community 126 - "AdminStatistiquesComponent"
Cohesion: 0.12
Nodes (14): AdminStatistiquesComponent, LigneRepartition, bloc(), element(), normaliser(), texte(), texteDe(), AdminStatistiquesService (+6 more)

### Community 129 - "7. Découpage pas à pas"
Cohesion: 0.08
Nodes (26): Pondérations, CritereNonEvaluable, 10. Commandes utiles, 11. Journal d'avancement, 1.1 Où vit la logique, 1.2 Décisions structurantes (et pourquoi), 1. Décisions d'architecture, 3.1 Axes et poids par défaut (+18 more)

### Community 130 - "PonderationRequest"
Cohesion: 0.15
Nodes (3): PonderationRequest, PonderationService, PonderationServiceTest

### Community 132 - ".calculer"
Cohesion: 0.11
Nodes (7): AlternanceCode, NON, OUI, PEU_IMPORTE, Resultat, SousScoreAlternance, Alternance

### Community 133 - "Role"
Cohesion: 0.11
Nodes (6): Role, ADMIN, STUDENT, RoleRequest, UserSpecifications, UserSpecificationsTest

### Community 135 - "ClientsContratTest.java"
Cohesion: 0.08
Nodes (12): CategorieMatiereCode, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES, MATHEMATIQUES, PHYSIQUE_CHIMIE, SCIENCES_AGRONOMIQUES (+4 more)

### Community 136 - "AdminEcolesComponent"
Cohesion: 0.12
Nodes (7): EcoleAdmin, AdminEcolesComponent, formulaireVide(), creer(), page(), saisir(), stable()

### Community 137 - "recommendation.models.ts"
Cohesion: 0.16
Nodes (17): RFC-9457, CODE_QUESTIONNAIRE_ABSENT, ConditionsAcces, CritereNonEvaluable, CritereScore, DerniereSoumission, EcoleRecommandee, FormationRecommandee (+9 more)

### Community 138 - "QuestionnaireControllerTest"
Cohesion: 0.18
Nodes (3): QuestionnaireSubmissionResponse, QuestionnaireAbsentException, QuestionnaireControllerTest

### Community 140 - "QuestionnaireService"
Cohesion: 0.21
Nodes (4): DerniereSoumissionResponse, QuestionnaireSubmission, QuestionnaireService, QuestionnaireServiceTest

### Community 142 - "EcoleIngenieur"
Cohesion: 0.24
Nodes (3): EcoleIngenieur, EcoleSpecifications, EcoleSpecificationsTest

### Community 143 - "RecommendationListComponent"
Cohesion: 0.13
Nodes (3): RecommendationListComponent, DomaineCode, GravitePointAttention

### Community 146 - "Masari — Engineering school orientation platform"
Cohesion: 0.11
Nodes (17): API overview, Architecture, Backend, Configuration, End-to-end administration (stack requise), Frontend, Getting started (Docker), Infrastructure (+9 more)

### Community 147 - "Azure deployment with Terraform — runbook"
Cohesion: 0.12
Nodes (16): 0. Prerequisites, 10. Day-2 operations, 1. Repository files, 2. Prepare the deploy SSH key, 3. Configure and apply Terraform, 4. Point DNS at the VM, 5. Prepare the VM, 6. Configure GitHub (+8 more)

### Community 148 - "recommendation-list.component.ts"
Cohesion: 0.27
Nodes (7): Ponderation, PonderationDetail, RecommandationResponse, RecommendationService, AxePonderation, DefinitionAxe, Étape 8 — Frontend : modèles et service

### Community 149 - "StudentProfileService"
Cohesion: 0.21
Nodes (5): StudentProfileDto, StudentProfileRequest, StudentProfileMapper, StudentProfileService, StudentProfileServiceTest

### Community 150 - "WeightPanelComponent"
Cohesion: 0.18
Nodes (3): extrairePoids(), sommePoids(), WeightPanelComponent

### Community 151 - "VilleCode"
Cohesion: 0.13
Nodes (13): VilleCode, AGADIR, CASABLANCA, EL_JADIDA, FES, KENITRA, MARRAKECH, MEKNES (+5 more)

### Community 152 - "ctx"
Cohesion: 0.16
Nodes (5): ctx(), FakeLLM, HashingEmbedder, make_token(), rsa_keys()

### Community 153 - "CatalogueIndisponibleException"
Cohesion: 0.21
Nodes (4): CatalogueClientFallbackFactory, ProfilClientFallbackFactory, ResilienceConfig, CatalogueIndisponibleException

### Community 155 - "recommendation-list.component.spec.ts"
Cohesion: 0.21
Nodes (11): url(), element(), text(), conditionsAcces(), critereScore(), ecoleRecommandee(), formationRecommandee(), pointAttention() (+3 more)

### Community 156 - "ProblemDetail"
Cohesion: 0.20
Nodes (10): ProblemDetail, API, Erreurs (`ProblemDetail`, RFC 9457), 5.1 Existant, à faire évoluer, 5.2 Pondérations (US17), 5.3 Classement (US14 / US15 / US16), 5.4 Erreurs, 5. Contrats d'API (+2 more)

### Community 157 - "Administration — US30, US33, US34"
Cohesion: 0.17
Nodes (11): 0. Décisions à valider (étape 0), 2.1 US30 — Administration du catalogue (`catalog-service`), 2.2 US33 — Utilisateurs et rôles (`auth-service`), 2.3 US34 — Statistiques (`ADMIN`), 2.4 Codes HTTP et format d'erreur, 2. Contrats d'API, 4. Stratégie de tests, 5. Risques et parades (+3 more)

### Community 158 - "admin-filieres.component.spec.ts"
Cohesion: 0.29
Nodes (8): ecole(), cocher(), creer(), detail(), filiere(), page(), saisir(), stable()

### Community 159 - "MatiereCode"
Cohesion: 0.18
Nodes (8): MatiereCode, CHIMIE, INFORMATIQUE, LANGUES, MATHS, PHYSIQUE, SCIENCES_INGENIEUR, SVT

### Community 163 - "3. Découpage pas à pas"
Cohesion: 0.22
Nodes (9): 3. Découpage pas à pas, Étape 0 — Cadrage, validation du plan et branche de travail, Étape 10 — US34 frontend : tableau de bord statistiques, Étape 11 — Intégration de bout en bout, documentation et CI, Étape 12 — Durcissement, revue finale et clôture, Étape 1 — Socle sécurité de `catalog-service`, Étape 2 — US30 backend : CRUD écoles, Étape 5 — US30 frontend : filières, formations et admissions (+1 more)

### Community 164 - "smoke-test.sh script"
Cohesion: 0.46
Nodes (6): rollback(), remote-deploy.sh script, bad(), check(), ok(), smoke-test.sh script

### Community 167 - "Features"
Cohesion: 0.25
Nodes (8): Accounts and access (`auth-service`), Administration (`/admin`, `ADMIN` role), Features, Orientation questionnaire (Angular), Recommendations (`recommendation-service`), Scaffolding, School and program catalog (`catalog-service`), Student profile and transcripts (`profile-service`)

### Community 168 - "Tests E2E"
Cohesion: 0.29
Nodes (6): Ce que couvre le scénario, Lancer le test, Mise à jour, Options, Prérequis, Tests E2E

### Community 169 - "RecommendationApiError"
Cohesion: 0.29
Nodes (3): corpsProbleme(), extraireChamps(), RecommendationApiError

### Community 174 - "Recommendations"
Cohesion: 0.50
Nodes (4): Error codes, Questionnaire contract (version 2), Recommendations, Response shape

## Knowledge Gaps
- **141 isolated node(s):** `@angular/animations`, `@angular/compiler`, `tslib`, `zone.js`, `@angular-devkit/build-angular` (+136 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 965 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **68 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Journal des étapes franchies` connect `AuthService` to `User`, `EcoleAdminControllerTest`, `AdminEcolesComponent`, `uuid`, `FiliereAdminControllerTest`, `StatistiquesUtilisateursDto`, `admin-catalogue.service.ts`, `org.junit.jupiter.api.Test`, `auth.service.ts`, `AdminFiliereDetailComponent`, `FormationAdminServiceTest`, `.findWithFilieresById`, `DomaineFiliere`, `EcoleRepository`, `ProblemDetail`, `Administration — US30, US33, US34`, `AdminStatistiquesComponent`, `UserAdminServiceTest`?**
  _High betweenness centrality (0.266) - this node is a cross-community bridge._
- **What connects `@angular/animations`, `@angular/compiler`, `tslib` to the rest of the system?**
  _141 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `conftest.py` be split into smaller, more focused modules?**
  _Cohesion score 0.11168831168831168 - nodes in this community are weakly interconnected._
- **Why does `AuthService` connect `AuthService` to `google-sign-in-button.component.ts`, `@angular/core`, `home.component.ts`, `admin-catalogue.service.ts`, `auth.service.ts`, `student-transcripts.component.ts`?**
  _High betweenness centrality (0.091) - this node is a cross-community bridge._
- **Should `User` be split into smaller, more focused modules?**
  _Cohesion score 0.10505050505050505 - nodes in this community are weakly interconnected._
- **Why does `ProblemDetail` connect `ProblemDetail` to `7. Découpage pas à pas`, `AuthService`, `3. Découpage pas à pas`, `Administration des utilisateurs (US33)`, `AuthController.java`, `recommendation.models.ts`, `.construire`, `Recommendations`, `recommendation-list.component.ts`, `API`, `TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service``, `Administration — US30, US33, US34`?**
  _High betweenness centrality (0.061) - this node is a cross-community bridge._
- **Should `options` be split into smaller, more focused modules?**
  _Cohesion score 0.050241545893719805 - nodes in this community are weakly interconnected._