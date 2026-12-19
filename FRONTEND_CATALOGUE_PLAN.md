# Plan de réalisation du frontend catalogue Masari

## 1. Objectif

Réaliser dans l'application Angular les interfaces de consultation des écoles
d'ingénieurs et des filières, conformément aux exigences RF6 à RF10 du
[cahier des charges du catalogue](./TASKS_catalog_consultation.md).

Le backend de consultation est déjà présent dans `pfa-backend/catalog-service` :
il expose les listes filtrées et paginées, les détails et les comparaisons. Le
travail à faire porte donc sur l'intégration Angular et l'expérience utilisateur,
pas sur la réécriture des endpoints.

## 2. Etat actuel du projet

### Déjà disponible

- API publique derrière la gateway sous `/api/catalog/...`.
- Liste paginée d'écoles et liste paginée de filières.
- Filtres `statut`, `ville`, `filiere`, `fraisMax` et `niveau`.
- Fiches détaillées d'école et de filière.
- Comparaison de deux ou trois écoles ou filières, avec ordre des identifiants
  conservé.
- DTO dédiés au catalogue, documentation Swagger et tests backend.
- Angular 18 en composants standalone; `HttpClient`, l'intercepteur
  d'authentification et le routage sont déjà configurés.
- Styles globaux et composants de page existants à réutiliser.

### A réaliser côté frontend

- Aucune route catalogue n'est actuellement déclarée dans
  `frontend/src/app/app.routes.ts`.
- Aucun composant ni service Angular n'appelle actuellement les endpoints
  `/api/catalog/ecoles` et `/api/catalog/filieres`.
- Le lien « Explorer les écoles » de la navigation est actuellement un lien
  d'ancre, pas un accès à une page de catalogue.
- La recherche de la barre de navigation n'est pas connectée à l'API.
- Il n'y a pas d'interface de détail ou de comparaison dans Angular.

### Limites du modèle actuel

- Une école expose : nom, statut, ville, type de concours, frais scolaires,
  filières, formations et critères d'admission.
- Une filière expose son nom, son école parente et ses formations.
- Les DTO d'école ne contiennent pas d'adresse, de logo, de site web, de téléphone
  ni d'image. Ne pas fabriquer ni afficher ces informations comme si elles
  provenaient du catalogue.
- Le filtre `filiere` cherche un texte dans le nom d'une filière; ce n'est pas un
  paramètre générique de recherche par nom d'école.
- `niveau` est une égalité insensible à la casse sur un texte libre de formation.
  Ce n'est pas une liste de niveaux normalisée côté API.

## 3. Alignement avec le design existant

S'appuyer sur les styles présents dans `frontend/src/styles.scss`, le composant
questionnaire et les composants de la page d'accueil.

### Palette et règles à reprendre

| Usage | Variable ou valeur existante |
|---|---|
| Bleu principal / titres | `--navy: #0e1f4d` |
| Bleu secondaire | `--navy-soft: #1a2f66` |
| Accent | `--teal: #1b7f9e` |
| Accent foncé | `--teal-dark: #136a86` |
| Fond léger | `--bg: #f3f6fd` |
| Surface des cartes | `--surface: #ffffff` |
| Texte secondaire | `--muted: #55627f` |
| Bordures | `--line: #e3e9f6` |
| Fond accent doux | `--mint: #d9f3ec` |
| Police | `--font` (Plus Jakarta Sans, Inter, système) |
| Rayon global | `--radius: 14px` |

### Direction visuelle

- Conserver la navigation sticky, le pied de page et le chatbot global : les pages
  catalogue doivent s'insérer dans le shell existant de `AppComponent`.
- Garder la mise en page claire, avec fond bleu très pâle, surfaces blanches,
  bordures fines, ombres discrètes et accent turquoise utilisé avec mesure.
- Réutiliser `.container`, `.btn`, les styles de titres et les espacements
  existants; ne pas introduire une nouvelle palette ou une autre identité.
