# Rapport de projet : application web « École »

*Module DEV9, rendu du 15 décembre 2026*

## 1. Objectif

Gérer une école depuis un navigateur : élèves, chambres, livres, unités de valeur (UV) et inscriptions, avec des comptes et des droits. Le projet applique l'architecture **MVC 2** et l'accès aux données par **DAO**.

## 2. Architecture

```
Navigateur
   │
   ▼
FiltreSecurite          session obligatoire, jeton CSRF, UTF-8, en-têtes
   │
   ▼
ControleurPrincipal     action → route ; rôle et méthode HTTP
   │
   ▼
*Metier                 validation, règles de gestion, messages
   │
   ▼
*Dao                    requêtes préparées, transactions
   │
   ▼
MySQL                   clés étrangères en cascade
```

Le résultat du métier est soit une **vue** (forward vers une JSP), soit une **redirection**.

| Paquetage | Responsabilité |
|---|---|
| `beans` | objets de données (Eleve, Chambre, Livre, Uv, Inscrit, Emprunt, Utilisateur, Statistiques) |
| `dao` | un DAO par table ; `RequeteSql` regroupe le code JDBC commun |
| `wrappers` | résultat d'une lecture : données + code de retour |
| `utils` | configuration, connexion, hachage des mots de passe |
| `inter.controleur` | `ControleurPrincipal`, `ServletConnexion`, `Route` |
| `inter.metier` | une classe par entité, plus l'administration |
| `inter.securite` | filtre, session, limite de tentatives |

`EcoleModel` ne dépend pas du web. `EcoleInterface` ne contient aucune requête SQL.

### Contrôleur unique

Une table associe chaque `idaction` à une `Route` : le traitement, le rôle exigé et la méthode HTTP. Ajouter une action revient à ajouter une ligne. Les droits sont vérifiés à un seul endroit.

| Cas | Réponse |
|---|---|
| Action absente | redirection vers l'accueil |
| Action inconnue | 404 |
| Rôle insuffisant | 403 |
| Modification demandée en GET | 405 |
| Base injoignable | 503 et message clair |

### Post / Redirect / Get

