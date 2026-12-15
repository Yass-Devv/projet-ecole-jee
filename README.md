# École : application web JEE (MVC 2)

Application de gestion d'une école : élèves, chambres de l'internat, livres de la bibliothèque, unités de valeur (UV) et inscriptions avec notes.
Module DEV9, rendu du 15 décembre 2026.

**Technologies** : Java 17, Servlet 4 / JSP / JSTL, JDBC, MySQL 8, Tomcat 9, JUnit 5, Maven, Docker.

## Démarrage rapide avec Docker

```bash
cp .env.example .env        # puis choisir un mot de passe dans .env
docker compose up -d --build --wait
```

Ouvrir <http://localhost:8080/EcoleInterface/>. Si le port 8080 est déjà pris, changer `ECOLE_PORT` dans `.env`.

| Identifiant | Mot de passe | Rôle |
|---|---|---|
| `admin` | `Admin2026!` | administrateur : toutes les opérations, tableau de bord, comptes |
| `eleve` | `Eleve2026!` | consultation uniquement |

Ces comptes servent à la démonstration : changer leurs mots de passe (*Administration > Gérer les comptes*) avant toute utilisation réelle.

Arrêter : `docker compose down`. Ajouter `-v` supprime aussi les données.

## Fonctionnalités

- **Élèves** : fiche complète (chambre, livres, UV, historique), recherche, tri, modification pré-remplie.
- **Chambres** : capacité, occupants ; loger, déplacer ou libérer un élève, sans dépassement ni double affectation.
- **Livres** : emprunt, retour, historique ; pas de double emprunt.
- **UV** : intitulé, heures, crédits, places, responsable ; liste des inscrits.
- **Inscriptions** : pas de doublon, UV complète refusée, note de 0 à 20.
- **Suppressions** : une page de confirmation annonce les conséquences sur les éléments liés.
- **Administration** : statistiques, remplissage des UV, livres à récupérer, gestion des comptes et des rôles.
- **Sécurité** : mots de passe hachés (PBKDF2), session, rôles, jeton CSRF, blocage d'une minute après cinq échecs.
- **Affichage** : adapté au téléphone, thème clair ou sombre mémorisé par cookie.

## Installation avec Eclipse et MAMP

1. Démarrer MySQL dans MAMP (port 8889), puis importer `EcoleModel/sql/ecole.sql`. **Attention : ce script supprime et recrée les tables.** Pour une base de la version 1, utiliser `EcoleModel/sql/migration_v2.sql`, qui garde les données.
2. *File > Open Projects from File System* : ouvrir `EcoleModel` et `EcoleInterface`.
3. Sélectionner les deux projets, F5, puis *Project > Clean*.
4. Ajouter `EcoleInterface` à un serveur Tomcat 9, puis *Clean* et *Start*.
5. Ouvrir <http://localhost:8080/EcoleInterface/>.

Le lien entre les deux projets est déjà réglé dans *Deployment Assembly*.

## Production sans Docker

```bash
mvn verify -DexcludedGroups=base        # crée EcoleInterface/target/EcoleInterface.war
mysql -u root -p < EcoleModel/sql/ecole.sql
cp EcoleInterface/target/EcoleInterface.war $CATALINA_HOME/webapps/
```

Définir ces variables d'environnement avant de démarrer Tomcat :

| Variable | Rôle | Valeur par défaut |
|---|---|---|
| `ECOLE_PROFIL` | `dev` ou `prod` : choisit `ecole-dev.properties` ou `ecole-prod.properties` | `dev` |
| `ECOLE_DB_URL` | adresse JDBC | celle du profil |
| `ECOLE_DB_USER` | utilisateur MySQL | celui du profil |
| `ECOLE_DB_PASSWORD` | mot de passe MySQL ; absent des fichiers en production | aucun en `prod` |

En production, placer Tomcat derrière un serveur HTTPS.

## Tests

| Commande | Contenu |
|---|---|
| `mvn verify -DexcludedGroups=base` | 98 tests de l'interface, sans base |
| `mvn verify` | les 168 tests ; la base `ecole` doit être démarrée |
| `python3 recette/recette.py [adresse]` | parcours complet par HTTP, 71 vérifications |

Dans Eclipse : clic droit sur le dossier `test` > *Run As > JUnit Test*. Résultats : [RAPPORT_TESTS.md](RAPPORT_TESTS.md).

## Organisation

```
EcoleModel/        modèle : beans, DAO, wrappers, utilitaires, scripts SQL, tests
EcoleInterface/    web : contrôleur, métier, sécurité, vues JSP, tests
recette/           vérification de bout en bout
Dockerfile, compose.yaml, .github/workflows/
```

Choix de conception : [RAPPORT_PROJET.md](RAPPORT_PROJET.md).

## Historique Git

Le projet a commencé sans Git. Les premiers commits reprennent des versions retrouvées dans l'historique local d'Eclipse ; leur message indique la date d'origine. La suite est développée dans des branches `feature/…`, fusionnées dans `main`.

## Dépannage

| Symptôme | Solution |
|---|---|
| « la base de données est injoignable » | démarrer MySQL ; vérifier `ECOLE_DB_URL` (port 8889 avec MAMP) |
| `NoClassDefFoundError com/s4m/jee/ecole/dao/…` | *Properties > Deployment Assembly* : ajouter le projet `EcoleModel` |
| Table ou colonne inconnue | importer `migration_v2.sql` |
| Port 8080 occupé | changer `ECOLE_PORT`, ou le port de Tomcat dans Eclipse |
