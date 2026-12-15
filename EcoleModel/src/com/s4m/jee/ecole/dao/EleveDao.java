package com.s4m.jee.ecole.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.s4m.jee.ecole.beans.Eleve;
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
 * correspondait) ou un code negatif de {@link CodeResponse}.</p>
 *
 * <p>{@code eleve.no} est la chambre de l'eleve. Changer {@code num} se repercute sur toutes les
 * tables liees ({@code ON UPDATE CASCADE}).</p>
 */
public class EleveDao {

	private static final String SELECT = "SELECT * FROM eleve";

	/** Classe utilitaire : toutes les methodes sont statiques. */
	public EleveDao() {
	}

	private static Eleve mapEleve(ResultSet rs) throws SQLException {
		return new Eleve(rs.getString("num"), rs.getInt("no"), rs.getString("nom"), rs.getInt("age"),
				rs.getString("adresse"));
	}

	private static EleveWrap getUn(String nom, String condition, Object param) {
		return RequeteSql.un(nom, EleveDao::mapEleve, EleveWrap::new, SELECT + " WHERE " + condition, param);
	}

	private static ElevesWrap getListe(String nom, String suite, Object... params) {
		return RequeteSql.liste(nom, EleveDao::mapEleve, ElevesWrap::new, SELECT + suite, params);
	}

	/**
	 * Recherche un eleve par son numero.
	 *
	 * @param num numero de l'eleve
	 * @return wrapper : code 1 et l'eleve si trouve, 0 si inexistant, negatif en cas d'erreur
	 */
	public static EleveWrap getEleveByNum(String num) {
		return getUn("getEleveByNum", "num = ?", num);
	}

	/**
	 * Recherche un eleve par son nom (premier eleve trouve si plusieurs homonymes).
	 *
	 * @param nom nom exact de l'eleve
	 * @return wrapper : code 1 et l'eleve si trouve, 0 si inexistant, negatif en cas d'erreur
	 */
	public static EleveWrap getEleveByNom(String nom) {
		return getUn("getEleveByNom", "nom = ?", nom);
	}

	/**
	 * Recherche le premier eleve loge dans une chambre.
	 *
	 * @param no numero de la chambre
	 * @return wrapper : code 1 et l'eleve si trouve, 0 si la chambre est vide, negatif en cas d'erreur
	 */
	public static EleveWrap getEleveByChambre(int no) {
		return getUn("getEleveByChambre", "no = ?", no);
	}

	/**
	 * Retourne tous les occupants d'une chambre.
	 *
	 * @param no numero de la chambre
	 * @return wrapper de liste (code 1, 0 ou negatif)
	 */
	public static ElevesWrap getElevesByChambre(int no) {
		return getListe("getElevesByChambre", " WHERE no = ? ORDER BY nom", no);
	}

	/**
	 * Recherche les eleves ayant un age donne.
	 *
	 * @param age age recherche
	 * @return wrapper de liste (code 1, 0 ou negatif)
	 */
	public static ElevesWrap getElevesByAge(int age) {
		return getListe("getElevesByAge", " WHERE age = ?", age);
	}

	/**
	 * Retourne tous les eleves.
	 *
	 * @return wrapper de liste (code 1, 0 ou negatif)
	 */
	public static ElevesWrap getAllEleves() {
		return rechercherEleves(null, null, false);
	}

	/**
	 * Recherche les eleves dont le numero, le nom ou l'adresse contient un texte.
	 *
	 * @param texte       texte recherche (vide = tous les eleves)
	 * @param tri         colonne de tri : nom (defaut), num, age, adresse ou no
	 * @param decroissant {@code true} pour l'ordre inverse
	 * @return wrapper de liste (code 1, 0 ou negatif)
	 */
	public static ElevesWrap rechercherEleves(String texte, String tri, boolean decroissant) {
		String motif = RequeteSql.contient(texte);
		return getListe("rechercherEleves", " WHERE num LIKE ? OR nom LIKE ? OR COALESCE(adresse, '') LIKE ?"
				+ RequeteSql.trier(tri, decroissant, "nom", "num", "age", "adresse", "no"), motif, motif, motif);
	}

	/**
	 * Ajoute un eleve. Un numero de chambre {@code <= 0} est enregistre comme {@code NULL}.
	 *
	 * @param e eleve a ajouter
	 * @return 1 si ajoute, {@link CodeResponse#DOUBLON} si le numero existe deja,
	 *         {@link CodeResponse#CONTRAINTE_FK} si la chambre n'existe pas, autre code negatif sinon
	 */
	public static int setEleve(Eleve e) {
		return RequeteSql.ecrire("setEleve", "INSERT INTO eleve (num, no, nom, age, adresse) VALUES (?, ?, ?, ?, ?)",
				e.getNum(), e.getNo() <= 0 ? null : e.getNo(), e.getNom(), e.getAge(), e.getAdresse());
	}