- Utiliser des composants standalone et, comme les composants existants, des
  templates et styles locaux aux composants, sauf besoin partagé démontré.
- Angular Material 18 est déjà installé : l'utiliser là où il apporte une valeur
  (par exemple pagination ou champs), sans reconstruire toute l'interface avec
  des composants lourds.
- Adapter les listes, fiches et comparaisons au mobile; éviter les tableaux
  obligés de défiler horizontalement sur les petits écrans.
- Les boutons, filtres et états doivent avoir des libellés français, des états de
  focus visibles et des associations label/champ accessibles.
- Prévoir des états de chargement, erreur et absence de résultats cohérents avec
  le style du questionnaire, plutôt qu'une page vide ou une donnée fictive.

## 4. Parcours et écrans

### A. Catalogue des écoles

Route proposée : `/catalogue/ecoles`

1. Titre « Écoles d'ingénieurs » et courte introduction.
2. Zone de filtres visible au-dessus de la liste (ou dans un panneau repliable
   sur mobile):
   - statut : Tous, Public, Privé;
   - ville : texte;
   - filière : texte;
   - frais maximum : nombre en dirhams;
   - niveau : texte.
3. Nombre de résultats et action « Effacer les filtres ».
4. Grille responsive de cartes d'écoles.
5. Pagination avec page courante, nombre total de résultats et taille de page.
6. Sélection de comparaison sur chaque carte, avec compteur et limite de trois.
7. Action persistante « Comparer la sélection » lorsqu'au moins deux éléments
   sont sélectionnés.

Contenu d'une carte : nom, ville, badge Public/Privé, type de concours, frais
scolaires et action pour ouvrir la fiche. Si une valeur optionnelle est absente,
afficher une mention discrète (« Non renseigné ») ou ne pas afficher la ligne.
Ne pas ajouter d'image d'école non fournie par l'API.

### B. Catalogue des filières

Route proposée : `/catalogue/filieres`

Conserver le même en-tête, panneau de filtres et pagination que les écoles. Les
cartes affichent le nom de la filière et les informations disponibles sur l'école
parente (nom, ville, statut, frais). Le filtre statut, ville et frais s'applique
à l'école parente selon le contrat backend.

Prévoir un sélecteur ou des onglets « Écoles » / « Filières » pour passer d'une
liste à l'autre sans perdre inutilement le contexte de navigation.

### C. Fiche école

Route proposée : `/catalogue/ecoles/:id`

- Fil d'Ariane « Catalogue / Écoles / [nom] ».
- En-tête avec nom, statut, ville et bouton « Ajouter à la comparaison ».
- Bloc de synthèse avec type de concours et frais de scolarité.
- Sections pour les filières, formations et critères d'admission.
- Par formation : nom, niveau, durée, description, moyenne minimale et matières
  clés si présentes.
- Liens vers les fiches des filières lorsque leur identifiant est disponible dans
  les données de l'écran (sinon ne pas fabriquer de lien).
- Erreur 404 lisible avec action de retour au catalogue.

Le DTO ne fournissant pas d'adresse ou de site web, la fiche reste une fiche
académique : ne pas réserver de grands blocs visuels à des informations absentes.

### D. Fiche filière

Route proposée : `/catalogue/filieres/:id`

- Fil d'Ariane « Catalogue / Filières / [nom] ».
- Nom de la filière et carte de l'école parente.
- Formations associées avec niveau, durée, description et critères d'admission.
- Actions « Voir l'école » et « Ajouter à la comparaison ».
- Etats de chargement, d'erreur et 404.

### E. Comparaison

Routes proposées :

- `/catalogue/comparer/ecoles?ids=1,2`
- `/catalogue/comparer/filieres?ids=1,2,3`

La comparaison doit être clairement tabulaire sur écran large, et devenir une
suite de panneaux/cartes lisibles sur mobile. Garder les critères en lignes et
les entités en colonnes/cartes.

