# User stories – Plateforme d'orientation vers les écoles d'ingénieurs

Chaque section = une **liste Trello**, chaque story = une **carte**. Responsables : **A** (auth, catalogue, recommandation) / **B** (questionnaire, coach IA, suivi). Priorités MoSCoW : Must / Should / Could.


## 1. Comptes et accès

### US01 – S'inscrire
En tant que visiteur, je veux créer un compte avec mon email et un mot de passe afin d'accéder aux fonctions personnalisées.

- **Critères d'acceptation** : Email unique et valide ; mot de passe haché ; consentement explicite aux données (loi 09-08) ; message d'erreur clair.
- **Priorité** : Must · **Responsable** : A · **Sprint** : S1-S2 · **Réf.** : RF1

### US02 – Se connecter
En tant qu'utilisateur inscrit, je veux me connecter afin d'accéder à mon espace.

- **Critères d'acceptation** : Jeton JWT d'accès + jeton de rafraîchissement émis ; identifiants invalides refusés ; redirection selon le rôle.
- **Priorité** : Must · **Responsable** : A · **Sprint** : S1-S2 · **Réf.** : RF1

### US03 – Accès protégé par rôle
En tant que système, je veux contrôler l'accès selon le rôle (visiteur, étudiant, admin) afin de protéger les données.

- **Critères d'acceptation** : Contrôle à la Gateway et dans les services ; accès refusé (401/403) sans droit ; routes admin réservées.
- **Priorité** : Must · **Responsable** : A · **Sprint** : S1-S2 · **Réf.** : RNF Sécurité

### US04 – Réinitialiser le mot de passe
En tant qu'utilisateur, je veux réinitialiser mon mot de passe afin de retrouver l'accès à mon compte.

- **Critères d'acceptation** : Lien envoyé par email ; lien à durée limitée ; ancien mot de passe invalidé.
- **Priorité** : Should · **Responsable** : A · **Sprint** : S3-S4 · **Réf.** : RF3


## 2. Catalogue

### US05 – Consulter la liste des écoles
En tant que visiteur, je veux parcourir les écoles d'ingénieurs afin de découvrir l'offre au Maroc.

- **Critères d'acceptation** : Liste paginée publique ; affichage nom, ville, type public/privé, frais.
- **Priorité** : Must · **Responsable** : A · **Sprint** : S3-S4 · **Réf.** : RF5

### US06 – Filtrer les écoles
En tant que visiteur, je veux filtrer par type, ville, filière, frais et niveau d'entrée afin de cibler ma recherche.

- **Critères d'acceptation** : Filtres combinables ; résultats mis à jour ; réponse en moins de 2 s.
- **Priorité** : Must · **Responsable** : A · **Sprint** : S3-S4 · **Réf.** : RF5

### US07 – Voir la fiche d'une école
En tant que visiteur, je veux consulter la fiche détaillée d'une école afin de connaître ses filières, admissions et frais.

- **Critères d'acceptation** : Présentation, filières, modes d'admission, frais, débouchés, contacts, site officiel ; source et date de mise à jour affichées.
- **Priorité** : Must · **Responsable** : A · **Sprint** : S3-S4 · **Réf.** : RF6

### US08 – Voir la fiche d'une filière
En tant que visiteur, je veux consulter la fiche d'une filière afin de comprendre son programme et ses débouchés.

- **Critères d'acceptation** : Programme, durée, débouchés, secteurs d'activité.
- **Priorité** : Must · **Responsable** : A · **Sprint** : S3-S4 · **Réf.** : RF7

### US09 – Comparer des écoles ou filières
En tant que visiteur, je veux comparer jusqu'à 3 éléments côte à côte afin de décider plus facilement.

- **Critères d'acceptation** : Sélection de 2 à 3 éléments ; tableau comparatif ; 4e sélection refusée.
- **Priorité** : Should · **Responsable** : A · **Sprint** : S5-S6 · **Réf.** : RF8


## 3. Profil et questionnaire