	/**
	 * Modifie toutes les informations d'un eleve, sauf sa chambre.
	 *
	 * @param num numero actuel
	 * @param e   nouvelles valeurs (un nouveau numero est repercute en cascade)
	 * @return 1 si modifie, 0 si inexistant, {@link CodeResponse#DOUBLON} si le nouveau numero est
	 *         deja pris, autre code negatif en cas d'erreur
	 */
	public static int updateEleve(String num, Eleve e) {
		return RequeteSql.ecrire("updateEleve", "UPDATE eleve SET num = ?, nom = ?, age = ?, adresse = ? WHERE num = ?",
				e.getNum(), e.getNom(), e.getAge(), e.getAdresse(), num);
	}

	/**
	 * Met a jour l'adresse d'un eleve.
	 *
	 * @param num     numero de l'eleve
	 * @param adresse nouvelle adresse
	 * @return 1 si mis a jour, 0 si eleve inexistant, code negatif en cas d'erreur
	 */
	public static int updateAdresseEleve(String num, String adresse) {
		return RequeteSql.ecrire("updateAdresseEleve", "UPDATE eleve SET adresse = ? WHERE num = ?", adresse, num);
	}

	/**
	 * Change le numero d'un eleve (repercute en cascade sur chambre, livre, emprunt et inscrit).
	 *
	 * @param oldNum numero actuel
	 * @param newNum nouveau numero
	 * @return 1 si mis a jour, 0 si eleve inexistant, {@link CodeResponse#DOUBLON} si le nouveau
	 *         numero existe deja, autre code negatif en cas d'erreur
	 */
	public static int updateNumEleve(String oldNum, String newNum) {
		return RequeteSql.ecrire("updateNumEleve", "UPDATE eleve SET num = ? WHERE num = ?", newNum, oldNum);
	}

	/**
	 * Loge un eleve dans une chambre, sans depasser sa capacite.
	 *
	 * <p>La ligne de la chambre est verrouillee pendant la transaction : deux affectations
	 * simultanees ne peuvent pas prendre la meme place.</p>
	 *
	 * @param num         numero de l'eleve
	 * @param no          numero de la chambre
	 * @param changement  {@code true} pour autoriser un eleve deja loge a changer de chambre
	 * @return 1 si loge, 0 si l'eleve ou la chambre n'existe pas, {@link CodeResponse#COMPLET} si la
	 *         chambre est pleine, {@link CodeResponse#CONFLIT} si l'eleve loge deja ailleurs
	 */
	public static int affecterChambre(String num, int no, boolean changement) {
		return RequeteSql.transaction("affecterChambre", con -> {
			String[] capacite = RequeteSql.valeur(con, "SELECT capacite FROM chambre WHERE no = ? FOR UPDATE", no);
			String[] actuelle = RequeteSql.valeur(con, "SELECT no FROM eleve WHERE num = ? FOR UPDATE", num);
			if (capacite == null || actuelle == null) {
				return CodeResponse.AUCUN_RESULTAT;
			}
			if (String.valueOf(no).equals(actuelle[0])) {
				return 1; // deja dans cette chambre
			}
			if (actuelle[0] != null && !changement) {
				return CodeResponse.CONFLIT;
			}
			int occupants = Integer.parseInt(RequeteSql.valeur(con, "SELECT COUNT(*) FROM eleve WHERE no = ?", no)[0]);
			if (occupants >= Integer.parseInt(capacite[0])) {
				return CodeResponse.COMPLET;
			}
			quitterChambre(con, num);
			RequeteSql.executer(con, "UPDATE chambre SET num = ? WHERE no = ? AND num IS NULL", num, no);
			return RequeteSql.executer(con, "UPDATE eleve SET no = ? WHERE num = ?", no, num);
		});
	}

	/**
	 * Libere la place occupee par un eleve.
	 *
	 * @param num numero de l'eleve
	 * @return 1 si l'eleve existe, 0 sinon, code negatif en cas d'erreur
	 */
	public static int libererChambre(String num) {
		return RequeteSql.transaction("libererChambre", con -> quitterChambre(con, num));
	}

	// retire l'eleve de sa chambre ; s'il en etait le referent, un autre occupant le devient
	private static int quitterChambre(Connection con, String num) throws SQLException {
		int lignes = RequeteSql.executer(con, "UPDATE eleve SET no = NULL WHERE num = ?", num);
		RequeteSql.executer(con, "UPDATE chambre c SET c.num = (SELECT MIN(e.num) FROM eleve e WHERE e.no = c.no)"
				+ " WHERE c.num = ?", num);
		return lignes;
	}

	/**
	 * Supprime un eleve et traite ses dependances dans la meme transaction : sa place en chambre est
	 * liberee, ses livres redeviennent disponibles, ses inscriptions et son historique d'emprunts sont
	 * supprimes par la cascade de la base.
	 *
	 * @param num numero de l'eleve a supprimer
	 * @return 1 si supprime, 0 si inexistant, code negatif en cas d'erreur (rien n'est alors modifie)
	 */
	public static int deleteEleveByNum(String num) {
		return RequeteSql.transaction("deleteEleveByNum", con -> {
			quitterChambre(con, num);
			RequeteSql.executer(con, "UPDATE livre SET num = NULL, datepret = NULL WHERE num = ?", num);
			return RequeteSql.executer(con, "DELETE FROM eleve WHERE num = ?", num);
		});
	}
}
