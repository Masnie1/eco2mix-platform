CREATE DATABASE IF NOT EXISTS eco2mix
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE eco2mix;

-- ---------------------------------------------------------------------
-- Referentiel region
-- Alimente par un job dedie (job-referentiel), avant le job de faits.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS region (
    code_insee   CHAR(2)       NOT NULL,
    libelle      VARCHAR(100)  NOT NULL,
    PRIMARY KEY (code_insee)
) ENGINE = InnoDB;


-- ---------------------------------------------------------------------
-- Faits : consommation et production par region, pas de 30 minutes
--
-- horodatage_utc : instant en UTC. On NE stocke PAS le couple
--   (date locale, heure locale) comme cle : le changement d'heure
--   produit deux 02:30 locales identiques pour une meme region.
--
-- Toutes les filieres sont NULLABLE : une valeur absente signifie
--   "cette filiere n'existe pas dans cette region" ou "la mesure
--   n'etait pas encore collectee a cette date". Ce n'est pas une erreur.
--
-- pompage peut etre NEGATIF (energie consommee pour le pompage).
--   Pas de contrainte de positivite globale.
--
-- Pas de FOREIGN KEY vers region : une violation de FK ferait echouer
--   tout le chunk. La verification du code region se fait dans le
--   processor, et la ligne fautive part en table de rejet.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS conso_regionale (
    id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    code_insee       CHAR(2)      NOT NULL,
    horodatage_utc   DATETIME     NOT NULL,
    nature           VARCHAR(30)  NULL,
    consommation     INT          NOT NULL,
    thermique        INT          NULL,
    nucleaire        INT          NULL,
    eolien           INT          NULL,
    solaire          INT          NULL,
    hydraulique      INT          NULL,
    pompage          INT          NULL,
    bioenergies      INT          NULL,
    ech_physiques    INT          NULL,

    -- tracabilite : d'ou vient la ligne, et par quelle execution
    fichier_source   VARCHAR(255) NULL,
    job_execution_id BIGINT       NULL,
    cree_le          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),

    -- Idempotence : rejouer le meme fichier ne duplique rien.
    -- C'est aussi le principal cout d'insertion, a mesurer au Lot 2.
    UNIQUE KEY uk_region_horodatage (code_insee, horodatage_utc),

    -- Requetes d'agregation de l'API : filtre temporel puis groupement.
    KEY idx_horodatage (horodatage_utc),
    KEY idx_job_execution (job_execution_id)
) ENGINE = InnoDB;


-- ---------------------------------------------------------------------
-- Lignes rejetees
-- Une ligne invalide n'arrete pas le job : elle atterrit ici avec son
-- contenu brut et le motif, pour analyse et rejeu manuel.
-- contenu_brut est volontairement en TEXT : on garde la ligne telle
-- qu'elle etait dans le fichier, sans tentative de parsing.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS ligne_rejetee (
    id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    job_execution_id BIGINT       NULL,
    fichier_source   VARCHAR(255) NULL,
    numero_ligne     INT          NULL,
    contenu_brut     TEXT         NOT NULL,
    motif            VARCHAR(255) NOT NULL,
    champ_en_cause   VARCHAR(50)  NULL,
    rejete_le        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_rejet_job (job_execution_id),
    KEY idx_rejet_motif (motif)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Lignes couple CODE_INSEE et libellé de la région
-- Ces données servirons à faire le lien entre un code Insee et la
-- pour l'affichage en front
-- ---------------------------------------------------------------------

INSERT IGNORE INTO region (code_insee, libelle) VALUES
  ('11', 'Île-de-France'), ('24', 'Centre-Val de Loire'),
  ('27', 'Bourgogne-Franche-Comté'), ('28', 'Normandie'),
  ('32', 'Hauts-de-France'), ('44', 'Grand Est'),
  ('52', 'Pays de la Loire'), ('53', 'Bretagne'),
  ('75', 'Nouvelle-Aquitaine'), ('76', 'Occitanie'),
  ('84', 'Auvergne-Rhône-Alpes'), ('93', 'Provence-Alpes-Côte d''Azur');