Après une modification réussie, le serveur **redirige** vers la fiche. Recharger la page ne renvoie donc pas le formulaire. Le message (« L'élève a été ajouté ») attend en session et s'affiche une seule fois. Si la saisie est invalide, le formulaire est réaffiché par **forward**, avec les valeurs saisies.

## 3. Modèle de données

| Table | Clé | Liens |
|---|---|---|
| `eleve` | `num` | `no` → chambre où il loge |
| `chambre` | `no` | `num` → élève référent |
| `livre` | `cote` | `num` → emprunteur actuel |
| `uv` | `code` | aucun |
| `inscrit` | `code`, `num` | UV et élève, avec la note |
| `emprunt` | `id` | livre et élève, avec les dates |
| `utilisateur` | `id` | `login` unique, rôle `ADMIN` ou `USER` |

Les occupants d'une chambre sont les élèves dont `no` désigne cette chambre. `chambre.num` désigne seulement le référent.

### Cascade

| Action | Effet | Règle SQL |
|---|---|---|
| Changer une clé (numéro, cote, code) | répercuté dans toutes les tables liées | `ON UPDATE CASCADE` |
| Supprimer un élève ou une UV | ses inscriptions disparaissent | `ON DELETE CASCADE` |
| Supprimer un élève ou un livre | l'historique d'emprunt associé disparaît | `ON DELETE CASCADE` |
| Supprimer un élève | ses livres redeviennent disponibles | `ON DELETE SET NULL` |
| Supprimer une chambre | ses occupants restent, sans chambre | `ON DELETE SET NULL` |

La règle suivie : on supprime ce qui n'a pas de sens sans son parent, on détache le reste.

Le projet utilise JDBC et non JPA. La cascade est donc assurée par MySQL, y compris pour une modification faite hors de l'application. Avec JPA, les équivalents seraient :

| Ici | JPA |
|---|---|
| `ON DELETE CASCADE` | `cascade = CascadeType.REMOVE`, `orphanRemoval = true` |
| `ON DELETE SET NULL` | pas de cascade : détacher l'association avant la suppression |
| `ON UPDATE CASCADE` | aucun équivalent : une clé JPA ne change pas |

## 4. Accès aux données

**Requêtes préparées.** Les valeurs ne sont jamais concaténées au SQL. Le nom d'une colonne de tri ne peut pas être un paramètre : il est choisi dans une liste fermée.

**Codes de retour.** Les DAO ne lèvent pas d'exception vers le métier :

| Code | Signification |
|---:|---|
| ≥ 1 | succès |
| 0 | aucun résultat |
| -1 | erreur SQL |
| -2 | base injoignable |
| -3 | doublon |
| -4 | élément lié inexistant |
| -5 | erreur technique |
| -6 | plus de place |
| -7 | élément déjà attribué |

**Transactions.** Loger un élève demande de vérifier la place puis d'écrire. `SELECT … FOR UPDATE` verrouille la chambre entre les deux. Un test lance trois demandes simultanées pour une seule place : une seule réussit.

**Connexion par thread.** Chaque requête HTTP s'exécute dans un thread et utilise sa propre connexion (`ThreadLocal`). Deux utilisateurs ne partagent donc jamais une transaction.

## 5. Session, cookies et sécurité

| Risque | Protection |
|---|---|
| Page ouverte sans connexion | filtre sur toutes les adresses |
| Action interdite au rôle | vérification dans le contrôleur ; masquer un bouton ne suffit pas |
| Vol de mots de passe dans la base | PBKDF2 avec sel |
| Fixation de session | nouvelle session à la connexion |
| Formulaire envoyé depuis un autre site (CSRF) | jeton secret dans chaque formulaire, cookies `SameSite=Lax` |
| Script dans une saisie (XSS) | échappement par `c:out` et règle `Content-Security-Policy` |
| Essais répétés de mots de passe | blocage d'une minute après cinq échecs |
| Page privée visible après déconnexion | `Cache-Control: no-store` |

La session expire après 30 minutes d'inactivité.

| Cookie | Contenu | Durée |
|---|---|---|
| `JSESSIONID` | identifiant de session | fermeture du navigateur |
| `ecole_identifiant` | identifiant, si la case est cochée | 30 jours |
| `ecole_theme` | `clair` ou `sombre` | 1 an |

Tous sont `HttpOnly`. Aucun ne contient de mot de passe.

## 6. Vues

Les JSP sont sous `WEB-INF` : seul le serveur peut les ouvrir. Elles ne contiennent pas de code Java. Les éléments répétés sont des *tag files* : `page`, `champ`, `formulaire`, `recherche`, `tri`, `lien`. Le jeton CSRF est ajouté par `formulaire`, il ne peut donc pas être oublié dans une vue.

## 7. Construction et déploiement

- **Maven** : un projet parent et deux modules, qui gardent les dossiers d'Eclipse.
- **Docker** : une étape compile et teste, une autre ne contient que Tomcat et le WAR. L'application s'exécute sans droits d'administration et attend que la base soit prête.
- **Configuration** : profils `dev` et `prod`, variables d'environnement prioritaires.
- **Intégration continue** : GitHub Actions lance tous les tests avec MySQL, puis démarre l'application avec Docker.

## 8. Difficultés rencontrées

| Difficulté | Solution |
|---|---|
| Références croisées entre `eleve` et `chambre` | tables créées d'abord, clés étrangères ensuite |
| Note absente lue comme 0 | appeler `wasNull()` juste après la lecture de la note |
| Versions écrasées par un ancien onglet Eclipse | détectées par les tests, restaurées depuis l'historique local ; passage à Git |
| Ancien pilote MySQL incompatible avec MySQL 8 et `utf8mb4` | passage à Connector/J 8 |
| Tester un contrôleur sans serveur | requêtes simulées avec `java.lang.reflect.Proxy` |

## 9. Limites et évolutions

- Un pool de connexions (`DataSource` JNDI) serait préférable avec beaucoup d'utilisateurs.
- Un changement de rôle ou la suppression d'un compte ne s'applique qu'à la fin de la session en cours.
- Les listes ne sont pas paginées.
- Le compteur de tentatives est en mémoire : il repart à zéro au redémarrage.
- Un livre n'existe qu'en un exemplaire et n'a pas de date limite de retour.
