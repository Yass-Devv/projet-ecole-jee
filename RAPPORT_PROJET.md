# Rapport de projet — Application web « École » (JEE, MVC 2)

*Module DEV9 — rendu du 15 décembre 2026*

---

## 1. Introduction

### 1.1 Contexte et objectifs

Le projet consiste à développer une application web de gestion d'une école en Java EE. Elle couvre cinq entités liées entre elles : les **élèves**, les **chambres** de l'internat, les **livres** de la bibliothèque, les **unités de valeur** (UV) et les **inscriptions** des élèves aux UV, avec leur note.

Les objectifs étaient :

- appliquer l'architecture **MVC 2** (un contrôleur unique, des classes métier, des vues JSP) ;
- isoler l'accès aux données dans une couche **DAO** qui renvoie des résultats exploitables sans exception (**pattern Wrapper**) ;
- garantir la robustesse : aucune saisie, même invalide ou malveillante, ne doit produire d'erreur HTTP 500 ;
- livrer des vues sans code Java (**JSTL uniquement**) et encodées en UTF-8 ;
- **prouver** le bon fonctionnement par des tests automatisés (JUnit 5) et une recette de bout en bout.

### 1.2 Périmètre livré

| Entité | Ajouter | Rechercher | Lister | Modifier | Supprimer | Spécifique |
|---|:-:|:-:|:-:|:-:|:-:|---|
| Élève | ✔ | ✔ | ✔ | adresse | ✔ | — |
| Chambre | ✔ | ✔ | ✔ | prix, occupant | ✔ | affecter / libérer |
| Livre | ✔ | ✔ | ✔ | — | ✔ | emprunter, rendre, livres disponibles |
| UV | ✔ | ✔ | ✔ | heures, coordinateur | ✔ | — |
| Inscription | ✔ | ✔ | ✔ (toutes, par élève, par UV) | note | ✔ | — |

Cela représente **29 actions** routées par le contrôleur.

### 1.3 Environnement

Java 17, Eclipse IDE (projets Java et Web dynamique), Apache Tomcat 9.0.100 (API `javax.servlet` 4.0), MySQL 8.0.46 sous MAMP (port 8889), Connector/J 5.1.7, JSTL 1.2, JUnit 5.14.

---

## 2. Architecture globale

### 2.1 Découpage en deux projets

| Projet | Type | Rôle |
|---|---|---|
| `EcoleModel` | Projet Java | **Modèle** : beans, DAO, wrappers, connexion JDBC. Il ne connaît pas l'API Servlet et peut donc être réutilisé (console, autre interface) et testé isolément. |
| `EcoleInterface` | Projet Web dynamique | **Métier + Contrôleur + Vues** : dépend de `EcoleModel`, ajouté au déploiement via *Deployment Assembly*. |

La dépendance ne va que dans un sens (Interface → Modèle), ce qui empêche toute fuite de logique de présentation dans le modèle.

### 2.2 Flux d'une requête

```
 Navigateur ── POST /ControleurPrincipal  idaction=addchambre&no=12&prix=300
     │
     ▼
 ControleurPrincipal.doGet()
     │  1. encodage UTF-8 de la requête
     │  2. normaliser(idaction)  →  "addchambre"
     │  3. ROUTES.get("addchambre") → ChambreMetier::processAddChambre
     ▼
 ChambreMetier.processAddChambre(request)
     │  4. Validation des saisies (aucun accès base si invalide)
     │  5. ChambreDao.setChambre(...)          → int  (1, -3, -4 …)
     │  6. pose txtconfirmationadd / txterro / laChambre …
     │  7. return "/chambre.jsp"
     ▼
 ControleurPrincipal → RequestDispatcher.forward("/chambre.jsp")
     ▼
 chambre.jsp (JSTL : c:if, c:out, c:forEach) → HTML
```

### 2.3 Responsabilités par couche

