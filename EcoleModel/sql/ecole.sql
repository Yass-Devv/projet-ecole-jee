-- =============================================================================
--  Base de donnees ECOLE - schema complet + jeu de donnees de test minimal
--  Cible : MySQL 5.7 / 8.0 (MAMP, port 8889) - import via phpMyAdmin ou :
--    /Applications/MAMP/Library/bin/mysql80/bin/mysql -uroot -proot -h127.0.0.1 -P8889 < ecole.sql
--
--  ATTENTION : le script SUPPRIME puis RECREE les 5 tables de la base `ecole`
--  (toutes les donnees existantes de ces tables sont perdues).
--
--  Modele :
--    eleve   (num PK, no -> chambre.no)
--    chambre (no PK,  num -> eleve.num)        [reference circulaire avec eleve]
--    livre   (cote PK, num -> eleve.num)
--    uv      (code PK)
--    inscrit (code -> uv.code, num -> eleve.num, PK (code, num))
--  Toutes les cles etrangeres : ON DELETE NO ACTION (suppression bloquee si
--  la ligne est referencee, erreur MySQL 1451) / ON UPDATE CASCADE.
-- =============================================================================

CREATE DATABASE IF NOT EXISTS `ecole` DEFAULT CHARACTER SET utf8mb4;
USE `ecole`;

SET NAMES utf8mb4;
-- la reference circulaire eleve <-> chambre impose de desactiver les controles
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `inscrit`;
DROP TABLE IF EXISTS `livre`;
DROP TABLE IF EXISTS `uv`;
DROP TABLE IF EXISTS `eleve`;
DROP TABLE IF EXISTS `chambre`;

