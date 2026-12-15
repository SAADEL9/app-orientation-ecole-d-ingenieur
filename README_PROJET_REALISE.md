# Masari - Etat reel du projet realise

## Presentation

**Masari** est une plateforme d'orientation vers les ecoles d'ingenieurs marocaines.
Elle permet aux utilisateurs de creer un compte, de renseigner leur profil academique,
de saisir leurs releves de notes, de consulter un catalogue d'etablissements et de
repondre a un questionnaire d'orientation.

Le projet est compose d'une application Angular et d'une architecture backend en
microservices Spring Boot. Les services communiquent via une passerelle API et un
registre Eureka, avec PostgreSQL comme base de donnees.

## Ce qui a ete realise

### Application Angular

- Page d'accueil avec presentation du service.
- Navigation responsive avec barre de navigation et pied de page.
- Creation de compte, connexion, deconnexion et consultation du profil utilisateur.
- Connexion Google via Google Identity Services.
- Mot de passe oublie et reinitialisation du mot de passe.
- Guardes Angular pour les pages protegees et l'espace administrateur.
- Intercepteur HTTP ajoutant le token d'acces aux requetes authentifiees.
- Profil etudiant avec informations personnelles et informations du bac.
- Gestion des releves de notes cote Angular.
- Questionnaire d'orientation en plusieurs etapes avec:
  - validation des champs;
  - barre de progression;
  - recapitulatif;
  - sauvegarde locale dans `localStorage`;
  - envoi des reponses au backend.
- Interface d'administration pour consulter les utilisateurs et modifier leurs roles.
- Catalogue des ecoles et filieres dans Angular:
  - listes filtrables, triables et paginees avec filtres conserves dans l'URL;
  - fiches detaillees d'ecole et de filiere;
  - selection de deux ou trois elements et comparateur cote a cote;
  - etats de chargement, erreur, absence de resultat et fiche introuvable.

### Authentification et autorisations

Le module `auth-service` propose:

- inscription locale avec mot de passe chiffre;
- connexion email/mot de passe;
- connexion Google;
- generation de jetons JWT acces signes avec une cle RSA;
- gestion de refresh tokens conserves en HttpOnly cookie;
- rotation et revoquation des sessions;
- roles `STUDENT` et `ADMIN`;
- consultation de l'utilisateur connecte;
- administration des utilisateurs;
- protection contre le retrait du role administrateur a soi-meme;
- demande de reinitialisation de mot de passe;
- token temporaire a usage unique avec expiration;
- envoi d'e-mails de reinitialisation via Mailpit en developpement;
- exposure des clefs publiques via `/.well-known/jwks.json`.

Le controle d'acces est applique avec Spring Security dans les services proteges.

### Catalogue des ecoles et filieres

Le module `catalog-service` contient une API complete pour:

- lister les ecoles d'ingenieurs avec pagination;
- filtrer les ecoles par statut, ville, filiere, frais et niveau;
- trier les resultats;
- consulter la fiche detaillee d'une ecole;
- consulter les criteres d'admission, formations et filieres associees;
- lister les filieres;
- filtrer et trier les filieres;
- consulter le detail d'une filiere;
- comparer deux ou trois ecoles;
- comparer deux ou trois filieres;
- retourner des erreurs HTTP structurees;
- documenter les endpoints avec OpenAPI et Swagger.

Les services utilisent des specifications JPA pour construire les filtres dynamiques.

### Catalogue dans l'application Angular

Les pages catalogue sont publiques (aucun `authGuard`) et n'appellent que la
gateway, sous `/api/catalog`:

| Route | Contenu |
|---|---|
| `/catalogue/ecoles` | Liste des ecoles: filtres statut, ville, filiere, frais maximum et niveau, tri, pagination |
| `/catalogue/filieres` | Liste des filieres avec les informations de l'ecole parente |
| `/catalogue/ecoles/:id` | Fiche ecole: synthese, filieres, formations et criteres d'admission |
| `/catalogue/filieres/:id` | Fiche filiere: ecole parente, formations et criteres |
| `/catalogue/comparer/ecoles?ids=1,2` | Comparaison tabulaire de deux ou trois ecoles |
| `/catalogue/comparer/filieres?ids=1,2,3` | Comparaison de deux ou trois filieres |

