# Rapport de tests

*Campagne du 15 décembre 2026*

## Résultats

| Campagne | Base requise | Réussis |
|---|---|---:|
| `EcoleModel`, JUnit 5 | oui | 70 / 70 |
| `EcoleInterface`, JUnit 5 | non | 98 / 98 |
| Recette HTTP, image Docker (MySQL 8.0) | oui | 71 / 71 |
| Recette HTTP, Tomcat 9.0.100 et MySQL de MAMP | oui | 71 / 71 |

Chaque campagne supprime les données qu'elle crée.

## Modèle (70 tests)

| Classe | Tests | Sujet |
|---|---:|---|
| `EleveDaoTest` | 15 | lecture, ajout, modification, doublons, liens |
| `ChambreDaoTest` | 12 | idem, avec capacité |
| `LivreDaoTest` | 11 | idem, avec emprunt et retour |
| `InscritDaoTest` | 11 | idem, avec note vide |
| `UvDaoTest` | 10 | idem, avec limites numériques |
| `CascadeEtCapaciteTest` | 7 | propagation des clés, places, accès simultanés |
| `UtilisateurTest` | 4 | hachage, comptes et rôles |

Trois threads demandent en même temps la dernière place d'une chambre : un seul doit l'obtenir. Ce test vérifie la transaction et son verrou.

## Interface (98 tests)

| Classe | Sujet |
|---|---|
| `ControleurRouteTest` | toutes les actions, codes 403, 404 et 405, redirection après un POST |
| `MetierValidationTest` | saisies vides, trop longues, hors limites ou non numériques |
| `SecuriteTest` | filtre, jeton CSRF, session neuve, blocage des tentatives |

Un test parcourt la table de routage et échoue si une action de modification n'exige pas à la fois un POST et le rôle administrateur.

## Recette de bout en bout (71 vérifications)

Le script `recette/recette.py` se comporte comme un navigateur :

1. accès refusé sans connexion, mauvais mot de passe, connexion, cookies ;
2. élèves : ajout, doublon, saisie conservée, recherche, tri, tentative d'injection SQL ;
3. chambres : loger, double affectation, chambre complète, changement, libération ;
4. livres : emprunt, double emprunt, retour, filtre ;
5. UV et inscriptions : places, doublon, notes ;
6. cascade : changement de numéro, annonce des conséquences, suppression ;
7. droits : compte en consultation bloqué, même avec une requête fabriquée ;
8. erreurs : faux jeton, modification par lien, page inconnue, script neutralisé.

## Rejouer

```bash
mvn verify                                  # base « ecole » démarrée
mvn verify -DexcludedGroups=base            # sans base
python3 recette/recette.py http://localhost:8080/EcoleInterface
```

## Limites

- Pas de mesure de la couverture de code.
- Pas de test de charge ; la concurrence est testée sur l'affectation des chambres.
- L'affichage a été contrôlé visuellement sur des captures de Chrome, en largeur d'ordinateur et de téléphone.