### US10 – Gérer mon profil
En tant qu'étudiant, je veux renseigner et modifier mon profil afin d'alimenter mes recommandations.

- **Critères d'acceptation** : Niveau d'études, type de bac, moyenne, ville modifiables ; validation des valeurs.
- **Priorité** : Must · **Responsable** : B · **Sprint** : S3-S4 · **Réf.** : RF2

### US11 – Remplir le questionnaire d'orientation
En tant qu'étudiant, je veux répondre à un questionnaire par sections afin de construire mon profil d'orientation.

- **Critères d'acceptation** : Sections : académique, intérêts, contraintes, objectifs, style d'apprentissage ; champs obligatoires contrôlés ; réponses enregistrées.
- **Priorité** : Must · **Responsable** : B · **Sprint** : S3-S4 · **Réf.** : RF9

### US12 – Sauvegarder et reprendre le questionnaire
En tant qu'étudiant, je veux sauvegarder mes réponses en cours afin de les reprendre plus tard.

- **Critères d'acceptation** : Sauvegarde automatique ou manuelle ; reprise à la dernière section.
- **Priorité** : Should · **Responsable** : B · **Sprint** : S5-S6 · **Réf.** : RF10

### US13 – Modifier mes réponses
En tant qu'étudiant, je veux corriger mes réponses afin d'obtenir des recommandations à jour.

- **Critères d'acceptation** : Réponses modifiables ; recalcul des recommandations après validation.
- **Priorité** : Should · **Responsable** : B · **Sprint** : S5-S6 · **Réf.** : RF11


## 4. Recommandation

### US14 – Obtenir une liste classée de filières
En tant qu'étudiant, je veux voir des filières et écoles classées selon mon profil afin de savoir où candidater.

- **Critères d'acceptation** : Filtrage éliminatoire (niveau, budget, villes, public/privé) puis classement ; calcul déterministe, sans LLM.
- **Priorité** : Must · **Responsable** : A · **Sprint** : S5-S6 · **Réf.** : RF12

### US15 – Comprendre le score de compatibilité
En tant qu'étudiant, je veux voir un score et une explication par critère afin de comprendre chaque recommandation.

- **Critères d'acceptation** : Score affiché ; critères qui correspondent et qui ne correspondent pas listés.
- **Priorité** : Must · **Responsable** : A · **Sprint** : S5-S6 · **Réf.** : RF13

### US16 – Voir conditions d'accès et points d'attention
En tant qu'étudiant, je veux connaître la sélectivité, le budget et les dates limites afin d'anticiper ma candidature.

- **Critères d'acceptation** : Informations liées à chaque recommandation ; mention de vérifier la source officielle.
- **Priorité** : Should · **Responsable** : A · **Sprint** : S5-S6 · **Réf.** : RF14

### US17 – Ajuster les pondérations
En tant qu'étudiant, je veux donner plus d'importance à certains critères (ex. budget) afin de personnaliser le classement.

- **Critères d'acceptation** : Curseurs ou niveaux d'importance ; classement recalculé.
- **Priorité** : Could · **Responsable** : A · **Sprint** : S7-S8 · **Réf.** : RF15


## 5. Coach IA

### US18 – Dialoguer avec le coach en français
En tant qu'étudiant, je veux poser mes questions en langage naturel afin d'être guidé à tout moment.

- **Critères d'acceptation** : Interface de chat ; réponse en streaming ; premier retour rapide.
- **Priorité** : Must · **Responsable** : B · **Sprint** : S5-S6 · **Réf.** : RF16

### US19 – Obtenir des réponses avec sources
En tant qu'étudiant, je veux que le coach cite ses sources afin de vérifier l'information.

- **Critères d'acceptation** : Réponses fondées sur la base de connaissances (RAG) ; sources affichées sous chaque réponse.
- **Priorité** : Must · **Responsable** : B · **Sprint** : S5-S6 · **Réf.** : RF17

### US20 – Coach honnête sur ses limites
En tant qu'étudiant, je veux que le coach dise quand il ne sait pas afin de ne pas être induit en erreur.

