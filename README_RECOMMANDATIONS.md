# Recommandations d'orientation — US14 à US17

Plan de réalisation pas à pas du lot « recommandations » du Sprint 4.

- **Branche de travail** : `feature/catalog-consultation` (conservée, comme demandé).
- **Périmètre** : US14 (liste classée de filières), US15 (score de compatibilité
  explicable), US16 (conditions d'accès et points d'attention), US17 (pondérations
  ajustables).
- **Principe directeur** : un vrai moteur de recommandation, déterministe,
  explicable et testé — pas de score « magique ». Chaque point de score doit
  pouvoir être justifié à l'utilisateur et reproduit par un test.
- **Hors périmètre** : tracking analytique, CRUD admin du catalogue, Flyway,
  cache distribué, apprentissage automatique.

Ce document est la référence d'exécution : une étape = un commit (ou une petite
série de commits), avec tests et critères d'acceptation avant de passer à la
suivante.

---

## 1. Décisions d'architecture

### 1.1 Où vit la logique

| Responsabilité | Service | Justification |
|---|---|---|
| Données « référentiel » (écoles, filières, formations, critères) | `catalog-service` | Source de vérité unique, déjà exposée via la gateway |
| Profil académique (moyenne, relevés, matières fortes) | `profile-service` | Déjà propriétaire de ces données |
| Réponses au questionnaire | `recommendation-service` | Déjà stockées (`questionnaire_submission`) |
| Calcul du score, classement, pondérations, points d'attention | `recommendation-service` | Service dédié, pas de logique métier dans la gateway |

`recommendation-service` devient un **consommateur** de `catalog-service` et
`profile-service` via OpenFeign + Eureka (dépendances déjà présentes dans son
`pom.xml`). Il ne duplique aucune donnée du catalogue.

### 1.2 Décisions structurantes (et pourquoi)

1. **Contrat de questionnaire typé et versionné.**
   Aujourd'hui `answers` est une `Map<String,Object>` libre : impossible de
   garantir qu'un champ existe ou a le bon type. On introduit un DTO validé
   (`@NotNull`, bornes) et une colonne `version` sur la soumission. Le JSON brut
   reste stocké pour l'audit. Les anciennes soumissions (version nulle) sont
   traitées comme version 1.

2. **Codes canoniques côté questionnaire, libellés en français côté UI.**
   Les valeurs envoyées deviennent des codes stables (`ia`, `data`, `dev`,
   `cyber`, `genie_civil`, …) et non des libellés accentués. Cela évite tout
   couplage fragile à l'orthographe et permet des enums Java. Les libellés
   restent affichés en français.

3. **Domaines multiples par filière.**
   Une filière « Génie informatique » couvre IA, Data, Dev et Cybersécurité.
   Un champ unique `domaine` serait faux. On ajoute un ensemble de domaines
   (`@ElementCollection`, table `filiere_domaine`).

4. **Admissibilité affichée, jamais masquée.**
   Une filière dont le seuil académique n'est pas atteint reste dans la liste,
   marquée `admissible=false` et reléguée après les filières admissibles. La
   masquer priverait l'étudiant d'une information utile (« voilà ce qu'il te
   manque »).

5. **Un score par filière, calculé sur la meilleure formation.**
   Une filière peut contenir plusieurs formations avec des critères différents.
   On évalue chaque formation, on garde la meilleure, et on expose la formation
   retenue. Pas de doublons de filières dans le classement.

6. **Pondérations normalisées côté serveur.**
   L'utilisateur ajuste des curseurs 0–100 ; le serveur normalise
   (`poidsEffectif = poids / Σpoids × 100`). Somme nulle → poids par défaut.
   Le client ne peut donc pas fausser le score en envoyant des valeurs
   arbitraires.

7. **Identité issue du JWT, jamais du corps de requête.**
   `userId = jwt.getSubject()`. Aucune API n'accepte un `userId` fourni par le
   client. Les pondérations et la soumission sont strictement liées au compte.

8. **Dégradation gracieuse.**
   Si `profile-service` est indisponible, le score utilise la moyenne déclarée
   dans le questionnaire et la réponse porte `profilUtilise=false`. Si
   `catalog-service` est indisponible, on renvoie `503` avec un code métier
   explicite : sans catalogue, aucun classement n'est possible.

