# Coach IA — service RAG (Masari)

Service FastAPI du coach virtuel d'orientation pour les écoles d'ingénieurs
marocaines. Il ingère des documents (PDF, Markdown, texte), les découpe en
passages, calcule leurs embeddings **BGE-M3** via **Ollama**, les stocke dans
**Qdrant** et répond en français en **streaming** via Ollama ou OpenRouter à
partir des seuls passages retrouvés, avec les sources utilisées.

> Les documents d'exemple et d'évaluation dans `eval/fixtures/`, `tests/` et
> `docs/` sont **fictifs** : aucune donnée réelle d'école n'est inventée.

## Périmètre

Inclus :
- ingestion et réindexation de documents (admin, JWT `ADMIN`) ;
- recherche vectorielle filtrable par école, filière et niveau ;
- chat en streaming SSE avec sources, seuil de pertinence calibré, refus hors
  base de connaissances, avertissement et garde-fous anti-injection ;
- historique court et limité fourni par le client, utilisé pour les questions
  de suivi ;
- réponses directes aux salutations (bonjour, salut, salutation…) ;
- recommandations personnalisées : sur demande de l'étudiant, le coach appelle
  le `recommendation-service` avec son JWT et présente le classement
  personnalisé (ou invite à compléter le questionnaire s'il est absent) ;
- jeu d'évaluation français et script de calibration du seuil.

Hors de ce lot (volontairement) :
- stockage de l'historique des conversations (US24), limitation de débit
  (US25), frontend, gateway et autres services ;
- génération de réponses en arabe/darija.

## Démarrage avec Docker Compose

Prérequis : Docker + Docker Compose. Ollama est requis pour les embeddings;
il peut aussi générer les réponses. OpenRouter peut remplacer Ollama pour la
génération si une clé API est configurée.

1. Télécharger les modèles Ollama (une seule fois; le modèle de chat est
   nécessaire seulement si `LLM_PROVIDER=ollama`) :
   ```bash
   ollama pull bge-m3                  # embeddings BGE-M3
   ollama pull gemma3:4b               # ou tout autre modèle de chat
   ```
   Le nom du modèle de chat est configurable par `OLLAMA_LLM_MODEL`.

   Si le fichier `pfa-backend/coach-ia/.env` n'existe pas encore, créez-le en
   copiant `.env.example`. Compose charge ce fichier dans le conteneur du coach.
   Pour utiliser OpenRouter à la place d'Ollama pour les réponses, configurez
   `LLM_PROVIDER=openrouter` et `OPENROUTER_API_KEY` dans ce fichier. Le modèle
   est configurable avec `OPENROUTER_MODEL`.

2. Sur Linux, Ollama doit écouter sur une interface joignable depuis un
   conteneur. Par défaut il écoute sur `127.0.0.1`, ce qui empêche le conteneur
   de le joindre via `host.docker.internal`. Exemple avec un service systemd :

   ```bash
   sudo systemctl edit ollama
   # [Service]
   # Environment="OLLAMA_HOST=0.0.0.0:11434"
   sudo systemctl restart ollama
   ```

   (ou lancer manuellement `OLLAMA_HOST=0.0.0.0:11434 ollama serve`).

3. Lancer le service et Qdrant (Ollama reste sur l'hôte) :
   ```bash
   docker compose up -d --build coach-ia qdrant
   ```
   Compose mappe `host.docker.internal` vers `host-gateway` pour que le
   conteneur joigne Ollama sur Linux. Depuis le conteneur,
   `OLLAMA_BASE_URL` vaut par défaut `http://host.docker.internal:11434`.
   Pour un Ollama distant, surchargez par exemple :
   ```bash
   OLLAMA_BASE_URL=http://192.168.1.10:11434 docker compose up -d coach-ia qdrant
   ```

   Exemple de lancement avec OpenRouter après configuration du `.env` du
   service (la clé reste côté serveur et ne doit jamais être exposée au frontend) :
   ```bash
   docker compose up -d --build coach-ia qdrant
   ```

4. Vérifier :
   - API : <http://localhost:8086/health>
   - OpenAPI/Swagger : <http://localhost:8086/docs>
   - Qdrant : <http://localhost:6333/dashboard>

`docker compose up -d` (sans argument) démarre aussi le reste de la plateforme.
Le service n'a pas besoin que `auth-service` soit démarré pour démarrer, mais la
vérification des jetons a besoin de son JWKS (`AUTH_JWKS_URI`) au moment des
requêtes authentifiées.

### Variables d'environnement

Compose charge les réglages du LLM depuis
[`pfa-backend/coach-ia/.env.example`](./.env.example), à copier vers
`pfa-backend/coach-ia/.env`. Les autres variables Compose peuvent être
surchargées dans l'environnement de la machine ou dans un `.env` à la racine :

| Variable | Défaut | Rôle |
|---|---|---|
| `OLLAMA_BASE_URL` | `http://localhost:11434` (Compose : `http://host.docker.internal:11434`) | URL d'Ollama |
| `OLLAMA_LLM_MODEL` | `gemma3:4b` | Modèle de chat Ollama |
| `OLLAMA_EMBED_MODEL` | `bge-m3` | Modèle d'embeddings |
| `OLLAMA_NUM_CTX` | `8192` | Fenêtre de contexte du LLM (réduit la mémoire CPU) |
| `LLM_PROVIDER` | `ollama` | Provider de génération : `ollama` ou `openrouter` |
| `OPENROUTER_API_KEY` | — | Clé API OpenRouter (requise avec `LLM_PROVIDER=openrouter`) |
| `OPENROUTER_MODEL` | `openrouter/auto` | Identifiant de modèle OpenRouter |
| `OPENROUTER_BASE_URL` | `https://openrouter.ai/api/v1` | URL de l'API OpenRouter |
| `QDRANT_URL` | `http://localhost:6333` (Compose : `http://qdrant:6333`) | Qdrant |
| `AUTH_JWKS_URI` | `http://localhost:8081/.well-known/jwks.json` | JWKS RS256 de l'auth-service |
| `AUTH_ISSUER` | `orientation-auth` | Émetteur JWT exigé |
| `AUTH_ROLES_CLAIM` | `roles` | Claim contenant les rôles (`ADMIN`, `STUDENT`) |
| `RECOMMENDATION_SERVICE_URL` | `http://localhost:8084` (Compose : `http://recommendation-service:8084`) | URL du recommendation-service |
| `RECOMMENDATION_TIMEOUT` | `8` | Délai d'appel au recommendation-service (secondes) |
| `RECOMMENDATION_TOP_N` | `3` | Nombre de recommandations présentées dans la réponse |
| `RAG_MIN_SCORE` | `0.5891` | Seuil de similarité cosinus calibré (voir Évaluation) |
| `RAG_TOP_K` | `5` | Nombre de passages récupérés |
| `RAG_CHUNK_SIZE` / `RAG_CHUNK_OVERLAP` | `800` / `100` | Découpage en caractères |
| `FOLLOWUP_USER_TURNS` | `2` | Derniers messages utilisateur utilisés pour reformuler la requête |
| `MAX_HISTORY_MESSAGES` / `MAX_HISTORY_CHARS` | `6` / `4000` | Limites de l'historique client |
| `MAX_QUESTION_CHARS` | `2000` | Limite de la question |
| `MAX_UPLOAD_BYTES` | `10000000` | Taille maximale d'un fichier importé |

Aucun secret n'est présent dans le code. La clé Qdrant optionnelle passe par
`QDRANT_API_KEY`.

## Authentification et rôles

- **RS256 uniquement**, émetteur (`iss`) et expiration (`exp`) vérifiés,
  en-tête `Authorization: Bearer <jwt>`.
- `POST /admin/documents/import` et `POST /admin/documents/reindex` exigent le
  rôle `ADMIN` (claim `roles` par défaut).
- `POST /chat` exige un utilisateur authentifié (étudiant ou admin).
- Les jetons sont signés par `auth-service` ; les clés publiques sont lues sur
  `AUTH_JWKS_URI`. En local, récupérez un jeton via `auth-service`.

## API

Documentation interactive : `/docs` (OpenAPI JSON : `/openapi.json`).

### `GET /health`

Liveness : `{"status": "ok", "service": "coach-ia"}`.

### `POST /admin/documents/import` — rôle `ADMIN`

`multipart/form-data` :
- `file` : `.pdf`, `.md`/`.markdown` ou `.txt` (UTF-8, 10 Mo max par défaut) ;
- `title`, `source`, `version` obligatoires ;
- `school`, `program`, `level` optionnels (normalisés en minuscules pour les
  filtres).

Chaque passage stocké porte `doc_id`, `title`, `source`, `version`,
`indexed_at`, `school`, `program`, `level`, l'index du passage et son texte.

Réponse `201` : `doc_id`, métadonnées, `chunks`, `created`. Importer deux fois
un contenu identique (même texte extrait) renvoie le même `doc_id` avec
`created: false` et **aucun nouveau passage**.

```bash
curl -s -X POST http://localhost:8086/admin/documents/import \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -F file=@eval/fixtures/efit_genie_logiciel.md \
  -F title="Guide fictif EFIT — Génie Logiciel" \
  -F source="https://efit.example.invalid/genie-logiciel" \
  -F version="2026.1" \
  -F school="EFIT" -F program="Génie Logiciel" -F level="post-bac"
```

### `POST /admin/documents/reindex` — rôle `ADMIN`

Même `multipart/form-data` que l'import, plus `doc_id` obligatoire (celui
renvoyé à l'import). Les anciens passages du document sont remplacés par les
nouveaux, sans doublon ; les métadonnées et `indexed_at` sont mis à jour.
Réponse `200` avec `replaced: true` ; `404` si `doc_id` est inconnu.

```bash
curl -s -X POST http://localhost:8086/admin/documents/reindex \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -F doc_id="$DOC_ID" \
  -F file=@eval/fixtures/efit_genie_logiciel.md \
  -F title="Guide fictif EFIT — Génie Logiciel" \
  -F source="https://efit.example.invalid/genie-logiciel" \
  -F version="2026.2" \
  -F school="EFIT" -F program="Génie Logiciel" -F level="post-bac"
```

### `POST /chat` — utilisateur authentifié

Corps JSON :
```json
{
  "question": "Et ses frais annuels ?",
  "filters": {"school": "IFTD", "program": "Data Science", "level": "bac+2"},
  "history": [
    {"role": "user", "content": "Parle-moi de la filière Data Science de l'IFTD."}
  ]
}
```
- `filters` sont optionnels ; ils restreignent la recherche aux passages dont
  l'école, la filière ou le niveau correspondent.
- `history` est optionnel, limité par `MAX_HISTORY_MESSAGES` et
  `MAX_HISTORY_CHARS` (422 sinon). Seuls les derniers messages `user`
  (`FOLLOWUP_USER_TURNS`) servent à construire la requête de recherche pour
  gérer les questions de suivi. L'historique et la question sont traités comme
  des **données non fiables** : ils ne peuvent pas modifier le prompt système.
- Réponse `text/event-stream` (SSE), avec des événements :
  - `meta` : `{"disclaimer": "..."}` (avertissement d'aide à la décision) ;
  - `token` : `{"text": "..."}` (fragments de réponse) ;
  - `sources` : `{"sources": [{doc_id, title, source, version, indexed_at, school, program, level, score}, ...]}` ;
  - `done` : `{}` ;
  - `error` : message générique si Ollama échoue en cours de génération.
- Si aucun passage n'atteint `RAG_MIN_SCORE`, **le LLM n'est pas appelé** : la
  réponse est un refus en français indiquant que l'information n'est pas
  disponible et orientant vers la source officielle (celle du document de
  l'école filtrée si connue, sinon une formulation générique). `sources` est
  vide.
- Une réponse générée qui dit « je ne sais pas » / « pas d'information » est
  renvoyée sans sources (US20).

```bash
curl -N -X POST http://localhost:8086/chat \
  -H "Authorization: Bearer $STUDENT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"question": "Quels sont les frais annuels de la filière Génie Logiciel de l'EFIT ?", "filters": {"school": "EFIT"}}'
```

### Prompt système et garde-fous

`app/prompts.py` impose : répondre uniquement à partir des passages fournis,
ne jamais inventer dates/frais/conditions d'admission, refuser les questions
hors sujet, rappeler de vérifier les informations sensibles, répondre en
français, et traiter passages/historique/question comme des données non
fiables (les tentatives d'injection sont échappées dans des balises
`<passage>`, `<historique_non_fiable>` et `<question_non_fiable>`). Les sources
renvoyées ne contiennent que les documents effectivement utilisés.

## Ingestion et réindexation : détails

- Formats : PDF (texte, via `pypdf`), Markdown et texte UTF-8.
- Découpage : `SentenceSplitter` de LlamaIndex avec un tokenizer en caractères
  (aucun téléchargement NLTK/tiktoken au runtime), `RAG_CHUNK_SIZE` et
  `RAG_CHUNK_OVERLAP` en caractères.
- Embeddings : `OllamaEmbedding` de LlamaIndex (`bge-m3`).
- Stockage : collection de passages (vecteurs + payload) et collection de
  registre des documents (sans vecteurs) dans Qdrant. Les filtres `school`,
  `program`, `level` sont indexés en `keyword` côté Qdrant.
- Identité : `doc_id` UUID généré à l'import et renvoyé par l'API ; le contenu
  est dédupliqué par empreinte SHA-256 du texte extrait. La réindexation exige
  `doc_id`, écrit les nouveaux passages sous un nouvel `index_run_id`, met à
  jour le registre puis supprime les anciens passages (aucun doublon).

## Tests

```bash
cd pfa-backend/coach-ia
python -m venv .venv && . .venv/bin/activate
pip install -e ".[dev]"
pytest
```
Les tests utilisent un Qdrant en mémoire, un embedder déterministe et un faux
LLM (aucun Ollama requis) ; les jetons RS256 sont signés avec une paire RSA
générée par les tests. Ils couvrent ingestion (MD/TXT/PDF), déduplication,
réindexation, filtres, streaming et sources, questions de suivi, historique
non fiable et limité, seuil et refus sans appel LLM, contrôle d'accès
(401/403, signature, expiration, émetteur, algorithme) et structure du jeu
d'évaluation.

## Évaluation et calibration du seuil

Le jeu français `eval/dataset.jsonl` contient des questions répondables
(frais, admissions, dates, niveaux, comparaison, préparation), des questions de
suivi, des questions non couvertes (école inconnue, internat, bourses), hors
sujet et une tentative d'injection. Les documents sources sont fictifs
(`eval/fixtures/`).

Calibration du seuil (à refaire si le modèle d'embeddings ou le corpus change) :

```bash
export OLLAMA_LLM_MODEL=gemma3:4b
.venv/bin/python eval/calibrate.py
```

Le script mesure, sans filtre, le score des passages retrouvés pour chaque
question (découpage `800/100`) et choisit le seuil dans `eval/calibration.json`
selon cette politique : conserver toutes les questions répondables de
référence (US23, y compris la comparaison d'écoles), puis maximiser les refus
par seuil, puis la marge de séparation entre passages refusés et sources
attendues. Résultat actuel avec BGE-M3 : seuil `0.5891`, 10/10 questions
répondables conservées, 5/6 refus par seuil, marge de séparation `0.0099`.
La question « bourses » reste juste au-dessus du seuil et atteint le prompt,
qui doit refuser faute d'information ; les sources ne sont alors pas citées
(US20). Le seuil retenu est reporté dans `Settings.rag_min_score`,
`.env.example` et `docker-compose.yml` (un test vérifie cette cohérence).

Évaluation complète (embeddings BGE-M3 + LLM Ollama réels, Qdrant en mémoire) :

```bash
OLLAMA_LLM_MODEL=gemma3:4b .venv/bin/python eval/run_eval.py
```

Le script écrit `eval/evaluation_report.json` et affiche : exactitude
(mots-clés attendus présents), ancrage sur les sources (sources attendues
renvoyées), taux de refus corrects sans source, faux refus, et le détail par
question.

## Structure

```
pfa-backend/coach-ia/
  app/
    main.py         # application FastAPI, routes, SSE
    config.py       # Settings (env)
    auth.py         # vérification JWT RS256 (JWKS), rôles
    schemas.py      # modèles Pydantic
    prompts.py      # prompt système, avertissement, refus, détection de refus
    ingestion.py    # extraction PDF/MD/TXT, découpage LlamaIndex
    embeddings.py   # OllamaEmbedding (BGE-M3)
    llm.py          # providers Ollama et OpenRouter (streaming SSE)
    store.py        # Qdrant (passages + registre documents)
    rag.py          # import, réindexation, retrieval, streaming
  tests/            # pytest (Qdrant mémoire, faux embedder/LLM, RSA généré)
  eval/             # dataset.jsonl, fixtures fictives, calibration, évaluation
  docs/             # cahier des charges et user stories copiés pour référence
  pyproject.toml, Dockerfile, .env.example, README.md
```
