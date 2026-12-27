# Tests E2E

Tests « de bout en bout » de la partie administration (US30, US33, US34), exécutés
via la gateway réelle (`/api/...`), sans mock : gateway → services Spring Boot →
PostgreSQL.

## Prérequis

- La stack Docker complète est démarrée (`docker compose up -d --build`) et
  initialisée (schémas créés par les services, catalogue de démo chargé si besoin).
- Python 3.9+ (bibliothèque standard uniquement, aucune dépendance à installer).
- Docker accessible (`docker` en direct, ou `wsl -d Ubuntu -- docker` sous
  Windows ; le script essaie les deux).
- Le conteneur PostgreSQL de dev s'appelle
  `app-orientation-ecole-d-ingenieur-postgres-1` (surchargeable avec
  `--postgres-container` ou `E2E_POSTGRES_CONTAINER`).

## Lancer le test

Depuis la racine du dépôt :

```bash
python3 e2e/admin_e2e.py
```

Sous Windows (PowerShell, si Docker est dans WSL) :

```powershell
wsl -d Ubuntu -- python3 /mnt/d/java/spring_boot/app-orientation-ecole-d-ingenieur/e2e/admin_e2e.py
```

Ou, si `python` est disponible directement sous Windows :

```powershell
python e2e\admin_e2e.py
```

Le script attend que la gateway et les services soient prêts (180 s par défaut),
exécute le scénario, puis **nettoie** ce qu'il a créé (catalogue et comptes de
test). Sortie `0` si tout passe, `1` sinon.

## Ce que couvre le scénario

1. **Création des comptes de test** : un étudiant et un admin.
   - Par défaut, un admin unique est créé via `/api/auth/register` puis promu
     `ADMIN` par SQL dans `auth_db` (profil de dev uniquement), car aucun admin
     n'est seedé.
   - Un étudiant unique est créé et activé.
2. **Contrôles d'accès** : sans jeton → `401` ; `STUDENT` sur `/api/auth/users*`,
   `/api/auth/statistiques`, `/api/catalog/admin/**`,
   `/api/recommendation/admin/statistiques` → `403` ; `ADMIN` sur les routes
   étudiantes (`/api/profile*`, `/api/recommendation/questionnaire/**`,
   `/api/recommendation/ponderation`, `/api/recommendation/recommandations*`)
   → `403` (séparation des espaces, modèle B).
3. **Utilisateurs** : recherche + filtre rôle + pagination, aucun
   `passwordHash` exposé, détail.
4. **Catalogue** : création école → filière → formation → critère d'admission
   (création + mise à jour), visibilité dans le catalogue public et la
   référence, contrôle `404 QUESTIONNAIRE_ABSENT` pour un étudiant sans
   questionnaire, puis soumission du questionnaire et présence de la nouvelle
   filière dans les recommandations de l'étudiant.
5. **Suppressions protégées** : `409 ECOLE_NON_VIDE`, `409 FILIERE_NON_VIDE`,
   puis suppression dans l'ordre inverse (`204`) et `404` sur l'école supprimée.
6. **Comptes et rôles** : garde-fous `AUTO_MODIFICATION_INTERDITE`, promotion /
   rétrogradation d'un étudiant, désactivation (`403 COMPTE_DESACTIVE` à la
   connexion) et réactivation.
7. **Statistiques** : les trois endpoints `ADMIN` répondent `200` avec tous les
   champs du contrat et des compteurs cohérents (invariants, pas de valeurs
   absolues liées au seed).
8. **Catalogue public** : `/api/catalog/ecoles`, `/api/catalog/filieres`,
   `/api/catalog/filieres/reference` restent `200` sans jeton.
9. **Durcissement** : entrées invalides (UUID, identifiants numériques, JSON
   malformé, champs de validation) → `400` avec `code`, jamais `500`.

## Options

| Option | Variable d'environnement | Défaut |
|---|---|---|
| `--base-url` | `E2E_BASE_URL` | `http://localhost:8080` |
| `--admin-email` / `--admin-password` | `E2E_ADMIN_EMAIL` / `E2E_ADMIN_PASSWORD` | vide (admin de test créé et supprimé) |
| `--postgres-container` | `E2E_POSTGRES_CONTAINER` | `app-orientation-ecole-d-ingenieur-postgres-1` |
| `--wait-seconds` | `E2E_WAIT_SECONDS` | `180` |
| `--no-cleanup` | `E2E_CLEANUP=0` | nettoyage activé |
| — | `E2E_WSL_DISTRO` | `Ubuntu` (repli Docker via WSL sous Windows) |

Exemple avec un admin préexistant (aucune promotion SQL ni suppression de cet
admin ; seul l'étudiant de test est créé puis supprimé) :

```bash
E2E_ADMIN_EMAIL=admin.test@example.com E2E_ADMIN_PASSWORD='AdminTest123!' \
  python3 e2e/admin_e2e.py
```

## Mise à jour

Ce test est vivant : à chaque nouvelle US ou évolution du contrat admin, ajouter
ou adapter le scénario correspondant dans `admin_e2e.py` et mettre à jour la
liste ci-dessus. Les valeurs absolues des statistiques ne doivent pas être
assertées (elles dépendent de la base locale) : privilégier les invariants.

Le test n'est pas branché dans la CI pour l'instant : il nécessite la stack
complète et une base de dev accessible. Il pourra être ajouté plus tard dans un
job CI dédié avec un environnement isolé (base éphémère, profil Compose dédié).
