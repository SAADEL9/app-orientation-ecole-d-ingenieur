# Graph Report - pfa  (2026-12-31)

## Corpus Check
- 451 files · ~215,753 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 80 file(s) not represented in the graph (top: (none) 43, .properties 18, .cmd 9)

## Summary
- 3874 nodes · 11960 edges · 194 communities (115 shown, 79 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 846 edges (avg confidence: 0.87)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `e1d5f5b3`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- import_document
- ingestion.py
- PasswordResetService
- AuthController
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
- EcoleControllerTest.java
- @angular/core
- AdminEcolesComponent
- io.swagger.v3.oas.annotations.Operation
- Filiere.java
- 4. Files to add when implementing
- org.springframework.context.annotation.Bean
- google-sign-in-button.component.ts
- Masari – Page d'accueil (Angular 18)
- lombok.RequiredArgsConstructor
- AGENTS.md
- org.springframework.stereotype.Service
- GoogleConfig.java
- com.micro.service:catalog-service
- com.micro.service:config-service
- com.micro.service:eureka-service
- com.micro.service:profile-service
- com.micro.service:recommendation-service
- com.micro.service:tracking-service
- AdminCatalogueService
- QuestionnaireComponent
- User
- ClientsContratTest
- ReponsesQuestionnaire
- admin-filiere-detail.component.ts
- org.junit.jupiter.api.Test
- .construire
- API
- ComparaisonService
- rag.py
- CatalogListComponent
- eval_utils.py
- ReleveNotesController.java
- TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`
- coach.service.ts
- dependencies
- ReleveNotesService.java
- main.py
- StudentProfileComponent
- tsconfig.spec.json
- .reponsesValides
- FeignConfigTest
- recommendation.models.ts
- .ecole
- karma.conf.js
- VilleCode
- UserRepository
- ProfileControllerTest
- RecommendationListComponent
- .toDetail
- Ponderation
- .creer
- ProfilDto
- RecommandationControllerTest.java
- Plan de réalisation du frontend catalogue Masari
- com.fasterxml.jackson.annotation.JsonCreator
- org.springframework.http.ProblemDetail
- .findWithFilieresById
- uuid
- StatutEcole
- WeightPanelComponent
- 4. Parcours et écrans
- admin_e2e.py
- UserAdminServiceTest
- TokenServiceTest.java
- RecommendationApiError
- AuthService
- QdrantVectorStore
- EcoleIngenieur
- Coach IA — service RAG (Masari)
- 5. Coach IA
- 8. Infrastructure et qualité
- User stories – Plateforme d'orientation vers les écoles d'ingénieurs
- Document fictif — EFIT, filière Génie Logiciel
- FiliereAdminControllerTest
- 2. Catalogue
- 7. Back-office
- Document fictif — EFIT, filière Génie Civil
- Document fictif — IFTD, filière Data Science
- .calculer
- FiliereAdminService
- 1. Comptes et accès
- 3. Profil et questionnaire
- 4. Recommandation
- auth.service.ts
- .calculer
- install-tool.sh
- coach-ia
- MoteurRecommandationTest
- admin-documents.component.ts
- FormationAdminServiceTest
- messageErreurAdmin
- RecommandationServiceTest
- RecommandationControllerTest
- ProblemDetail
- PonderationRequest
- AuthControllerAdminTest
- GenerateurExplication
- admin-catalogue.service.ts
- ReleveNotesControllerTest
- Role
- QuestionnaireControllerTest
- PointsAttentionEvaluatorTest
- catalogservice/support/DockerDisponibleCondition.java
- recommendation-list.component.ts
- RecommandationServiceTest.java
- 9. Étapes
- PonderationControllerTest
- assertthat
- Masari — Engineering school orientation platform
- Azure deployment with Terraform — runbook
- recommendation-list.component.spec.ts
- FiliereControllerTest
- CatalogueClientFallbackFactory
- CatalogDetailComponent
- conftest.py
- NavbarComponent
- Recommandations d'orientation — US14 à US17
- QuestionnaireService
- .calculer
- Administration — US30, US33, US34
- CatalogComparisonComponent
- Features
- FormationAdminControllerTest
- 7. Découpage pas à pas
- CoherenceQuestionnaire
- DomaineCode
- smoke-test.sh script
- ProfileParcoursIntegrationTest
- org.springframework.transaction.annotation.Transactional
- Tests E2E
- AdminCatalogueIntegrationTest
- CatalogueClientFallbackFactoryTest.java
- EcoleAdminControllerTest
- StudentProfileService
- 5. Contrat d'API (base : `/catalog`)
- CategorieMatiereCode
- org.springframework.web.bind.annotation.ResponseStatus
- TypeBacCode
- ReleveNotesParcoursIntegrationTest
- admin-filiere-detail.component.spec.ts
- llm.py
- org.springframework.context.annotation.Configuration
- PasswordResetToken
- 3. Découpage pas à pas
- UserAdminService.java
- SecurityConfigTest
- test_ingestion.py
- PasswordResetMailer
- Administration des utilisateurs (US33)
- .setRole
- com.nimbusds.jose.jwk.RSAKey
- IdentiteJwtTest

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
- `6. Structure Angular suggérée` --references--> `authGuard()`  [INFERRED]
  FRONTEND_CATALOGUE_PLAN.md → frontend/src/app/auth/auth.guard.ts
- `Catalogue dans l'application Angular` --references--> `authGuard()`  [INFERRED]
  README_PROJET_REALISE.md → frontend/src/app/auth/auth.guard.ts
- `Étape 9 — Frontend : écran « Mes recommandations » (US14/US15)` --references--> `authGuard()`  [INFERRED]
  README_RECOMMANDATIONS.md → frontend/src/app/auth/auth.guard.ts
- `1.1 Où vit la logique` --references--> `adminGuard()`  [INFERRED]
  README_ADMINISTRATION.md → frontend/src/app/auth/auth.guard.ts

## Import Cycles
- None detected.

## Communities (194 total, 79 thin omitted)

### Community 0 - "import_document"
Cohesion: 0.13
Nodes (30): chat(), import_document(), parse_sse(), reindex_document(), sse_sources(), stream_text(), auth(), test_admin_endpoints_require_admin_role() (+22 more)

### Community 1 - "ingestion.py"
Cohesion: 0.12
Nodes (8): content_hash(), DocumentExtractionError, extract_text(), split_passages(), _split_sentences(), UnsupportedDocumentType, DocumentFields, utc_now_iso()

### Community 2 - "PasswordResetService"
Cohesion: 0.19
Nodes (3): PasswordResetTokenRepository, PasswordResetService, PasswordResetServiceTest

### Community 3 - "AuthController"
Cohesion: 0.14
Nodes (7): AuthController, ForgotPasswordRequest, GoogleRequest, LoginRequest, MessageResponse, RegisterRequest, ResetPasswordRequest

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
Cohesion: 0.12
Nodes (5): UserMapper, Provider, GOOGLE, LOCAL, Étape 6 — US33 backend : gestion des utilisateurs et des rôles

### Community 9 - "AdminFiliereDetailComponent"
Cohesion: 0.12
Nodes (5): FormationAdmin, FormationAdminRequest, AdminFiliereDetailComponent, critereVide(), formationVide()

### Community 10 - "org.springframework.boot.autoconfigure.SpringBootApplication"
Cohesion: 0.10
Nodes (9): ApiGatewayApplication, AuthServiceApplication, CatalogServiceApplication, ConfigServiceApplication, EurekaServiceApplication, ProfileServiceApplication, RecommendationServiceApplication, PfaBackendApplication (+1 more)

### Community 11 - "Masari - Etat reel du projet realise"
Cohesion: 0.07
Nodes (26): Application Angular, Architecture du backend, Authentification et autorisations, Avec Docker Compose, Backend, Catalogue dans l'application Angular, Catalogue des ecoles et filieres, Ce qui a ete realise (+18 more)

### Community 15 - "tsconfig.app.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 20 - "EcoleControllerTest.java"
Cohesion: 0.07
Nodes (27): CatalogueFilter, ComparaisonEcolesResponse, ComparaisonFilieresResponse, CritereAdmissionDto, EcoleDetail, EcoleResume, FiliereAvecFormations, FiliereDetail (+19 more)

### Community 21 - "@angular/core"
Cohesion: 0.05
Nodes (30): ADMIN_ROUTES, AppComponent, DashboardTestComponent, routes, adminGuard(), authGuard(), EtatAuth, studentGuard() (+22 more)

### Community 22 - "AdminEcolesComponent"
Cohesion: 0.12
Nodes (10): EcoleAdmin, EcoleAdminRequest, AdminEcolesComponent, FormulaireEcole, formulaireVide(), creer(), page(), saisir() (+2 more)

### Community 23 - "io.swagger.v3.oas.annotations.Operation"
Cohesion: 0.14
Nodes (4): EcoleController, FiliereController, ReleveNotesController, Étape 3 : lecture, RF6, RF8, RF9

### Community 30 - "Filiere.java"
Cohesion: 0.17
Nodes (4): CritereAdmission, Formation, StudentProfile, PonderationUtilisateur

### Community 31 - "4. Files to add when implementing"
Cohesion: 0.08
Nodes (23): 1. Decisions, 2. How it runs, 3. Security tests, 4.10 `deploy/smoke-test.sh`, 4.1 `.github/workflows/ci.yml`, 4.2 `.github/workflows/deploy.yml`, 4.3 `.github/workflows/dast.yml`, 4.4 `.github/scripts/install-tool.sh` (+15 more)

### Community 32 - "org.springframework.context.annotation.Bean"
Cohesion: 0.16
Nodes (4): SecurityConfig, SecurityConfig, SecurityConfig, SecurityConfig

### Community 33 - "google-sign-in-button.component.ts"
Cohesion: 0.21
Nodes (5): GoogleCredentialResponse, GoogleIdentityServices, GoogleSignInButtonComponent, initialize(), Window

### Community 34 - "Masari – Page d'accueil (Angular 18)"
Cohesion: 0.40
Nodes (4): Connexion Google, Lancer le projet, Masari – Page d'accueil (Angular 18), Structure

### Community 35 - "lombok.RequiredArgsConstructor"
Cohesion: 0.26
Nodes (13): StatistiquesController, StatistiquesUtilisateursDto, EcoleAdminController, FiliereAdminController, FormationAdminController, StatistiquesCatalogueController, SecurityTestPublicController, CatalogueBacController (+5 more)

### Community 37 - "org.springframework.stereotype.Service"
Cohesion: 0.15
Nodes (8): StatistiquesRecommandationDto, PonderationUtilisateurRepository, QuestionnaireSubmissionRepository, StatistiquesService, StatistiquesControllerTest, StatistiquesServiceTest, Journal des étapes franchies, Étape 9 — US34 backend : statistiques d'activité recommandation

### Community 45 - "AdminCatalogueService"
Cohesion: 0.09
Nodes (5): AdminCatalogueService, AdminShellComponent, EnfantTestComponent, HoteTestComponent, Étape 4 — US30 frontend : shell admin et écran écoles

### Community 46 - "QuestionnaireComponent"
Cohesion: 0.07
Nodes (21): minArrayLength(), QuestionnaireComponent, ACTIVITES, ALTERNANCES, APRES_DIPLOME, BUDGETS, DOMAINES, MATIERES (+13 more)

### Community 47 - "User"
Cohesion: 0.15
Nodes (7): RefreshToken, User, RefreshTokenRepository, TokenService, AccessTokenTests, RefreshTokenTests, TokenServiceTest

### Community 49 - "ReponsesQuestionnaire"
Cohesion: 0.06
Nodes (21): ActiviteCode, ANALYSER, CONSTRUIRE, EXPERIMENTER, ORGANISER, PROGRAMMER, PointAttentionDto, ReponsesQuestionnaire (+13 more)

### Community 50 - "admin-filiere-detail.component.ts"
Cohesion: 0.08
Nodes (21): FiliereAdmin, FiliereAdminDetail, FiliereAdminRequest, ecole(), FormulaireCritere, FormulaireFormation, AdminFilieresComponent, FormulaireFiliere (+13 more)

### Community 51 - "org.junit.jupiter.api.Test"
Cohesion: 0.05
Nodes (13): ApiGatewayApplicationTests, AuthServiceApplicationTests, SecurityConfigTest, StatistiquesControllerTest, CatalogParcoursIntegrationTest, CatalogueFilterTest, GlobalExceptionHandlerTest, ConfigServiceApplicationTests (+5 more)

### Community 52 - ".construire"
Cohesion: 0.20
Nodes (7): Contrat questionnaire — version 2, Resultat, SousScoreDomaine, Domaine, Objectifs, ReponsesTestBuilder, 2. Contrat canonique du questionnaire

### Community 53 - "API"
Cohesion: 0.12
Nodes (16): Administration (US30, US34), API, catalog-service, Comparaison (RF10), Configuration, Documentation interactive, Données de démonstration, Démarrage local (+8 more)

### Community 54 - "ComparaisonService"
Cohesion: 0.17
Nodes (3): ComparaisonInvalideException, ComparaisonService, ComparaisonServiceTest

### Community 55 - "rag.py"
Cohesion: 0.09
Nodes (25): normalize_filter_value(), ChatLLM, LLMMessage, build_refusal(), build_system_prompt(), format_passages(), is_refusal_answer(), _normalize_french() (+17 more)

### Community 57 - "eval_utils.py"
Cohesion: 0.15
Nodes (16): get_settings(), Settings, build_retrieval_query(), evaluate_threshold(), main(), source_list(), build_service(), ingest_fixtures() (+8 more)

### Community 59 - "TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`"
Cohesion: 0.18
Nodes (8): 10. Hypothèses à valider avec l'équipe, 1. Contexte, 2. Exigences à réaliser, 3. Règles de travail (obligatoires), 4. Modèle de données (déjà créé : lis le code, ne le recrée pas), 6. Bonnes pratiques à respecter, 8. Hors périmètre (ne pas faire), TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`

### Community 60 - "coach.service.ts"
Cohesion: 0.12
Nodes (10): ChatbotComponent, ChatMessage, buildHistory(), ChatHistoryMessage, CoachService, CoachSource, CoachStreamHandlers, errorMessage() (+2 more)

### Community 61 - "dependencies"
Cohesion: 0.08
Nodes (24): dependencies, @angular/animations, @angular/cdk, @angular/common, @angular/compiler, @angular/core, @angular/forms, @angular/material (+16 more)

### Community 62 - "ReleveNotesService.java"
Cohesion: 0.07
Nodes (29): CatalogueBacProperties, FiliereProperties, MatiereProperties, CatalogueBacService, CategorieMatiere, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE (+21 more)

### Community 63 - "main.py"
Cohesion: 0.06
Nodes (18): AuthError, get_current_principal(), get_verifier(), JwtVerifier, Principal, require_admin(), Embedder, OllamaEmbedder (+10 more)

### Community 65 - "tsconfig.spec.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 68 - "recommendation.models.ts"
Cohesion: 0.16
Nodes (17): RFC-9457, CODE_QUESTIONNAIRE_ABSENT, ConditionsAcces, CritereNonEvaluable, CritereScore, DerniereSoumission, EcoleRecommandee, FormationRecommandee (+9 more)

### Community 70 - "karma.conf.js"
Cohesion: 0.29
Nodes (3): browserBinary, fs, path

### Community 77 - "VilleCode"
Cohesion: 0.12
Nodes (13): VilleCode, AGADIR, CASABLANCA, EL_JADIDA, FES, KENITRA, MARRAKECH, MEKNES (+5 more)

### Community 78 - "UserRepository"
Cohesion: 0.33
Nodes (3): UserRepository, StatistiquesService, Étape 8 — US34 backend : statistiques utilisateurs et catalogue

### Community 80 - "RecommendationListComponent"
Cohesion: 0.13
Nodes (3): RecommendationListComponent, DomaineCode, GravitePointAttention

### Community 82 - "Ponderation"
Cohesion: 0.20
Nodes (3): PoidsEffectifs, Ponderation, PonderationTest

### Community 84 - "ProfilDto"
Cohesion: 0.12
Nodes (8): CatalogueClient, ProfilDto, ProfilClient, ProfilClient, RecommandationService, CatalogueIndisponibleTest, SondeCatalogueController, Étape 3 — Clients Feign catalogue et profil

### Community 86 - "Plan de réalisation du frontend catalogue Masari"
Cohesion: 0.12
Nodes (17): 1. Objectif, 2. Etat actuel du projet, 3. Alignement avec le design existant, 5. Contrat d'intégration API, 6. Structure Angular suggérée, 7. Critères d'acceptation frontend, 8. Ordre conseillé d'implémentation, 9. Références du dépôt (+9 more)

### Community 87 - "com.fasterxml.jackson.annotation.JsonCreator"
Cohesion: 0.04
Nodes (38): MatiereForteDto, ResumeAcademiqueDto, AlternanceCode, NON, OUI, PEU_IMPORTE, ApresDiplomeCode, EMPLOI (+30 more)

### Community 88 - "org.springframework.http.ProblemDetail"
Cohesion: 0.11
Nodes (4): AuthExceptionHandler, GlobalExceptionHandler, GlobalExceptionHandler, PonderationInvalideException

### Community 89 - ".findWithFilieresById"
Cohesion: 0.17
Nodes (3): EcoleAdminRequest, EcoleAdminService, EcoleAdminServiceTest

### Community 90 - "uuid"
Cohesion: 0.08
Nodes (13): RepartitionDomaine, RepartitionVille, StatistiquesCatalogueDto, DemandeInvalideException, CritereAdmissionRepository, EcoleRepository, RepartitionVille, FiliereRepository (+5 more)

### Community 91 - "StatutEcole"
Cohesion: 0.14
Nodes (10): PageableFactory, StatutEcole, PRIVE, PUBLIC, ParametreInvalideException, CatalogServiceApplicationTests, EcoleRepositoryTest, FiliereRepositoryTest (+2 more)

### Community 92 - "WeightPanelComponent"
Cohesion: 0.17
Nodes (3): extrairePoids(), sommePoids(), WeightPanelComponent

### Community 93 - "4. Parcours et écrans"
Cohesion: 0.33
Nodes (6): 4. Parcours et écrans, A. Catalogue des écoles, B. Catalogue des filières, C. Fiche école, D. Fiche filière, E. Comparaison

### Community 94 - "admin_e2e.py"
Cohesion: 0.09
Nodes (10): ClientApi, code_probleme(), corps_route(), est_date_iso(), main(), parser_arguments(), prefixes_docker(), psql() (+2 more)

### Community 95 - "UserAdminServiceTest"
Cohesion: 0.14
Nodes (5): UserDto, AuthResponse, UserAdminService, Executable, UserAdminServiceTest

### Community 97 - "RecommendationApiError"
Cohesion: 0.29
Nodes (3): corpsProbleme(), extraireChamps(), RecommendationApiError

### Community 98 - "AuthService"
Cohesion: 0.05
Nodes (8): AuthService, HeroComponent, HomeComponent, SchoolsPreviewComponent, StatsComponent, StepsComponent, initAuth(), 1.3 État existant réutilisé

### Community 100 - "EcoleIngenieur"
Cohesion: 0.13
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
Nodes (6): Resultat, SousScoreAcademique, Couverture, FamillesFortes, Seuil, SousScoreAcademiqueTest

### Community 112 - "FiliereAdminService"
Cohesion: 0.20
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

### Community 116 - "auth.service.ts"
Cohesion: 0.07
Nodes (18): Forme des réponses à typer côté Angular, Page, AdminUtilisateursComponent, Confirmation, FiltreRole, bouton(), choisirRole(), configurer() (+10 more)

### Community 117 - ".calculer"
Cohesion: 0.17
Nodes (4): Resultat, SousScoreAlternance, Alternance, SousScoresTest

### Community 124 - "admin-documents.component.ts"
Cohesion: 0.18
Nodes (4): AdminDocumentsComponent, AdminRagService, DocumentRag, DocumentRagUpload

### Community 125 - "FormationAdminServiceTest"
Cohesion: 0.13
Nodes (4): CritereAdmissionRequest, FormationAdminRequest, FormationAdminService, FormationAdminServiceTest

### Community 126 - "messageErreurAdmin"
Cohesion: 0.08
Nodes (20): ChampErreur, codeErreurAdmin(), CorpsProbleme, messageErreurAdmin(), MESSAGES_CODE, messagesChamps(), AdminStatistiquesComponent, LigneRepartition (+12 more)

### Community 128 - "RecommandationControllerTest"
Cohesion: 0.13
Nodes (3): PaginationInvalideException, QuestionnaireAbsentException, RecommandationControllerTest

### Community 129 - "ProblemDetail"
Cohesion: 0.20
Nodes (10): ProblemDetail, API, Erreurs (`ProblemDetail`, RFC 9457), Étape 2 — US30 backend : CRUD écoles, Error codes, Questionnaire contract (version 2), Recommendations, Response shape (+2 more)

### Community 130 - "PonderationRequest"
Cohesion: 0.15
Nodes (3): PonderationRequest, PonderationService, PonderationServiceTest

### Community 132 - "GenerateurExplication"
Cohesion: 0.07
Nodes (3): GenerateurExplication, Resultat, SousScoreObjectifs

### Community 133 - "admin-catalogue.service.ts"
Cohesion: 0.09
Nodes (26): CritereAdmissionAdminRequest, formation(), CritereComparaison, setup(), setup(), setup(), CatalogFilters, CatalogKind (+18 more)

### Community 137 - "Role"
Cohesion: 0.16
Nodes (6): Role, ADMIN, STUDENT, RoleRequest, UserSpecifications, UserSpecificationsTest

### Community 141 - "recommendation-list.component.ts"
Cohesion: 0.27
Nodes (7): Ponderation, PonderationDetail, RecommandationResponse, RecommendationService, AxePonderation, DefinitionAxe, Étape 8 — Frontend : modèles et service

### Community 142 - "RecommandationServiceTest.java"
Cohesion: 0.08
Nodes (17): CritereDto, EcoleDto, FiliereReferenceDto, FormationDto, StatutEcoleCode, PRIVE, PUBLIC, ConditionsAccesDto (+9 more)

### Community 143 - "9. Étapes"
Cohesion: 0.29
Nodes (7): 9. Étapes, Étape 0 : prérequis, Étape 4 : filtres, RF7, Étape 5 : comparaison, RF10, Étape 6 : intégration et couverture, Étape 7 : DevOps (CI et conteneur), Étape 8 : clôture

### Community 145 - "assertthat"
Cohesion: 0.14
Nodes (5): StatistiquesServiceTest, ConflitCatalogueException, RessourceIntrouvableException, DerniereSoumissionResponse, QuestionnaireSubmissionResponse

### Community 146 - "Masari — Engineering school orientation platform"
Cohesion: 0.11
Nodes (17): API overview, Architecture, Backend, Configuration, End-to-end administration (stack requise), Frontend, Getting started (Docker), Infrastructure (+9 more)

### Community 147 - "Azure deployment with Terraform — runbook"
Cohesion: 0.12
Nodes (16): 0. Prerequisites, 10. Day-2 operations, 1. Repository files, 2. Prepare the deploy SSH key, 3. Configure and apply Terraform, 4. Point DNS at the VM, 5. Prepare the VM, 6. Configure GitHub (+8 more)

### Community 148 - "recommendation-list.component.spec.ts"
Cohesion: 0.27
Nodes (9): url(), element(), setup(), text(), critereScore(), ecoleRecommandee(), formationRecommandee(), pointAttention() (+1 more)

### Community 149 - "FiliereControllerTest"
Cohesion: 0.14
Nodes (4): FiliereService, FiliereControllerTest, FiliereServiceTest, Étape 1 — Catalogue : domaines, alternance, endpoint de référence

### Community 150 - "CatalogueClientFallbackFactory"
Cohesion: 0.27
Nodes (3): CatalogueClientFallbackFactory, ProfilClientFallbackFactory, ResilienceConfig

### Community 152 - "conftest.py"
Cohesion: 0.13
Nodes (6): ctx(), FakeLLM, HashingEmbedder, make_settings(), make_token(), rsa_keys()

### Community 154 - "Recommandations d'orientation — US14 à US17"
Cohesion: 0.06
Nodes (34): conditionsAcces(), Conditions d'accès, Configuration, Démarrage local, Logs, Moteur de score, Points d'attention, Pondérations (+26 more)

### Community 155 - "QuestionnaireService"
Cohesion: 0.25
Nodes (3): QuestionnaireSubmission, QuestionnaireService, QuestionnaireServiceTest

### Community 157 - "Administration — US30, US33, US34"
Cohesion: 0.13
Nodes (14): 0. Décisions à valider (étape 0), 1.1 Où vit la logique, 1.2 Règles structurantes, 1. Décisions d'architecture, 2.1 US30 — Administration du catalogue (`catalog-service`), 2.2 US33 — Utilisateurs et rôles (`auth-service`), 2.3 US34 — Statistiques (`ADMIN`), 2.4 Codes HTTP et format d'erreur (+6 more)

### Community 159 - "Features"
Cohesion: 0.25
Nodes (8): Accounts and access (`auth-service`), Administration (`/admin`, `ADMIN` role), Features, Orientation questionnaire (Angular), Recommendations (`recommendation-service`), Scaffolding, School and program catalog (`catalog-service`), Student profile and transcripts (`profile-service`)

### Community 161 - "7. Découpage pas à pas"
Cohesion: 0.22
Nodes (9): 7. Découpage pas à pas, Étape 0 — Cadrage et gel du contrat, Étape 10 — Frontend : panneau de pondérations (US17), Étape 11 — Frontend : conditions d'accès, points d'attention, boucle questionnaire, Étape 12 — Durcissement, documentation, vérification de bout en bout, Étape 4 — Moteur de score (US15), Étape 5 — Pondérations utilisateur (US17), Étape 6 — API de classement (US14) (+1 more)

### Community 163 - "DomaineCode"
Cohesion: 0.12
Nodes (12): DomaineCode, BIOMEDICAL, CYBER, DATA, DEV, ELECTRIQUE, ENERGIE, GENIE_CIVIL (+4 more)

### Community 164 - "smoke-test.sh script"
Cohesion: 0.46
Nodes (6): rollback(), remote-deploy.sh script, bad(), check(), ok(), smoke-test.sh script

### Community 166 - "ProfileParcoursIntegrationTest"
Cohesion: 0.20
Nodes (3): ProfileParcoursIntegrationTest, ProfileServiceApplicationTests, AbstractPostgresTest

### Community 167 - "org.springframework.transaction.annotation.Transactional"
Cohesion: 0.19
Nodes (6): NoteMatiereDto, ReleveNotesDto, NoteMatiere, ReleveNotes, ReleveNotesMapper, ReleveNotesService

### Community 168 - "Tests E2E"
Cohesion: 0.29
Nodes (6): Ce que couvre le scénario, Lancer le test, Mise à jour, Options, Prérequis, Tests E2E

### Community 172 - "StudentProfileService"
Cohesion: 0.19
Nodes (6): StudentProfileDto, StudentProfileRequest, StudentProfileMapper, StudentProfileRepository, StudentProfileService, StudentProfileServiceTest

### Community 173 - "5. Contrat d'API (base : `/catalog`)"
Cohesion: 0.33
Nodes (6): 5. Contrat d'API (base : `/catalog`), DTO (des `record` Java, dans le package `dto` ; **ne jamais exposer une entité**), Filtres (RF7), identiques pour `/ecoles` et `/filieres`, combinés en **ET**, tous optionnels, Format des erreurs, Pagination et tri, Règles de la comparaison (RF10)

### Community 174 - "CategorieMatiereCode"
Cohesion: 0.14
Nodes (12): CategorieMatiereCode, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES, MATHEMATIQUES, PHYSIQUE_CHIMIE, SCIENCES_AGRONOMIQUES (+4 more)

### Community 176 - "TypeBacCode"
Cohesion: 0.17
Nodes (9): TypeBacCode, AUTRE, ECONOMIE, PC, SM_A, SM_B, STE, STM (+1 more)

### Community 177 - "ReleveNotesParcoursIntegrationTest"
Cohesion: 0.21
Nodes (3): ReleveNotesRepository, ReleveNotesParcoursIntegrationTest, ReleveNotesServiceTest

### Community 178 - "admin-filiere-detail.component.spec.ts"
Cohesion: 0.33
Nodes (6): cocher(), creer(), detail(), recharger(), saisir(), stable()

### Community 183 - "3. Découpage pas à pas"
Cohesion: 0.22
Nodes (9): 3. Découpage pas à pas, Étape 0 — Cadrage, validation du plan et branche de travail, Étape 10 — US34 frontend : tableau de bord statistiques, Étape 11 — Intégration de bout en bout, documentation et CI, Étape 12 — Durcissement, revue finale et clôture, Étape 1 — Socle sécurité de `catalog-service`, Étape 3 — US30 backend : filières, formations et critères d'admission, Étape 5 — US30 frontend : filières, formations et admissions (+1 more)

### Community 186 - "test_ingestion.py"
Cohesion: 0.36
Nodes (5): make_pdf(), test_import_accepts_txt_and_pdf(), test_import_identical_content_twice_adds_no_passages(), test_import_markdown_stores_passages_with_metadata(), test_import_rejects_unsupported_empty_corrupt_and_oversized()

### Community 188 - "Administration des utilisateurs (US33)"
Cohesion: 0.29
Nodes (6): Administration des utilisateurs (US33), Auth service keys, Endpoints, Exemples via la gateway, Garde-fous, Recherche, filtre et pagination

## Knowledge Gaps
- **141 isolated node(s):** `@angular/animations`, `@angular/compiler`, `tslib`, `zone.js`, `@angular-devkit/build-angular` (+136 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 987 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **79 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Journal des étapes franchies` connect `org.springframework.stereotype.Service` to `ProblemDetail`, `AuthController`, `AdminFiliereDetailComponent`, `@angular/core`, `AdminEcolesComponent`, `Administration — US30, US33, US34`, `FormationAdminControllerTest`, `lombok.RequiredArgsConstructor`, `AdminCatalogueIntegrationTest`, `EcoleAdminControllerTest`, `AdminCatalogueService`, `admin-filiere-detail.component.ts`, `org.junit.jupiter.api.Test`, `.findWithFilieresById`, `uuid`, `UserAdminServiceTest`, `AuthService`, `FiliereAdminControllerTest`, `FiliereAdminService`, `auth.service.ts`, `FormationAdminServiceTest`, `messageErreurAdmin`?**
  _High betweenness centrality (0.286) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `EcoleIngenieur` (e.g. with `.filiere()` and `10. Hypothèses à valider avec l'équipe`) actually correct?**
  _`EcoleIngenieur` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `@angular/animations`, `@angular/compiler`, `tslib` to the rest of the system?**
  _141 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `import_document` be split into smaller, more focused modules?**
  _Cohesion score 0.12943262411347517 - nodes in this community are weakly interconnected._
- **Why does `AuthService` connect `AuthService` to `google-sign-in-button.component.ts`, `org.springframework.stereotype.Service`, `AdminCatalogueService`, `auth.service.ts`, `@angular/core`, `coach.service.ts`?**
  _High betweenness centrality (0.084) - this node is a cross-community bridge._
- **Should `ingestion.py` be split into smaller, more focused modules?**
  _Cohesion score 0.11965811965811966 - nodes in this community are weakly interconnected._
- **Why does `studentGuard()` connect `@angular/core` to `org.springframework.stereotype.Service`?**
  _High betweenness centrality (0.064) - this node is a cross-community bridge._