- **Critères d'acceptation** : Réponse « je ne sais pas » sans source ; renvoi vers la source officielle ; refus des questions hors sujet.
- **Priorité** : Must · **Responsable** : B · **Sprint** : S5-S6 · **Réf.** : RF21

### US21 – Avertissement aide à la décision
En tant qu'étudiant, je veux être prévenu que la plateforme n'est pas une source officielle afin de vérifier les informations sensibles.

- **Critères d'acceptation** : Avertissement visible dans le chat ; rappel pour dates, frais et conditions.
- **Priorité** : Must · **Responsable** : B · **Sprint** : S5-S6 · **Réf.** : RNF Fiabilité IA

### US22 – Réponses personnalisées
En tant qu'étudiant, je veux que le coach tienne compte de mon profil et de mes recommandations afin d'avoir des conseils adaptés.

- **Critères d'acceptation** : Profil et recommandations injectés dans le contexte ; cohérence avec les scores calculés.
- **Priorité** : Should · **Responsable** : B · **Sprint** : S5-S6 · **Réf.** : RF18

### US23 – Cas d'usage du coach
En tant qu'étudiant, je veux de l'aide pour comparer des écoles, comprendre les admissions et préparer concours et entretiens afin de clarifier mes choix.

- **Critères d'acceptation** : Exemples de questions testés : filières et métiers, comparaison, étapes de candidature, préparation, questions de réflexion.
- **Priorité** : Should · **Responsable** : B · **Sprint** : S5-S6 · **Réf.** : RF19

### US24 – Historique des conversations
En tant qu'étudiant, je veux consulter et supprimer mes conversations afin de garder le contrôle de mes données.

- **Critères d'acceptation** : Liste des sessions ; suppression définitive.
- **Priorité** : Should · **Responsable** : B · **Sprint** : S7-S8 · **Réf.** : RF20

### US25 – Limiter l'abus du chatbot
En tant que système, je veux limiter le débit des requêtes au coach afin de maîtriser les coûts et les abus.

- **Critères d'acceptation** : Limite par utilisateur ; message clair en cas de dépassement.
- **Priorité** : Should · **Responsable** : A · **Sprint** : S5-S6 · **Réf.** : RNF Sécurité


## 6. Suivi de candidature

### US26 – Ajouter des favoris
En tant qu'étudiant, je veux mettre des écoles et filières en favoris afin de suivre mes choix.

- **Critères d'acceptation** : Ajout et retrait en un clic ; liste des favoris avec statut de candidature.
- **Priorité** : Should · **Responsable** : B · **Sprint** : S7-S8 · **Réf.** : RF22

### US27 – Consulter le calendrier des échéances
En tant qu'étudiant, je veux voir les dates limites d'inscription, de concours et de tests afin de ne rien manquer.

- **Critères d'acceptation** : Dates triées ; liées aux favoris.
- **Priorité** : Could · **Responsable** : B · **Sprint** : S7-S8 · **Réf.** : RF23

### US28 – Checklist des documents
En tant qu'étudiant, je veux une checklist par école afin de préparer mon dossier.

- **Critères d'acceptation** : Documents listés ; case à cocher persistée.
- **Priorité** : Could · **Responsable** : B · **Sprint** : S7-S8 · **Réf.** : RF24

### US29 – Recevoir des rappels
En tant qu'étudiant, je veux être notifié avant les dates limites afin de respecter les échéances.

- **Critères d'acceptation** : Notification dans l'application et par email ; évolution après la V1.
- **Priorité** : Could · **Responsable** : B · **Sprint** : Après V1 · **Réf.** : RF25


## 7. Back-office

### US30 – Gérer écoles, filières et admissions
En tant qu'administrateur, je veux créer, modifier et supprimer les écoles, filières et conditions d'admission afin de maintenir le catalogue.

- **Critères d'acceptation** : CRUD complet ; source et date de mise à jour obligatoires.
- **Priorité** : Must · **Responsable** : A · **Sprint** : S3-S4 · **Réf.** : RF26

