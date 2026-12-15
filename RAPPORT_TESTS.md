# Rapport de tests — Projet École (JEE, MVC 2)

*Rendu du 15 décembre 2026 — campagne exécutée le 8 décembre 2026.*

## 1. Synthèse

| Périmètre | Suites | Tests | Réussis | Échecs | Base requise |
|---|---|---:|---:|---:|---|
| `EcoleModel` — DAO (JUnit 5) | 5 | 57 | 57 | 0 | Oui (MAMP) |
| `EcoleInterface` — Métier & Contrôleur (JUnit 5) | 2 | 86 | 86 | 0 | **Non** |
| **Total automatisé** | **7** | **143** | **143** | **0** | |
| Recette web de bout en bout (Tomcat 9 + MAMP) | 1 scénario | 29 actions / 61 requêtes | 61 | 0 | Oui |
| Tests console historiques (`*Test.java` avec `main`) | 5 | 58 vérifications | 58 | 0 | Oui |

**Environnement d'exécution** : Java 17 (`--release 17`, compilateur Eclipse ECJ 3.46), JUnit Jupiter 5.14.4 / Platform 1.14.4, Apache Tomcat 9.0.100, MySQL 8.0.46 (MAMP, port 8889), Connector/J 5.1.7.

**Compilation** : `EcoleModel` (src + test) et `EcoleInterface` (src + test) compilés avec ECJ : **0 erreur, 0 avertissement**. JavaDoc de `EcoleModel` validée par `javadoc -Xdoclint:all` : 0 avertissement.

**Absence de pollution** : le contenu des 5 tables est comparé avant et après chaque campagne (JUnit modèle, tests console, recette web). Il est identique : chaque test supprime ses propres données.

## 2. Tests de la couche Modèle — `EcoleModel` (57 tests)

### 2.1 Stratégie

- Ce sont des **tests d'intégration** sur la vraie base MAMP : ils valident les requêtes SQL, les contraintes réelles (InnoDB) et la traduction des erreurs MySQL en codes `CodeResponse`.
- **Isolation** : chaque test crée ses propres données dans `@BeforeEach`, avec des clés réservées (préfixe `JU_`, chambres 99xx) qui ne peuvent pas entrer en collision avec les données réelles. `@AfterEach` les supprime dans l'ordre imposé par les clés étrangères (on libère la chambre, puis on supprime les livres et les inscriptions, puis les élèves, puis les chambres).
- Chaque lecture est vérifiée **à la fois** sur `codeResponse` et sur le contenu du Wrapper : objet non `null` si 1, objet `null` ou liste **vide non nulle** si 0.

### 2.2 Couverture par catégorie

| Catégorie | Eleve | Chambre | Livre | Uv | Inscrit | Total |
|---|---:|---:|---:|---:|---:|---:|
| Lecture nominale (`SUCCES`) | 5 | 4 | 3 | 3 | 3 | 18 |
| Introuvable (`AUCUN_RESULTAT`, liste vide) | 1 | 1 | 1 | 1 | 1 | 5 |
| Écriture nominale (ajout, mise à jour, suppression) | 4 | 3 | 2 | 3 | 2 | 14 |
| Doublon de clé (`DOUBLON = -3`, MySQL 1062) | 1 | 1 | 1 | 1 | 1 | 5 |
| Clé étrangère (`CONTRAINTE_FK = -4`, MySQL 1451/1452) | 4 | 3 | 3 | 1 | 3 | 14 |
| Erreur SQL (`ERREUR_SQL = -1`) | – | – | – | 1 | – | 1 |
| **Total** | **15** | **12** | **10** | **10** | **10** | **57** |

> Certains tests vérifient plusieurs aspects à la fois (par exemple `updateNumEleve` : renommage nominal **et** doublon). Ils sont classés selon leur objectif principal.

### 2.3 Cas de doublons testés (`-3`)