Pour les écoles, comparer au minimum nom, statut, ville, type de concours, frais,
filières, formations et critères d'admission disponibles. Pour les filières,
comparer nom, école parente et formations/critères disponibles. Signaler les
valeurs manquantes sans les confondre avec zéro ou une liste vide.

Garder les identifiants dans l'URL afin que le rechargement et le partage du lien
restaurent la comparaison. Permettre de retirer un élément et de retourner à la
liste pour en ajouter. Le service backend exige 2 ou 3 identifiants distincts;
prévenir toute soumission qui ne respecte pas cette règle.

## 5. Contrat d'intégration API

La base Angular doit utiliser les chemins de la gateway, conformément au service
de profil existant :

| Opération | Requête Angular |
|---|---|
| Lister les écoles | `GET /api/catalog/ecoles` |
| Détail d'une école | `GET /api/catalog/ecoles/{id}` |
| Comparer des écoles | `GET /api/catalog/ecoles/comparaison?ids=1,2,3` |
| Lister les filières | `GET /api/catalog/filieres` |
| Détail d'une filière | `GET /api/catalog/filieres/{id}` |
| Comparer des filières | `GET /api/catalog/filieres/comparaison?ids=1,2,3` |

La gateway retire `/api` avant de transmettre la requête au microservice. Le
frontend ne doit donc ni appeler directement le port 8082 ni ajouter un second
préfixe `/catalog` au chemin public `/api/catalog/...`.

### Paramètres de liste

Construire les paramètres avec `HttpParams` et omettre ceux qui sont vides :

```text
statut=PUBLIC|PRIVE
ville=Rabat
filiere=informatique
fraisMax=45000
niveau=Cycle ingénieur
page=0
size=20
sort=nom,asc
```

Les filtres sont combinés en ET. Après un changement de filtre, revenir à la
première page. Garder filtres et pagination dans les query params de la route
pour permettre le retour arrière et le partage d'une recherche.

Champs de tri supportés :

- écoles : `nom`, `ville`, `fraisScolaire`;
- filières : `nom`.

Le backend limite `size` à 100. Commencer avec 20 résultats par page, valeur
par défaut de l'API.

### Forme des réponses à typer côté Angular

Créer des interfaces TypeScript correspondant aux DTO backend, notamment :

- résumé école : `id`, `nom`, `statut`, `ville`, `typeConcours`,
  `fraisScolaire`;
- résumé filière : `id`, `nom`, `ecole`;
- formation : `id`, `nom`, `niveau`, `duree`, `description`, `critere`;
- critère : `moyenneMin`, `matieresCle`;
- pages Spring : `content`, `totalElements`, `totalPages`, `number`, `size`,
  ainsi que les indicateurs de pagination utiles.

Les formes détaillées et de comparaison sont décrites dans le
[README du service catalogue](./pfa-backend/catalog-service/README.md) et les
DTO du module. Vérifier les JSON réellement retournés avant de figer les
interfaces; ne pas utiliser `any` et ne pas créer un deuxième modèle divergent.

### Erreurs et états réseau

- `400` : afficher un message français utile pour paramètres invalides ou
  comparaison impossible; conserver les filtres pour permettre leur correction.
- `404` : afficher une fiche introuvable avec retour à la liste.
- `500` ou panne réseau : afficher un message neutre et une action « Réessayer ».
- Réponse de liste vide : expliquer qu'aucun résultat ne correspond et proposer
  d'effacer les filtres.
- Ne pas présenter une erreur comme une liste vide ni masquer l'échec de requête.

## 6. Structure Angular suggérée

Proposition de structure, à adapter aux conventions du dépôt :

```text
frontend/src/app/catalog/
  catalog.routes.ts                 (optionnel si routes séparées)
  catalog.models.ts                 (DTO et types de pagination)
  catalog.service.ts                (HttpClient et endpoints publics)
  catalog-list/
    catalog-list.component.ts       (liste écoles ou filières réutilisable)
  school-detail/
    school-detail.component.ts
  program-detail/
    program-detail.component.ts
  catalog-comparison/
    catalog-comparison.component.ts
  shared/
    catalog-filters.component.ts
    school-card.component.ts
    program-card.component.ts
```