### US31 – Alimenter la base de connaissances du coach
En tant qu'administrateur, je veux importer et réindexer des documents afin que le coach s'appuie sur des données à jour.

- **Critères d'acceptation** : Import de documents ; réindexation lancée ; version et date d'indexation enregistrées.
- **Priorité** : Must · **Responsable** : B · **Sprint** : S5-S6 · **Réf.** : RF28

### US32 – Gérer le questionnaire
En tant qu'administrateur, je veux modifier les questions et leurs pondérations afin d'améliorer les recommandations.

- **Critères d'acceptation** : Questions et pondérations modifiables sans redéploiement.
- **Priorité** : Should · **Responsable** : B · **Sprint** : S7-S8 · **Réf.** : RF27

### US33 – Gérer utilisateurs et rôles
En tant qu'administrateur, je veux gérer les comptes et les rôles afin de contrôler l'accès.

- **Critères d'acceptation** : Liste des utilisateurs ; changement de rôle ; accès réservé à l'admin.
- **Priorité** : Should · **Responsable** : A · **Sprint** : S7-S8 · **Réf.** : RF30

### US34 – Consulter les statistiques
En tant qu'administrateur, je veux un tableau de bord afin de suivre l'usage de la plateforme.

- **Critères d'acceptation** : Utilisateurs, questionnaires complétés, filières les plus recommandées, questions fréquentes ; données anonymisées.
- **Priorité** : Could · **Responsable** : B · **Sprint** : S7-S8 · **Réf.** : RF29


## 8. Infrastructure et qualité


### US35 – Documentation d'API OpenAPI
En tant que développeur, je veux des contrats d'API documentés afin de brancher front et services.

- **Critères d'acceptation** : Swagger accessible par service ; contrats figés en S1-S2.
- **Priorité** : Should · **Responsable** : A+B · **Sprint** : S1-S2 · **Réf.** : RNF Maintenabilité

### US36 – Évaluation du coach
En tant qu'équipe, je veux tester le coach sur des questions de référence afin de mesurer sa fiabilité.

- **Critères d'acceptation** : Jeu de questions : exactitude, ancrage sur sources, refus hors périmètre.
- **Priorité** : Should · **Responsable** : B · **Sprint** : S7-S8 · **Réf.** : Tests

### US37 – Tests de bout en bout
En tant qu'équipe, je veux tester les parcours clés afin de valider la V1.

- **Critères d'acceptation** : Parcours : inscription, questionnaire, recommandations, coach.
- **Priorité** : Should · **Responsable** : A+B · **Sprint** : S7-S8 · **Réf.** : Tests

### US38 – Supervision
En tant qu'équipe, je veux des journaux et métriques afin de surveiller les services.

- **Critères d'acceptation** : Prometheus et Grafana ; journaux centralisés.
- **Priorité** : Could · **Responsable** : B · **Sprint** : S7-S8 · **Réf.** : RNF Observabilité


### US39 – Saisie des écoles et filières
En tant qu'équipe, je veux un jeu de données initial sourcé afin d'alimenter le catalogue et le coach.

- **Critères d'acceptation** : Échantillon d'écoles publiques et privées ; source et date pour chaque information.
- **Priorité** : Must · **Responsable** : A+B · **Sprint** : S3-S6 · **Réf.** : Données

### US40 – Rédaction du rapport
En tant qu'équipe, je veux rédiger le rapport au fil du projet afin de ne pas tout faire à la fin.

- **Critères d'acceptation** : Chapitres 3 et 4 (conception, réalisation) ; relecture croisée.
- **Priorité** : Must · **Responsable** : A+B · **Sprint** : S5-S8 · **Réf.** : Livrable

### US41 – Documentation et démonstration
En tant qu'équipe, je veux un guide utilisateur et une démo afin de présenter le projet.

- **Critères d'acceptation** : Guide étudiant/admin ; README par service ; scénario de démo.
- **Priorité** : Should · **Responsable** : A+B · **Sprint** : S7-S8 · **Réf.** : Livrable