9. **Pas de cache pour l'instant.**
   Le référentiel fait quelques dizaines de filières. Un appel par requête est
   négligeable et évite un cache à invalider. Décision à réévaluer au-delà de
   ~1 000 filières (documentée dans le README du service).

10. **Pas de score inventé sur des données absentes.**
    `theoriePratique`, `importanceStages`, `apresDiplome` et `international`
    n'ont aucun équivalent dans le catalogue : ils ne sont pas notés. Ils
    restent collectés et pourront alimenter de futurs critères. C'est assumé et
    documenté dans l'API (`criteresNonEvaluables`).

---

## 2. Contrat canonique du questionnaire

Champs envoyés dans `POST /api/recommendation/questionnaire` (objet `answers`).

| Champ | Type | Valeurs canoniques | Contrainte |
|---|---|---|---|
| `niveau` | string | `2bac`, `bachelier` | requis |
| `typeBac` | string | `sm_a`, `sm_b`, `pc`, `svt`, `ste`, `stm`, `economie`, `autre` | requis |
| `moyenne` | number | 0–20 | requis, 2 décimales max |
| `matieresFortes` | string[] | `maths`, `physique`, `chimie`, `svt`, `informatique`, `sciences_ingenieur`, `langues` | 1 à 3 |
| `niveauMaths` | int | 1–5 | requis |
| `niveauSciences` | int | 1–5 | requis |
| `domainesPreferes` | string[] ordonné | `ia`, `data`, `dev`, `cyber`, `telecoms`, `genie_civil`, `mecanique`, `electrique`, `energie`, `industriel`, `biomedical` | 1 à 3, l'ordre = préférence |
| `activites` | string[] | `programmer`, `construire`, `analyser`, `organiser`, `experimenter` | ≥ 1 |
| `domainesEviter` | string[] | mêmes codes que `domainesPreferes` | 0 à 3 |
| `typeEcole` | string | `public`, `prive`, `les_deux` | requis |
| `budget` | string | `moins_30k`, `30_60k`, `60_90k`, `plus_90k` | requis si `typeEcole != public` |
| `villes` | string[] | noms exacts du catalogue (`Casablanca`, …) ou `partout` | ≥ 1 |
| `metierVise` | string | `developpeur`, `data_scientist`, `cyber`, `reseaux`, `civil`, `mecanique`, `industriel`, `energie`, `inconnu` | requis |
| `apresDiplome` | string | `emploi`, `entrepreneuriat`, `recherche`, `poursuite_etudes` | requis, non noté |
| `international` | int | 1–5 | requis, non noté |
| `theoriePratique` | int | 1–5 | requis, non noté |
| `importanceStages` | int | 1–5 | requis, non noté |
| `alternance` | string | `oui`, `non`, `peu_importe` | requis |

Conséquences frontend :
- mise à jour de `questionnaire.config.ts` (codes + libellés) ;
- clé de brouillon `masari.questionnaire.draft.v2` (les brouillons v1 sont
  ignorés, pas migrés) ;
- les specs du composant questionnaire sont adaptées.

---

## 3. Modèle de score (US15)

### 3.1 Axes et poids par défaut

