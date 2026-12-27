# Administration — US30, US33, US34

Plan de réalisation pas à pas du lot « administration » du sprint en cours.

- **Branche de travail** : à créer depuis `main`, par exemple `feature/admin-sprint`.
  État constaté le 25/12/2026 : la branche locale `develop` est en retard sur
  `main` (qui contient déjà la PR #10 et le lot recommandations US14–US17).
- **Périmètre** :
  - **US30** — Gérer les écoles, filières et admissions ;
  - **US33** — Gérer les utilisateurs et les rôles ;
  - **US34** — Consulter les statistiques.
- **Principe directeur** : chaque service reste propriétaire de ses données ;
  seul un compte `ADMIN` peut écrire dans le catalogue et gérer les comptes ;
  les lectures publiques du catalogue restent inchangées ; pas de nouvelle
  dépendance frontend.
- **Hors périmètre** : tracking d'événements, analytics temps réel, création ou
  suppression physique de comptes par un admin, refonte du questionnaire ou du
  moteur de recommandation, Flyway, nouveau service, bibliothèque de graphiques.
- **Statut de ce document** : plan à valider en étape 0 avant tout code.

Convention de suivi : **une étape = code + tests verts + commit + case cochée
dans le journal (§9)**, avec une ligne de journal (date, commit, résultat) à
chaque étape franchie.

---

## 0. Décisions à valider (étape 0)

Le plan ci-dessous applique les choix par défaut suivants. Toute réponse
contraire ajuste les étapes concernées avant de commencer.

> **Validation du 25/12/2026** : les choix par défaut D1–D6 sont retenus pour
> démarrer le lot ; D6 : travail sur `feature/admin-sprint`, alignée sur `main`
> par fast-forward (`6b1a375 → 2d10dc5`).

| # | Sujet | Choix par défaut | Alternative possible |
|---|---|---|---|
| D1 | Contenu de US30 | CRUD **écoles**, **filières**, **formations** et **critère d'admission** (moyenne minimale + matières clés) ; `typeConcours` et `fraisScolaire` restent portés par l'école | Ajouter un archivage (`actif`) ou une entité d'admission distincte |
| D2 | Suppression catalogue | Suppression **physique** autorisée seulement sans enfant : école sans filière, filière sans formation → `409` sinon ; critère supprimable ; une formation se supprime avec son critère | Archivage logique ou suppression en cascade |
| D3 | Contenu de US33 | En plus de l'existant (liste + changement de rôle) : recherche, filtre rôle, pagination, détail, **activation/désactivation** d'un compte (soft), garde-fous anti-auto-verrouillage | CRUD complet (création/édition nom-email par l'admin, suppression physique) ; ou garder uniquement liste + rôle |
| D4 | Contenu de US34 | Tableau de bord **admin** `/admin/statistiques` : comptes, catalogue, activité questionnaire + pondérations ; agrégats calculés par chaque service, sans accès croisé aux bases | Rendre aussi les compteurs de la page d'accueil dynamiques |
| D5 | Rôle de `tracking-service` | Reste un squelette ; les statistiques portent sur les données déjà persistées (aucun événement de tracking) | Instrumenter des événements de consultation |
| D6 | Branche de base | Nouvelle branche depuis `main` | Rester sur `develop` (déconseillé : retard sur `main`) |

Si D3 est refusé sur l'activation/désactivation, retirer le champ `actif`, les
règles `COMPTE_DESACTIVE`, l'endpoint de statut et les compteurs correspondants
(étapes 6, 7, 8).

---

## 1. Décisions d'architecture

### 1.1 Où vit la logique

| Responsabilité | Service | Justification |
|---|---|---|
| Écriture écoles / filières / formations / critères d'admission | `catalog-service` | Seul propriétaire du référentiel ; les endpoints publics de lecture existants ne changent pas |
| Comptes, rôles, activation, statistiques utilisateurs | `auth-service` | Seul propriétaire de `users` |
| Soumissions de questionnaire, pondérations, statistiques d'activité | `recommendation-service` | Seul propriétaire de `questionnaire_submission` et `ponderation_utilisateur` |
| Agrégats catalogue | `catalog-service` | Comptages et répartitions calculés sur sa propre base |
| Écrans d'administration | `frontend`, espace `/admin` | Shell admin avec onglets, protégé par `adminGuard` |
| Routage | `api-gateway` | **Aucune modification** : les routes `/api/catalog/**`, `/api/auth/**`, `/api/recommendation/**` existent déjà |

### 1.2 Règles structurantes

1. **Séparation lecture publique / écriture admin.**
   - `GET /catalog/ecoles...` et `GET /catalog/filieres...` restent publics.
   - Toutes les écritures vivent sous `/catalog/admin/**` et exigent le rôle
     `ADMIN`.
   - `catalog-service` devient une ressource OAuth2 : il valide le JWT avec le
     JWKS de `auth-service` (même modèle que `profile-service` :
     `AUTH_JWKS_URI` + issuer `orientation-auth`).

2. **Identité issue du JWT, jamais du corps.** L'admin qui agit vient du token ;
   aucun `userId` d'acteur n'est accepté dans une requête. Les réponses
   utilisateurs n'exposent jamais `passwordHash` ni token.

3. **Pas d'accès croisé entre bases.** US34 n'introduit ni requête SQL
   inter-services ni nouvel agrégateur : chaque service expose ses propres
   compteurs, le frontend compose le tableau de bord.

4. **Dégradation partielle des statistiques.** Le tableau de bord charge chaque
   bloc indépendamment ; si un service est indisponible, les autres blocs
   s'affichent et le bloc fautif propose « Réessayer » (aucune page blanche).

5. **Erreurs homogènes (`ProblemDetail`, RFC 9457)** avec un `code` stable dans
   `properties` pour les cas métier : `RESSOURCE_INTROUVABLE`,
   `ECOLE_NON_VIDE`, `FILIERE_NON_VIDE`, `CRITERE_INTROUVABLE`,
   `AUTO_MODIFICATION_INTERDITE`, `DERNIER_ADMIN_ACTIF`,
   `COMPTE_DESACTIVE`, `IDENTIFIANT_INVALIDE`. Une entrée utilisateur ne doit
   jamais produire de `500`.

6. **Validation systématique côté serveur** (Bean Validation + règles métier),
   même si le formulaire Angular valide déjà.

7. **Pas d'information sensible dans les statistiques.** Uniquement des
   comptages et répartitions ; jamais de réponses brutes de questionnaire, ni
   d'email/nom dans les endpoints de statistiques.

8. **Journalisation des écritures admin** : un log `INFO` par mutation
   (`acteur`, action, entité, identifiant), sans secret ni contenu de compte.

### 1.3 État existant réutilisé

- `auth-service` expose déjà `GET /auth/users` et `PATCH /auth/users/{id}/role`
  (protégés `@PreAuthorize("hasRole('ADMIN')")`), avec refus de retirer son
  propre rôle admin.
- Le frontend contient déjà `AdminComponent` (`/admin`) et `AuthService` avec
  `users()` / `setRole()`.
- `catalog-service` n'a **aucune** sécurité actuelle : toutes ses routes sont
  publiques.
- `recommendation-service` valide déjà le JWT mais n'a pas
  `@EnableMethodSecurity` ni de conversion `roles → ROLE_*` pour
  `@PreAuthorize` : à ajouter pour US34.
- `StatsComponent` de la page d'accueil est un bandeau marketing statique
  (`+50`, `+30`, `100%`) : il reste hors périmètre du lot.

---

## 2. Contrats d'API

Toutes les URL ci-dessous sont celles vues **via la gateway**
(`http://localhost:8080/api/...`). Côté service, le préfixe est sans `/api`.

### 2.1 US30 — Administration du catalogue (`catalog-service`)

Lecture : réutiliser les endpoints publics existants
(`/api/catalog/ecoles`, `/api/catalog/ecoles/{id}`, `/api/catalog/filieres`,
`/api/catalog/filieres/{id}`), qui exposent déjà écoles, filières, formations et
critères.

Écriture (toutes `ADMIN`) :

| Méthode | Endpoint | Corps | Réponse | Erreurs |
|---|---|---|---|---|
| `POST` | `/api/catalog/admin/ecoles` | `EcoleAdminRequest` | `201` `EcoleDetail` | `400`, `401`, `403` |
| `PUT` | `/api/catalog/admin/ecoles/{id}` | `EcoleAdminRequest` | `200` `EcoleDetail` | `400`, `404` |
| `DELETE` | `/api/catalog/admin/ecoles/{id}` | — | `204` | `404`, `409` `ECOLE_NON_VIDE` |
| `POST` | `/api/catalog/admin/filieres` | `FiliereAdminRequest` | `201` `FiliereDetail` | `400`, `404` école |
| `PUT` | `/api/catalog/admin/filieres/{id}` | `FiliereAdminRequest` | `200` `FiliereDetail` | `400`, `404` |
| `DELETE` | `/api/catalog/admin/filieres/{id}` | — | `204` | `404`, `409` `FILIERE_NON_VIDE` |
| `POST` | `/api/catalog/admin/filieres/{filiereId}/formations` | `FormationAdminRequest` | `201` `FormationDto` | `400`, `404` filière |
| `PUT` | `/api/catalog/admin/formations/{id}` | `FormationAdminRequest` | `200` `FormationDto` | `400`, `404` |
| `DELETE` | `/api/catalog/admin/formations/{id}` | — | `204` | `404` |
| `PUT` | `/api/catalog/admin/formations/{id}/critere-admission` | `CritereAdmissionRequest` | `200` `CritereAdmissionDto` (upsert) | `400`, `404` formation |
| `DELETE` | `/api/catalog/admin/formations/{id}/critere-admission` | — | `204` | `404` `CRITERE_INTROUVABLE` |

Brouillons de corps :

```jsonc
// EcoleAdminRequest
{ "nom": "ENSIAS", "statut": "PUBLIC", "ville": "Rabat",
  "typeConcours": "Concours", "fraisScolaire": 0 }

// FiliereAdminRequest
{ "nom": "Génie informatique", "ecoleId": 1,
  "domaines": ["ia", "data", "dev", "cyber"] }

// FormationAdminRequest
{ "nom": "Cycle ingénieur", "niveau": "Bac+2 à Bac+5", "duree": 3,
  "description": "…", "alternance": false }

// CritereAdmissionRequest
{ "moyenneMin": 13.0,
  "matieresCle": ["Mathématiques", "Physique", "Informatique"] }
```

Règles de validation :

- `EcoleAdminRequest` : `nom` et `ville` non vides (≤ 150 caractères), `statut`
  obligatoire (`PUBLIC`/`PRIVE`), `typeConcours` ≤ 100, `fraisScolaire` ≥ 0 ;
- `FiliereAdminRequest` : `nom` non vide, `ecoleId` existante, `domaines` non
  vide, codes autorisés `ia, data, dev, cyber, telecoms, genie_civil, mecanique,
  electrique, energie, industriel, biomedical`, sans doublon ;
- `FormationAdminRequest` : `nom` non vide, `duree` > 0 si présente, `niveau` ≤
  100, `description` ≤ 2000, `alternance` booléen optionnel (absent = non
  renseigné) ;
- `CritereAdmissionRequest` : `moyenneMin` dans `[0, 20]` si présent,
  `matieresCle` sans doublon ni entrée vide (≤ 10 matières, ≤ 60 caractères) ;
  libellés attendus alignés sur le seed (`Mathématiques`, `Physique`,
  `Chimie`, `SVT`/`Sciences de la vie`, `Informatique`, `Anglais`,
  `Technologie`, `Sciences de l'ingénieur`) ; la correspondance fine reste
  normalisée par le moteur de recommandation ;
- `PUT` = remplacement complet de la ressource (pas de `PATCH` partiel) ;
- les mises à jour ne créent pas de doublon et ne changent pas
  l'identité (`id`) de la ressource ;
- les réponses Formation réutilisent le `FormationDto` public existant
  (`id`, `nom`, `niveau`, `duree`, `description`, `critere`, `alternance`).

### 2.2 US33 — Utilisateurs et rôles (`auth-service`)

| Méthode | Endpoint | Corps | Réponse |
|---|---|---|---|
| `GET` | `/api/auth/users?recherche=&role=&page=0&size=20` | — | `200` `Page<UserDto>` |
| `GET` | `/api/auth/users/{id}` | — | `200` `UserDto`, `404` |
| `PATCH` | `/api/auth/users/{id}/role` | `{ "role": "ADMIN" }` | `200` `UserDto` |
| `PATCH` | `/api/auth/users/{id}/statut` | `{ "actif": false }` | `200` `UserDto` *(si D3 validé)* |

- `UserDto` : `{ id, email, name, role, actif, provider, createdAt }` — les
  champs existants restent, trois champs d'information sont ajoutés.
- `recherche` : insensible à la casse, porte sur `name` et `email` ;
  `role` : `STUDENT` ou `ADMIN` (vide = tous) ; `page` ≥ 0, `size` borné
  (1–100, défaut 20) ; tri stable par `name` puis `id`.
- Rôle : impossible de retirer son propre rôle admin
  (`400 AUTO_MODIFICATION_INTERDITE`) ; promotion `STUDENT → ADMIN` et
  rétrogradation `ADMIN → STUDENT` autorisées dans les autres cas.
- Statut (si D3) : impossible de se désactiver soi-même
  (`400 AUTO_MODIFICATION_INTERDITE`) ; impossible de désactiver ou rétrograder
  le dernier admin actif (`400 DERNIER_ADMIN_ACTIF`) ; la création reste le
  parcours `/register` (ou Google), aucune création par l'admin ; aucune
  suppression physique.
- Un compte inactif est refusé à la connexion, au refresh et à Google
  (`403 COMPTE_DESACTIVE`). Un access token déjà émis reste valable jusqu'à son
  expiration (15 min) : limite connue et documentée, pas de révocation
  distribuée dans ce lot.
- Les endpoints existants `/auth/register`, `/auth/login`, `/auth/me`,
  `/auth/refresh`, etc. conservent leur contrat ; `/auth/users` change de forme
  (tableau → page) et son unique client, le frontend admin, est adapté dans le
  même lot.

### 2.3 US34 — Statistiques (`ADMIN`)

| Endpoint | Service | Réponse `200` |
|---|---|---|
| `GET /api/auth/statistiques` | `auth-service` | `{ totalUtilisateurs, etudiants, admins, comptesActifs, comptesDesactives, nouveaux7Jours, nouveaux30Jours }` |
| `GET /api/catalog/admin/statistiques` | `catalog-service` | `{ totalEcoles, ecolesPubliques, ecolesPrivees, totalFilieres, totalFormations, formationsAvecCritere, repartitionVilles: [{ ville, ecoles }], repartitionDomaines: [{ domaine, filieres }] }` |
| `GET /api/recommendation/admin/statistiques` | `recommendation-service` | `{ totalSoumissions, utilisateursAyantSoumis, soumissions7Jours, soumissions30Jours, ponderationsPersonnalisees, derniereSoumission }` |

- `derniereSoumission` : date ISO 8601 ou `null`.
- Répartitions triées par effectif décroissant puis libellé croissant.
- Les compteurs `comptesActifs`, `comptesDesactives` sont retirés si D3 est
  refusé.
- Aucune donnée personnelle ; aucun détail de soumission ni de pondération.

### 2.4 Codes HTTP et format d'erreur

- `400` : validation (`properties.champs` ou message clair), règle métier
  (`properties.code`) ; `404` : ressource inconnue ; `409` : suppression
  bloquée par des enfants ; `401` : token absent/invalide ; `403` : rôle
  insuffisant ou compte désactivé.
- Forme : `ProblemDetail` standard avec `title`, `status`, `detail`,
  `properties.code`.
- Les erreurs de sécurité pourront rester au format Spring Security par défaut
  (`401`/`403` sans corps) : testées sur le statut uniquement.

---

## 3. Découpage pas à pas

### Étape 0 — Cadrage, validation du plan et branche de travail

**US** : US30, US33, US34 (cadrage).

- Répondre aux décisions D1–D6 du §0 ; ajuster ce document si nécessaire.
- Créer la branche depuis `main` : `git switch main && git pull` puis
  `git switch -c feature/admin-sprint` (après accord).
- Vérifier que `README_RECOMMANDATIONS.md`, le moteur de recommandation et le
  seed catalogue sont présents (sinon on n'est pas sur la bonne base).
- Aucun code applicatif.

**DoD** : décisions D1–D6 tranchées et reportées dans ce document ; branche de
travail créée depuis `main`.

---

### Étape 1 — Socle sécurité de `catalog-service`

**US** : socle de US30/US34.

Fichiers :
- `pfa-backend/catalog-service/pom.xml` : `spring-boot-starter-security`,
  `spring-boot-starter-oauth2-resource-server`,
  `spring-boot-starter-security-test` (test).
- `.../catalogservice/config/SecurityConfig.java` (nouveau) : ressource OAuth2
  stateless, `jwk-set-uri` + issuer `orientation-auth`, conversion du claim
  `roles` en `ROLE_*`, `@EnableMethodSecurity` ; `GET` publics et
  swagger/actuator/health ouverts, `/catalog/admin/**` exige `ADMIN`, le reste
  authentifié.
- `src/main/resources/application.yml` :
  `spring.security.oauth2.resourceserver.jwt.jwk-set-uri: ${AUTH_JWKS_URI:http://localhost:8081/.well-known/jwks.json}`
  et `app.auth.issuer: orientation-auth`.
- `docker-compose.yml` : pour `catalog-service`, ajouter
  `AUTH_JWKS_URI: http://auth-service:8081/.well-known/jwks.json` et
  `depends_on: auth-service` (déjà `postgres`).
- Tests : `SecurityConfigTest` (sans token → `401` sur une route admin ; token
  `STUDENT` → `403` ; token `ADMIN` → le contrôleur est atteint ; `GET`
  catalogue public reste `200` sans token).

**DoD** : tests `catalog-service` verts ; les `GET` publics existants passent
toujours sans token ; une route `/catalog/admin/**` protégée renvoie
`401`/`403` correctement en test MockMvc.

---

### Étape 2 — US30 backend : CRUD écoles

**US** : US30.

Fichiers :
- `.../catalogservice/dto/EcoleAdminRequest.java` (record validé),
  `FormationAdminDto` si la réponse de détail ne suffit pas.
- `.../catalogservice/service/EcoleAdminService.java` (création, mise à jour,
  suppression) ; réutiliser `EcoleRepository` et le mapper existant.
- `.../catalogservice/controller/EcoleAdminController.java`
  (`@RequestMapping("/catalog/admin/ecoles")`, `@PreAuthorize("hasRole('ADMIN')")`).
- Exceptions métier (`EcoleNonVideException` ou équivalent) + ajout des
  handlers dans `GlobalExceptionHandler` (`404`, `409`, `400` avec
  `ProblemDetail`).
- Tests : `EcoleAdminServiceTest` (création, mise à jour, `404`, suppression
  bloquée si filières, suppression OK sinon) ; `EcoleAdminControllerTest`
  (`@WebMvcTest` : `201`, `200`, `204`, `400` champ invalide, `409`, `401`,
  `403`).

Détails :
- `@Transactional` sur les écritures ; `fraisScolaire` et `typeConcours`
  optionnels ; `fraisScolaire` null reste null ;
- suppression : compter les filières de l'école, refuser `409 ECOLE_NON_VIDE`
  sinon supprimer ;
- log `INFO` par mutation (id admin, action, id école).

**DoD** : tests verts ; via la gateway, un `ADMIN` crée, modifie et supprime une
école sans filière ; un `STUDENT` reçoit `403` ; une école avec filières renvoie
`409`.

---

### Étape 3 — US30 backend : filières, formations et critères d'admission

**US** : US30.

Fichiers :
- `.../dto/FiliereAdminRequest.java`, `FormationAdminRequest.java`,
  `CritereAdmissionRequest.java`, `FormationAdminDto.java` (si besoin).
- `.../service/FiliereAdminService.java`,
  `.../service/FormationAdminService.java` (ou un seul service catalogue admin
  cohérent avec le style existant).
- `.../controller/FiliereAdminController.java`
  (`/catalog/admin/filieres`), `.../controller/FormationAdminController.java`
  (`/catalog/admin/formations`).
- Tests : services (domaines, école inconnue, `409 FILIERE_NON_VIDE`, upsert et
  suppression du critère, `404`) ; contrôleurs MockMvc (statuts, validation,
  `401`/`403`).

Détails :
- `FiliereAdminService` : vérifier l'école, convertir les codes de domaines via
  `DomaineFiliere` (refus `400` d'un code inconnu), supprimer la filière
  seulement si elle n'a aucune formation.
- `FormationAdminService` : vérifier la filière à la création, `PUT` par id ;
  suppression via `orphanRemoval`/cascade du critère ; `PUT critere-admission`
  crée le critère s'il n'existe pas et le met à jour sinon (idempotent) ;
  `DELETE` renvoie `404 CRITERE_INTROUVABLE` s'il n'y en a pas.
- Ne pas casser `GET /catalog/filieres/reference` : les écritures passent par
  les mêmes entités et le même mapper.
- Test de non-régression : après création d'une filière + formation + critère
  en base de test, `GET /catalog/filieres/reference` (ou le service
  `listerReference`) expose la nouvelle filière complète.
- Seed : vérifier qu'aucun test ne dépend des ids fixes du seed ; les tests
  Testcontainers créent leurs propres données.

**DoD** : tests `catalog-service` verts ; parcours admin complet (école →
filière → formation → critère) en test ; `GET /api/catalog/filieres/reference`
inchangé pour le moteur de recommandation.

---

### Étape 4 — US30 frontend : shell admin et écran écoles

**US** : US30 (et socle navigation admin pour US33/US34).

Fichiers :
- `frontend/src/app/admin/admin.routes.ts` (ou routes enfants dans
  `app.routes.ts`) :
  `/admin` → `AdminShellComponent` avec enfants
  `utilisateurs` (écran existant dans un premier temps),
  `catalogue/ecoles`, `catalogue/filieres`, `catalogue/filieres/:id` ;
  `canActivate: [adminGuard]` sur le parent ; redirection `/admin` →
  `/admin/utilisateurs`.
- `frontend/src/app/admin/admin-shell.component.ts` (+ `.spec.ts`) : titre,
  onglets/liens (`Utilisateurs`, `Catalogue`), `router-outlet`, lien actif ;
  l'onglet `Statistiques` sera ajouté à l'étape 10.
- `frontend/src/app/admin/admin-catalogue.service.ts` (+ `.spec.ts`) : modèles
  `EcoleAdmin`, `FiliereAdmin`, `FormationAdmin`, `CritereAdmission` ; méthodes
  `creerEcole`, `modifierEcole`, `supprimerEcole` (les méthodes filières/
  formations/critères seront ajoutées à l'étape 5).
- `frontend/src/app/admin/admin-ecoles.component.ts` (+ `.spec.ts`) : liste
  (via `GET /api/catalog/ecoles?size=100`), formulaire de création/édition
  (nom, statut, ville, type de concours, frais), suppression avec confirmation,
  états chargement / erreur / succès, messages `400` (champs) et `409`
  (`ECOLE_NON_VIDE`).
- `navbar` : le lien `Admin` pointe toujours sur `/admin` ;
  `app.routes.ts` est adapté.

Détails :
- toutes les URL sont relatives et passent par `/api/catalog/...` (jamais
  `8082`, jamais `/api/api/...` ou `/catalog/...` sans préfixe) ;
- `withCredentials` non nécessaire pour le catalogue (Bearer via un
  intercepteur existant ? sinon utiliser le token de `AuthService` comme le
  fait le service recommandation — suivre le mécanisme déjà en place dans le
  frontend) ;
- accessibilité : labels associés, `aria-live` sur les confirmations et
  erreurs, focus visible, boutons désactivés pendant l'enregistrement ;
- pas de nouvelle bibliothèque UI.

**DoD** : `npm test` vert ; `npm run build` vert ; un `ADMIN` navigue dans
l'onglet Écoles et fait créer/modifier/supprimer une école via la gateway.

---

### Étape 5 — US30 frontend : filières, formations et admissions

**US** : US30.

Fichiers :
- `frontend/src/app/admin/admin-catalogue.service.ts` : ajouter la lecture
  publique (`GET /api/catalog/filieres?size=100`, `GET /api/catalog/filieres/{id}`,
  `GET /api/catalog/ecoles?size=100`) et les méthodes admin (créer/modifier/
  supprimer filière, créer/modifier/supprimer formation, enregistrer/supprimer
  critère d'admission).
- `frontend/src/app/admin/admin-filieres.component.ts` (+ `.spec.ts`) : liste
  des filières (nom, école, domaines, nb de formations), création/édition
  (nom, école, cases à cocher des 11 domaines avec libellés français),
  suppression avec confirmation et gestion `409`.
- `frontend/src/app/admin/admin-filiere-detail.component.ts` (+ `.spec.ts`) :
  détail d'une filière (`/admin/catalogue/filieres/:id`), liste de ses
  formations, formulaire formation (nom, niveau, durée, description,
  alternance), formulaire critère d'admission (moyenne minimale 0–20, liste de
  matières clés avec suggestions issues du seed, ajout/suppression de
  matières), suppression de critère et de formation.
- Tests de service `HttpTestingController` : URLs exactes, corps envoyés,
  gestion `400`/`404`/`409`/`401`/`403`.
- Routes et navigation mises à jour.

Détails :
- libellés des domaines centralisés dans un seul fichier (`domaines-admin.ts`
  ou dans les modèles) pour éviter la duplication ;
- validation côté formulaire (champs obligatoires, bornes) **et** affichage
  des erreurs serveur ;
- pas de perte silencieuse : après suppression d'un critère ou d'une formation,
  recharger le détail ;
- état vide explicite (« Aucune formation ») et bouton « Réessayer » en cas
  d'erreur réseau.

**DoD** : `npm test` et `npm run build` verts ; parcours complet école →
filière → formation → critère réalisable depuis l'UI ; le catalogue public et
« Mes recommandations » reflètent les modifications (vérification manuelle via
la gateway).

---

### Étape 6 — US33 backend : gestion des utilisateurs et des rôles

**US** : US33.

Fichiers :
- `.../authservice/entities/User.java` : champ `actif` (`boolean`, défaut
  `true`, colonne `not null` avec `columnDefinition = "boolean default true"`
  pour les lignes existantes) ; conserver `Role` et `Provider`.
- `.../authservice/dto/UserDto.java` : ajouter `actif`, `provider`,
  `createdAt` (les champs existants restent).
- `.../authservice/repository/UserRepository.java` : requête de recherche
  paginée (nom/email insensible à la casse, rôle optionnel), comptages pour
  l'étape 8, et comptage des admins actifs.
- `.../authservice/service/UserAdminService.java` (nouveau, testable sans
  Spring Web) : `lister(recherche, role, page, size)`,
  `detail(id)`, `changerRole(id, role, acteurId)`,
  `changerStatut(id, actif, acteurId)` si D3.
- `.../authservice/controller/AuthController.java` : remplacer
  `GET /users` par la version paginée, ajouter `GET /users/{id}`,
  `PATCH /users/{id}/statut` ; conserver `PATCH /users/{id}/role` en déléguant
  au service ; dans `login`, `google`, `refresh`, refuser un compte inactif
  (`403 COMPTE_DESACTIVE`).
- Gestion d'erreurs : `ResponseStatusException` existante ou `ProblemDetail`
  avec `properties.code` (reprendre le format déjà utilisé par
  `GlobalExceptionHandler` de `recommendation-service` / `catalog-service`).
- Tests : `UserAdminServiceTest` (recherche, filtre, pagination, auto-rôle
  interdit, dernier admin actif protégé, auto-désactivation interdite, compte
  inactif refusé) ; `AuthControllerAdminTest` (MockMvc : `200` page, `404`,
  `400`, `403` pour un `STUDENT`, `403 COMPTE_DESACTIVE` à la connexion).
- Documentation : `pfa-backend/auth-service/README.md` (endpoints admin).

Détails :
- bornes de pagination validées (`page` ≥ 0, `size` 1–100) → `400` sinon ;
- recherche vide/espaces = pas de filtre ; `role` inconnu = `400` ;
- ne jamais retourner `passwordHash` ; le mapper `dto(User)` reste la seule
  voie de sérialisation ;
- mettre à jour `Schema` OpenAPI / Swagger des contrôleurs concernés.

**DoD** : tests `auth-service` verts ; via la gateway, un `ADMIN` recherche,
filtre, pagine, promeut/rétrograde un utilisateur (sans toucher au dernier
admin actif) et active/désactive un compte ; un `STUDENT` reçoit `403`.

---

### Étape 7 — US33 frontend : écran utilisateurs et rôles

**US** : US33.

Fichiers :
- `frontend/src/app/auth/auth.service.ts` : `users(params)` retourne
  `Page<User>` ; ajouter `user(id)`, `setRole`, `setStatut` ; mettre à jour
  l'interface `User` (`actif`, `provider`, `createdAt`).
- `frontend/src/app/admin/admin-utilisateurs.component.ts` (+ `.spec.ts`) :
  remplace l'actuel `AdminComponent` (supprimer ou vider l'ancien fichier) et
  devient la route enfant `utilisateurs`.
- `frontend/src/app/admin/admin.models.ts` : type `Page<T>` partagé si absent.
- Tests `auth.service.spec.ts` (ou équivalent) + specs du composant.

Contenu de l'écran :
- barre de recherche (debounce 300 ms, `switchMap` + annulation), filtre rôle
  (`Tous`, `Étudiant`, `Admin`), tableau paginé (nom, email, fournisseur,
  rôle, statut, date d'inscription, actions) ;
- changement de rôle via sélection + confirmation, bouton désactiver/activer
  avec confirmation ; contrôles désactivés pour l'utilisateur courant ;
- pagination précédent/suivant + numéro de page, conservation des filtres ;
- états chargement, vide, erreur avec « Réessayer » ; messages d'erreur
  serveur (`AUTO_MODIFICATION_INTERDITE`, `DERNIER_ADMIN_ACTIF`,
  `COMPTE_DESACTIVE`) affichés clairement ;
- `aria-live` pour les confirmations et erreurs, libellés de boutons explicites.

**DoD** : `npm test` et `npm run build` verts ; parcours réel via la gateway
pour rechercher/filtrer/changer rôle/désactiver ; aucun appel à l'ancienne
réponse tableau de `/api/auth/users`.

---

### Étape 8 — US34 backend : statistiques utilisateurs et catalogue

**US** : US34.

Fichiers `auth-service` :
- `.../authservice/controller/StatistiquesController.java`
  (`GET /auth/statistiques`, `@PreAuthorize("hasRole('ADMIN')")`).
- `.../authservice/service/StatistiquesService.java` : comptages
  (`count`, `countByRole`, `countByActif`, `countByCreatedAtAfter`).
- `.../dto/StatistiquesUtilisateursDto.java`.
- Tests service + contrôleur (`403` pour `STUDENT`, `401` sans token).

Fichiers `catalog-service` :
- `.../catalogservice/controller/StatistiquesCatalogueController.java`
  (`GET /catalog/admin/statistiques`, couvert par la règle `/catalog/admin/**`
  de l'étape 1 + `@PreAuthorize`).
- `.../catalogservice/service/StatistiquesCatalogueService.java` : comptages
  écoles (total, par statut), filières, formations, formations avec critère,
  répartition par ville, répartition par domaine.
- `.../dto/StatistiquesCatalogueDto.java` + sous-records de répartition.
- Requêtes JPQL ciblées dans `EcoleRepository`, `FiliereRepository`,
  `FormationRepository` (group by `e.ville`, group by `d` sur `f.domaines`) —
  pas de chargement de toutes les entités en mémoire pour compter.
- Tests service (mocks) + contrôleur MockMvc + test de requêtes sur base de
  test si le motif `AbstractPostgresTest` est disponible.

**DoD** : tests `auth-service` et `catalog-service` verts ; `ADMIN` obtient les
compteurs cohérents avec le seed et les créations de l'étape 2/3 ; `STUDENT` et
anonyme refusés.

---

### Étape 9 — US34 backend : statistiques d'activité recommandation

**US** : US34.

Fichiers :
- `.../recommendationservice/config/SecurityConfig.java` : ajouter
  `@EnableMethodSecurity` et la conversion du claim `roles` en `ROLE_*` (comme
  `profile-service`) pour que `@PreAuthorize("hasRole('ADMIN')")` fonctionne.
- `.../controller/StatistiquesController.java`
  (`GET /recommendation/admin/statistiques`).
- `.../service/StatistiquesService.java` : `count()` des soumissions,
  `countDistinctByUserId`, comptages sur `submittedAt >= seuil` (7 et 30
  jours), `max(submittedAt)`, `count()` des pondérations.
- `.../dto/StatistiquesRecommandationDto.java`.
- Requêtes ajoutées dans `QuestionnaireSubmissionRepository` et
  `PonderationUtilisateurRepository`.
- Tests service + contrôleur MockMvc (`401`/`403`/`200`).

Détails :
- calculer les seuils à partir d'une horloge injectable (`Clock`) pour des
  tests déterministes, ou paramétrer le service ;
- aucune lecture du JSON `answers` : uniquement des agrégats ;
- cohérence avec les logs existants du service.

**DoD** : tests `recommendation-service` verts ; `GET
/api/recommendation/admin/statistiques` renvoie les compteurs attendus via la
gateway pour un `ADMIN`, refuse les autres.

---

### Étape 10 — US34 frontend : tableau de bord statistiques

**US** : US34.

Fichiers :
- `frontend/src/app/admin/admin-statistiques.service.ts` (+ `.spec.ts`) :
  trois appels `GET /api/auth/statistiques`, `GET /api/catalog/admin/statistiques`,
  `GET /api/recommendation/admin/statistiques` ; chaque appel gère son erreur
  indépendamment (résultat `{ data } | { error }` ou `catchError` par flux).
- `frontend/src/app/admin/admin-statistiques.component.ts` (+ `.spec.ts`) :
  - cartes : utilisateurs (total, étudiants, admins, actifs, nouveaux 7/30 j),
    catalogue (écoles, filières, formations, formations avec critère),
    activité (soumissions, utilisateurs ayant répondu, 7/30 jours,
    pondérations personnalisées, dernière soumission) ;
  - répartitions : barres CSS pour rôles, écoles publiques/privées, domaines,
    villes (pas de librairie de graphiques) ;
  - chaque bloc a son propre état chargement / erreur / « Réessayer » ;
    si un service répond en erreur, les autres blocs restent visibles.
- `admin-shell.component.ts` : ajouter l'onglet `Statistiques` ;
  `admin.routes.ts` : route `statistiques`.

Détails :
- nombres formatés en français (`Intl.NumberFormat`), dates lisibles ou
  « Aucune soumission » ;
- pas de HTML injecté dynamiquement, pas de dépendance externe ;
- accessibilité : titres de sections, `aria-live` pour les erreurs, barres avec
  libellé texte (pas uniquement la couleur).

**DoD** : `npm test` et `npm run build` verts ; tableau de bord vérifié via la
gateway avec les données réelles ; test d'erreur partielle (un endpoint en
`503`) montrant les autres blocs.

---

### Étape 11 — Intégration de bout en bout, documentation et CI

**US** : US30, US33, US34 (intégration).

- `README.md` racine : section « Administration » (rôles, endpoints, écrans),
  mise à jour de la ligne « admins can list users and change roles ».
- `pfa-backend/catalog-service/README.md`, `pfa-backend/auth-service/README.md`,
  `pfa-backend/recommendation-service/README.md` : endpoints admin, sécurité,
  codes d'erreur, exemples `curl` via la gateway.
- Vérifier `docker-compose.yml` (variables `AUTH_JWKS_URI`, `depends_on`) et
  qu'aucun autre service n'a besoin d'être modifié.
- Parcours manuel complet via la gateway (stack Docker) :
  1. connexion admin, `GET /api/auth/users?recherche=...` ;
  2. création école → filière → formation → critère ;
  3. `GET /api/catalog/filieres/reference` et `GET /api/recommendation/recommandations`
     reflètent la nouvelle filière, puis suppression dans l'ordre inverse ;
  4. changement de rôle et activation/désactivation d'un compte de test ;
  5. `GET` des trois endpoints de statistiques ;
  6. contrôles négatifs : sans token `401`, compte `STUDENT` `403` sur toutes
     les routes admin, `403 COMPTE_DESACTIVE` à la connexion d'un compte
     désactivé.
- Vérifier la CI : la matrice détecte `pom.xml` et lance les tests des services
  touchés + `npm test`/`npm run build` du frontend ; aucune modification de
  `.github/workflows/ci.yml` n'est attendue.

**DoD** : parcours complet validé ; documentation à jour ; aucune régression
des endpoints publics ou du moteur de recommandation.

---

### Étape 12 — Durcissement, revue finale et clôture

**US** : US30, US33, US34.

- Relire chaque contrôleur admin : aucune entrée utilisateur ne produit `500`
  (types invalides, JSON malformé, ids non UUID/non numériques, bornes,
  chaînes vides, listes nulles).
- Vérifier les requêtes N+1 sur les listes admin et les statistiques.
- Vérifier qu'aucun secret ni donnée sensible n'apparaît dans les logs ou les
  réponses ; logs `INFO` par mutation admin.
- Vérifier l'absence de régression d'autorisation : `GET` catalogue public
  toujours ouvert ; toutes les routes admin couvertes par un test
  `401`/`403`/`200`.
- Lancer la validation finale :
  - `.\mvnw.cmd test` dans `auth-service`, `catalog-service`,
    `recommendation-service` ;
  - `npm test -- --watch=false` et `npm run build` dans `frontend` ;
  - vérification gateway ci-dessus.
- Mettre à jour ce fichier (journal §9, décisions effectives) et commiter la
  clôture.

**DoD** : tous les tests et builds verts ; journal complet ; aucune case
cochée sans preuve (test ou vérification manuelle).

---

## 4. Stratégie de tests

| Niveau | Outil | Cible |
|---|---|---|
| Services backend | JUnit 5 + Mockito | Règles métier (validation, suppression protégée, garde-fous admin, agrégats) |
| Contrôleurs | `@WebMvcTest` + `@MockitoBean` + `spring-security-test` | Statuts, validation, `ProblemDetail`, `401`/`403`/`200` |
| Sécurité catalogue | MockMvc avec JWT simulé | `GET` publics sans token, `/catalog/admin/**` réservé `ADMIN` |
| Persistance | Testcontainers (motif `AbstractPostgresTest`, ignoré si Docker absent) | Entités, contraintes, requêtes group by, cascade critère |
| Frontend services | `HttpTestingController` | URLs relatives, params, corps, erreurs `400`/`403`/`409` |
| Frontend composants | TestBed | Rendu, formulaires, confirmations, pagination, états d'erreur, a11y |

Règle : aucun test ne dépend du réseau ; les tests de logique métier ne
dépendent pas de Docker. Chaque étape ajoute ses tests avant le commit.

---

## 5. Risques et parades

| Risque | Parade |
|---|---|
| Régression du catalogue public ou de `/catalog/filieres/reference` | Endpoints publics inchangés ; test de non-régression après écritures ; le moteur reste en lecture seule |
| JWT `roles` non converti en `ROLE_ADMIN` dans catalog/recommendation | Même convertisseur que `profile-service` + tests MockMvc `ADMIN`/`STUDENT` |
| Anciens utilisateurs avec `actif = null` après ajout de colonne | `columnDefinition = "boolean default true"` + valeur par défaut `true` ; test de lecture |
| Rupture de contrat de `GET /auth/users` (tableau → page) | Client unique adapté dans le même lot ; aucun autre appel frontend existant |
| Auto-verrouillage ou suppression du dernier admin | Garde-fous `AUTO_MODIFICATION_INTERDITE` et `DERNIER_ADMIN_ACTIF` testés |
| Un service de statistiques indisponible | Appels indépendants côté frontend, erreur par bloc + « Réessayer » |
| Suppression d'une école/filière utilisée | Refus `409` explicite avec message ; pas de cascade depuis l'école |
| Requêtes de statistiques coûteuses | Comptages et `group by` en base, pas de chargement complet des entités |
| Dérive de périmètre (création de comptes, tracking, refonte UI) | Hors-périmètre explicite ; toute extension passe d'abord par une décision du §0 |
| Token encore valide après désactivation | Access token 15 min, refresh refusé ; limite documentée, pas de révocation distribuée |

---

## 6. Commandes utiles

```powershell
# Se placer sur une base à jour avant de créer la branche
git switch main
git pull
git switch -c feature/admin-sprint

# Backend auth
cd pfa-backend/auth-service
.\mvnw.cmd test

# Backend catalogue
cd pfa-backend/catalog-service
.\mvnw.cmd test

# Backend recommandations
cd pfa-backend/recommendation-service
.\mvnw.cmd test

# Frontend
cd frontend
npm test -- --watch=false
npm run build

# Stack complète (Docker)
wsl -d Ubuntu -- bash -lc "cd /mnt/d/java/spring_boot/app-orientation-ecole-d-ingenieur && docker compose up -d postgres eureka-service auth-service catalog-service profile-service recommendation-service api-gateway frontend"

# Vérifications rapides via la gateway (adapter le token admin)
curl http://localhost:8080/api/catalog/ecoles
curl http://localhost:8080/api/catalog/filieres/reference
curl -H "Authorization: Bearer <TOKEN_ADMIN>" "http://localhost:8080/api/auth/users?page=0&size=20"
curl -H "Authorization: Bearer <TOKEN_ADMIN>" http://localhost:8080/api/auth/statistiques
curl -H "Authorization: Bearer <TOKEN_ADMIN>" http://localhost:8080/api/catalog/admin/statistiques
curl -H "Authorization: Bearer <TOKEN_ADMIN>" http://localhost:8080/api/recommendation/admin/statistiques
```

---

## 7. Journal d'avancement

- [x] Étape 0 — Cadrage, validation du plan et branche de travail
- [x] Étape 1 — Socle sécurité de `catalog-service`
- [x] Étape 2 — US30 backend : CRUD écoles
- [x] Étape 3 — US30 backend : filières, formations et critères d'admission
- [x] Étape 4 — US30 frontend : shell admin et écran écoles
- [x] Étape 5 — US30 frontend : filières, formations et admissions
- [x] Étape 6 — US33 backend : gestion des utilisateurs et des rôles
- [x] Étape 7 — US33 frontend : écran utilisateurs et rôles
- [x] Étape 8 — US34 backend : statistiques utilisateurs et catalogue
- [x] Étape 9 — US34 backend : statistiques d'activité recommandation
- [x] Étape 10 — US34 frontend : tableau de bord statistiques
- [x] Étape 11 — Intégration de bout en bout, documentation et CI
- [x] Étape 12 — Durcissement, revue finale et clôture

### Journal des étapes franchies

| Date | Étape | Commit | Tests / vérifications | Décisions ou écarts |
|---|---|---|---|---|
| 25/12/2026 | 0 — Cadrage, validation du plan et branche de travail | `dbc47e6` | décisions D1–D6 retenues ; branche alignée sur `main` | — |
| 25/12/2026 | 1 — Socle sécurité de `catalog-service` | `d327873` | `.\mvnw.cmd test` catalog : 108 tests, 0 échec, 36 ignorés (Testcontainers, Docker indisponible) ; `SecurityConfigTest` 5/5 | `GET` publics sans jeton `200`, admin sans jeton `401`, `STUDENT` `403`, `ADMIN` `200` ; `AUTH_JWKS_URI` ajouté à Compose |
| 25/12/2026 | 2 — US30 backend : CRUD écoles | `aef6f06` | `.\mvnw.cmd test` catalog : 126 tests, 0 échec, 36 ignorés ; `EcoleAdminControllerTest` 11/11, `EcoleAdminServiceTest` 7/7 | `ProblemDetail` : `400 CORPS_INVALIDE` / `PARAMETRE_INVALIDE`, `404 RESSOURCE_INTROUVABLE`, `409 ECOLE_NON_VIDE` |
| 25/12/2026 | 3 — US30 backend : filières, formations et critères d'admission | `bc6fc4d` | `.\mvnw.cmd test` catalog : 177 tests, 0 échec, 38 ignorés (dont `AdminCatalogueIntegrationTest` 2/2, Docker indisponible) ; `FiliereAdminControllerTest` 12/12, `FormationAdminControllerTest` 13/13, `FiliereAdminServiceTest` 10/10, `FormationAdminServiceTest` 14/14 | `FormationDto` public réutilisé comme réponse admin (pas de `FormationAdminDto` dédié) ; codes `DOMAINE_INVALIDE`, `DOMAINE_DUPLIQUE`, `MATIERE_DUPLIQUEE`, `MATIERE_INVALIDE`, `FILIERE_NON_VIDE`, `CRITERE_INTROUVABLE` ; `RessourceIntrouvableException` porte désormais un code |
| 25/12/2026 | 4 — US30 frontend : shell admin et écran écoles | `81276ec` | `npm test` : 116 tests, 0 échec ; `npm run build` OK (avertissement budget styles préexistant sur `recommendation-list`) | `admin.routes.ts` avec `AdminShellComponent` (onglets Utilisateurs/Catalogue, sous-onglets Écoles/Filières) et `adminGuard` sur le parent ; `AdminCatalogueService` + `admin-errors.ts` (`ProblemDetail` : codes métier, champs 400, 401/403/404) ; `AdminEcolesComponent` : liste `size=100`, création/édition, suppression confirmée, états chargement/erreur/succès ; route `/admin` redirigée vers `/admin/utilisateurs` ; `EcoleAdmin = EcoleResume` réutilisé |
| 25/12/2026 | 5 — US30 frontend : filières, formations et admissions | `2d06ffd` | `npm test` : 148 tests, 0 échec ; `npm run build` OK (même avertissement préexistant) | `AdminFilieresComponent` (liste `size=100` + détail public pour le nb de formations, formulaire avec 11 domaines, suppression confirmée) et `AdminFiliereDetailComponent` (formations, critère d'admission avec suggestions du seed, ajout/retrait de matières, suppressions confirmées) ; libellés centralisés dans `domaines-admin.ts` ; `admin-errors.ts` préfère `detail` pour `RESSOURCE_INTROUVABLE` mais garde le message dédié de `CRITERE_INTROUVABLE` ; vérification manuelle via gateway non faite localement (Docker indisponible), parcours couvert par les specs `HttpTestingController` |
| 25/12/2026 | 6 — US33 backend : gestion des utilisateurs et des rôles | `dc2f2a9` | `.\mvnw.cmd test -Dtest=UserAdminServiceTest,UserSpecificationsTest,AuthControllerAdminTest,SecurityConfigTest,TokenServiceTest,PasswordResetServiceTest` : 63 tests, 0 échec (`AuthServiceApplicationTests.contextLoads` ignoré localement car il exige Postgres sur `localhost:5432`, démarré par la CI) | `User.actif` (`boolean`, défaut `true`) ; `UserDto` étendu (`actif`, `provider`, `createdAt`) via `UserMapper` unique ; `GET /auth/users` paginé (`recherche`, `role`, `page`, `size` 1–100), `GET /auth/users/{id}`, `PATCH /auth/users/{id}/statut`, `PATCH /auth/users/{id}/role` délégué à `UserAdminService` ; `ProblemDetail` avec `code` (`PARAMETRE_INVALIDE`, `IDENTIFIANT_INVALIDE`, `CORPS_INVALIDE`, `RESSOURCE_INTROUVABLE`, `AUTO_MODIFICATION_INTERDITE`, `DERNIER_ADMIN_ACTIF`, `COMPTE_DESACTIVE`) ; promotion de soi avec le même rôle tolérée, seul le retrait de son propre rôle `ADMIN` est bloqué ; `login`/`google`/`refresh` refusent un compte inactif après vérification du mot de passe ; `spring-boot-starter-webmvc-test` ajouté au pom ; README auth-service complété |
| 26/12/2026 | 7 — US33 frontend : écran utilisateurs et rôles | `6fb0a23` | `npm test` : 165 tests, 0 échec ; `npm run build` OK (avertissements de budget : styles `recommendation-list` préexistant et chunk initial 721,18 kB pour 716,80 kB) | `AuthService` : `users(params)` paginé (`Page<User>` dans `admin.models.ts`), `user(id)`, `setRole`, `setStatut`, `User` enrichi (`actif`, `provider`, `createdAt`), champ privé renommé `utilisateur` ; `AdminUtilisateursComponent` remplace `AdminComponent` (supprimé) : recherche avec debounce 300 ms + `switchMap` (annulation), filtre rôle, pagination 10/page, changement de rôle et activation/désactivation avec confirmation inline, contrôles désactivés pour le compte courant, états chargement/vide/erreur + « Réessayer », `aria-live` ; code `COMPTE_DESACTIVE` ajouté à `admin-errors.ts` ; vérification manuelle via gateway non faite localement (Docker indisponible) |
| 26/12/2026 | 8 - US34 backend : statistiques utilisateurs et catalogue | `9f30759` | `auth-service` : 67 tests ciblés, 0 échec (`StatistiquesServiceTest`, `StatistiquesControllerTest` 3/3, + suites admin existantes) ; `catalog-service` : tests unitaires/MockMvc verts, tests d'intégration PostgreSQL ignorés localement (Docker indisponible) | `GET /auth/statistiques` (`ADMIN`) : `StatistiquesService` (horloge injectable) + `StatistiquesUtilisateursDto` (`totalUtilisateurs`, `etudiants`, `admins`, `comptesActifs`, `comptesDesactives`, `nouveaux7Jours`, `nouveaux30Jours`) ; `GET /catalog/admin/statistiques` (`ADMIN`, règle `/catalog/admin/**`) : `StatistiquesCatalogueService` + `StatistiquesCatalogueDto` (écoles publiques/privées, filières, formations, formations avec critère, répartitions par ville et par domaine via JPQL `group by` ciblés dans les repositories) ; README auth-service complété |
| 26/12/2026 | 9 - US34 backend : statistiques d'activité recommandation | `1d82c4f` | `recommendation-service` : 91 tests ciblés, 0 échec (`StatistiquesServiceTest` 2, `StatistiquesControllerTest` 4, `SecurityConfigTest` 2 + suites contrôleurs existantes 80) ; `contextLoads` non exécuté localement (pas de Postgres sur `localhost:5432`, démarré par la CI) | `SecurityConfig` : `@EnableMethodSecurity` + conversion du claim `roles` en `ROLE_*` ; `GET /recommendation/admin/statistiques` (`ADMIN`) : `StatistiquesService` (horloge injectable) + `StatistiquesRecommandationDto` (`totalSoumissions`, `utilisateursAyantSoumis`, `soumissions7Jours`, `soumissions30Jours`, `ponderationsPersonnalisees`, `derniereSoumission`) ; requêtes ajoutées dans `QuestionnaireSubmissionRepository` (`countBySubmittedAtGreaterThanEqual`, `count distinct userId`, `max(submittedAt)`) ; `GlobalExceptionHandler` traduit `AccessDeniedException` en `403` `ProblemDetail` (sans ce handler, le `@ExceptionHandler(Exception.class)` renvoyait `500` sur un refus `@PreAuthorize`) ; README recommendation-service complété |
| 26/12/2026 | 10 - US34 frontend : tableau de bord statistiques | `71ab16f` | `npm test` : 173 tests, 0 échec ; `npm run build` OK (avertissements de budget : chunk initial 734,66 kB pour 716,80 kB et styles `recommendation-list` préexistant) | `AdminStatistiquesService` : appels `GET /api/auth/statistiques`, `/api/catalog/admin/statistiques`, `/api/recommendation/admin/statistiques`, chaque erreur convertie en `{ donnees: null, erreur }` sans bloquer les autres ; `AdminStatistiquesComponent` (`/admin/statistiques`, onglet `Statistiques` du shell) : trois blocs indépendants avec chargement/erreur/« Réessayer », cartes, barres CSS accessibles (libellé + valeur texte, barre `aria-hidden`), libellés de domaines, dates UTC, nombres `Intl.NumberFormat('fr-FR')`, `aria-live` sur les erreurs ; `provideRouter([])` dans les specs ; vérification manuelle via gateway non faite localement (Docker indisponible) |
| 26/12/2026 | Séparation des espaces (modèle B) | `28d7be4` | `npm test` : 184 tests, 0 échec (dont `auth.guard.spec.ts` 8 et `navbar.component.spec.ts` 3) ; `npm run build` OK (avertissements de budget préexistants) ; `recommendation-service` `.\mvnw.cmd test` : 274 tests, 0 échec | `studentGuard` protège `/mon-profil`, `/questionnaire`, `/recommandations` (un `ADMIN` est redirigé vers `/admin`, un visiteur vers `/login`) ; navbar : liens étudiant masqués pour l'admin, lien profil vers `/profile` pour l'admin et `/mon-profil` pour l'étudiant ; CTA d'accueil et redirections post-login/Google/inscription via `AuthService.homeUrl` (`/admin` pour un admin) ; `recommendation-service` : `hasRole('STUDENT')` sur `/recommendation/{questionnaire,ponderation,recommandations}/**` et `hasRole('ADMIN')` sur `/recommendation/admin/**`, tests `403` admin sur les endpoints étudiants ; README racine et README recommendation-service mis à jour |
| 26/12/2026 | Intégration du test E2E administration | `60eed9c` | `python3 e2e/admin_e2e.py` via WSL sur la stack Docker locale : **97 PASS, 0 échec, 0 warning** | Dossier `e2e/` : `admin_e2e.py` (stdlib Python, via gateway, sans mock), `README.md` ; attend que gateway/auth/catalog/profile/recommendation soient prêts, crée admin (promotion SQL) + étudiant uniques, vérifie accès `401/403` y compris modèle B (`ADMIN` → `403` sur routes étudiantes), utilisateurs, CRUD catalogue + critères, visibilité publique, `404 QUESTIONNAIRE_ABSENT` sans questionnaire, suppressions protégées, cycle rôle/statut, statistiques par invariants et endpoints publics ; nettoyage en `finally` (catalogue + comptes via SQL) ; options `E2E_ADMIN_EMAIL`/`E2E_ADMIN_PASSWORD`, `E2E_BASE_URL`, `E2E_POSTGRES_CONTAINER`, `--no-cleanup` ; non branché en CI pour l'instant |
| 27/12/2026 | 11 — Intégration de bout en bout, documentation et CI | commit de clôture | `README.md` racine, README `auth-service`, `catalog-service` et `recommendation-service` à jour ; `docker-compose.yml` vérifié (`AUTH_JWKS_URI`, `depends_on`), aucun autre service modifié ; parcours gateway couvert par `e2e/admin_e2e.py` (dont nouvelle filière visible dans `/api/recommendation/recommandations` après questionnaire) ; CI inchangée (matrice `pom.xml`/Angular détecte déjà les services et le frontend) | Documentation des endpoints admin, sécurité, codes d'erreur et exemples `curl` via la gateway ; le parcours UI manuel n'a pas été refait (couvert par les tests frontend et l'E2E gateway) ; E2E non branché en CI |
| 27/12/2026 | 12 — Durcissement, revue finale et clôture | commit de clôture | `auth-service` : 68 tests, 0 échec ; `catalog-service` : 183 tests, 0 échec, 39 ignorés (Testcontainers, Docker indisponible côté JVM Windows) ; `recommendation-service` : 274 tests, 0 échec ; `frontend` : 184 tests, 0 échec, `npm run build` OK (avertissements de budget préexistants) ; `e2e/admin_e2e.py` : **111 PASS, 0 échec, 0 warning** | Revue contrôleurs/services admin : `MethodArgumentNotValidException` ajouté au `GlobalExceptionHandler` de `catalog-service` (`400 CORPS_INVALIDE` + `champs`, aligné sur `auth-service`) ; aucune requête N+1 (agrégats `group by`/`count` en base) ; logs `INFO` par mutation admin sans secret ; routes admin couvertes `401/403/200`, `GET` publics inchangés ; E2E étendu aux entrées invalides (UUID/numérique/JSON/validation) sans `500` et à la présence de la nouvelle filière dans les recommandations après soumission du questionnaire (nettoyage des soumissions/pondérations de test) |