| Couche | Classes | Responsabilité | Ce qu'elle ne fait **pas** |
|---|---|---|---|
| Contrôleur | `ControleurPrincipal` | aiguiller selon `idaction`, gérer l'action absente ou inconnue, intercepter les exceptions, faire le *forward* | aucune règle de gestion, aucun SQL |
| Métier | `*Metier`, `Validation`, `MetierSupport` | lire et valider les paramètres, appliquer les règles de gestion, traduire les codes en messages, choisir la vue | aucun SQL, aucun HTML |
| Modèle | `*Dao`, `*Wrap`, `DBAction`, beans | requêtes SQL paramétrées, traduction des erreurs MySQL en codes | aucune connaissance de HTTP |
| Vue | JSP + JSTL | afficher les attributs de requête | aucun code Java (zéro scriptlet) |

### 2.4 Le contrôleur unique

Le contrôleur repose sur une **table de routage** déclarative plutôt que sur une longue cascade de `if / else if` :

```java
private static final Map<String, Function<HttpServletRequest, String>> ROUTES = new LinkedHashMap<>();
static {
    ROUTES.put("addchambre",     ChambreMetier::processAddChambre);
    ROUTES.put("emprunterlivre", LivreMetier::processEmprunterLivre);
    // ... 29 actions + 1 alias historique
}
```

Ce choix a trois avantages :

1. **Lisibilité** : une ligne par action.
2. **Extensibilité** : ajouter une action revient à ajouter une ligne.
3. **Testabilité** : la table est consultable (`trouverTraitement`, `actionsDisponibles`), ce qui permet de tester le routage sans Tomcat.

Les clés sont normalisées (minuscules, sans espaces). Les anciens formulaires (`addEleve`, `getallEleves`, `deleteEleveBynum`) continuent donc de fonctionner sans modification. La servlet est accessible par `/ControleurPrincipal` et `/MainServlet` (annotation `@WebServlet`), et l'ancien mapping `/controleur.html` de `web.xml` est conservé.

---

## 3. Conception du Modèle et Wrappers

### 3.1 Schéma relationnel

```
eleve   (num PK, no FK→chambre, nom, age TINYINT, adresse)
chambre (no PK, num FK→eleve, prix)
livre   (cote PK, num FK→eleve, titre, datepret)
uv      (code PK, nbh TINYINT, coord)
inscrit (code FK→uv, num FK→eleve, note)        PK(code, num)
```

Toutes les clés étrangères sont en `ON DELETE NO ACTION` : on ne peut pas supprimer un élève qui emprunte un livre, est inscrit à une UV ou occupe une chambre. La relation **circulaire** `eleve.no ↔ chambre.num` impose que le script `ecole.sql` crée d'abord les tables, puis ajoute les clés étrangères par `ALTER TABLE`.

### 3.2 Le problème résolu par les Wrappers

Dans la version initiale, une méthode de lecture renvoyait directement un `Eleve`, ou `null`. Le code appelant ne pouvait pas distinguer trois situations pourtant très différentes :

| Situation | Message attendu par l'utilisateur |
|---|---|
| l'élève n'existe pas | « Élève introuvable » |
| la base est arrêtée | « Serveur de données indisponible » |
| la requête SQL a échoué | « Erreur technique » |

Le **Wrapper** associe le résultat et un code de retour :

```java
public class ChambreWrap {
    private Chambre chambre;     // null si codeResponse != 1
    private int codeResponse;    // voir CodeResponse
}
public class ChambresWrap {
    private List<Chambre> chambres;  // vide si 0, null si erreur
    private int codeResponse;
}
```

Les **10 wrappers** (un « objet » et un « liste » par entité) suivent le même contrat. Les méthodes d'**écriture** gardent un retour `int` : nombre de lignes affectées si ≥ 0, code d'erreur si < 0.

### 3.3 Codes de retour normalisés

| Constante | Valeur | Origine |
|---|---:|---|
| `SUCCES` | 1 | au moins un résultat |
| `AUCUN_RESULTAT` | 0 | aucun résultat |
| `ERREUR_SQL` | −1 | autre `SQLException` (par exemple valeur hors limites) |
| `ERREUR_CONNEXION` | −2 | connexion impossible |
| `DOUBLON` | −3 | MySQL 1062 (clé primaire dupliquée) |
| `CONTRAINTE_FK` | −4 | MySQL 1451 (parent référencé) / 1452 (parent absent) |
| `ERREUR_TECHNIQUE` | −5 | exception Java inattendue |