| Axe | Clé | Poids défaut |
|---|---|---|
| Adéquation académique | `academique` | 30 |
| Affinité de domaine | `domaine` | 25 |
| Contraintes (ville, budget, type d'école) | `contraintes` | 20 |
| Objectif professionnel | `objectifs` | 15 |
| Alternance | `alternance` | 10 |

Poids utilisateur : entiers 0–100, stockés tels quels, normalisés au calcul.
`Σ = 0` → retour aux défauts.

### 3.2 Sous-scores (0–100)

**Académique** — sur la formation évaluée :
- `seuil = critere.moyenneMin` (absent → sous-score neutre 60) ;
- `moyenne` = moyenne du profil si le profil est complet, sinon `answers.moyenne` ;
- base :
  - si `moyenne >= seuil` : `70 + 30 × min(1, (moyenne − seuil) / max(0.01, 20 − seuil))` ;
  - sinon : `70 × (moyenne / seuil)` ;
- couverture des matières clés : `clés = critere.matieresCle`,
  `fortes = answers.matieresFortes ∪ matières du relevé avec note ≥ 12`,
  `couverture = |clés ∩ fortes| / |clés|` (1 si `clés` vide) ;
- `sousScore = round(0.75 × base + 0.25 × 100 × couverture)`.

**Domaine** — tags de la filière vs `domainesPreferes` ordonnés :
- match rang 1 → 100, rang 2 → 75, rang 3 → 50 (on garde le meilleur) ;
- aucun match → 20 ;
- tag présent dans `domainesEviter` sans match préféré → 0 ;
- match préféré + évité → on garde le match, avec point d'attention `INFO`.

**Contraintes** — moyenne pondérée :
- ville : 100 si `partout` ou ville de l'école ∈ `villes`, sinon 0 ;
- budget : `B` = 30 000 / 60 000 / 90 000 / ∞ selon `budget` ; si `frais <= B` → 100 ;
  sinon `100 × max(0, 1 − (frais − B) / B)` ; budget non applicable → 100 ;
- type : `public`/`prive` correspondant → 100 ; `les_deux` → 100 ; sinon 30 ;
- `sousScore = round(0.4 × ville + 0.4 × budget + 0.2 × type)`.

**Objectifs** :
- `metierVise` → domaines cibles : `developpeur→[dev]`, `data_scientist→[data, ia]`,
  `cyber→[cyber]`, `reseaux→[telecoms]`, `civil→[genie_civil]`,
  `mecanique→[mecanique]`, `industriel→[industriel]`, `energie→[energie]`,
  `inconnu→neutre 60` ;
- intersection avec les domaines de la filière → 100 ;
- sinon, si la filière partage un domaine avec `domainesPreferes` → 60 ;
- sinon 25.

**Alternance** :
- `oui` : 100 si au moins une formation de la filière est en alternance, sinon 30 ;
- `non` : 100 si aucune alternance, sinon 70 ;
- `peu_importe` : 80 ;
- donnée absente (`null`) : 60.

### 3.3 Score final et classement

- `score = round(Σ(poidsEffectif_i × sousScore_i) / 100)`, borné à 0–100.
- `admissible = moyenne >= seuil` de la formation retenue.
- Tri : **admissibles d'abord**, puis `score` décroissant, puis sous-score
  académique décroissant, puis `nom` de filière, puis `id` (déterminisme total).
- `rang` calculé avant pagination (page 2 commence à 21, etc.).
- Une filière = une ligne : la formation retenue est celle qui maximise le score.

### 3.4 Explicabilité (US15)

Chaque ligne renvoie :
- `criteres[]` : `{cle, libelle, poids, poidsEffectif, sousScore, contribution, explication}` ;
- `contribution = round(poidsEffectif × sousScore / 100)` (la somme des
  contributions = score, aux arrondis près) ;
- `explication` : phrase en français, générée à partir des valeurs
  (« Ta moyenne de 14,20 dépasse le seuil de 13,00 »).

Les critères non évalués sont listés dans `criteresNonEvaluables` avec la raison.

---

## 4. Points d'attention et conditions d'accès (US16)

Les « points d'attention » sont **calculés**, jamais saisis dans le catalogue.

| Code | Gravité | Déclencheur | Message |
|---|---|---|---|
| `MOYENNE_SOUS_SEUIL` | `BLOQUANT` | `moyenne < moyenneMin` | « Moyenne inférieure au seuil de X/20 » |
| `MATIERE_CLE_NON_MISE_EN_AVANT` | `ATTENTION` | matière clé absente des matières fortes/relevé | « Matière clé non mise en avant : X » |
| `BUDGET_DEPASSE` | `ATTENTION` | `frais > budget max` | « Frais annuels supérieurs à ton budget » |
| `VILLE_NON_SOUHAITEE` | `ATTENTION` | ville non acceptée | « École située à X, hors de tes villes » |
| `TYPE_ECOLE_DIFFERENT` | `INFO` | type demandé ≠ statut | « École privée alors que tu vises le public » |
| `DOMAINE_A_EVITER` | `ATTENTION` | domaine dans `domainesEviter` | « Filière dans un domaine que tu voulais éviter » |
| `ADMISSION_SUR_CONCOURS` | `INFO` | `typeConcours = Concours` | « Admission sur concours » |
| `ALTERNANCE_NON_DISPONIBLE` | `INFO` | alternance souhaitée, absente | « Pas d'alternance proposée » |
| `PROFIL_ACADEMIQUE_INCOMPLET` | `INFO` | profil incomplet | « Score basé sur ta moyenne déclarée » |
| `PROFIL_INDISPONIBLE` | `INFO` | `profile-service` en échec | « Profil momentanément indisponible » |

`conditionsAcces` accompagne chaque filière : `moyenneMin`, `matieresCle`,
`typeConcours`, `fraisScolaire`, `statut`, `ville`, `niveau`, `duree`.

---

## 5. Contrats d'API

Toutes les routes passent par la gateway : `/api/recommendation/**`
(déjà configurée, aucune modification de l'`api-gateway`).

### 5.1 Existant, à faire évoluer

```
POST /api/recommendation/questionnaire
  body  { "answers": { ...contrat §2... } }
  201   { "id": "...", "userId": "...", "submittedAt": "..." }
  400   ProblemDetail (champ manquant / hors bornes)
```

Ajout :

```
GET /api/recommendation/questionnaire/derniere
  200   { "id", "submittedAt", "version" }
  404   ProblemDetail code QUESTIONNAIRE_ABSENT
```

### 5.2 Pondérations (US17)

```
GET /api/recommendation/ponderation
  200 { "academique": 30, "domaine": 25, "contraintes": 20,
        "objectifs": 15, "alternance": 10,
        "poidsEffectifs": { ... }, "personnalisee": false }

PUT /api/recommendation/ponderation
  body { "academique": 40, "domaine": 30, "contraintes": 20,
         "objectifs": 5, "alternance": 5 }
  200  mêmes champs, "personnalisee": true
  400  ProblemDetail code PONDERATION_INVALIDE (valeur < 0 ou > 100)
```

### 5.3 Classement (US14 / US15 / US16)

```
GET /api/recommendation/recommandations?page=0&size=20
  200 {
    "calculeLe": "2026-12-19T10:00:00Z",
    "profilUtilise": true,
    "ponderation": { ... },
    "page": 0, "size": 20, "total": 9,
    "items": [
      {
        "rang": 1,
        "filiereId": 1,
        "filiereNom": "Génie informatique",
        "ecole": { "id": 1, "nom": "...", "statut": "PRIVE",
                   "ville": "Casablanca", "typeConcours": "Concours",
                   "fraisScolaire": 45000 },
        "domaines": ["dev", "data", "ia", "cyber"],
        "formation": { "id": 1, "nom": "...", "niveau": "Cycle ingénieur",
                       "duree": 5, "alternance": false },
        "score": 78,
        "admissible": true,
        "conditionsAcces": { "moyenneMin": 13.0, "matieresCle": ["Maths"],
                             "typeConcours": "Concours", "fraisScolaire": 45000 },
        "criteres": [ { "cle": "academique", "libelle": "Adéquation académique",
                        "poids": 30, "poidsEffectif": 30, "sousScore": 82,
                        "contribution": 25, "explication": "..." } ],
        "pointsAttention": [ { "code": "ADMISSION_SUR_CONCOURS",
                               "gravite": "INFO", "message": "..." } ]
      }
    ],
    "criteresNonEvaluables": [
      { "cle": "theoriePratique", "raison": "Aucune donnée équivalente au catalogue" }
    ]
  }
  404 ProblemDetail code QUESTIONNAIRE_ABSENT
  503 ProblemDetail code CATALOGUE_INDISPONIBLE
```

Aperçu live des curseurs, sans persistance :

```
POST /api/recommendation/recommandations/apercu?page=0&size=20
  body { "academique": 40, ... }   // mêmes bornes que PUT
  200  même structure que GET (mêmes règles de pagination, aucune écriture)
```

### 5.4 Erreurs

Format `ProblemDetail` (RFC 9457) avec `code` métier dans `properties.code`.
Codes : `QUESTIONNAIRE_ABSENT`, `PONDERATION_INVALIDE`,
`CATALOGUE_INDISPONIBLE`, `PROFIL_INDISPONIBLE` (jamais renvoyé en erreur :
dégradation), `QUESTIONNAIRE_INVALIDE`.

---

## 6. Évolutions du catalogue

Ajouts minimaux, sans casser les contrats existants (champs additifs) :

1. `filiere_domaine` (`filiere_id`, `domaine`) via `@ElementCollection`
   + enum `DomaineFiliere` (11 valeurs, §2).
2. `formation.alternance` (`boolean`, nullable) — l'alternance est une
   caractéristique de formation, pas de filière.
3. `FiliereResume`, `FiliereDetail`, `FiliereAvecFormations` exposent
   `domaines` ; `FormationDto` expose `alternance`.
4. Nouvel endpoint de référence, non paginé, pour le moteur :
```
GET /catalog/filieres/reference
  200 [ FiliereDetail, ... ]   // toutes les filières + école + formations + critères
```

   Justification : le moteur a besoin de l'intégralité du référentiel en un
   appel. Réutiliser `GET /catalog/filieres/{id}` en boucle produirait un N+1.
   L'endpoint est en lecture seule, sans effet de bord.

5. Seed `infra/postgres/seed-catalog.sql` : domaines par filière et alternance
   par formation (données toujours 100 % fictives). Le script reste idempotent.
6. Sérialisation des domaines en **codes minuscules** (`@JsonValue`) identiques
   au contrat questionnaire (`dev`, `genie_civil`, …) ; désérialisation
   tolérante (`@JsonCreator` acceptant aussi la forme majuscule). Le catalogue
   et le moteur partagent ainsi un seul vocabulaire de codes.

---

## 7. Découpage pas à pas

> Convention : chaque étape se termine par les tests verts et un commit.
> Les étapes backend précèdent les étapes frontend pour disposer du contrat réel.

### Étape 0 — Cadrage et gel du contrat

- Vérifier la branche : `git branch --show-current` → `feature/catalog-consultation`.
- Relire ce document, valider les codes §2 et les formules §3.
- Aucun code.

**DoD** : accord explicite sur le contrat et les formules.

---

### Étape 1 — Catalogue : domaines, alternance, endpoint de référence

**US** : socle de US14/US15/US16.

Fichiers :
- `catalog-service/.../entity/DomaineFiliere.java` (nouveau)
- `catalog-service/.../entity/Filiere.java` (`@ElementCollection`)
- `catalog-service/.../entity/Formation.java` (`alternance`)
- DTO `FiliereResume`, `FiliereDetail`, `FiliereAvecFormations`, `FormationDto`
- `FiliereController#reference` + `FiliereService#listerReference`
- `infra/postgres/seed-catalog.sql`
- tests : `FiliereControllerTest`, `FiliereServiceTest` (mapping domaines/alternance)

Détails :
- `domaines` = `Set<DomaineFiliere>` (ordre non significatif) ;
- endpoint `GET /catalog/filieres/reference` trié par `id`, retour `List<FiliereDetail>` ;
- conserver la pagination et les tris existants inchangés.

**Tests** : endpoint 200 + contenu complet (formations, critères, domaines,
alternance) ; absence de doublons ; seed relançable sans erreur.

**DoD** : `.\mvnw.cmd test` vert dans `catalog-service` ; `GET
/api/catalog/filieres/reference` répond 200 via la gateway ; le frontend
catalogue compile sans modification.

---

### Étape 2 — Questionnaire typé et versionné (socle US15)

**US** : US15 (fiabilité des entrées).

Fichiers :
- `recommendation-service/.../dto/ReponsesQuestionnaire.java` (record + validation)
- enums `DomaineCode`, `MetierCode`, `TypeEcoleCode`, `BudgetCode`, `AlternanceCode`,
  `VilleCode` (ou validation par ensemble de valeurs)
- `QuestionnaireSubmission.version`
- `QuestionnaireService#enregistrer(UUID, ReponsesQuestionnaire)`
- `QuestionnaireSubmissionRequest` (type fort)
- `GET /recommendation/questionnaire/derniere`
- tests : `QuestionnaireControllerTest` (400 par champ), `QuestionnaireServiceTest`

Détails :
- validation : bornes 0–20, 1–5, tailles 1–3, cohérence `budget`/`typeEcole` ;
- stockage : JSON brut + `version = 2` ;
- lecture : `version` nulle → 1 (compatibilité) ;
- erreurs en `ProblemDetail` avec `properties.code = QUESTIONNAIRE_INVALIDE`.

**DoD** : tests verts ; une soumission invalide renvoie 400 avec le champ fautif.

---

### Étape 3 — Clients Feign catalogue et profil

**US** : socle de US14/US15/US16.

Fichiers :
- `.../client/CatalogueClient.java` (`@FeignClient("catalog-service")`)
- `.../client/ProfilClient.java` (`@FeignClient("profile-service")`)
- `.../client/dto/*` (miroirs en lecture : `FiliereReferenceDto`, `EcoleDto`,
  `FormationDto`, `CritereDto`, `ProfilDto`, `ResumeAcademiqueDto`)
- `.../config/FeignConfig.java` : propagation du `Authorization: Bearer`
  (`RequestInterceptor` lisant le `Jwt` courant), timeouts 2 s / 3 s
- `.../config/ResilienceConfig.java` (circuit breaker + fallback)
- `@EnableFeignClients` sur l'application
- tests : clients mockés (`@MockitoBean`), propagation du header vérifiée

Détails :
- aucun `userId` transmis : le JWT porte l'identité ;
- `ProfilClient` : `GET /profile` et `GET /profile/releves/resume` ;
- échec profil → `Optional.empty()` + log `WARN`, pas d'exception ;
- échec catalogue → exception métier `CatalogueIndisponibleException` → 503.

**DoD** : tests verts sans réseau ; un catalogue indisponible produit un 503
`CATALOGUE_INDISPONIBLE`.

---

### Étape 4 — Moteur de score (US15)

**US** : US15.

Fichiers (package `.../recommandation/`) :
- `MoteurRecommandation.java` (pur, sans Spring, testable)
- `SousScoreAcademique.java`, `SousScoreDomaine.java`, `SousScoreContraintes.java`,
  `SousScoreObjectifs.java`, `SousScoreAlternance.java`
- `Ponderation.java` (record + normalisation)
- `ScoreFiliere.java`, `CritereScore.java`, `PointAttention.java`
- `GenerateurExplication.java` (phrases françaises)
- tests unitaires : `MoteurRecommandationTest` (cas nominaux + limites)

Détails :
- respecter strictement les formules §3 et les arrondis (`RoundingMode.HALF_UP`) ;
- déterminisme : aucun `Random`, aucun accès réseau, aucune horloge dans le calcul ;
- un test par branche de formule (seuil atteint/non atteint, budget dépassé,
  domaine évité, alternance absente, critères vides) ;
- test de propriété : `Σ contributions ≈ score` (± arrondi) ;
- test de monotonie : augmenter le poids d'un axe ne peut pas faire baisser la
  contribution de cet axe.

**DoD** : couverture du moteur > 90 % ; tous les cas §3 testés.

---

### Étape 5 — Pondérations utilisateur (US17)

**US** : US17.

Fichiers :
- `.../entity/PonderationUtilisateur.java` (`user_id` PK, 5 entiers, `updated_at`)
- `.../repository/PonderationUtilisateurRepository.java`
- `.../service/PonderationService.java` (lecture, écriture, défauts, normalisation)
- `.../controller/PonderationController.java` (`GET`/`PUT`)
- `.../dto/PonderationDto.java`
- tests : service (normalisation, somme nulle, bornes), contrôleur (200/400, JWT)

Détails :
- valeurs 0–100, rejet hors bornes (`PONDERATION_INVALIDE`) ;
- `GET` sans ligne → défauts, `personnalisee=false` ;
- `PUT` idempotent, met à jour `updated_at` ;
- jamais de `userId` dans le corps.

**DoD** : tests verts ; deux utilisateurs ne partagent pas leurs pondérations.

---

### Étape 6 — API de classement (US14)

**US** : US14 (avec US15/US16 dans la réponse).

Fichiers :
- `.../service/RecommandationService.java` : orchestration
  (dernière soumission → profil → référentiel → moteur → tri → pagination)
- `.../controller/RecommandationController.java` (`GET` + `POST /apercu`)
- `.../dto/RecommandationResponse.java`, `RecommandationFiliereDto.java`,
  `ConditionsAccesDto.java`, `FormationRecommandeeDto.java`
- tests : service (orchestration, 404 sans questionnaire, tri, pagination,
  dégradation profil), contrôleur (`@WebMvcTest`)

Détails :
- `page` ≥ 0, `size` 1–50 (défaut 20) → sinon 400 ;
- tri et `rang` globaux (§3.3) ;
- `POST /apercu` : mêmes calculs, pondérations du corps, aucune écriture ;
- un seul appel catalogue par requête (`/filieres/reference`).

**DoD** : `GET /api/recommendation/recommandations` renvoie 9 filières triées,
sans doublon ; `size=5&page=1` renvoie les rangs 6 à 9.

---

### Étape 7 — Points d'attention et conditions d'accès (US16)

**US** : US16.

Fichiers :
- `.../recommandation/PointsAttentionEvaluator.java`
- `.../dto/PointAttentionDto.java` (code, gravite, message)
- `ConditionsAccesDto` enrichi (statut, ville, niveau, durée)
- tests : un test par code du tableau §4, ordre de gravité stable
  (`BLOQUANT` > `ATTENTION` > `INFO`)

Détails :
- messages construits avec les valeurs réelles (seuil, ville, montant) ;
- aucun point d'attention en double pour une même cause ;
- `criteresNonEvaluables` documente les champs non notés.

**DoD** : tests verts ; une filière sous le seuil porte `MOYENNE_SOUS_SEUIL`
en `BLOQUANT` et reste présente dans la liste.

---

### Étape 8 — Frontend : modèles et service

**US** : socle frontend US14–US17.

Fichiers :
- `frontend/src/app/recommendation/recommendation.models.ts`
- `frontend/src/app/recommendation/recommendation.service.ts` (+ `.spec.ts`)
- `frontend/src/app/recommendation/recommendation-testing.ts` (factories)

Détails :
- `getRecommandations(page, size)`, `previsualiser(poids)`,
  `getPonderation()`, `enregistrerPonderation(poids)`,
  `getDerniereSoumission()` ;
- URLs relatives `/api/recommendation/...` (proxy dev + gateway) ;
- erreurs typées (`code` du `ProblemDetail`) pour distinguer
  `QUESTIONNAIRE_ABSENT` d'une panne ;
- tests `HttpTestingController` : succès, 404, 503, 400.

**DoD** : `npm test` vert ; aucune URL absolue, aucun double préfixe.

---

### Étape 9 — Frontend : écran « Mes recommandations » (US14/US15)

**US** : US14, US15.

Fichiers :
- `frontend/src/app/recommendation/recommendation-list.component.ts` (+ `.spec.ts`)
- route `/recommandations` avec `authGuard` dans `app.routes.ts`
- lien conditionnel dans la navbar (utilisateur connecté)

Contenu :
- en-tête : « X filières classées selon ton profil », date de calcul ;
- liste : rang, score (anneau ou jauge), nom, école, ville, frais, formation
  retenue, badge « admissible » / « à renforcer » ;
- « Pourquoi ce score ? » : barres de contribution par critère + explication ;
- points d'attention affichés dès la carte (US16 en lecture) ;
- lien vers `/catalogue/filieres/:id` ;
- pagination 10/20 dans les query params (`page`, `size`) ;
- états : chargement, erreur + « Réessayer », questionnaire absent → CTA vers
  `/questionnaire`, liste vide ;
- `aria-live` sur le nombre de résultats, contrastes et focus visibles.

**DoD** : specs composant vertes (rendu, tri affiché, pagination, erreurs) ;
navigation réelle vérifiée dans le navigateur.

---

### Étape 10 — Frontend : panneau de pondérations (US17)

**US** : US17.

Fichiers :
- `frontend/src/app/recommendation/weight-panel.component.ts` (+ `.spec.ts`)
- intégration dans `recommendation-list.component.ts`

Contenu :
- 5 curseurs 0–100 (pas de 5), valeurs et pourcentages normalisés affichés ;
- aperçu live : `POST /apercu` avec debounce 350 ms, annulation de la requête
  précédente (`switchMap`) ;
- « Enregistrer » → `PUT` puis rechargement ; « Réinitialiser » → défauts ;
- somme nulle → message et bouton désactivé ;
- état `saving` et confirmation discrète (`aria-live`) ;
- tests : debounce, requête annulée, sauvegarde, reset, somme nulle.

**DoD** : specs vertes ; modifier un curseur change l'ordre sans rechargement
de page.

---

### Étape 11 — Frontend : conditions d'accès, points d'attention, boucle questionnaire

**US** : US16 + intégration.

Fichiers :
- `recommendation-list.component.ts` (section conditions d'accès)
- `questionnaire.component.ts` : après succès → `router.navigate(['/recommandations'])`,
  message de confirmation mis à jour
- `questionnaire.config.ts` : codes canoniques §2 + libellés
- specs questionnaire adaptées

Contenu :
- bloc « Conditions d'accès » par filière (seuil, matières clés, concours, frais) ;
- badges de gravité avec libellés français et `aria-label` explicite ;
- le bouton « Voir mes recommandations » mène réellement aux résultats ;
- brouillon v1 ignoré (clé v2).

**DoD** : parcours complet questionnaire → recommandations fonctionnel ;
specs vertes ; plus aucun texte « bientôt disponible ».

---

### Étape 12 — Durcissement, documentation, vérification de bout en bout

- Relecture des erreurs : aucun 500 possible sur entrée utilisateur.
- Logs : `INFO` par calcul (userId, nb filières, durée), `WARN` sur dégradation.
- `README.md` racine : section « Recommandations » (endpoints, poids, codes).
- `pfa-backend/recommendation-service/README.md` : config, contrat, formules.
- `docker-compose.yml` : aucune modification attendue (service et base déjà
  présents) ; vérifier `depends_on` catalogue/profil si nécessaire.
- CI : s'assurer que `recommendation-service` est bien dans la matrice (déjà le
  cas) et que les tests frontend passent.
- Vérification manuelle via la gateway :
  - `POST /api/recommendation/questionnaire` → 201 ;
  - `GET /api/recommendation/recommandations` → 200, classement cohérent ;
  - `PUT /api/recommendation/ponderation` → 200, ordre modifié ;
  - `GET /api/catalog/filieres/reference` → 200.

**DoD** : `npm test`, `npm run build`, `.\mvnw.cmd test` (catalog + recommendation)
verts ; parcours complet validé sur la stack Docker.

---

## 8. Stratégie de tests

| Niveau | Outil | Cible |
|---|---|---|
| Moteur | JUnit 5 pur | Formules, bornes, déterminisme, contributions |
| Service | JUnit + mocks | Orchestration, 404/503, dégradation profil |
| Contrôleur | `@WebMvcTest` + `@MockitoBean` | Statuts, validation, `ProblemDetail` |
| Clients | Mocks Feign | Propagation JWT, fallback |
| Persistance | Testcontainers (motif `AbstractPostgresTest` existant) | Pondérations, version de soumission |
| Frontend service | `HttpTestingController` | URLs, params, erreurs typées |
| Frontend composants | TestBed | Rendu, états, pagination, debounce, a11y |

Règle : aucun test ne dépend du réseau ni de Docker pour la logique métier.
Les tests Testcontainers restent ignorés si Docker est injoignable
(`DockerDisponibleCondition`).

---

## 9. Risques et parades

| Risque | Parade |
|---|---|
| Contrat questionnaire divergent entre front et back | §2 fait foi ; un test de désérialisation par code |
| Score perçu comme arbitraire | Contributions affichées, somme vérifiée par test, explications en français |
| Catalogue indisponible | 503 explicite + bouton « Réessayer » |
| Profil incomplet | Moyenne déclarée + mention « profil incomplet » |
| Filière sans critère d'admission | Sous-score académique neutre (60), documenté |
| Données de démo pauvres (9 filières) | Seed enrichi en domaines/alternance ; volume suffisant pour tester le tri |
| Dérive de périmètre | Ce document liste explicitement le hors-périmètre |

---

## 10. Commandes utiles

```powershell
# Backend catalogue
cd pfa-backend/catalog-service
.\mvnw.cmd test

# Backend recommandation
cd pfa-backend/recommendation-service
.\mvnw.cmd test

# Frontend
cd frontend
npm test -- --watch=false
npm run build

# Stack complète (Docker via WSL)
wsl -d Ubuntu -- bash -lc "cd /mnt/d/java/spring_boot/app-orientation-ecole-d-ingenieur && docker compose up -d postgres eureka-service catalog-service api-gateway recommendation-service profile-service"

# Vérifications gateway
curl http://localhost:8080/api/catalog/filieres/reference
curl http://localhost:8080/api/recommendation/recommandations
```

---

## 11. Journal d'avancement

- [x] Étape 0 — Cadrage et gel du contrat
- [x] Étape 1 — Catalogue : domaines, alternance, endpoint de référence
- [x] Étape 2 — Questionnaire typé et versionné
- [x] Étape 3 — Clients Feign catalogue et profil
- [x] Étape 4 — Moteur de score (US15)
- [x] Étape 5 — Pondérations utilisateur (US17)
- [x] Étape 6 — API de classement (US14)
- [ ] Étape 7 — Points d'attention et conditions d'accès (US16)
- [ ] Étape 8 — Frontend : modèles et service
- [ ] Étape 9 — Frontend : écran « Mes recommandations »
- [ ] Étape 10 — Frontend : panneau de pondérations
- [ ] Étape 11 — Frontend : conditions, points d'attention, boucle questionnaire
- [ ] Étape 12 — Durcissement, documentation, vérification de bout en bout
