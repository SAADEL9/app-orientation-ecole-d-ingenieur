# Graph Report - pfa  (2026-12-29)

## Corpus Check
- 446 files · ~209,862 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 80 file(s) not represented in the graph (top: (none) 43, .properties 18, .cmd 9)

## Summary
- 3836 nodes · 11872 edges · 182 communities (114 shown, 68 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 846 edges (avg confidence: 0.87)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `383a3e50`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- import_document
- io.swagger.v3.oas.annotations.Operation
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
- EcoleControllerTest.java
- @angular/core
- AdminCatalogueService
- org.springframework.security.oauth2.jwt.Jwt
- Filiere.java
- 4. Files to add when implementing
- org.springframework.context.annotation.Bean
- GoogleSignInButtonComponent
- Masari – Page d'accueil (Angular 18)
- admin-catalogue.service.ts
- AGENTS.md
- UserDto
- GoogleConfig.java
- com.micro.service:catalog-service
- com.micro.service:config-service
- com.micro.service:eureka-service
- com.micro.service:profile-service
- com.micro.service:recommendation-service
- com.micro.service:tracking-service
- ReleveNotesParcoursIntegrationTest
- QuestionnaireComponent
- User
- EcoleIngenieur
- RecommandationServiceTest.java
- AdminFilieresComponent
- org.junit.jupiter.api.Test
- student-transcripts.component.ts
- catalog-service
- ReleveNotesControllerTest
- rag.py
- ComparaisonService
- eval_utils.py
- ClientsContratTest
- TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`
- ChatbotComponent
- dependencies
- ReleveNotesService.java
- main.py
- StudentProfileComponent
- tsconfig.spec.json
- AuthService
- ReleveNotesController.java
- FiliereBacDto
- .ecole
- karma.conf.js
- .construire
- list
- ProfileControllerTest
- CatalogComparisonComponent
- ProfileParcoursIntegrationTest
- catalog-testing.ts
- .creer
- ReleveNotesService
- RecommandationControllerTest.java
- Plan de réalisation du frontend catalogue Masari
- ReponsesQuestionnaire
- org.springframework.http.ProblemDetail
- .findWithFilieresById
- org.springframework.transaction.annotation.Transactional
- CatalogParcoursIntegrationTest.java
- ingestion.py
- 4. Parcours et écrans
- admin_e2e.py
- UserAdminServiceTest
- TokenServiceTest.java
- TypeEcoleCode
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
- FiliereAdminService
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
- AdminStatistiquesComponent
- RecommandationServiceTest
- RecommandationControllerTest
- Recommandations d'orientation — US14 à US17
- PonderationRequest
- AuthControllerAdminTest
- .calculer
- Role
- CategorieMatiereCode
- AdminEcolesComponent
- recommendation.models.ts
- QuestionnaireControllerTest
- PointsAttentionEvaluatorTest
- Ponderation
- recommendation-service
- VilleCode
- RecommendationListComponent
- PonderationControllerTest
- UserRepository
- Masari — Engineering school orientation platform
- Azure deployment with Terraform — runbook
- recommendation-list.component.ts
- StudentProfile
- WeightPanelComponent
- CatalogDetailComponent
- conftest.py
- test_ingestion.py
- EcoleAdminControllerTest
- EcoleControllerTest
- FormationAdminControllerTest
- ProblemDetail
- Ce qui a ete realise
- FiliereAdminControllerTest
- Technologies utilisees
- 2. Etat actuel du projet
- CoherenceQuestionnaire
- ScoreFiliere
- smoke-test.sh script
- FeignConfigTest
- catalogservice/support/DockerDisponibleCondition.java
- MatiereCode
- Tests E2E
- RecommendationApiError
- CatalogueClientFallbackFactory
- org.springframework.context.annotation.Configuration
- CatalogueClientFallbackFactoryTest.java
- NavbarComponent
- 7. Découpage pas à pas
- .ask
- 9. Étapes
- API
- 5. Contrat d'API (base : `/catalog`)
- RegisterComponent
- RecommandationService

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

## Communities (182 total, 68 thin omitted)

### Community 0 - "import_document"
Cohesion: 0.13
Nodes (30): chat(), import_document(), parse_sse(), reindex_document(), sse_sources(), stream_text(), auth(), test_admin_endpoints_require_admin_role() (+22 more)

### Community 1 - "io.swagger.v3.oas.annotations.Operation"
Cohesion: 0.15
Nodes (6): FiliereController, SecurityTestPublicController, PonderationController, RecommandationController, PonderationDto, RecommandationResponse

### Community 2 - "PasswordResetService"
Cohesion: 0.14
Nodes (4): PasswordResetTokenRepository, PasswordResetMailer, PasswordResetService, PasswordResetServiceTest

### Community 3 - "AuthController"
Cohesion: 0.14
Nodes (7): AuthController, ForgotPasswordRequest, GoogleRequest, LoginRequest, MessageResponse, RegisterRequest, ResetPasswordRequest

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

### Community 9 - "home.component.ts"
Cohesion: 0.12
Nodes (6): HeroComponent, HomeComponent, SchoolsPreviewComponent, StatsComponent, StepsComponent, 1.3 État existant réutilisé

### Community 10 - "org.springframework.boot.autoconfigure.SpringBootApplication"
Cohesion: 0.10
Nodes (9): ApiGatewayApplication, AuthServiceApplication, CatalogServiceApplication, ConfigServiceApplication, EurekaServiceApplication, ProfileServiceApplication, RecommendationServiceApplication, PfaBackendApplication (+1 more)

### Community 11 - "Masari - Etat reel du projet realise"
Cohesion: 0.14
Nodes (13): Architecture du backend, Avec Docker Compose, Demarrage rapide, Etat d'avancement, Fonctionnalites disponibles, Fonctionnalites restantes ou inachevees, Masari - Etat reel du projet realise, Organisation du depot (+5 more)

### Community 15 - "tsconfig.app.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 20 - "EcoleControllerTest.java"
Cohesion: 0.08
Nodes (28): CatalogueFilter, ComparaisonEcolesResponse, ComparaisonFilieresResponse, CritereAdmissionDto, EcoleDetail, EcoleResume, FiliereAvecFormations, FiliereDetail (+20 more)

### Community 21 - "@angular/core"
Cohesion: 0.06
Nodes (29): AppComponent, routes, authInterceptor(), AuthResponse, GoogleConfig, UtilisateursQuery, ForgotPasswordComponent, GoogleCredentialResponse (+21 more)

### Community 22 - "AdminCatalogueService"
Cohesion: 0.08
Nodes (6): AdminCatalogueService, ADMIN_ROUTES, AdminShellComponent, EnfantTestComponent, HoteTestComponent, Étape 4 — US30 frontend : shell admin et écran écoles

### Community 23 - "org.springframework.security.oauth2.jwt.Jwt"
Cohesion: 0.11
Nodes (3): StatutRequest, ReleveNotesController, IdentiteJwtTest

### Community 30 - "Filiere.java"
Cohesion: 0.22
Nodes (3): CritereAdmission, Formation, PonderationUtilisateur

### Community 31 - "4. Files to add when implementing"
Cohesion: 0.08
Nodes (23): 1. Decisions, 2. How it runs, 3. Security tests, 4.10 `deploy/smoke-test.sh`, 4.1 `.github/workflows/ci.yml`, 4.2 `.github/workflows/deploy.yml`, 4.3 `.github/workflows/dast.yml`, 4.4 `.github/scripts/install-tool.sh` (+15 more)

### Community 34 - "Masari – Page d'accueil (Angular 18)"
Cohesion: 0.40
Nodes (4): Connexion Google, Lancer le projet, Masari – Page d'accueil (Angular 18), Structure

### Community 35 - "admin-catalogue.service.ts"
Cohesion: 0.09
Nodes (17): EcoleAdminRequest, FormulaireEcole, CritereComparaison, CatalogListComponent, CatalogFilters, CatalogKind, CritereAdmission, EcoleDetail (+9 more)

### Community 37 - "UserDto"
Cohesion: 0.17
Nodes (8): Administration des utilisateurs (US33), Auth service keys, Endpoints, Exemples via la gateway, Garde-fous, Recherche, filtre et pagination, UserDto, AuthResponse

### Community 45 - "ReleveNotesParcoursIntegrationTest"
Cohesion: 0.19
Nodes (3): ReleveNotesRepository, ReleveNotesParcoursIntegrationTest, ReleveNotesServiceTest

### Community 46 - "QuestionnaireComponent"
Cohesion: 0.07
Nodes (21): minArrayLength(), QuestionnaireComponent, ACTIVITES, ALTERNANCES, APRES_DIPLOME, BUDGETS, DOMAINES, MATIERES (+13 more)

### Community 47 - "User"
Cohesion: 0.09
Nodes (8): PasswordResetToken, RefreshToken, User, RefreshTokenRepository, TokenService, AccessTokenTests, RefreshTokenTests, TokenServiceTest

### Community 48 - "EcoleIngenieur"
Cohesion: 0.11
Nodes (7): EcoleIngenieur, Filiere, FiliereMapper, EcoleSpecifications, FiliereSpecifications, EcoleSpecificationsTest, FiliereSpecificationsTest

### Community 49 - "RecommandationServiceTest.java"
Cohesion: 0.06
Nodes (24): CatalogueClient, CritereDto, EcoleDto, FiliereReferenceDto, FormationDto, MatiereForteDto, ProfilDto, ResumeAcademiqueDto (+16 more)

### Community 50 - "AdminFilieresComponent"
Cohesion: 0.09
Nodes (18): FiliereAdmin, FiliereAdminDetail, FiliereAdminRequest, ecole(), AdminFilieresComponent, FormulaireFiliere, formulaireVide(), cocher() (+10 more)

### Community 51 - "org.junit.jupiter.api.Test"
Cohesion: 0.04
Nodes (12): ApiGatewayApplicationTests, AuthServiceApplicationTests, SecurityConfigTest, CatalogParcoursIntegrationTest, GlobalExceptionHandlerTest, ConfigServiceApplicationTests, EurekaServiceApplicationTests, SecurityConfigTest (+4 more)

### Community 52 - "student-transcripts.component.ts"
Cohesion: 0.11
Nodes (13): fr, FiliereBac, NiveauBac, NoteMatiere, ReleveNotesService, ResumeAcademique, ChampProfil, TYPES_BAC (+5 more)

### Community 53 - "catalog-service"
Cohesion: 0.22
Nodes (9): Administration (US30, US34), catalog-service, Configuration, Documentation interactive, Données de démonstration, Démarrage local, Organisation des packages, Stack (+1 more)

### Community 55 - "rag.py"
Cohesion: 0.09
Nodes (25): normalize_filter_value(), ChatLLM, LLMMessage, build_refusal(), build_system_prompt(), format_passages(), is_refusal_answer(), _normalize_french() (+17 more)

### Community 56 - "ComparaisonService"
Cohesion: 0.16
Nodes (3): ComparaisonInvalideException, ComparaisonService, ComparaisonServiceTest

### Community 57 - "eval_utils.py"
Cohesion: 0.15
Nodes (16): get_settings(), Settings, build_retrieval_query(), evaluate_threshold(), main(), source_list(), build_service(), ingest_fixtures() (+8 more)

### Community 59 - "TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`"
Cohesion: 0.18
Nodes (8): 10. Hypothèses à valider avec l'équipe, 1. Contexte, 2. Exigences à réaliser, 3. Règles de travail (obligatoires), 4. Modèle de données (déjà créé : lis le code, ne le recrée pas), 6. Bonnes pratiques à respecter, 8. Hors périmètre (ne pas faire), TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`

### Community 61 - "dependencies"
Cohesion: 0.08
Nodes (24): dependencies, @angular/animations, @angular/cdk, @angular/common, @angular/compiler, @angular/core, @angular/forms, @angular/material (+16 more)

### Community 62 - "ReleveNotesService.java"
Cohesion: 0.08
Nodes (20): CategorieMatiere, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES, MATHEMATIQUES, PHYSIQUE_CHIMIE, SCIENCES_AGRONOMIQUES (+12 more)

### Community 63 - "main.py"
Cohesion: 0.06
Nodes (18): AuthError, get_current_principal(), get_verifier(), JwtVerifier, Principal, require_admin(), Embedder, OllamaEmbedder (+10 more)

### Community 65 - "tsconfig.spec.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 66 - "AuthService"
Cohesion: 0.07
Nodes (8): adminGuard(), EtatAuth, url(), studentGuard(), AuthService, initAuth(), Journal des étapes franchies, Administration

### Community 68 - "FiliereBacDto"
Cohesion: 0.17
Nodes (9): CatalogueBacProperties, FiliereProperties, MatiereProperties, CatalogueBacService, NiveauBac, DEUXIEME_BAC, PREMIERE_BAC, FiliereBacDto (+1 more)

### Community 70 - "karma.conf.js"
Cohesion: 0.29
Nodes (3): browserBinary, fs, path

### Community 77 - ".construire"
Cohesion: 0.15
Nodes (10): Contrat questionnaire — version 2, Resultat, SousScoreDomaine, Contraintes, Domaine, Objectifs, ReponsesTestBuilder, 2. Contrat canonique du questionnaire (+2 more)

### Community 81 - "ProfileParcoursIntegrationTest"
Cohesion: 0.16
Nodes (4): StudentProfileRepository, ProfileParcoursIntegrationTest, ProfileServiceApplicationTests, AbstractPostgresTest

### Community 82 - "catalog-testing.ts"
Cohesion: 0.18
Nodes (15): setup(), setup(), setup(), Formation, ActivatedRouteStubOptions, createActivatedRouteStub(), ecoleDetail(), ecoleResume() (+7 more)

### Community 83 - ".creer"
Cohesion: 0.12
Nodes (4): PageableFactory, ParametreInvalideException, PageableFactoryTest, CatalogueFilterTest

### Community 84 - "ReleveNotesService"
Cohesion: 0.17
Nodes (6): NoteMatiereDto, ReleveNotesDto, NoteMatiere, ReleveNotes, ReleveNotesMapper, ReleveNotesService

### Community 85 - "RecommandationControllerTest.java"
Cohesion: 0.18
Nodes (7): StatistiquesControllerTest, SecurityConfig, SecurityConfigTest, StatistiquesCatalogueControllerTest, StatistiquesCatalogueIntegrationTest, SecurityConfig, CatalogueIndisponibleTest

### Community 86 - "Plan de réalisation du frontend catalogue Masari"
Cohesion: 0.17
Nodes (12): 1. Objectif, 3. Alignement avec le design existant, 5. Contrat d'intégration API, 7. Critères d'acceptation frontend, 8. Ordre conseillé d'implémentation, 9. Références du dépôt, Direction visuelle, Erreurs et états réseau (+4 more)

### Community 87 - "ReponsesQuestionnaire"
Cohesion: 0.04
Nodes (35): ActiviteCode, ANALYSER, CONSTRUIRE, EXPERIMENTER, ORGANISER, PROGRAMMER, ApresDiplomeCode, EMPLOI (+27 more)

### Community 88 - "org.springframework.http.ProblemDetail"
Cohesion: 0.11
Nodes (4): AuthExceptionHandler, GlobalExceptionHandler, GlobalExceptionHandler, PonderationInvalideException

### Community 89 - ".findWithFilieresById"
Cohesion: 0.18
Nodes (5): EcoleAdminRequest, ConflitCatalogueException, EcoleAdminService, EcoleAdminServiceTest, Étape 2 — US30 backend : CRUD écoles

### Community 90 - "org.springframework.transaction.annotation.Transactional"
Cohesion: 0.07
Nodes (20): RepartitionDomaine, RepartitionVille, StatistiquesCatalogueDto, DemandeInvalideException, RessourceIntrouvableException, EcoleMapper, CritereAdmissionRepository, EcoleRepository (+12 more)

### Community 91 - "CatalogParcoursIntegrationTest.java"
Cohesion: 0.14
Nodes (6): AdminCatalogueIntegrationTest, CatalogServiceApplicationTests, EcoleRepositoryTest, FiliereRepositoryTest, AbstractPostgresTest, CatalogTestData

### Community 92 - "ingestion.py"
Cohesion: 0.12
Nodes (8): content_hash(), DocumentExtractionError, extract_text(), split_passages(), _split_sentences(), UnsupportedDocumentType, DocumentFields, utc_now_iso()

### Community 93 - "4. Parcours et écrans"
Cohesion: 0.33
Nodes (6): 4. Parcours et écrans, A. Catalogue des écoles, B. Catalogue des filières, C. Fiche école, D. Fiche filière, E. Comparaison

### Community 94 - "admin_e2e.py"
Cohesion: 0.09
Nodes (10): ClientApi, code_probleme(), corps_route(), est_date_iso(), main(), parser_arguments(), prefixes_docker(), psql() (+2 more)

### Community 96 - "TokenServiceTest.java"
Cohesion: 0.12
Nodes (3): JwtConfig, RsaKeyProperties, JwksController

### Community 98 - "TypeEcoleCode"
Cohesion: 0.07
Nodes (13): PointAttentionDto, TypeEcoleCode, LES_DEUX, PRIVE, PUBLIC, Gravite, ATTENTION, BLOQUANT (+5 more)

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
Cohesion: 0.07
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

### Community 116 - "AdminUtilisateursComponent"
Cohesion: 0.08
Nodes (15): Forme des réponses à typer côté Angular, Page, AdminUtilisateursComponent, Confirmation, FiltreRole, bouton(), choisirRole(), configurer() (+7 more)

### Community 117 - "AdminFiliereDetailComponent"
Cohesion: 0.07
Nodes (22): CritereAdmissionAdminRequest, FormationAdmin, FormationAdminRequest, ChampErreur, codeErreurAdmin(), CorpsProbleme, messageErreurAdmin(), MESSAGES_CODE (+14 more)

### Community 124 - "lombok.RequiredArgsConstructor"
Cohesion: 0.25
Nodes (12): StatistiquesController, EcoleAdminController, EcoleController, FiliereAdminController, FormationAdminController, StatistiquesCatalogueController, SecurityTestAdminController, CatalogueBacController (+4 more)

### Community 125 - "FormationAdminServiceTest"
Cohesion: 0.16
Nodes (3): CritereAdmissionRequest, FormationAdminRequest, FormationAdminServiceTest

### Community 126 - "AdminStatistiquesComponent"
Cohesion: 0.10
Nodes (14): AdminStatistiquesComponent, LigneRepartition, bloc(), element(), normaliser(), texte(), texteDe(), AdminStatistiquesService (+6 more)

### Community 128 - "RecommandationControllerTest"
Cohesion: 0.11
Nodes (4): CatalogueIndisponibleException, PaginationInvalideException, QuestionnaireAbsentException, RecommandationControllerTest

### Community 129 - "Recommandations d'orientation — US14 à US17"
Cohesion: 0.11
Nodes (17): conditionsAcces(), Conditions d'accès, 10. Commandes utiles, 11. Journal d'avancement, 1.1 Où vit la logique, 1.2 Décisions structurantes (et pourquoi), 1. Décisions d'architecture, 4. Points d'attention et conditions d'accès (US16) (+9 more)

### Community 130 - "PonderationRequest"
Cohesion: 0.18
Nodes (3): PonderationRequest, PonderationService, PonderationServiceTest

### Community 132 - ".calculer"
Cohesion: 0.11
Nodes (8): AlternanceCode, NON, OUI, PEU_IMPORTE, Resultat, SousScoreAlternance, Alternance, SousScoresTest

### Community 133 - "Role"
Cohesion: 0.19
Nodes (6): Role, ADMIN, STUDENT, RoleRequest, UserSpecifications, UserSpecificationsTest

### Community 135 - "CategorieMatiereCode"
Cohesion: 0.14
Nodes (12): CategorieMatiereCode, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES, MATHEMATIQUES, PHYSIQUE_CHIMIE, SCIENCES_AGRONOMIQUES (+4 more)

### Community 136 - "AdminEcolesComponent"
Cohesion: 0.12
Nodes (7): EcoleAdmin, AdminEcolesComponent, formulaireVide(), creer(), page(), saisir(), stable()

### Community 137 - "recommendation.models.ts"
Cohesion: 0.15
Nodes (20): RFC-9457, CODE_QUESTIONNAIRE_ABSENT, ConditionsAcces, CritereNonEvaluable, CritereScore, EcoleRecommandee, FormationRecommandee, PointAttention (+12 more)

### Community 138 - "QuestionnaireControllerTest"
Cohesion: 0.12
Nodes (7): DerniereSoumissionResponse, QuestionnaireSubmissionResponse, QuestionnaireSubmission, QuestionnaireSubmissionRepository, QuestionnaireService, QuestionnaireControllerTest, QuestionnaireServiceTest

### Community 140 - "Ponderation"
Cohesion: 0.20
Nodes (3): PoidsEffectifs, Ponderation, PonderationTest

### Community 141 - "recommendation-service"
Cohesion: 0.10
Nodes (19): Démarrage local, Logs, Moteur de score, Points d'attention, Pondérations, recommendation-service, Score final et tri, Sous-scores (0–100) (+11 more)

### Community 142 - "VilleCode"
Cohesion: 0.12
Nodes (13): VilleCode, AGADIR, CASABLANCA, EL_JADIDA, FES, KENITRA, MARRAKECH, MEKNES (+5 more)

### Community 143 - "RecommendationListComponent"
Cohesion: 0.12
Nodes (4): RecommendationListComponent, DomaineCode, GravitePointAttention, RecommandationFiliere

### Community 145 - "UserRepository"
Cohesion: 0.10
Nodes (9): StatistiquesUtilisateursDto, UserRepository, StatistiquesService, StatistiquesRecommandationDto, PonderationUtilisateurRepository, StatistiquesService, StatistiquesControllerTest, StatistiquesServiceTest (+1 more)

### Community 146 - "Masari — Engineering school orientation platform"
Cohesion: 0.08
Nodes (25): Accounts and access (`auth-service`), Administration (`/admin`, `ADMIN` role), API overview, Architecture, Backend, Configuration, End-to-end administration (stack requise), Features (+17 more)

### Community 147 - "Azure deployment with Terraform — runbook"
Cohesion: 0.12
Nodes (16): 0. Prerequisites, 10. Day-2 operations, 1. Repository files, 2. Prepare the deploy SSH key, 3. Configure and apply Terraform, 4. Point DNS at the VM, 5. Prepare the VM, 6. Configure GitHub (+8 more)

### Community 148 - "recommendation-list.component.ts"
Cohesion: 0.25
Nodes (8): DerniereSoumission, Ponderation, PonderationDetail, RecommandationResponse, RecommendationService, AxePonderation, DefinitionAxe, Étape 8 — Frontend : modèles et service

### Community 149 - "StudentProfile"
Cohesion: 0.14
Nodes (6): StudentProfileDto, StudentProfileRequest, StudentProfile, StudentProfileMapper, StudentProfileService, StudentProfileServiceTest

### Community 150 - "WeightPanelComponent"
Cohesion: 0.18
Nodes (3): extrairePoids(), sommePoids(), WeightPanelComponent

### Community 152 - "conftest.py"
Cohesion: 0.13
Nodes (6): ctx(), FakeLLM, HashingEmbedder, make_settings(), make_token(), rsa_keys()

### Community 153 - "test_ingestion.py"
Cohesion: 0.36
Nodes (5): make_pdf(), test_import_accepts_txt_and_pdf(), test_import_identical_content_twice_adds_no_passages(), test_import_markdown_stores_passages_with_metadata(), test_import_rejects_unsupported_empty_corrupt_and_oversized()

### Community 157 - "ProblemDetail"
Cohesion: 0.06
Nodes (32): ProblemDetail, Provider, GOOGLE, LOCAL, API, Erreurs (`ProblemDetail`, RFC 9457), 0. Décisions à valider (étape 0), 1.1 Où vit la logique (+24 more)

### Community 158 - "Ce qui a ete realise"
Cohesion: 0.18
Nodes (11): 6. Structure Angular suggérée, authGuard(), Application Angular, Authentification et autorisations, Catalogue dans l'application Angular, Catalogue des ecoles et filieres, Ce qui a ete realise, Infrastructure et execution (+3 more)

### Community 160 - "Technologies utilisees"
Cohesion: 0.40
Nodes (5): Backend, DevOps, Frontend, Technologies utilisees, Tests

### Community 161 - "2. Etat actuel du projet"
Cohesion: 0.50
Nodes (4): 2. Etat actuel du projet, A réaliser côté frontend, Déjà disponible, Limites du modèle actuel

### Community 163 - "ScoreFiliere"
Cohesion: 0.20
Nodes (4): CritereNonEvaluable, MoteurRecommandation, ScoreFiliere, Étape 7 — Points d'attention et conditions d'accès (US16)

### Community 164 - "smoke-test.sh script"
Cohesion: 0.46
Nodes (6): rollback(), remote-deploy.sh script, bad(), check(), ok(), smoke-test.sh script

### Community 165 - "FeignConfigTest"
Cohesion: 0.26
Nodes (3): Configuration, FeignConfig, FeignConfigTest

### Community 167 - "MatiereCode"
Cohesion: 0.17
Nodes (8): MatiereCode, CHIMIE, INFORMATIQUE, LANGUES, MATHS, PHYSIQUE, SCIENCES_INGENIEUR, SVT

### Community 168 - "Tests E2E"
Cohesion: 0.29
Nodes (6): Ce que couvre le scénario, Lancer le test, Mise à jour, Options, Prérequis, Tests E2E

### Community 169 - "RecommendationApiError"
Cohesion: 0.29
Nodes (3): corpsProbleme(), extraireChamps(), RecommendationApiError

### Community 170 - "CatalogueClientFallbackFactory"
Cohesion: 0.27
Nodes (3): CatalogueClientFallbackFactory, ProfilClientFallbackFactory, ResilienceConfig

### Community 175 - "7. Découpage pas à pas"
Cohesion: 0.25
Nodes (8): 7. Découpage pas à pas, Étape 0 — Cadrage et gel du contrat, Étape 10 — Frontend : panneau de pondérations (US17), Étape 11 — Frontend : conditions d'accès, points d'attention, boucle questionnaire, Étape 12 — Durcissement, documentation, vérification de bout en bout, Étape 4 — Moteur de score (US15), Étape 5 — Pondérations utilisateur (US17), Étape 6 — API de classement (US14)

### Community 177 - "9. Étapes"
Cohesion: 0.29
Nodes (7): 9. Étapes, Étape 0 : prérequis, Étape 4 : filtres, RF7, Étape 5 : comparaison, RF10, Étape 6 : intégration et couverture, Étape 7 : DevOps (CI et conteneur), Étape 8 : clôture

### Community 178 - "API"
Cohesion: 0.33
Nodes (6): API, Erreurs, Exemples, Filtres (RF7), combinés en ET, tous optionnels, Pagination et tri, Référentiel pour la recommandation

### Community 179 - "5. Contrat d'API (base : `/catalog`)"
Cohesion: 0.33
Nodes (6): 5. Contrat d'API (base : `/catalog`), DTO (des `record` Java, dans le package `dto` ; **ne jamais exposer une entité**), Filtres (RF7), identiques pour `/ecoles` et `/filieres`, combinés en **ET**, tous optionnels, Format des erreurs, Pagination et tri, Règles de la comparaison (RF10)

## Knowledge Gaps
- **141 isolated node(s):** `@angular/animations`, `@angular/compiler`, `tslib`, `zone.js`, `@angular-devkit/build-angular` (+136 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 969 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **68 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Journal des étapes franchies` connect `AuthService` to `AuthController`, `AdminEcolesComponent`, `QuestionnaireControllerTest`, `UserRepository`, `AdminCatalogueService`, `EcoleAdminControllerTest`, `FormationAdminControllerTest`, `ProblemDetail`, `FiliereAdminControllerTest`, `UserDto`, `AdminFilieresComponent`, `org.junit.jupiter.api.Test`, `.findWithFilieresById`, `org.springframework.transaction.annotation.Transactional`, `CatalogParcoursIntegrationTest.java`, `FiliereAdminService`, `AdminUtilisateursComponent`, `AdminFiliereDetailComponent`, `FormationAdminServiceTest`, `AdminStatistiquesComponent`?**
  _High betweenness centrality (0.263) - this node is a cross-community bridge._
- **What connects `@angular/animations`, `@angular/compiler`, `tslib` to the rest of the system?**
  _141 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `import_document` be split into smaller, more focused modules?**
  _Cohesion score 0.12943262411347517 - nodes in this community are weakly interconnected._
- **Why does `AuthService` connect `AuthService` to `home.component.ts`, `AdminUtilisateursComponent`, `@angular/core`, `AdminCatalogueService`?**
  _High betweenness centrality (0.083) - this node is a cross-community bridge._
- **Should `PasswordResetService` be split into smaller, more focused modules?**
  _Cohesion score 0.14015151515151514 - nodes in this community are weakly interconnected._
- **Why does `studentGuard()` connect `AuthService` to `@angular/core`?**
  _High betweenness centrality (0.063) - this node is a cross-community bridge._
- **Should `AuthController` be split into smaller, more focused modules?**
  _Cohesion score 0.13756613756613756 - nodes in this community are weakly interconnected._