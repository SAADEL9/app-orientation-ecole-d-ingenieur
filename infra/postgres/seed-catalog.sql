-- =============================================================================
-- Jeu de données de DÉMONSTRATION pour catalog-service (RF6 à RF10).
--
-- ATTENTION : toutes les écoles, filières et formations de ce fichier sont
-- FICTIVES. Elles ne décrivent aucune école réelle et ne servent qu'à tester
-- les endpoints (filtres, fiches détaillées, comparaison).
--
-- Prérequis : le schéma doit déjà exister. Démarrez une fois catalog-service
-- (spring.jpa.hibernate.ddl-auto=update crée les cinq tables), puis exécutez :
--
--   docker compose exec -T postgres psql -U catalog -d catalog_db \
--       < infra/postgres/seed-catalog.sql
--
-- Le script est idempotent : il vide les tables du catalogue puis les recharge
-- avec des identifiants fixes (1 à 5 pour les écoles, etc.).
--
-- Contenu : 5 écoles fictives (3 publiques / 2 privées, 4 villes, frais de 0 à
-- 60 000), 9 filières, 10 formations, 8 critères et 21 matières clés. Cas
-- couverts : filtrer par statut/ville/filière/frais/niveau, ouvrir une fiche,
-- comparer 2 ou 3 écoles/filières, et vérifier l'absence de doublons (une
-- filière porte deux formations de niveau « Cycle ingénieur »).
-- =============================================================================

SET client_encoding = 'UTF8';

BEGIN;

TRUNCATE TABLE critere_matiere_cle, critere_admission, formation, filiere, ecole_ingenieur
    RESTART IDENTITY CASCADE;

-- ---------------------------------------------------------------------------
-- Écoles (5) : statuts, villes et frais variés pour exercer les filtres RF7.
-- ---------------------------------------------------------------------------
INSERT INTO ecole_ingenieur (id, nom, statut, ville, type_concours, frais_scolaire) VALUES
    (1, 'École fictive Atlas', 'PRIVE', 'Casablanca', 'Concours', 45000),
    (2, 'Institut fictif Al-Andalus', 'PUBLIC', 'Rabat', 'Concours', 0),
    (3, 'Institut fictif Saïdia', 'PUBLIC', 'Fès', 'Dossier', 3000),
    (4, 'École fictive des Sciences Appliquées', 'PRIVE', 'Marrakech', 'Concours', 60000),
    (5, 'Centre fictif Oujda', 'PUBLIC', 'Oujda', 'Dossier', 2000);

-- ---------------------------------------------------------------------------
-- Filières (9) : « Génie informatique » existe dans trois écoles pour tester
-- le filtre par filière, le dédoublonnage et la comparaison.
-- ---------------------------------------------------------------------------
INSERT INTO filiere (id, nom, ecole_id) VALUES
    (1, 'Génie informatique', 1),
    (2, 'Génie civil', 1),
    (3, 'Génie électrique', 2),
    (4, 'Génie informatique', 3),
    (5, 'Génie industriel', 3),
    (6, 'Génie informatique', 4),
    (7, 'Génie biomédical', 4),
    (8, 'Génie civil', 5),
    (9, 'Génie mécanique', 5);

-- ---------------------------------------------------------------------------
-- Formations (10) : la filière 4 porte deux formations de niveau « Cycle
-- ingénieur » pour vérifier l'absence de doublons dans les pages.
-- ---------------------------------------------------------------------------
INSERT INTO formation (id, nom, niveau, duree, description, filiere_id) VALUES
    (1,  'Cycle ingénieur', 'Cycle ingénieur', 5, 'Formation d''ingénieur en informatique', 1),
    (2,  'Cycle préparatoire', 'Cycle préparatoire', 2, 'Tronc commun scientifique', 2),
    (3,  'Cycle ingénieur', 'Cycle ingénieur', 5, 'Formation d''ingénieur en génie électrique', 3),
    (4,  'Cycle ingénieur', 'Cycle ingénieur', 5, 'Formation d''ingénieur en informatique', 4),
    (5,  'Cycle ingénieur en alternance', 'Cycle ingénieur', 5, 'Formation d''ingénieur en alternance', 4),
    (6,  'Cycle ingénieur', 'Cycle ingénieur', 5, 'Formation d''ingénieur en génie industriel', 5),
    (7,  'Cycle ingénieur', 'Cycle ingénieur', 5, 'Formation d''ingénieur en informatique', 6),
    (8,  'Cycle ingénieur', 'Cycle ingénieur', 5, 'Formation d''ingénieur biomédical', 7),
    (9,  'Cycle préparatoire', 'Cycle préparatoire', 2, 'Tronc commun scientifique', 8),
    (10, 'Cycle ingénieur', 'Cycle ingénieur', 5, 'Formation d''ingénieur en génie mécanique', 9);

-- ---------------------------------------------------------------------------
-- Critères d'admission (8) et matières clés.
-- ---------------------------------------------------------------------------
INSERT INTO critere_admission (id, formation_id, moyenne_min) VALUES
    (1, 1,  13.5),
    (2, 3,  14.0),
    (3, 4,  12.0),
    (4, 5,  12.0),
    (5, 6,  12.5),
    (6, 7,  15.0),
    (7, 8,  14.5),
    (8, 10, 12.0);

INSERT INTO critere_matiere_cle (critere_admission_id, matiere) VALUES
    (1, 'Mathématiques'),
    (1, 'Physique'),
    (2, 'Mathématiques'),
    (2, 'Physique'),
    (2, 'Chimie'),
    (3, 'Mathématiques'),
    (3, 'Informatique'),
    (4, 'Mathématiques'),
    (4, 'Informatique'),
    (4, 'Anglais'),
    (5, 'Mathématiques'),
    (5, 'Physique'),
    (6, 'Mathématiques'),
    (6, 'Informatique'),
    (6, 'Physique'),
    (7, 'Mathématiques'),
    (7, 'Physique'),
    (7, 'Sciences de la vie'),
    (8, 'Mathématiques'),
    (8, 'Physique'),
    (8, 'Technologie');

-- ---------------------------------------------------------------------------
-- Resynchronisation des séquences après insertion d'identifiants explicites :
-- les prochaines créations via JPA ne doivent pas entrer en collision.
-- ---------------------------------------------------------------------------
SELECT setval(pg_get_serial_sequence('ecole_ingenieur', 'id'),
              (SELECT max(id) FROM ecole_ingenieur));
SELECT setval(pg_get_serial_sequence('filiere', 'id'),
              (SELECT max(id) FROM filiere));
SELECT setval(pg_get_serial_sequence('formation', 'id'),
              (SELECT max(id) FROM formation));
SELECT setval(pg_get_serial_sequence('critere_admission', 'id'),
              (SELECT max(id) FROM critere_admission));

COMMIT;