| DAO | Scénario | Vérification complémentaire |
|---|---|---|
| `EleveDao.setEleve` | numéro d'élève existant | l'élève d'origine n'est pas modifié |
| `EleveDao.updateNumEleve` | renommage vers un numéro existant | — |
| `ChambreDao.setChambre` | numéro de chambre existant | le prix d'origine n'est pas modifié |
| `LivreDao.setLivre` | cote existante | le titre d'origine n'est pas modifié |
| `UvDao.setUv` | code existant | le nombre d'heures d'origine n'est pas modifié |
| `InscritDao.setInscrit` | couple (UV, élève) déjà inscrit | la note d'origine (NULL) n'est pas modifiée |

### 2.4 Cas de clés étrangères testés (`-4`)

| Type | Scénario | Code MySQL |
|---|---|---|
| Suppression d'un parent référencé | élève emprunteur d'un livre | 1451 |
| | élève inscrit à une UV | 1451 |
| | élève occupant d'une chambre (`chambre.num`) | 1451 |
| | chambre rattachée à un élève (`eleve.no`) | 1451 |
| | UV comportant des inscrits | 1451 |
| Insertion vers un parent inexistant | élève dans une chambre inexistante | 1452 |
| | chambre avec un occupant inexistant | 1452 |
| | livre avec un emprunteur inexistant | 1452 |
| | inscription d'un élève inexistant | 1452 |
| | inscription à une UV inexistante | 1452 |
| Mise à jour vers un parent inexistant | affectation d'une chambre à un élève inexistant | 1452 |
| | emprunt par un élève inexistant | 1452 |

Pour chaque suppression refusée, le test **relit** la ligne pour prouver qu'elle n'a pas été supprimée.

### 2.5 Liste des tests

<details><summary>EleveDaoTest (15)</summary>

- getEleveByNum : élève existant → SUCCES et objet rempli
- getEleveByNum : élève inexistant → AUCUN_RESULTAT et objet null
- getEleveByNom : SUCCES si trouvé, AUCUN_RESULTAT sinon
- getEleveByChambre : SUCCES pour la chambre occupée, AUCUN_RESULTAT sinon
- getElevesByAge : SUCCES avec liste, AUCUN_RESULTAT avec liste vide non null
- getAllEleves : SUCCES et contient l'élève de test
- setEleve : nouvel élève sans chambre → 1 et no NULL
- setEleve : numéro déjà existant → DOUBLON
- setEleve : chambre inexistante → CONTRAINTE_FK (1452)
- deleteEleveByNum : élève référencé par un livre → CONTRAINTE_FK (1451)
- deleteEleveByNum : élève référencé par une inscription → CONTRAINTE_FK
- deleteEleveByNum : élève occupant d'une chambre → CONTRAINTE_FK
- deleteEleveByNum : 1 si supprimé, 0 si inexistant
- updateAdresseEleve : 1 et adresse modifiée, 0 si inexistant
- updateNumEleve : renommage OK, DOUBLON si le nouveau numéro existe
</details>

<details><summary>ChambreDaoTest (12)</summary>

- getChambreByNo : existante → SUCCES / inexistante → AUCUN_RESULTAT
- getChambreByOccupant : AUCUN_RESULTAT puis SUCCES après attribution
- getChambresPrixSuperieur : SUCCES / AUCUN_RESULTAT avec liste vide
- getChambresNonOccupees / getAllChambres : contiennent la chambre de test
- setChambre : nouvelle → 1 ; doublon → DOUBLON ; occupant inexistant → CONTRAINTE_FK
- updateOccupantChambre : attribution, libération, CONTRAINTE_FK si élève inexistant
- updatePrixChambre : 1 / 0 si inexistante
- deleteChambreByNo : référencée par eleve.no → CONTRAINTE_FK ; 1 / 0
</details>

<details><summary>LivreDaoTest (10)</summary>

- getLivreByCote : existant → SUCCES / inexistant → AUCUN_RESULTAT
- Emprunt / retour : getLivresByEleve et getLivresDisponibles suivent l'état du livre
- getAllLivres : SUCCES
- setLivre : doublon → DOUBLON ; emprunteur inexistant → CONTRAINTE_FK
- updateEmprunteurLivre : élève inexistant → CONTRAINTE_FK
- deleteEleveByNum : emprunteur d'un livre → CONTRAINTE_FK
- updateTitreLivre : 1 / 0 ; deleteLivreByCote : 1 / 0
</details>

<details><summary>UvDaoTest (10)</summary>

