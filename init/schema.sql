CREATE DATABASE IF NOT EXISTS eco2mix
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE eco2mix;

-- ---------------------------------------------------------------------
-- Referentiel des regions
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS region (
    insee_code  CHAR(2)       NOT NULL,
    name        VARCHAR(100)  NOT NULL,
    PRIMARY KEY (insee_code)
) ENGINE = InnoDB;


-- ---------------------------------------------------------------------
-- Faits : consommation et production par region, pas de 30 minutes
--
-- measured_at_utc : instant en UTC. On NE stocke PAS le couple
--   (date locale, heure locale) comme cle : le changement d'heure
--   produit deux 02:30 locales identiques pour une meme region.
--
-- Toutes les filieres sont NULLABLE : une valeur absente signifie
--   "cette filiere n'existe pas dans cette region" ou "la mesure
--   n'etait pas encore collectee a cette date". Ce n'est pas une erreur.
--
-- pumping peut etre NEGATIF (energie consommee pour le pompage).
--
-- Pas de FOREIGN KEY vers region : une violation de FK ferait echouer
--   tout le chunk. La verification du code region se fait dans le
--   processor, et la ligne fautive part en table de rejet.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS regional_consumption (
    id                  BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    insee_code          CHAR(2)      NOT NULL,
    measured_at_utc     DATETIME     NOT NULL,
    data_status         VARCHAR(30)  NULL,
    consumption         INT          NOT NULL,
    thermal             INT          NULL,
    nuclear             INT          NULL,
    wind                INT          NULL,
    solar               INT          NULL,
    hydro               INT          NULL,
    pumping             INT          NULL,
    bioenergy           INT          NULL,
    physical_exchanges  INT          NULL,

    -- tracabilite : d'ou vient la ligne, et par quelle execution
    source_file         VARCHAR(255) NULL,
    job_execution_id    BIGINT       NULL,
    created_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),

    -- Idempotence : rejouer le meme fichier ne duplique rien.
    UNIQUE KEY uk_region_measured_at (insee_code, measured_at_utc),

    -- Requetes d'agregation de l'API : filtre temporel puis groupement.
    KEY idx_measured_at (measured_at_utc),
    KEY idx_job_execution (job_execution_id)
) ENGINE = InnoDB;


-- ---------------------------------------------------------------------
-- Lignes rejetees
-- Une ligne invalide n'arrete pas le job : elle atterrit ici avec son
-- contenu brut et le motif, pour analyse et rejeu manuel.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS rejected_line (
    id                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    job_execution_id  BIGINT       NULL,
    source_file       VARCHAR(255) NULL,
    line_number       INT          NULL,
    raw_content       TEXT         NOT NULL,
    reason            VARCHAR(255) NOT NULL,
    field_name        VARCHAR(50)  NULL,
    rejected_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_rejected_job (job_execution_id),
    KEY idx_rejected_reason (reason)
) ENGINE = InnoDB;


-- ---------------------------------------------------------------------
-- Codes INSEE et noms des regions (12 regions, pas la Corse : reseau non gere par RTE)
-- ---------------------------------------------------------------------
INSERT IGNORE INTO region (insee_code, name) VALUES
  ('11', 'Île-de-France'), ('24', 'Centre-Val de Loire'),
  ('27', 'Bourgogne-Franche-Comté'), ('28', 'Normandie'),
  ('32', 'Hauts-de-France'), ('44', 'Grand Est'),
  ('52', 'Pays de la Loire'), ('53', 'Bretagne'),
  ('75', 'Nouvelle-Aquitaine'), ('76', 'Occitanie'),
  ('84', 'Auvergne-Rhône-Alpes'), ('93', 'Provence-Alpes-Côte d''Azur');