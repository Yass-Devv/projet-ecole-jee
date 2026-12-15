-- =============================================================================
--  Migration d'une base `ecole` existante (version 1) vers la version 2,
--  SANS perte de donnees. A executer une seule fois.
--  Pour repartir d'une base neuve, utiliser plutot ecole.sql.
-- =============================================================================
USE `ecole`;
SET NAMES utf8mb4;

ALTER TABLE `chambre`
  ADD COLUMN `capacite` int NOT NULL DEFAULT 1 COMMENT 'Nombre de places',
  ADD CONSTRAINT `chambre_capacite_ck` CHECK (`capacite` >= 1);

ALTER TABLE `uv`
  ADD COLUMN `intitule` varchar(150) DEFAULT NULL COMMENT 'Intitulé de l''uv',
  ADD COLUMN `credits` int NOT NULL DEFAULT 0 COMMENT 'Nombre de crédits',
  ADD COLUMN `capacite` int NOT NULL DEFAULT 30 COMMENT 'Nombre maximal d''inscrits',
  ADD CONSTRAINT `uv_capacite_ck` CHECK (`capacite` >= 1);

-- l'occupation des chambres est desormais portee par eleve.no
UPDATE `eleve` e JOIN `chambre` c ON c.`num` = e.`num` SET e.`no` = c.`no` WHERE e.`no` IS NULL;
UPDATE `chambre` c
  JOIN (SELECT `no`, COUNT(*) AS nb, MIN(`num`) AS premier FROM `eleve` WHERE `no` IS NOT NULL GROUP BY `no`) o
    ON o.`no` = c.`no`
  SET c.`capacite` = GREATEST(c.`capacite`, o.nb), c.`num` = COALESCE(c.`num`, o.premier);

CREATE TABLE `emprunt` (
  `id` int NOT NULL AUTO_INCREMENT,
  `cote` varchar(100) NOT NULL COMMENT 'Livre emprunté',
  `num` varchar(100) NOT NULL COMMENT 'Élève emprunteur',
  `date_emprunt` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `date_retour` datetime DEFAULT NULL COMMENT 'NULL tant que le livre n''est pas rendu',
  PRIMARY KEY (`id`),
  KEY `emprunt_index_livre` (`cote`),
  KEY `emprunt_index_eleve` (`num`),
  CONSTRAINT `emprunt_fk1` FOREIGN KEY (`cote`) REFERENCES `livre` (`cote`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `emprunt_fk2` FOREIGN KEY (`num`) REFERENCES `eleve` (`num`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COMMENT='Historique des emprunts de livres';

INSERT INTO `emprunt` (`cote`, `num`, `date_emprunt`)
  SELECT `cote`, `num`, COALESCE(`datepret`, NOW()) FROM `livre` WHERE `num` IS NOT NULL;

CREATE TABLE `utilisateur` (
  `id` int NOT NULL AUTO_INCREMENT,
  `login` varchar(50) NOT NULL,
  `mot_de_passe` varchar(255) NOT NULL COMMENT 'Empreinte PBKDF2, jamais le mot de passe en clair',
  `role` enum('ADMIN','USER') NOT NULL DEFAULT 'USER',
  `date_creation` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `utilisateur_login_uk` (`login`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COMMENT='Comptes des utilisateurs de l''application';

-- Comptes de demonstration (a changer en production) : admin / Admin2026! et eleve / Eleve2026!
INSERT INTO `utilisateur` (`login`, `mot_de_passe`, `role`) VALUES
  ('admin', '120000:52GTQ3OBy8GjEypLPbp4dw==:vRZk68jOQP2Wf5qq5tVCD3sLyFrEorwKZnT4Tm8w//U=', 'ADMIN'),
  ('eleve', '120000:o+XBiB6/8PiKFM79V8M4DQ==:EXGjCEGA23h+/HGFgRWLjOZYR9Lbgf8GqNST5UCLeKc=', 'USER');

-- regles de suppression en cascade
ALTER TABLE `chambre` DROP FOREIGN KEY `chambre_fk1`;
ALTER TABLE `chambre` ADD CONSTRAINT `chambre_fk1` FOREIGN KEY (`num`) REFERENCES `eleve` (`num`) ON DELETE SET NULL ON UPDATE CASCADE;
ALTER TABLE `eleve` DROP FOREIGN KEY `Eleve_fk1`;
ALTER TABLE `eleve` ADD CONSTRAINT `Eleve_fk1` FOREIGN KEY (`no`) REFERENCES `chambre` (`no`) ON DELETE SET NULL ON UPDATE CASCADE;
ALTER TABLE `livre` DROP FOREIGN KEY `livre_fk1`;
ALTER TABLE `livre` ADD CONSTRAINT `livre_fk1` FOREIGN KEY (`num`) REFERENCES `eleve` (`num`) ON DELETE SET NULL ON UPDATE CASCADE;
ALTER TABLE `inscrit` DROP FOREIGN KEY `inscrit_fk1`, DROP FOREIGN KEY `inscrit_fk2`;
ALTER TABLE `inscrit`
  ADD CONSTRAINT `inscrit_fk1` FOREIGN KEY (`num`) REFERENCES `eleve` (`num`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `inscrit_fk2` FOREIGN KEY (`code`) REFERENCES `uv` (`code`) ON DELETE CASCADE ON UPDATE CASCADE;