La traduction est **centralisée** dans `DBAction.codeErreur(SQLException, String)`, qui sert aux 5 DAO. Grâce aux codes −3 et −4, le métier peut afficher « cette chambre existe déjà » ou « l'élève occupant n'existe pas » au lieu d'un message SQL brut.

### 3.4 Qualité du code DAO

- **Requêtes paramétrées** (`PreparedStatement`) partout : aucune concaténation de saisie utilisateur, donc aucune injection SQL possible.
- **try-with-resources** : les `PreparedStatement` et `ResultSet` sont toujours fermés, même en cas d'erreur.
- **Factorisation** : chaque DAO a deux méthodes privées génériques (`getUn`, `getListe`) qui exécutent une requête et construisent le wrapper. Les méthodes publiques font chacune 1 à 3 lignes.
- **Gestion des valeurs `NULL`** : `chambre.num`, `livre.num`, `livre.datepret` et `inscrit.note` (type `Double`, pas `double`) sont lus et écrits en respectant `NULL`.
- **JavaDoc complète**, vérifiée par `javadoc -Xdoclint:all` (0 avertissement).

---

## 4. Métier & Contrôleur

### 4.1 Validation en amont

La classe `Validation` regroupe des fonctions **pures**, qui ne lèvent jamais d'exception :

| Méthode | Règle |
|---|---|
| `parseEntier`, `parseDecimal` | `null` au lieu de `NumberFormatException` ; virgule française acceptée ; `NaN` et `Infinity` rejetés |
| `ageValide`, `nbhValide` | 1 à 127 (bornes du `TINYINT` MySQL) |
| `noteValide` | 0 à 20 |
| `prixValide` | > 0 et ≤ 100 000 |
| `identifiantValide` | non vide, 100 caractères maximum (taille des colonnes) |

