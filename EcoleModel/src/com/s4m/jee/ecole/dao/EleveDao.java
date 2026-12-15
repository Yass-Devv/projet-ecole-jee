package com.s4m.jee.ecole.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.s4m.jee.ecole.beans.Eleve;
import com.s4m.jee.ecole.utils.DBAction;
import com.s4m.jee.ecole.wrappers.CodeResponse;
import com.s4m.jee.ecole.wrappers.EleveWrap;
import com.s4m.jee.ecole.wrappers.ElevesWrap;

/**
 * Acces aux donnees de la table {@code eleve}.
 *
 * <p><b>Lectures</b> : retournent un {@link EleveWrap} ou un {@link ElevesWrap} dont le
 * {@code codeResponse} vaut 1 (trouve), 0 (aucun resultat) ou un code negatif (erreur).</p>
 *
 * <p><b>Ecritures</b> : retournent le nombre de lignes affectees (0 si aucune ligne ne
 * correspondait) ou un code negatif : {@link CodeResponse#ERREUR_SQL},
 * {@link CodeResponse#ERREUR_CONNEXION}, {@link CodeResponse#DOUBLON},
 * {@link CodeResponse#CONTRAINTE_FK} ou {@link CodeResponse#ERREUR_TECHNIQUE}.</p>
 *
 * <p>Contraintes : {@code eleve.no} reference {@code chambre.no} ; un eleve est reference par
 * {@code chambre.num}, {@code livre.num} et {@code inscrit.num} (suppression bloquee tant
 * qu'il est reference).</p>
 */
public class EleveDao {

    /** Classe utilitaire : toutes les methodes sont statiques. */
    public EleveDao() {
    }

    // lecture d'une ligne
    private static Eleve mapEleve(ResultSet rs) throws SQLException {
        return new Eleve(rs.getString("num"), rs.getInt("no"), rs.getString("nom"), rs.getInt("age"), rs.getString("adresse"));
    }

