# Masari – Page d'accueil (Angular 18)

## Lancer le projet

L'inscription et la connexion nécessitent PostgreSQL, le service d'authentification
et l'API gateway. Lancez-les dans des terminaux séparés depuis la racine du projet :

```bash
docker compose up -d postgres
```

Sur un nouveau checkout, générez une paire de clés de développement une seule fois :

```bash
cd pfa-backend/auth-service
./generate-dev-keys.sh
```

Puis démarrez le service d'authentification :

```bash
cd pfa-backend/auth-service
./mvnw spring-boot:run
```

Dans un autre terminal, démarrez la gateway :

```bash
cd pfa-backend/api-gateway
./mvnw spring-boot:run
```

Ensuite démarrez Angular :

```bash
cd frontend
npm install
npm start        # http://localhost:4200
```

### Connexion Google

La connexion Google nécessite un identifiant OAuth client de type Web. Placez
`GOOGLE_CLIENT_ID=votre-client-id.apps.googleusercontent.com` dans le fichier
`.env` à la racine du projet. L'auth-service charge ce fichier au démarrage.
Dans Google Cloud Console, ajoutez `http://localhost:4200` aux origines
JavaScript autorisées, puis redémarrez l'auth-service après toute modification
du fichier `.env`. La variable d'environnement `GOOGLE_CLIENT_ID` est aussi
acceptée.

Sans cet identifiant, le bouton Google apparaît désactivé et indique comment
l'activer. Les clés générées pour le développement ne doivent pas être utilisées
en production.

## Structure
- `src/app/navbar`  : barre de navigation (responsive, menu burger)
- `src/app/hero`    : titre, boutons, image
- `src/app/stats`   : +50 écoles / +30 filières / 100 %
- `src/app/steps`   : section « Comment ça marche ? »
- `src/app/footer`  : pied de page
- `src/styles.scss` : couleurs et styles globaux (variables CSS)
- `src/assets/hero.jpeg` : image du hero (remplaçable)