**Chaque méthode `process...` valide toutes ses saisies avant d'appeler un DAO.** Une saisie invalide n'atteint donc jamais la base, et le message renvoyé est précis (« Le nombre d'heures doit être un entier entre 1 et 127 ») plutôt que le générique « erreur SQL » qu'aurait produit MySQL.

### 4.2 Règles de gestion

Le métier ne se contente pas de relayer les codes du DAO. Il applique des règles qui protègent la cohérence des données :

| Opération | Règles vérifiées |
|---|---|
| Affecter une chambre | la chambre existe ; elle n'est pas déjà occupée par un autre élève ; l'élève existe ; l'élève n'occupe pas déjà une autre chambre |
| Libérer une chambre | champ « élève » laissé vide : l'occupant est remis à `NULL` |
| Supprimer une chambre | refusé si elle est occupée (message explicite) ; −4 traduit si elle est référencée par `eleve.no` |
| Emprunter un livre | le livre existe et n'est pas déjà emprunté ; l'élève existe ; la date du prêt est celle du jour |
| Rendre / supprimer un livre | retour refusé si le livre n'est pas emprunté ; suppression refusée s'il est en cours d'emprunt |
| Inscrire à une UV | l'élève puis l'UV existent (message distinct pour chaque cas) ; note facultative entre 0 et 20 ; doublon → « déjà inscrit » |
| Noter | note vide = « non noté » (`NULL`) |
| Supprimer une UV / un élève | −4 traduit en « des élèves sont inscrits… » / « encore rattaché à une chambre, un livre… » |

### 4.3 Convention de communication avec les vues

`MetierSupport` fixe les noms d'attributs communs à toutes les vues :

| Attribut | Sens | Style |
|---|---|---|
| `txtconfirmationadd` | ajout réussi | vert |
| `txtresult` | information (résultat, modification réussie) | bleu |
| `txterro` | erreur de saisie ou règle de gestion | rouge |
| `txterreur` | erreur technique (base arrêtée…) → `/WEB-INF/error.jsp` | page d'erreur |

Les données métier utilisent un nom par entité : `laChambre` / `lesChambres`, `leLivre` / `lesLivres`, `laUv` / `lesUvs`, `lInscrit` / `lesInscrits`, ainsi que `titreListe`.

### 4.4 « Jamais d'erreur 500 » : défense en profondeur

1. **Validation** : aucune conversion de type ne peut lever d'exception.
2. **DAO** : toutes les `SQLException` et `RuntimeException` sont converties en codes.
3. **Métier** : chaque code négatif inattendu mène à une page d'erreur lisible.
4. **Contrôleur** : un `try/catch (RuntimeException)` autour de l'appel métier, une page `null` redirigée vers l'erreur, et une action inconnue renvoyée vers `error.jsp`.
5. **`web.xml`** : `error-page` pour 404, 500 et `java.lang.Throwable`, qui couvre aussi les erreurs de compilation JSP.

La recette web (61 requêtes, dont des saisies invalides, des doublons, des violations de clés étrangères et une tentative d'injection) n'a produit **aucun** code 500 ni aucune exception dans les journaux.

---

## 5. Vues et sécurisation JSTL

### 5.1 Organisation

| Fichier | Rôle |
|---|---|
| `WEB-INF/taglibs.jsp` | *prélude* injecté automatiquement (via `web.xml`) dans toutes les JSP : déclaration de la taglib `c` et variable `${ctx}` (chemin de contexte) |
| `WEB-INF/menu.jsp` | bandeau de navigation commun ; la rubrique courante est mise en évidence |
| `WEB-INF/messages.jsp` | affichage uniforme des 3 types de messages |
| `WEB-INF/error.jsp` | page d'erreur unique (technique, 404, 500) ; placée sous `WEB-INF` pour ne pas être accessible directement |
| `index.jsp` | accueil, une carte par entité |
| `eleve.jsp`, `chambre.jsp`, `livre.jsp`, `uv.jsp`, `inscrit.jsp` | une page par rubrique, avec tous les formulaires et la fiche détaillée de l'objet consulté |
| `alleleves.jsp`, `chambres.jsp`, `livres.jsp`, `uvs.jsp`, `inscrits.jsp` | listes, avec liens vers le détail ou les inscriptions |
| `addeleve.jsp`, `searcheleve.jsp`, `alleleveform.jsp`, `confirmationadd.jsp`, `foundornot.jsp` | pages historiques de l'élève, conservées et modernisées |
| `resources/style.css` | feuille de style unique (grille de cartes, tableaux, messages colorés) |

### 5.2 Sécurisation

- **Zéro scriptlet** : vérifié par recherche automatique (`<%` hors directives `<%@` et commentaires `<%--`) dans toutes les JSP.
- **Protection XSS** : toute donnée provenant de l'utilisateur ou de la base est affichée avec `<c:out>`, qui échappe `< > & ' "`. En recette, `idaction=<script>alert(1)</script>` s'affiche sous la forme `&lt;script&gt;…`.
- **URL construites par `<c:url>` / `<c:param>`** : les paramètres sont encodés (cotes ou codes contenant des espaces ou des accents).
- **Formulaires en POST** pour toutes les opérations qui modifient les données ; la suppression utilise un bouton de style « danger » distinct.
- **Validation HTML5** (`required`, `min`, `max`, `maxlength`) pour le confort de l'utilisateur, **doublée** d'une validation serveur, la seule qui fasse foi.
- **UTF-8 de bout en bout** : `pageEncoding` sur chaque JSP et dans `web.xml`, `request.setCharacterEncoding("UTF-8")` dans le contrôleur, base en `utf8mb3`. Les accents (« Élève Web », « Les Misérables ») sont stockés et réaffichés correctement.

---

## 6. Bilan des tests

| Campagne | Tests | Résultat |
|---|---:|---|
| `EcoleModel` — 5 classes JUnit 5 (DAO sur base réelle) | 57 | **57/57** |
| `EcoleInterface` — `MetierValidationTest` | 42 | **42/42** |
| `EcoleInterface` — `ControleurRouteTest` | 44 | **44/44** |
| Tests console historiques | 58 | **58/58** |
| Recette web de bout en bout (Tomcat 9 + MySQL) | 61 requêtes | **61/61**, 0 erreur 500 |

Points méthodologiques :

- **Tests du modèle** : tests d'intégration sur la vraie base, isolés par des données dédiées (préfixe `JU_`) créées et supprimées autour de chaque test. Ils couvrent systématiquement les cas nominal, introuvable, doublon (−3) et clé étrangère (−4), soit 14 scénarios de clé étrangère.
- **Tests de l'interface** : exécutés **sans le pilote MySQL** sur le classpath, ce qui prouve que la validation est entièrement réalisée avant la base. Les objets Servlet sont simulés par `java.lang.reflect.Proxy`, sans bibliothèque de *mock*.
- **Non-régression des données** : le contenu des tables est comparé avant et après chaque campagne. Il est identique.

Le détail figure dans `RAPPORT_TESTS.md`.

---

## 7. Gestion des difficultés

| Difficulté | Analyse | Solution retenue |
|---|---|---|
| **`NullPointerException` quand MAMP est arrêté** | `DBConnexion` renvoyait `null`, que les DAO utilisaient sans vérification | connexion et fermeture *null-safe* ; code −2 `ERREUR_CONNEXION` propagé jusqu'à un message clair |
| **Erreurs MySQL indifférenciées** | tout échec donnait −1 : impossible de dire « déjà existant » | lecture de `SQLException.getErrorCode()` (1062, 1451, 1452) centralisée dans `DBAction.codeErreur` |
| **Bugs du code initial** | dans `processAddEleve`, la condition de succès était inversée ; il manquait un `return` dans `processDeleteEleve` | corrigés, puis couverts par les tests et la recette |
| **Référence circulaire eleve ↔ chambre** | impossible de créer les tables avec leurs clés étrangères dans l'ordre | script en deux temps (`CREATE` puis `ALTER TABLE … ADD CONSTRAINT`) ; règles métier empêchant qu'un élève occupe deux chambres |
| **`TINYINT` signé (−128..127)** | `nbh = 200` provoquait une erreur SQL peu parlante | borne 1..127 validée côté métier ; le cas reste testé côté DAO (→ −1) |
| **JSP encodées en ISO-8859-1** | accents corrompus ; certains outils refusaient de modifier ces fichiers | réécriture complète en UTF-8 ; `page-encoding` imposé globalement dans `web.xml` |
| **Régression de `ChambreDao`** | pendant le développement, une sauvegarde depuis un onglet Eclipse resté ouvert a remplacé `ChambreDao.java` par une ancienne version : 4 tests sont passés au rouge (53/57) | détectée **grâce à la suite JUnit** ; version finalisée restaurée après validation, retour à 57/57. Leçon : relancer les tests après chaque modification et fermer les onglets obsolètes |
| **Tester des servlets sans conteneur** | aucune bibliothèque de *mock* disponible | doublures construites avec `java.lang.reflect.Proxy` ; logique de routage exposée dans une table statique |
| **Projet Modèle absent du déploiement** | `NoClassDefFoundError` au démarrage de Tomcat | procédure *Deployment Assembly* documentée (README, étape 3) |

---

## 8. Conclusion et perspectives

L'application couvre l'ensemble du périmètre demandé : 5 entités et 29 actions, avec une architecture MVC 2 où chaque couche a une responsabilité unique. Le pattern Wrapper et les codes normalisés permettent d'afficher un message adapté à chaque situation, de la saisie erronée à l'arrêt de la base, sans jamais exposer d'erreur 500. Au total, 143 tests automatisés et une recette de 61 requêtes garantissent ce comportement.

Pistes d'amélioration :

- **Pool de connexions** (`DataSource` JNDI de Tomcat) à la place de la connexion statique partagée de `DBAction`, qui n'est pas adaptée aux accès concurrents.
- **Transactions** pour les opérations en plusieurs étapes (vérification puis mise à jour), afin d'éviter les conflits entre deux utilisateurs simultanés.
- **Protection CSRF** (jeton de formulaire) et **authentification** (rôle administrateur pour les suppressions).
- **Pattern PRG** (*Post / Redirect / Get*) pour éviter la double soumission d'un formulaire en cas de rafraîchissement.
- Mise à jour du pilote MySQL (Connector/J 8.x) et passage de la base en `utf8mb4`.