-- -----------------------------------------------------------------------------
-- Table chambre
-- -----------------------------------------------------------------------------
CREATE TABLE `chambre` (
  `no` int NOT NULL COMMENT 'Numéro identifiant de la chambre de l''élève',
  `num` varchar(100) DEFAULT NULL COMMENT 'Numéro identifiant de l''élève',
  `prix` float NOT NULL COMMENT 'Prix de location de la chambre',
  PRIMARY KEY (`no`),
  KEY `Chambre_index_Eleve` (`num`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COMMENT='Table des chambres éventuellement associées aux élèves.';

-- -----------------------------------------------------------------------------
-- Table eleve
-- -----------------------------------------------------------------------------
CREATE TABLE `eleve` (
  `num` varchar(100) NOT NULL COMMENT 'Numéro identifiant l''elève',
  `no` int DEFAULT NULL COMMENT 'Numéro de la chambre de l''élève',
  `nom` varchar(50) DEFAULT NULL COMMENT 'Nom de l''élève',
  `age` tinyint DEFAULT NULL COMMENT 'Age de l''élève',
  `adresse` varchar(200) DEFAULT NULL COMMENT 'Adresse de l''élève',
  PRIMARY KEY (`num`),
  KEY `Eleve_index_Chambre` (`no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COMMENT='Table contenant l''ensemble des élèves';

-- -----------------------------------------------------------------------------
-- Table livre
-- -----------------------------------------------------------------------------
CREATE TABLE `livre` (
  `cote` varchar(100) NOT NULL COMMENT 'Numéro identifiant du livre',
  `num` varchar(100) DEFAULT NULL COMMENT 'Numéro identifiant de l''élève qui a emprunté le livre',
  `titre` varchar(100) NOT NULL COMMENT 'Titre du livre',
  `datepret` datetime DEFAULT NULL COMMENT 'Date et heure du pret du livre par l''élève',
  PRIMARY KEY (`cote`),
  KEY `Livre_index_Eleve` (`num`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COMMENT='Table contenant les livres éventuellement associés aux élèves.';

-- -----------------------------------------------------------------------------
-- Table uv
-- -----------------------------------------------------------------------------
CREATE TABLE `uv` (
  `code` varchar(100) NOT NULL COMMENT 'Id Code de l''uv',
  `nbh` tinyint NOT NULL COMMENT 'Nombre d''heure de cour',
  `coord` varchar(255) DEFAULT NULL COMMENT 'COORD',
  PRIMARY KEY (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COMMENT='Table des unités de valeurs ou d''enseignement';

-- -----------------------------------------------------------------------------
-- Table inscrit
-- -----------------------------------------------------------------------------
CREATE TABLE `inscrit` (
  `code` varchar(100) NOT NULL COMMENT 'Id Code de l''uv',
  `num` varchar(100) NOT NULL COMMENT 'Numéro identifiant de l''élève',
  `note` float DEFAULT NULL COMMENT 'Note accordée à un élève sur une matière ou UV',
  PRIMARY KEY (`code`,`num`),
  KEY `inscrit_index_Eleve` (`num`),
  KEY `inscrit_index_Uv` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COMMENT='Table recapitulant les élèves inscrit aux différents UV';

-- -----------------------------------------------------------------------------
-- Cles etrangeres (ajoutees apres creation a cause de la reference circulaire)
-- -----------------------------------------------------------------------------
ALTER TABLE `chambre`
  ADD CONSTRAINT `chambre_fk1` FOREIGN KEY (`num`) REFERENCES `eleve` (`num`) ON UPDATE CASCADE;

ALTER TABLE `eleve`
  ADD CONSTRAINT `Eleve_fk1` FOREIGN KEY (`no`) REFERENCES `chambre` (`no`) ON UPDATE CASCADE;

ALTER TABLE `livre`
  ADD CONSTRAINT `livre_fk1` FOREIGN KEY (`num`) REFERENCES `eleve` (`num`) ON UPDATE CASCADE;

ALTER TABLE `inscrit`
  ADD CONSTRAINT `inscrit_fk1` FOREIGN KEY (`num`) REFERENCES `eleve` (`num`) ON UPDATE CASCADE,
  ADD CONSTRAINT `inscrit_fk2` FOREIGN KEY (`code`) REFERENCES `uv` (`code`) ON UPDATE CASCADE;

-- =============================================================================
-- Jeu de donnees de test minimal
-- =============================================================================

INSERT INTO `chambre` (`no`, `num`, `prix`) VALUES
  (1, 'MARTIN001', 350.25),
  (2, NULL, 400.55),
  (3, NULL, 350.25),
  (4, NULL, 400.55),
  (5, NULL, 250.45),
  (6, NULL, 150.75),
  (7, NULL, 200.25);

INSERT INTO `eleve` (`num`, `no`, `nom`, `age`, `adresse`) VALUES
  ('MARTIN001', 1, 'MARTIN Max', 40, '1 Rue des Exemples 75000 Paris'),
  ('BERNARD002', NULL, 'BERNARD Hugo', 30, '2 Rue des Exemples 78000 Versailles'),
  ('PETIT003', NULL, 'PETIT Chloé', 30, '3 Rue des Exemples 75000 Paris'),
  ('DURAND004', NULL, 'DURAND Paul', 52, '4 Rue des Exemples 75000 Paris'),
  ('LEROY005', NULL, 'LEROY Diogène', 50, '5 Rue des Exemples 78300 Poissy');

INSERT INTO `livre` (`cote`, `num`, `titre`, `datepret`) VALUES
  ('ISBN10000', NULL, 'Un vase d''honneur', NULL),
  ('ISBN10001', 'PETIT003', 'Seul au monde', '2026-11-15 10:30:00'),
  ('ISBN10002', NULL, 'Meutre à la maison blanche', NULL),
  ('ISBN10003', NULL, 'Double Impact', NULL);

INSERT INTO `uv` (`code`, `nbh`, `coord`) VALUES
  ('JAVA_Grp1', 30, 'Mme Moreau'),
  ('maths_info_Grp1', 26, 'M. Simon'),
  ('Web_Service_Grp1', 10, 'M. Laurent');

INSERT INTO `inscrit` (`code`, `num`, `note`) VALUES
  ('JAVA_Grp1', 'MARTIN001', 14.5),
  ('JAVA_Grp1', 'BERNARD002', NULL),
  ('maths_info_Grp1', 'PETIT003', 12);

SET FOREIGN_KEY_CHECKS = 1;