Les filtres, le tri, la page et la taille de page restent dans les query params
pour permettre le retour arriere et le partage d'un lien. La selection de
comparaison est limitee a trois elements et les identifiants retenus sont
conserves dans l'URL de la page de comparaison.

Les composants reutilisent la palette et les styles globaux (`styles.scss`) et
n'affichent que les champs reellement fournis par l'API: pas d'adresse, de logo,
de site web ni d'image inventes.

### Profil academique et releves de notes

Le module `profile-service` permet:

- de creer ou modifier le profil de l'etudiant connecte;
- de renseigner les informations personnelles et le baccalaureat;
- de consulter un catalogue de filieres de bac et de matieres;
- d'ajouter plusieurs releves de notes;
- de renseigner les coefficients;
- de distinguer les evaluations continue, regionale et nationale;
- de calculer automatiquement les moyennes par matiere;
- de calculer une moyenne generale;
- de produire un resume academique;
- d'identifier l'etudiant a partir du JWT transmis par `auth-service`.

Les endpoints du profil exigent le role `STUDENT`.

### Questionnaire d'orientation

Le frontend propose un parcours en plusieurs parties:

1. profil academique;
2. centres d'interet;
3. contraintes;
4. objectifs;
5. style d'apprentissage.

Le composant Angular prepare et valide les reponses avant leur envoi. Le service
`recommendation-service` est actuellement capable d'enregistrer une soumission
associee a l'identifiant utilisateur extrait du JWT.

### Infrastructure et execution

- PostgreSQL 16 avec une base distincte par service.
- Eureka Server pour la decouverte des services.
- API Gateway Spring Cloud pour centraliser les routes HTTP.
- Dockerfiles propres a chaque service.
- Docker Compose pour demarrer toute la pile locale.
- Frontend Angular compile et servi avec nginx.
- Script d'initialisation PostgreSQL pour creer les bases et utilisateurs.
- Donnees fictives de demonstration pour peupler le catalogue.
- Mailpit pour tester les e-mails en local.
- Variables d'environnement centralisees dans `.env.example`.

La passerelle expose les API sous `/api` et redirige vers les microservices
enregistrés dans Eureka.

## Architecture du backend

| Module | Port local | Base de donnees | Etat |
|---|---:|---|---|
| `frontend` | 80 en Docker / 4200 en Angular | - | Fonctionnel |
| `api-gateway` | 8080 | - | Fonctionnel |
| `auth-service` | 8081 | `auth_db` | Fonctionnel |
| `catalog-service` | 8082 | `catalog_db` | Fonctionnel |
| `profile-service` | 8083 | `profile_db` | Fonctionnel |
| `recommendation-service` | 8084 | `recommendation_db` | Stockage du questionnaire uniquement |
| `tracking-service` | 8085 | `tracking_db` | Squelette a developper |
| `eureka-service` | 8761 | - | Fonctionnel |
| `config-service` | - | - | Squelette non active |
| `postgres` | 5432 | Plusieurs bases | Infrastructure |
| `mailpit` | 8025 / 1025 | - | Infrastructure |

## Technologies utilisees

### Frontend

- Angular 18
- Angular Material 18
- TypeScript 5.5
- RxJS
- SCSS
- Jasmine, Karma
- Google Identity Services

### Backend

- Java 21
- Spring Boot 4.2
- Spring Cloud Gateway MVC
- Spring Cloud Netflix Eureka
- Spring Security
- OAuth2 Resource Server
- Spring Data JPA / Hibernate
- PostgreSQL 16
- Maven
- Lombok
- Bean Validation
- springdoc-openapi

### Tests

- JUnit Jupiter
- Mockito
- AssertJ
- Testcontainers
- Tests unitaires de controleurs, services, repositories et specifications
- Tests d'integration PostgreSQL pour les parcours catalogue et profil
- Jasmine et Karma pour les services et composants Angular, catalogue inclus
### DevOps