- getUvByCode : existante → SUCCES / inexistante → AUCUN_RESULTAT
- getUvsByCoord : SUCCES / AUCUN_RESULTAT avec liste vide ; getAllUvs : SUCCES
- setUv : sans coordinateur → 1 ; doublon → DOUBLON ; nbh = 200 (hors TINYINT) → ERREUR_SQL
- updateNbhUv / updateCoordUv : 1 / 0
- deleteUvByCode : avec inscrits → CONTRAINTE_FK ; 1 / 0
</details>

<details><summary>InscritDaoTest (10)</summary>

- getInscrit : existante (note NULL conservée) → SUCCES / inexistante → AUCUN_RESULTAT
- getInscritsByEleve / getInscritsByUv : SUCCES / AUCUN_RESULTAT avec liste vide
- getAllInscrits : SUCCES
- setInscrit : doublon → DOUBLON ; élève inexistant → CONTRAINTE_FK ; UV inexistante → CONTRAINTE_FK
- Suppression d'un élève ou d'une UV référencés → CONTRAINTE_FK
- updateNoteInscrit : 15.5 puis NULL ; 0 si inexistante
- deleteInscrit : 1 / 0
</details>

## 3. Tests de la couche Interface — `EcoleInterface` (86 tests)

### 3.1 Stratégie : aucune dépendance à la base

Les règles de saisie sont regroupées dans la classe `Validation` (fonctions pures), et chaque méthode `process...` **valide les saisies avant tout appel à un DAO**. On peut donc tester les rejets sans base ni Tomcat :

- `RequeteFactice` construit avec `java.lang.reflect.Proxy` de fausses implémentations de `HttpServletRequest`, `HttpServletResponse`, `ServletContext`, `ServletConfig` et `RequestDispatcher`. Elles enregistrent les paramètres, les attributs posés, la page du *forward* et l'URL de la redirection. Aucune bibliothèque supplémentaire n'est nécessaire.
- **Preuve de l'indépendance** : la campagne a été exécutée **sans le pilote MySQL sur le classpath**. Un accès à la base aurait été tracé (`ERROR in Connexion`) et aurait fait échouer les assertions. Résultat : **0 tentative de connexion**, 86/86 réussis.

### 3.2 `MetierValidationTest` (42 tests)