Commencer simplement : un composant de liste réutilisable est pertinent si les
deux modes gardent la même interaction et le même agencement. Eviter de créer une
abstraction générique pour les fiches ou comparaisons si elle rend les modèles
moins lisibles.

Les pages catalogue sont publiques et n'ont pas besoin de `authGuard`. Réutiliser
`HttpClient` injecté par fonction, `Router`/`RouterLink`, les signaux et les états
explicites (`loading`, `error`, données) déjà employés dans le frontend.

Mettre à jour `frontend/src/app/app.routes.ts` et relier le lien « Explorer les
écoles » de la navigation à `/catalogue/ecoles`. Ne pas prétendre que le champ de
recherche actuel recherche les noms d'écoles tant que le contrat backend ne
propose pas de paramètre de recherche correspondant.

## 7. Critères d'acceptation frontend

- [ ] Navigation vers les listes d'écoles et de filières depuis le menu principal.
- [ ] Listes chargées depuis l'API via `/api/catalog`, sans données mockées en
  production.
- [ ] Pagination conservant les filtres et actualisant correctement les résultats.
- [ ] Chaque filtre correspond exactement à la sémantique du backend.
- [ ] Les fiches école et filière affichent les champs réellement disponibles.
- [ ] Les liens vers les fiches fonctionnent et traitent le cas 404.
- [ ] Comparaison de 2 ou 3 éléments distincts, dans l'ordre choisi.
- [ ] Limite de 3 éléments clairement indiquée dans l'interface.
- [ ] Sélection, filtres et erreurs accessibles au clavier et annoncés par les
  technologies d'assistance lorsque nécessaire.
- [ ] Affichage utilisable sur mobile, tablette et ordinateur.
- [ ] Pas de nouvelle palette; utilisation des variables de `styles.scss`.
- [ ] Tests unitaires du service Angular avec `HttpTestingController` :
  chemins, paramètres omis/présents, pagination et erreurs.
- [ ] Tests des composants pour les états chargement, résultat vide, erreur,
  navigation et limite de comparaison.
- [ ] `npm test` et `npm run build` passent dans `frontend/`.

## 8. Ordre conseillé d'implémentation

1. Vérifier les DTO et échantillons JSON d'API; finaliser les interfaces TS.
2. Créer le service catalogue et ses tests HTTP.
3. Ajouter routes et liste des écoles, puis brancher la navigation.
4. Ajouter filtres, pagination, URL partageable et mode filières.
5. Créer les fiches école et filière.
6. Créer la sélection et les vues de comparaison responsives.
7. Ajouter les états d'erreur, d'accessibilité et les tests composants.
8. Exécuter `npm test` et `npm run build`; vérifier le parcours via gateway avec
   backend et PostgreSQL démarrés.

### Périmètre et séparation du cahier backend

Le cahier des charges backend restreint explicitement les changements de son
chantier aux fichiers du service catalogue, au workflow CI et éventuellement au
seed SQL. Le frontend ne doit pas être ajouté à cette portée backend par
accident : réaliser cette interface comme un chantier séparé dans `frontend/`,
sans modifier les services, la gateway ou `docker-compose.yml`.

## 9. Références du dépôt

- [Cahier des charges RF6–RF10](./TASKS_catalog_consultation.md)
- [README du backend catalogue](./pfa-backend/catalog-service/README.md)
- [Routes Angular](./frontend/src/app/app.routes.ts)
- [Styles globaux](./frontend/src/styles.scss)
- [Navbar](./frontend/src/app/navbar/navbar.component.ts)
- [Questionnaire Angular](./frontend/src/app/questionnaire/questionnaire.component.ts)
- [Service HTTP de profil, exemple de convention](./frontend/src/app/student-profile/student-profile.service.ts)