- Docker
- Docker Compose
- GitHub Actions
- nginx
- Mailpit
- JaCoCo

## Tests automatises

Les modules comprennent plusieurs niveaux de validation:

- tests de composants et services Angular;
- tests de securite et de reinitialisation du mot de passe;
- tests des controlleurs REST;
- tests des services metier;
- tests des repositories;
- tests des specifications de filtrage;
- tests d'integration avec PostgreSQL via Testcontainers;
- verification Maven avec JaCoCo.

Le workflow GitHub Actions actuel cible le module `catalog-service`: compilation,
tests, rapport de couverture et construction de l'image Docker.

## Demarrage rapide

### Avec Docker Compose

1. Copier le fichier d'environnement:

```bash
cp .env.example .env
```

2. Renseigner `GOOGLE_CLIENT_ID` pour activer la connexion Google.

3. Generer les clefs RSA du service d'authentification si elles sont absentes:

```bash
cd pfa-backend/auth-service
./generate-dev-keys.sh
cd ../..
```

4. Construire et demarrer la plateforme:

```bash
docker compose up -d --build
```

### URLs principales

| Service | URL |
|---|---|
| Application | http://localhost |
| API Gateway | http://localhost:8080 |
| Eureka | http://localhost:8761 |
| Mailpit | http://localhost:8025 |
| Swagger catalogue | http://localhost:8082/swagger-ui.html |
| Swagger profil | http://localhost:8083/swagger-ui.html |

## Organisation du depot

```text
frontend/
  src/app/
    auth/
    admin/
    student-profile/
    questionnaire/
    chatbot/
pfa-backend/
  api-gateway/
  auth-service/
  catalog-service/
  profile-service/
  recommendation-service/
  tracking-service/
  eureka-service/
  config-service/
infra/
  postgres/
.github/
  workflows/
graphify-out/
docker-compose.yml
README.md
README_PROJET_REALISE.md
TASKS_catalog_consultation.md
```

## Etat d'avancement

### Fonctionnalites disponibles

- comptes locaux et Google;
- gestion des refresh tokens;
- mot de passe oublie;
- roles utilisateur et administrateur;
- catalogue complet des ecoles et filieres;
- comparaison des etablissements;
- profil academique;
- releves de notes et moyennes;
- sauvegarde du questionnaire;
- Docker Compose.

### Fonctionnalites restantes ou inachevees

- moteur de recommandation automatique absent;
- affichage des recommandations personnalisees dans Angular incomplet;
- historique des soumissions du questionnaire a ajouter;
- service `tracking-service` non implemente;
- `config-service` non utilise dans le demarrage principal;
- securisation complete pour un environnement de production;
- migrations de base de donnees par Flyway ou Liquibase;
- CI GitHub Actions a etendre aux autres microservices;
- chatbot present dans le depot sans fonctionnalite metier centrale documentee;
- tests end-to-end complets de toute la plateforme.

## Points d'attention pour la suite

1. Implementer le moteur de recommandation a partir du profil, des releves et des
   reponses du questionnaire.
2. Ajouter une consultation de l'historique des recommandations.
3. Developper le suivi des choix d'orientation dans `tracking-service`.
4. Remplacer `ddl-auto: update` par des migrations versionnees.
5. Ajouter un pipeline CI pour chaque service.
6. Renforcer la configuration HTTPS, les secrets et les politiques CORS en production.
7. Ajouter des tests bout-en-bout couvrant inscription, connexion, questionnaire,
   profil et catalogue.

## Resume

Le socle principal du projet est deja implemente: authentification, gestion des
roles, e-mails de reinitialisation, profil etudiant, releves de notes, catalogue
d'ecoles et de filieres, comparaison et infrastructure Docker.

Le travail suivant doit surtout transformer ces blocs fonctionnels en parcours
d'orientation complet, avec le moteur de recommandation, les pages Angular finales
et le suivi des decisions des etudiants.