| Groupe | Tests | Cas couverts |
|---|---:|---|
| Classe `Validation` | 8 | champs vides (`null`, `""`, espaces) ; `parseEntier` (texte, décimal, dépassement d'`int`) ; `parseDecimal` (virgule française, `NaN`, `Infinity`) ; âge (−5, 0, 1, 127, 128) ; note (−0,5, 0, 20, 20,01) ; nbh (0, 1, 127, 128) ; prix (0, négatif, maximum) ; identifiants (vide, 100 et 101 caractères) |
| `EleveMetier` | 8 | âge `-5`, `0`, `128`, `abc`, vide, `12.5` refusé ; numéro ou nom vide ; recherche / suppression / mise à jour sans numéro |
| `ChambreMetier` | 10 | prix `0`, `-10`, `abc`, vide, `NaN` ; numéro `0`, `-1`, `abc`, vide (ajout, recherche, suppression) ; modification sans rien à modifier, ou avec un prix négatif |
| `LivreMetier` | 2 | cote vide, titre vide ou de plus de 100 caractères ; emprunt sans élève ; retour, suppression ou recherche sans cote |
| `UvMetier` | 8 | nbh `0`, `128`, `200`, `-4`, `dix`, vide ; code vide ; coordinateur de plus de 255 caractères ; modification invalide |
| `InscritMetier` | 6 | note `-1`, `20.5`, `21`, `abc`, `NaN` (ajout **et** mise à jour) ; clé composite incomplète pour les 6 opérations |

Chaque test vérifie **la page retournée** (le formulaire de la rubrique) et **la présence du message** `txterro`.

### 3.3 `ControleurRouteTest` (44 tests)

| Test | Nb | Vérification |
|---|---:|---|
| Chaque action du sujet est routée | 29 | `trouverTraitement(action)` non nul pour les 29 actions exigées |
| Table de routage complète | 1 | 29 actions + l'alias historique `getalleleves` = 30 entrées |
| Normalisation | 1 | casse et espaces ignorés (`addEleve`, `ADDChambre`, `getallEleves`) |
| Action absente, vide ou inconnue | 6 | `null`, `""`, `"   "`, `inconnue`, `addeleves`, `drop table` → aucun traitement |
| Mapping de la servlet | 1 | `@WebServlet` = `/ControleurPrincipal` et `/MainServlet` |
| `idaction` absent ou vide | 3 | **redirection** vers `/EcoleInterface/index.jsp`, aucun *forward* |
| `idaction` inconnu | 1 | *forward* vers `/WEB-INF/error.jsp`, message contenant l'action |
| Action connue | 1 | `AddChambre` avec un prix invalide → *forward* vers `/chambre.jsp` avec message |
| Compatibilité | 1 | `addEleve` (casse des anciens formulaires) → `/addeleve.jsp` |

Les tests du contrôleur passent par `HttpServlet.service(...)`, comme Tomcat : c'est le vrai `doGet` qui est exécuté.

## 4. Recette web de bout en bout

Application déployée sur une instance Tomcat 9 isolée (port 18080), sur la base MAMP réelle. Le scénario envoie 61 requêtes HTTP (58 requêtes métier couvrant les 29 actions et 3 contrôles du contrôleur) et relève le message affiché. Résultat : **61/61 conformes, aucune erreur HTTP 500, aucune exception dans les journaux Tomcat**, base identique avant et après.

| Rubrique | Cas nominaux vérifiés | Cas d'erreur vérifiés |
|---|---|---|
| Élève | ajout (avec accents), recherche, mise à jour d'adresse, liste, suppression | doublon ; âge `-3` ; suppression d'un élève occupant une chambre → message de clé étrangère |
| Chambre | ajout (prix `310,50`), recherche, modification du prix, affectation, libération, liste, suppression | doublon (-3) ; prix 0 ; occupant inexistant (-4) ; chambre introuvable ; chambre déjà occupée ; suppression d'une chambre occupée |
| Livre | ajout, recherche, emprunt, retour, livres disponibles, liste, suppression | doublon (-3) ; titre vide ; emprunteur inexistant ; livre déjà emprunté ; retour d'un livre non emprunté ; suppression d'un livre emprunté |
| UV | ajout, recherche, modification des heures, retrait du coordinateur, liste, suppression | doublon (-3) ; nbh 128 ; suppression d'une UV ayant des inscrits (-4) |
| Inscription | inscription, recherche, note `15,5`, note vide (non noté), listes par élève, par UV et complète, désinscription | doublon (-3) ; UV inexistante ; note 25 ; note 21 |
| Contrôleur | `/MainServlet` répond ; `idaction` absent → 302 vers `index.jsp` | action inconnue → page d'erreur ; `<script>` injecté dans `idaction` → affiché échappé (`&lt;script&gt;`) |

Les 16 pages JSP ont aussi été demandées directement : 16 × HTTP 200. Une page inexistante renvoie une 404 affichée par `error.jsp`.

## 5. Comment rejouer les tests

1. **Modèle** : démarrer MAMP, puis dans Eclipse, clic droit sur `EcoleModel/test` › *Run As › JUnit Test* → 57/57.
2. **Interface** : clic droit sur `EcoleInterface/test` › *Run As › JUnit Test* → 86/86. MAMP n'est pas nécessaire.
3. **Recette web** : déployer sur Tomcat (voir `README.txt`, section 5), puis dérouler le tableau de la section 4 depuis le navigateur.

## 6. Limites connues

- Les tests du modèle exigent que MAMP soit démarré : si ce n'est pas le cas, ils échouent dès la préparation avec le message « MAMP est-il démarré ? ».
- Le refus de suppression d'une chambre rattachée par `eleve.no` (code -4) est couvert par `ChambreDaoTest`, mais il n'est pas reproductible depuis l'interface web : aucun formulaire ne renseigne `eleve.no`, l'occupation étant gérée par `chambre.num`.
- La connexion partagée (statique) de `DBAction` n'est pas conçue pour des requêtes concurrentes. Aucun test de charge n'a été réalisé (voir `RAPPORT_PROJET.md`, section 8).
