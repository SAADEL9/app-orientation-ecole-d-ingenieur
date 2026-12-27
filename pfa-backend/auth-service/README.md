# Auth service keys

The service needs an RSA key pair to sign access tokens. Private PEM files are
ignored by Git. On a fresh checkout, generate a local development pair before
starting the service:

```sh
./generate-dev-keys.sh
```

The script refuses to overwrite an existing private key. The generated pair is
for local development only. In production, provide `RSA_PUBLIC_KEY` and
`RSA_PRIVATE_KEY` as Spring resource locations for your managed key pair; never
use a development private key in a deployed environment.

# Administration des utilisateurs (US33)

Tous les endpoints ci-dessous sont exposés via la gateway sous
`/api/auth/...` et réservés au rôle `ADMIN` (`@PreAuthorize("hasRole('ADMIN')")`) :
un jeton absent renvoie `401`, un compte `STUDENT` renvoie `403`.

## Endpoints

| Méthode | Endpoint | Rôle | Réponse |
|---|---|---|---|
| `GET` | `/api/auth/users?recherche=&role=&page=0&size=20` | `ADMIN` | `200` `Page<UserDto>` |
| `GET` | `/api/auth/users/{id}` | `ADMIN` | `200` `UserDto` |
| `PATCH` | `/api/auth/users/{id}/role` | `ADMIN` | `200` `UserDto` (corps `{"role":"ADMIN"}` ou `{"role":"STUDENT"}`) |
| `PATCH` | `/api/auth/users/{id}/statut` | `ADMIN` | `200` `UserDto` (corps `{"actif": false}` ou `{"actif": true}`) |
| `GET` | `/api/auth/statistiques` | `ADMIN` | `200` `{ totalUtilisateurs, etudiants, admins, comptesActifs, comptesDesactives, nouveaux7Jours, nouveaux30Jours }` |

Les statistiques ne contiennent aucune donnée personnelle : uniquement des compteurs
(les seuils de 7 et 30 jours sont calculés à partir de l'instant courant côté service).

`UserDto` expose `id`, `email`, `name`, `role`, `actif`, `provider`, `createdAt`.
Le mot de passe (`passwordHash`) n'est jamais sérialisé.

## Recherche, filtre et pagination

- `recherche` : texte libre comparé sans tenir compte de la casse sur `name` et
  `email` (espaces ignorés ; vide = aucun filtre).
- `role` : `STUDENT` ou `ADMIN` (sans tenir compte de la casse) ; toute autre
  valeur renvoie `400 PARAMETRE_INVALIDE`.
- `page` ≥ 0 et `size` compris entre 1 et 100 (défaut 20) ; sinon
  `400 PARAMETRE_INVALIDE`. Tri stable par nom puis identifiant.

## Garde-fous

- `400 AUTO_MODIFICATION_INTERDITE` : un administrateur ne peut ni retirer son
  propre rôle `ADMIN` ni désactiver son propre compte.
- `400 DERNIER_ADMIN_ACTIF` : impossible de rétrograder ou désactiver le
  dernier administrateur actif.
- `403 COMPTE_DESACTIVE` : un compte désactivé ne peut plus se connecter
  (mot de passe, Google) ni rafraîchir son jeton ; le mot de passe reste
  vérifié avant de révéler le statut.
- `404 RESSOURCE_INTROUVABLE` : identifiant inconnu.
- `400 CORPS_INVALIDE` : corps invalide ou champ manquant, avec le détail dans
  `champs`.
- `400 IDENTIFIANT_INVALIDE` : identifiant ou sujet de jeton non UUID.

Les erreurs suivent le format `ProblemDetail` (RFC 7807) avec la propriété
`code` ; les champs invalides sont dans `champs`.

## Exemples via la gateway

```sh
# Connexion admin
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@example.com","password":"ChangeMe123!"}' | jq -r .accessToken)

# Recherche paginée
curl -s "http://localhost:8080/api/auth/users?recherche=alice&role=STUDENT&page=0&size=20" \
  -H "Authorization: Bearer $TOKEN"

# Détail
curl -s http://localhost:8080/api/auth/users/$ID -H "Authorization: Bearer $TOKEN"

# Promotion / rétrogradation
curl -s -X PATCH http://localhost:8080/api/auth/users/$ID/role \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"role":"ADMIN"}'

# Désactivation / réactivation
curl -s -X PATCH http://localhost:8080/api/auth/users/$ID/statut \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"actif":false}'

# Statistiques utilisateurs agrégées
curl -s http://localhost:8080/api/auth/statistiques \
  -H "Authorization: Bearer $TOKEN"
```
