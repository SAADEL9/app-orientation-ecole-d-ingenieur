# Graph Report - pfa  (2026-12-30)

## Corpus Check
- 451 files · ~215,198 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 80 file(s) not represented in the graph (top: (none) 43, .properties 18, .cmd 9)

## Summary
- 3873 nodes · 11956 edges · 183 communities (109 shown, 74 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 846 edges (avg confidence: 0.87)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `70da301d`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- import_document
- EcoleControllerTest
- org.springframework.data.jpa.repository.JpaRepository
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
- list
- @angular/core
- AdminEcolesComponent
- lombok.RequiredArgsConstructor
- Filiere.java
- 4. Files to add when implementing
- SecurityConfig
- GoogleSignInButtonComponent
- Masari – Page d'accueil (Angular 18)
- @angular/common
- AGENTS.md
- org.springframework.boot.test.context.SpringBootTest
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
- TypeEcoleCode
- messageErreurAdmin
- org.junit.jupiter.api.Test
- .construire
- catalog-service
- .ecoleComplete
- rag.py
- CatalogListComponent
- eval_utils.py
- auth.py
- TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`
- ChatbotComponent
- dependencies
- CategorieMatiere
- main.py
- StudentProfileComponent
- tsconfig.spec.json
- ReponsesQuestionnaireTest.java
- FeignConfigTest
- recommendation.models.ts
- .ecole
- karma.conf.js
- VilleCode
- UserRepository
- ProfileControllerTest
- RecommendationListComponent
- FiliereMapper
- Ponderation
- .creer
- RecommandationService
- RecommandationControllerTest.java
- Plan de réalisation du frontend catalogue Masari
- com.fasterxml.jackson.annotation.JsonCreator
- org.springframework.http.ProblemDetail
- EcoleAdminService
- Journal des étapes franchies
- org.springframework.test.context.ActiveProfiles
- WeightPanelComponent
- 4. Parcours et écrans
- admin_e2e.py
- UserAdminServiceTest
- TokenServiceTest.java
- RecommendationApiError
- home.component.ts
- QdrantVectorStore
- Filiere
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
- ResumeAcademiqueDto
- FiliereAdminService
- 1. Comptes et accès
- 3. Profil et questionnaire
- 4. Recommandation
- AdminUtilisateursComponent
- EcoleSpecificationsTest
- install-tool.sh
- coach-ia
- MoteurRecommandationTest
- admin-documents.component.ts
- FormationAdminServiceTest
- AdminStatistiquesComponent
- RecommandationServiceTest
- RecommandationControllerTest
- .alternance
- PonderationServiceTest
- AuthControllerAdminTest
- DomaineCode
- admin-catalogue.service.ts
- PonderationRequest
- ReleveNotesControllerTest
- Role
- QuestionnaireControllerTest
- PointsAttentionEvaluatorTest
- catalogservice/support/DockerDisponibleCondition.java
- recommendation-list.component.ts
- ReponsesQuestionnaire
- 9. Étapes
- PonderationControllerTest
- instant
- Masari — Engineering school orientation platform
- Azure deployment with Terraform — runbook
- recommendation-list.component.spec.ts
- org.springframework.transaction.annotation.Transactional
- org.springframework.context.annotation.Bean
- CatalogDetailComponent
- conftest.py
- NavbarComponent
- Recommandations d'orientation — US14 à US17
- .depuis
- ReleveNotesService.java
- ProblemDetail
- CatalogComparisonComponent
- Features
- FormationAdminControllerTest
- 7. Découpage pas à pas
- CoherenceQuestionnaire
- .ask
- smoke-test.sh script
- Moteur de score
- AbstractPostgresTest
- NoteMatiere
- Tests E2E
- AdminCatalogueIntegrationTest
- RecommandationServiceTest.java
- .criteresNonEvaluables
- StudentProfileServiceTest
- 5. Contrat d'API (base : `/catalog`)
- Local development
- 3. Alignement avec le design existant
- ReleveNotes
- recommendation-service
- org.springframework.context.annotation.Configuration
- API
- RegisterComponent

## God Nodes (most connected - your core abstractions)
1. `@angular/core` - 76 edges
2. `EcoleIngenieur` - 53 edges
3. `ReponsesQuestionnaire` - 53 edges
4. `Filiere` - 52 edges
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
- `Erreurs` --references--> `ProblemDetail`  [INFERRED]
  pfa-backend/catalog-service/README.md → frontend/src/app/recommendation/recommendation.models.ts
- `Error codes` --references--> `ProblemDetail`  [INFERRED]
  README.md → frontend/src/app/recommendation/recommendation.models.ts

## Import Cycles
- None detected.

## Communities (183 total, 74 thin omitted)

### Community 0 - "import_document"
Cohesion: 0.11
Nodes (35): chat(), import_document(), make_pdf(), parse_sse(), reindex_document(), sse_sources(), stream_text(), auth() (+27 more)

### Community 2 - "org.springframework.data.jpa.repository.JpaRepository"
Cohesion: 0.11
Nodes (7): PasswordResetToken, PasswordResetTokenRepository, RefreshTokenRepository, PasswordResetMailer, PasswordResetService, PasswordResetServiceTest, CritereAdmissionRepository

### Community 3 - "AuthController"
Cohesion: 0.09
Nodes (10): AuthController, UserDto, AuthResponse, ForgotPasswordRequest, GoogleRequest, LoginRequest, MessageResponse, RegisterRequest (+2 more)

### Community 4 - "options"
Cohesion: 0.05
Nodes (45): build, serve, test, builder, configurations, defaultConfiguration, options, development (+37 more)

### Community 5 - "StudentTranscriptsComponent"
Cohesion: 0.10
Nodes (6): MatiereBac, NiveauBac, ReleveNotes, TypeEvaluation, LigneNote, StudentTranscriptsComponent

### Community 6 - "package.json"
Cohesion: 0.06
Nodes (28): name, private, scripts, build, ng, start, test, watch (+20 more)

### Community 7 - "compilerOptions"
Cohesion: 0.08
Nodes (23): angularCompilerOptions, enableI18nLegacyMessageIdFormat, strictInjectionParameters, strictInputAccessModifiers, strictTemplates, compileOnSave, compilerOptions, declaration (+15 more)

### Community 9 - "AdminFiliereDetailComponent"
Cohesion: 0.11
Nodes (8): CritereAdmissionAdminRequest, FormationAdmin, FormationAdminRequest, AdminFiliereDetailComponent, critereVide(), formationVide(), FormulaireCritere, FormulaireFormation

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
Cohesion: 0.08
Nodes (29): ComparaisonEcolesResponse, ComparaisonFilieresResponse, CritereAdmissionDto, EcoleDetail, EcoleResume, FiliereAvecFormations, FiliereDetail, FiliereResume (+21 more)

### Community 21 - "@angular/core"
Cohesion: 0.04
Nodes (38): 6. Structure Angular suggérée, ADMIN_ROUTES, AppComponent, DashboardTestComponent, routes, adminGuard(), authGuard(), EtatAuth (+30 more)

### Community 22 - "AdminEcolesComponent"
Cohesion: 0.12
Nodes (7): EcoleAdmin, AdminEcolesComponent, formulaireVide(), creer(), page(), saisir(), stable()

### Community 23 - "lombok.RequiredArgsConstructor"
Cohesion: 0.09
Nodes (19): StatistiquesController, EcoleAdminController, EcoleController, FiliereAdminController, FiliereController, FormationAdminController, StatistiquesCatalogueController, ComparaisonService (+11 more)

### Community 30 - "Filiere.java"
Cohesion: 0.20
Nodes (5): CritereAdmission, Formation, StudentProfile, PonderationUtilisateur, QuestionnaireSubmission

### Community 31 - "4. Files to add when implementing"
Cohesion: 0.08
Nodes (23): 1. Decisions, 2. How it runs, 3. Security tests, 4.10 `deploy/smoke-test.sh`, 4.1 `.github/workflows/ci.yml`, 4.2 `.github/workflows/deploy.yml`, 4.3 `.github/workflows/dast.yml`, 4.4 `.github/scripts/install-tool.sh` (+15 more)

### Community 32 - "SecurityConfig"
Cohesion: 0.18
Nodes (4): SecurityConfig, SecurityConfig, SecurityConfig, SecurityConfig

### Community 34 - "Masari – Page d'accueil (Angular 18)"
Cohesion: 0.40
Nodes (4): Connexion Google, Lancer le projet, Masari – Page d'accueil (Angular 18), Structure

### Community 35 - "@angular/common"
Cohesion: 0.12
Nodes (13): fr, FiliereBac, NoteMatiere, ReleveNotesService, ResumeAcademique, ChampProfil, TYPES_BAC, StudentProfile (+5 more)

### Community 37 - "org.springframework.boot.test.context.SpringBootTest"
Cohesion: 0.10
Nodes (8): ApiGatewayApplicationTests, AuthServiceApplicationTests, ConfigServiceApplicationTests, EurekaServiceApplicationTests, ProfileParcoursIntegrationTest, RecommendationServiceApplicationTests, PfaBackendApplicationTests, TrackingServiceApplicationTests

### Community 45 - "AdminCatalogueService"
Cohesion: 0.09
Nodes (5): AdminCatalogueService, AdminShellComponent, EnfantTestComponent, HoteTestComponent, Étape 4 — US30 frontend : shell admin et écran écoles

### Community 46 - "QuestionnaireComponent"
Cohesion: 0.07
Nodes (21): minArrayLength(), QuestionnaireComponent, ACTIVITES, ALTERNANCES, APRES_DIPLOME, BUDGETS, DOMAINES, MATIERES (+13 more)

### Community 47 - "User"
Cohesion: 0.10
Nodes (6): RefreshToken, User, TokenService, AccessTokenTests, RefreshTokenTests, TokenServiceTest

### Community 49 - "TypeEcoleCode"
Cohesion: 0.10
Nodes (10): TypeEcoleCode, LES_DEUX, PRIVE, PUBLIC, Gravite, ATTENTION, BLOQUANT, INFO (+2 more)

### Community 50 - "messageErreurAdmin"
Cohesion: 0.07
Nodes (25): FiliereAdmin, FiliereAdminDetail, FiliereAdminRequest, ecole(), ChampErreur, codeErreurAdmin(), CorpsProbleme, messageErreurAdmin() (+17 more)

### Community 51 - "org.junit.jupiter.api.Test"
Cohesion: 0.06
Nodes (7): SecurityConfigTest, CatalogParcoursIntegrationTest, SecurityConfigTest, EcoleAdminControllerTest, GlobalExceptionHandlerTest, IdentiteJwtTest, SecurityConfigTest

### Community 52 - ".construire"
Cohesion: 0.15
Nodes (10): Contrat questionnaire — version 2, Resultat, SousScoreDomaine, Contraintes, Domaine, Objectifs, SousScoresTest, 2. Contrat canonique du questionnaire (+2 more)

### Community 53 - "catalog-service"
Cohesion: 0.22
Nodes (9): Administration (US30, US34), catalog-service, Configuration, Documentation interactive, Données de démonstration, Démarrage local, Organisation des packages, Stack (+1 more)

### Community 55 - "rag.py"
Cohesion: 0.07
Nodes (23): content_hash(), extract_text(), normalize_filter_value(), split_passages(), _split_sentences(), build_refusal(), build_system_prompt(), format_passages() (+15 more)

### Community 57 - "eval_utils.py"
Cohesion: 0.11
Nodes (19): get_settings(), Settings, build_retrieval_query(), ChatFilters, ChatHistoryMessage, ChatRequest, evaluate_threshold(), main() (+11 more)

### Community 58 - "auth.py"
Cohesion: 0.16
Nodes (6): AuthError, get_current_principal(), get_verifier(), JwtVerifier, Principal, require_admin()

### Community 59 - "TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`"
Cohesion: 0.18
Nodes (8): 10. Hypothèses à valider avec l'équipe, 1. Contexte, 2. Exigences à réaliser, 3. Règles de travail (obligatoires), 4. Modèle de données (déjà créé : lis le code, ne le recrée pas), 6. Bonnes pratiques à respecter, 8. Hors périmètre (ne pas faire), TASKS – Consultation du catalogue (RF6 à RF10) – `catalog-service`

### Community 61 - "dependencies"
Cohesion: 0.08
Nodes (24): dependencies, @angular/animations, @angular/cdk, @angular/common, @angular/compiler, @angular/core, @angular/forms, @angular/material (+16 more)

### Community 62 - "CategorieMatiere"
Cohesion: 0.09
Nodes (21): CatalogueBacProperties, FiliereProperties, MatiereProperties, CategorieMatiere, EDUCATION_ISLAMIQUE, EPS, INFORMATIQUE, LANGUES (+13 more)

### Community 63 - "main.py"
Cohesion: 0.06
Nodes (20): Embedder, OllamaEmbedder, DocumentExtractionError, UnsupportedDocumentType, ChatLLM, LLMMessage, OllamaChatLLM, create_app() (+12 more)

### Community 65 - "tsconfig.spec.json"
Cohesion: 0.25
Nodes (7): compilerOptions, outDir, types, extends, files, include, ./tsconfig.json

### Community 68 - "recommendation.models.ts"
Cohesion: 0.16
Nodes (17): RFC-9457, CODE_QUESTIONNAIRE_ABSENT, ConditionsAcces, CritereNonEvaluable, CritereScore, DerniereSoumission, EcoleRecommandee, FormationRecommandee (+9 more)

### Community 69 - ".ecole"
Cohesion: 0.14
Nodes (3): FiliereMapperTest, FiliereServiceTest, CatalogTestData

### Community 70 - "karma.conf.js"
Cohesion: 0.29
Nodes (3): browserBinary, fs, path

### Community 77 - "VilleCode"
Cohesion: 0.10
Nodes (14): VilleCode, AGADIR, CASABLANCA, EL_JADIDA, FES, KENITRA, MARRAKECH, MEKNES (+6 more)

### Community 78 - "UserRepository"
Cohesion: 0.29
Nodes (4): UserRepository, UserAdminService, StatistiquesServiceTest, Étape 8 — US34 backend : statistiques utilisateurs et catalogue

### Community 80 - "RecommendationListComponent"
Cohesion: 0.13
Nodes (3): RecommendationListComponent, DomaineCode, GravitePointAttention

### Community 82 - "Ponderation"
Cohesion: 0.20
Nodes (3): PoidsEffectifs, Ponderation, PonderationTest

### Community 83 - ".creer"
Cohesion: 0.18
Nodes (3): PageableFactory, ParametreInvalideException, PageableFactoryTest

### Community 84 - "RecommandationService"
Cohesion: 0.18
Nodes (5): CatalogueClient, ProfilClient, RecommandationService, CatalogueIndisponibleTest, SondeCatalogueController

### Community 85 - "RecommandationControllerTest.java"
Cohesion: 0.17
Nodes (4): StatistiquesControllerTest, StatistiquesCatalogueControllerTest, StatistiquesCatalogueIntegrationTest, StatistiquesControllerTest

### Community 86 - "Plan de réalisation du frontend catalogue Masari"
Cohesion: 0.15
Nodes (13): 1. Objectif, 2. Etat actuel du projet, 5. Contrat d'intégration API, 7. Critères d'acceptation frontend, 8. Ordre conseillé d'implémentation, 9. Références du dépôt, A réaliser côté frontend, Déjà disponible (+5 more)

### Community 87 - "com.fasterxml.jackson.annotation.JsonCreator"
Cohesion: 0.03
Nodes (51): ActiviteCode, ANALYSER, CONSTRUIRE, EXPERIMENTER, ORGANISER, PROGRAMMER, AlternanceCode, NON (+43 more)

### Community 88 - "org.springframework.http.ProblemDetail"
Cohesion: 0.09
Nodes (7): AuthExceptionHandler, GlobalExceptionHandler, CatalogueClientFallbackFactory, ProfilClientFallbackFactory, ProfilClient, CatalogueIndisponibleException, GlobalExceptionHandler

### Community 89 - "EcoleAdminService"
Cohesion: 0.22
Nodes (4): EcoleAdminRequest, ConflitCatalogueException, EcoleAdminService, EcoleAdminServiceTest

### Community 90 - "Journal des étapes franchies"
Cohesion: 0.07
Nodes (8): RepartitionVille, RepartitionDomaine, StatistiquesCatalogueServiceTest, QuestionnaireSubmissionRepository, QuestionnaireService, QuestionnaireServiceTest, StatistiquesServiceTest, Journal des étapes franchies

### Community 91 - "org.springframework.test.context.ActiveProfiles"
Cohesion: 0.22
Nodes (4): CatalogServiceApplicationTests, EcoleRepositoryTest, FiliereRepositoryTest, AbstractPostgresTest

### Community 92 - "WeightPanelComponent"
Cohesion: 0.17
Nodes (3): extrairePoids(), sommePoids(), WeightPanelComponent

### Community 93 - "4. Parcours et écrans"
Cohesion: 0.33
Nodes (6): 4. Parcours et écrans, A. Catalogue des écoles, B. Catalogue des filières, C. Fiche école, D. Fiche filière, E. Comparaison

### Community 94 - "admin_e2e.py"
Cohesion: 0.09
Nodes (10): ClientApi, code_probleme(), corps_route(), est_date_iso(), main(), parser_arguments(), prefixes_docker(), psql() (+2 more)

### Community 96 - "TokenServiceTest.java"
Cohesion: 0.11
Nodes (3): JwtConfig, RsaKeyProperties, JwksController

### Community 97 - "RecommendationApiError"
Cohesion: 0.29
Nodes (3): corpsProbleme(), extraireChamps(), RecommendationApiError

### Community 98 - "home.component.ts"
Cohesion: 0.12
Nodes (6): HeroComponent, HomeComponent, SchoolsPreviewComponent, StatsComponent, StepsComponent, 1.3 État existant réutilisé

### Community 100 - "Filiere"
Cohesion: 0.19
Nodes (4): Filiere, FiliereRepository, FiliereSpecifications, FiliereSpecificationsTest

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

### Community 112 - "FiliereAdminService"
Cohesion: 0.20
Nodes (4): FiliereAdminRequest, FormationRepository, FiliereAdminService, FiliereAdminServiceTest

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

### Community 124 - "admin-documents.component.ts"
Cohesion: 0.18
Nodes (4): AdminDocumentsComponent, AdminRagService, DocumentRag, DocumentRagUpload

### Community 125 - "FormationAdminServiceTest"
Cohesion: 0.15
Nodes (4): CritereAdmissionRequest, FormationAdminRequest, FormationAdminService, FormationAdminServiceTest

### Community 126 - "AdminStatistiquesComponent"
Cohesion: 0.09
Nodes (14): AdminStatistiquesComponent, LigneRepartition, bloc(), element(), normaliser(), texte(), texteDe(), AdminStatistiquesService (+6 more)

### Community 128 - "RecommandationControllerTest"
Cohesion: 0.11
Nodes (3): PaginationInvalideException, QuestionnaireAbsentException, RecommandationControllerTest

### Community 129 - ".alternance"
Cohesion: 0.16
Nodes (12): Pondérations, Error codes, Questionnaire contract (version 2), 3.1 Axes et poids par défaut, 3.3 Score final et classement, 3.4 Explicabilité (US15), 3. Modèle de score (US15), 6. Évolutions du catalogue (+4 more)

### Community 132 - "DomaineCode"
Cohesion: 0.04
Nodes (18): DomaineCode, BIOMEDICAL, CYBER, DATA, DEV, ELECTRIQUE, ENERGIE, GENIE_CIVIL (+10 more)

### Community 133 - "admin-catalogue.service.ts"
Cohesion: 0.07
Nodes (34): EcoleAdminRequest, FormulaireEcole, cocher(), creer(), detail(), formation(), recharger(), saisir() (+26 more)

### Community 137 - "Role"
Cohesion: 0.17
Nodes (6): Role, ADMIN, STUDENT, RoleRequest, UserSpecifications, UserSpecificationsTest

### Community 141 - "recommendation-list.component.ts"
Cohesion: 0.27
Nodes (7): Ponderation, PonderationDetail, RecommandationResponse, RecommendationService, AxePonderation, DefinitionAxe, Étape 8 — Frontend : modèles et service

### Community 142 - "ReponsesQuestionnaire"
Cohesion: 0.10
Nodes (18): CritereDto, EcoleDto, FiliereReferenceDto, FormationDto, ProfilDto, StatutEcoleCode, PRIVE, PUBLIC (+10 more)

### Community 143 - "9. Étapes"
Cohesion: 0.25
Nodes (8): 9. Étapes, Étape 0 : prérequis, Étape 2 : repositories, DTO et mapping, Étape 4 : filtres, RF7, Étape 5 : comparaison, RF10, Étape 6 : intégration et couverture, Étape 7 : DevOps (CI et conteneur), Étape 8 : clôture

### Community 145 - "instant"
Cohesion: 0.09
Nodes (8): StatistiquesUtilisateursDto, StatistiquesService, API, DerniereSoumissionResponse, QuestionnaireSubmissionResponse, StatistiquesRecommandationDto, PonderationUtilisateurRepository, StatistiquesService

### Community 146 - "Masari — Engineering school orientation platform"
Cohesion: 0.14
Nodes (13): API overview, Architecture, Configuration, End-to-end administration (stack requise), Getting started (Docker), Knowledge graph, Masari — Engineering school orientation platform, Password reset, end to end (+5 more)

### Community 147 - "Azure deployment with Terraform — runbook"
Cohesion: 0.12
Nodes (16): 0. Prerequisites, 10. Day-2 operations, 1. Repository files, 2. Prepare the deploy SSH key, 3. Configure and apply Terraform, 4. Point DNS at the VM, 5. Prepare the VM, 6. Configure GitHub (+8 more)

### Community 148 - "recommendation-list.component.spec.ts"
Cohesion: 0.27
Nodes (9): url(), element(), setup(), text(), critereScore(), ecoleRecommandee(), formationRecommandee(), pointAttention() (+1 more)

### Community 149 - "org.springframework.transaction.annotation.Transactional"
Cohesion: 0.08
Nodes (15): CatalogueFilter, RepartitionDomaine, RepartitionVille, StatistiquesCatalogueDto, EcoleService, FiliereService, StatistiquesCatalogueService, FiliereControllerTest (+7 more)

### Community 152 - "conftest.py"
Cohesion: 0.14
Nodes (6): ctx(), FakeLLM, HashingEmbedder, make_settings(), make_token(), rsa_keys()

### Community 154 - "Recommandations d'orientation — US14 à US17"
Cohesion: 0.18
Nodes (10): 10. Commandes utiles, 11. Journal d'avancement, 5.1 Existant, à faire évoluer, 5.2 Pondérations (US17), 5.3 Classement (US14 / US15 / US16), 5.4 Erreurs, 5. Contrats d'API, 8. Stratégie de tests (+2 more)

### Community 156 - "ReleveNotesService.java"
Cohesion: 0.13
Nodes (8): CatalogueBacService, NiveauBac, DEUXIEME_BAC, PREMIERE_BAC, FiliereBacDto, MatiereBacDto, NoteMatiereRequest, ReleveNotesService

### Community 157 - "ProblemDetail"
Cohesion: 0.05
Nodes (38): ProblemDetail, Administration des utilisateurs (US33), Auth service keys, Endpoints, Exemples via la gateway, Garde-fous, Recherche, filtre et pagination, Provider (+30 more)

### Community 159 - "Features"
Cohesion: 0.25
Nodes (8): Accounts and access (`auth-service`), Administration (`/admin`, `ADMIN` role), Features, Orientation questionnaire (Angular), Recommendations (`recommendation-service`), Scaffolding, School and program catalog (`catalog-service`), Student profile and transcripts (`profile-service`)

### Community 161 - "7. Découpage pas à pas"
Cohesion: 0.25
Nodes (8): 7. Découpage pas à pas, Étape 0 — Cadrage et gel du contrat, Étape 10 — Frontend : panneau de pondérations (US17), Étape 11 — Frontend : conditions d'accès, points d'attention, boucle questionnaire, Étape 12 — Durcissement, documentation, vérification de bout en bout, Étape 4 — Moteur de score (US15), Étape 5 — Pondérations utilisateur (US17), Étape 6 — API de classement (US14)

### Community 164 - "smoke-test.sh script"
Cohesion: 0.46
Nodes (6): rollback(), remote-deploy.sh script, bad(), check(), ok(), smoke-test.sh script

### Community 165 - "Moteur de score"
Cohesion: 0.29
Nodes (7): conditionsAcces(), Conditions d'accès, Moteur de score, Points d'attention, Score final et tri, Sous-scores (0–100), 4. Points d'attention et conditions d'accès (US16)

### Community 167 - "NoteMatiere"
Cohesion: 0.23
Nodes (4): NoteMatiereDto, ReleveNotesDto, NoteMatiere, ReleveNotesMapper

### Community 168 - "Tests E2E"
Cohesion: 0.29
Nodes (6): Ce que couvre le scénario, Lancer le test, Mise à jour, Options, Prérequis, Tests E2E

### Community 170 - "RecommandationServiceTest.java"
Cohesion: 0.08
Nodes (6): PointAttentionDto, PonderationDto, RecommandationResponse, PonderationInvalideException, CatalogueClientFallbackFactoryTest, ProfilClientFallbackFactoryTest

### Community 171 - ".criteresNonEvaluables"
Cohesion: 0.29
Nodes (5): CritereNonEvaluable, 1.1 Où vit la logique, 1.2 Décisions structurantes (et pourquoi), 1. Décisions d'architecture, Étape 7 — Points d'attention et conditions d'accès (US16)

### Community 173 - "5. Contrat d'API (base : `/catalog`)"
Cohesion: 0.33
Nodes (6): 5. Contrat d'API (base : `/catalog`), DTO (des `record` Java, dans le package `dto` ; **ne jamais exposer une entité**), Filtres (RF7), identiques pour `/ecoles` et `/filieres`, combinés en **ET**, tous optionnels, Format des erreurs, Pagination et tri, Règles de la comparaison (RF10)

### Community 174 - "Local development"
Cohesion: 0.50
Nodes (4): Backend, Frontend, Infrastructure, Local development

### Community 175 - "3. Alignement avec le design existant"
Cohesion: 0.67
Nodes (3): 3. Alignement avec le design existant, Direction visuelle, Palette et règles à reprendre

### Community 177 - "ReleveNotes"
Cohesion: 0.22
Nodes (4): ReleveNotes, ReleveNotesRepository, ReleveNotesParcoursIntegrationTest, ReleveNotesServiceTest

### Community 178 - "recommendation-service"
Cohesion: 0.29
Nodes (6): Configuration, Démarrage local, Logs, recommendation-service, Stack, Tests

### Community 183 - "API"
Cohesion: 0.29
Nodes (7): API, Comparaison (RF10), Erreurs, Exemples, Filtres (RF7), combinés en ET, tous optionnels, Pagination et tri, Référentiel pour la recommandation

## Knowledge Gaps
- **141 isolated node(s):** `@angular/animations`, `@angular/compiler`, `tslib`, `zone.js`, `@angular-devkit/build-angular` (+136 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 986 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **74 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Journal des étapes franchies` connect `Journal des étapes franchies` to `AuthController`, `AdminFiliereDetailComponent`, `instant`, `@angular/core`, `AdminEcolesComponent`, `org.springframework.transaction.annotation.Transactional`, `ProblemDetail`, `FormationAdminControllerTest`, `org.springframework.boot.test.context.SpringBootTest`, `AdminCatalogueIntegrationTest`, `AdminCatalogueService`, `messageErreurAdmin`, `org.junit.jupiter.api.Test`, `EcoleAdminService`, `FiliereAdminControllerTest`, `FiliereAdminService`, `AdminUtilisateursComponent`, `FormationAdminServiceTest`, `AdminStatistiquesComponent`?**
  _High betweenness centrality (0.280) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `EcoleIngenieur` (e.g. with `.filiere()` and `10. Hypothèses à valider avec l'équipe`) actually correct?**
  _`EcoleIngenieur` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `@angular/animations`, `@angular/compiler`, `tslib` to the rest of the system?**
  _141 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `import_document` be split into smaller, more focused modules?**
  _Cohesion score 0.10519480519480519 - nodes in this community are weakly interconnected._
- **Why does `AuthService` connect `@angular/core` to `home.component.ts`, `@angular/common`, `AdminCatalogueService`, `AdminUtilisateursComponent`, `Journal des étapes franchies`?**
  _High betweenness centrality (0.081) - this node is a cross-community bridge._
- **Should `org.springframework.data.jpa.repository.JpaRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.10520487264673312 - nodes in this community are weakly interconnected._
- **Why does `studentGuard()` connect `@angular/core` to `Journal des étapes franchies`?**
  _High betweenness centrality (0.065) - this node is a cross-community bridge._