    // lecture d'un seul élève : 1 = trouvé, 0 = aucun résultat, < 0 = erreur
    private static EleveWrap getUn(String query, String nomMethode, Object... params) {
        if (DBAction.DBConnexion() != null) {
            return new EleveWrap(null, CodeResponse.ERREUR_CONNEXION);
        }
        try (PreparedStatement ps = DBAction.getCon().prepareStatement(query)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new EleveWrap(mapEleve(rs), CodeResponse.SUCCES);
                }
                return new EleveWrap(null, CodeResponse.AUCUN_RESULTAT);
            }
        } catch (SQLException ex) {
            System.out.println("Erreur " + nomMethode + " : " + ex.getMessage());
            return new EleveWrap(null, CodeResponse.ERREUR_SQL);
        } catch (RuntimeException ex) {
            System.out.println("Erreur technique " + nomMethode + " : " + ex);
            return new EleveWrap(null, CodeResponse.ERREUR_TECHNIQUE);
        } finally {
            DBAction.DBClose();
        }
    }

    // lecture d'une liste d'élèves : 1 = liste non vide, 0 = liste vide, < 0 = erreur (liste null)
    private static ElevesWrap getListe(String query, String nomMethode, Object... params) {
        if (DBAction.DBConnexion() != null) {
            return new ElevesWrap(null, CodeResponse.ERREUR_CONNEXION);
        }
        try (PreparedStatement ps = DBAction.getCon().prepareStatement(query)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            List<Eleve> liste = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(mapEleve(rs));
                }
            }
            return new ElevesWrap(liste, liste.isEmpty() ? CodeResponse.AUCUN_RESULTAT : CodeResponse.SUCCES);
        } catch (SQLException ex) {
            System.out.println("Erreur " + nomMethode + " : " + ex.getMessage());
            return new ElevesWrap(null, CodeResponse.ERREUR_SQL);
        } catch (RuntimeException ex) {
            System.out.println("Erreur technique " + nomMethode + " : " + ex);
            return new ElevesWrap(null, CodeResponse.ERREUR_TECHNIQUE);
        } finally {
            DBAction.DBClose();
        }
    }

    /**
     * Recherche un eleve par son numero.
     *
     * @param num numero de l'eleve
     * @return wrapper : code 1 et l'eleve si trouve, 0 si inexistant, negatif en cas d'erreur
     */
    public static EleveWrap getEleveByNum(String num) {
        return getUn("SELECT * FROM eleve WHERE num = ?", "getEleveByNum", num);
    }

    /**
     * Recherche un eleve par son nom (premier eleve trouve si plusieurs homonymes).
     *
     * @param nom nom exact de l'eleve
     * @return wrapper : code 1 et l'eleve si trouve, 0 si inexistant, negatif en cas d'erreur
     */
    public static EleveWrap getEleveByNom(String nom) {
        return getUn("SELECT * FROM eleve WHERE nom = ?", "getEleveByNom", nom);
    }

    /**
     * Recherche l'eleve loge dans une chambre.
     *
     * @param no numero de la chambre
     * @return wrapper : code 1 et l'eleve si trouve, 0 si aucun eleve dans cette chambre,
     *         negatif en cas d'erreur
     */
    public static EleveWrap getEleveByChambre(int no) {
        return getUn("SELECT * FROM eleve WHERE no = ?", "getEleveByChambre", no);
    }

    /**
     * Supprime un eleve par son numero.
     *
     * @param num numero de l'eleve a supprimer
     * @return 1 si supprime, 0 si inexistant, {@link CodeResponse#CONTRAINTE_FK} si l'eleve est
     *         encore reference (chambre, livre ou inscription), autre code negatif en cas d'erreur
     */
    public static int deleteEleveByNum(String num) {
        if (DBAction.DBConnexion() != null) {
            return CodeResponse.ERREUR_CONNEXION;
        }
        try (PreparedStatement ps = DBAction.getCon().prepareStatement("DELETE FROM eleve WHERE num = ?")) {
            ps.setString(1, num);
            return ps.executeUpdate();
        } catch (SQLException ex) {
            return DBAction.codeErreur(ex, "deleteEleveByNum");
        } catch (RuntimeException ex) {
            System.out.println("Erreur technique deleteEleveByNum : " + ex);
            return CodeResponse.ERREUR_TECHNIQUE;
        } finally {
            DBAction.DBClose();
        }
    }

    /**
     * Met a jour l'adresse d'un eleve.
     *
     * @param num     numero de l'eleve
     * @param adresse nouvelle adresse
     * @return 1 si mis a jour, 0 si eleve inexistant, code negatif en cas d'erreur
     */
    public static int updateAdresseEleve(String num, String adresse) {
        if (DBAction.DBConnexion() != null) {
            return CodeResponse.ERREUR_CONNEXION;
        }
        try (PreparedStatement ps = DBAction.getCon().prepareStatement("UPDATE eleve SET adresse = ? WHERE num = ?")) {
            ps.setString(1, adresse);
            ps.setString(2, num);
            return ps.executeUpdate();
        } catch (SQLException ex) {
            return DBAction.codeErreur(ex, "updateAdresseEleve");
        } catch (RuntimeException ex) {
            System.out.println("Erreur technique updateAdresseEleve : " + ex);
            return CodeResponse.ERREUR_TECHNIQUE;
        } finally {
            DBAction.DBClose();
        }
    }

    /**
     * Change le numero d'un eleve (repercute en cascade sur chambre, livre et inscrit).
     *
     * @param oldNum numero actuel
     * @param newNum nouveau numero
     * @return 1 si mis a jour, 0 si eleve inexistant, {@link CodeResponse#DOUBLON} si le nouveau
     *         numero existe deja, autre code negatif en cas d'erreur
     */
    public static int updateNumEleve(String oldNum, String newNum) {
        if (DBAction.DBConnexion() != null) {
            return CodeResponse.ERREUR_CONNEXION;
        }
        try (PreparedStatement ps = DBAction.getCon().prepareStatement("UPDATE eleve SET num = ? WHERE num = ?")) {
            ps.setString(1, newNum);
            ps.setString(2, oldNum);
            return ps.executeUpdate();
        } catch (SQLException ex) {
            return DBAction.codeErreur(ex, "updateNumEleve");
        } catch (RuntimeException ex) {
            System.out.println("Erreur technique updateNumEleve : " + ex);
            return CodeResponse.ERREUR_TECHNIQUE;
        } finally {
            DBAction.DBClose();
        }
    }

    /**
     * Ajoute un eleve. Un numero de chambre {@code <= 0} est enregistre comme {@code NULL}.
     *
     * @param e eleve a ajouter
     * @return 1 si ajoute, {@link CodeResponse#DOUBLON} si le numero existe deja,
     *         {@link CodeResponse#CONTRAINTE_FK} si la chambre n'existe pas,
     *         autre code negatif en cas d'erreur
     */
    public static int setEleve(Eleve e) {
        if (DBAction.DBConnexion() != null) {
            return CodeResponse.ERREUR_CONNEXION;
        }
        try (PreparedStatement ps = DBAction.getCon().prepareStatement("INSERT INTO eleve (num, no, nom, age, adresse) VALUES (?, ?, ?, ?, ?)")) {
            ps.setString(1, e.getNum());
            if (e.getNo() <= 0) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, e.getNo());
            }
            ps.setString(3, e.getNom());
            ps.setInt(4, e.getAge());
            ps.setString(5, e.getAdresse());
            return ps.executeUpdate();
        } catch (SQLException ex) {
            return DBAction.codeErreur(ex, "setEleve");
        } catch (RuntimeException ex) {
            System.out.println("Erreur technique setEleve : " + ex);
            return CodeResponse.ERREUR_TECHNIQUE;
        } finally {
            DBAction.DBClose();
        }
    }

    /**
     * Recherche les eleves ayant un age donne.
     *
     * @param age age recherche
     * @return wrapper : code 1 et la liste si au moins un eleve, 0 et liste vide sinon,
     *         negatif et liste {@code null} en cas d'erreur
     */
    public static ElevesWrap getElevesByAge(int age) {
        return getListe("SELECT * FROM eleve WHERE age = ?", "getElevesByAge", age);
    }

    /**
     * Retourne tous les eleves.
     *
     * @return wrapper : code 1 et la liste si au moins un eleve, 0 et liste vide sinon,
     *         negatif et liste {@code null} en cas d'erreur
     */
    public static ElevesWrap getAllEleves() {
        return getListe("SELECT * FROM eleve", "getAllEleves");
    }
}
