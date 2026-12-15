package com.s4m.jee.ecole.dao;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.s4m.jee.ecole.beans.Chambre;
import com.s4m.jee.ecole.wrappers.ChambreWrap;
import com.s4m.jee.ecole.wrappers.ChambresWrap;
import com.s4m.jee.ecole.wrappers.CodeResponse;

/**
 * Acces aux donnees de la table {@code chambre}.
 *
 * <p><b>Lectures</b> : retournent un {@link ChambreWrap} ou un {@link ChambresWrap} dont le
 * {@code codeResponse} vaut 1 (trouve), 0 (aucun resultat) ou un code negatif (erreur).</p>
 *
 * <p><b>Ecritures</b> : retournent le nombre de lignes affectees (0 si aucune ligne ne
 * correspondait) ou un code negatif de {@link CodeResponse}.</p>
 *
 * <p>Les occupants sont les eleves dont {@code eleve.no} designe la chambre ; {@code chambre.num}
 * est le referent (un des occupants). L'affectation est dans {@link EleveDao#affecterChambre}.</p>
 */
public class ChambreDao {

	private static final String SELECT = "SELECT * FROM (SELECT c.*,"
			+ " (SELECT COUNT(*) FROM eleve e WHERE e.no = c.no) AS occupants FROM chambre c) v";

	/** Classe utilitaire : toutes les methodes sont statiques. */
	public ChambreDao() {
	}

	private static Chambre mapChambre(ResultSet rs) throws SQLException {
		Chambre c = new Chambre(rs.getInt("no"), rs.getString("num"), rs.getDouble("prix"), rs.getInt("capacite"));
		c.setOccupants(rs.getInt("occupants"));
		return c;
	}

	private static ChambreWrap getUn(String nom, String condition, Object param) {
		return RequeteSql.un(nom, ChambreDao::mapChambre, ChambreWrap::new, SELECT + " WHERE " + condition, param);
	}

	private static ChambresWrap getListe(String nom, String suite, Object... params) {
		return RequeteSql.liste(nom, ChambreDao::mapChambre, ChambresWrap::new, SELECT + suite, params);
	}

	/**
	 * Recherche une chambre par son numero.
	 *
	 * @param no numero de la chambre
	 * @return wrapper : code 1 et la chambre si trouvee, 0 si inexistante, negatif en cas d'erreur
	 */
	public static ChambreWrap getChambreByNo(int no) {
		return getUn("getChambreByNo", "no = ?", no);
	}

	/**
	 * Recherche la chambre dont un eleve est le referent.
	 *
	 * @param num numero de l'eleve
	 * @return wrapper : code 1 et la chambre si trouvee, 0 sinon, negatif en cas d'erreur
	 */
	public static ChambreWrap getChambreByOccupant(String num) {
		return getUn("getChambreByOccupant", "num = ?", num);
	}

	/**
	 * Recherche les chambres dont le prix est strictement superieur a une valeur.
	 *
	 * @param prix prix plancher (exclu)
	 * @return wrapper de liste (code 1, 0 ou negatif)
	 */
	public static ChambresWrap getChambresPrixSuperieur(double prix) {
		return getListe("getChambresPrixSuperieur", " WHERE prix > ? ORDER BY no", prix);
	}

	/**
	 * Retourne toutes les chambres.
	 *
	 * @return wrapper de liste (code 1, 0 ou negatif)
	 */
	public static ChambresWrap getAllChambres() {
		return rechercherChambres(null, false, null, false);
	}

	/**
	 * Retourne les chambres sans aucun occupant.
	 *
	 * @return wrapper de liste (code 1, 0 ou negatif)
	 */
	public static ChambresWrap getChambresNonOccupees() {
		return getListe("getChambresNonOccupees", " WHERE num IS NULL AND occupants = 0 ORDER BY no");
	}

	/**
	 * Recherche des chambres.
	 *
	 * @param texte       debut du numero de chambre (vide = toutes)
	 * @param disponibles {@code true} pour ne garder que celles ayant une place libre
	 * @param tri         colonne de tri : no (defaut), prix, capacite ou occupants
	 * @param decroissant {@code true} pour l'ordre inverse
	 * @return wrapper de liste (code 1, 0 ou negatif)
	 */
	public static ChambresWrap rechercherChambres(String texte, boolean disponibles, String tri, boolean decroissant) {
		return getListe("rechercherChambres",
				" WHERE CAST(no AS CHAR) LIKE ?" + (disponibles ? " AND occupants < capacite" : "")
						+ RequeteSql.trier(tri, decroissant, "no", "prix", "capacite", "occupants"),
				RequeteSql.contient(texte).replaceFirst("^%", "") + "%");
	}

	/**
	 * Ajoute une chambre. Un referent {@code null} ou vide est enregistre comme {@code NULL}.
	 *
	 * @param c chambre a ajouter
	 * @return 1 si ajoutee, {@link CodeResponse#DOUBLON} si le numero existe deja,
	 *         {@link CodeResponse#CONTRAINTE_FK} si le referent n'existe pas, autre code negatif sinon
	 */
	public static int setChambre(Chambre c) {
		return RequeteSql.ecrire("setChambre", "INSERT INTO chambre (no, num, prix, capacite) VALUES (?, ?, ?, ?)",
				c.getNo(), RequeteSql.nullSiVide(c.getNum()), c.getPrix(), c.getCapacite());
	}

	/**
	 * Modifie le numero, le prix et la capacite d'une chambre.
	 *
	 * @param no numero actuel
	 * @param c  nouvelles valeurs (un nouveau numero est repercute en cascade sur les occupants)
	 * @return 1 si modifiee, 0 si inexistante, {@link CodeResponse#COMPLET} si la nouvelle capacite est
	 *         inferieure au nombre d'occupants, {@link CodeResponse#DOUBLON} si le numero est deja pris
	 */
	public static int updateChambre(int no, Chambre c) {
		return RequeteSql.transaction("updateChambre", con -> {
			if (RequeteSql.valeur(con, "SELECT no FROM chambre WHERE no = ? FOR UPDATE", no) == null) {
				return CodeResponse.AUCUN_RESULTAT;
			}
			int occupants = Integer.parseInt(RequeteSql.valeur(con, "SELECT COUNT(*) FROM eleve WHERE no = ?", no)[0]);
			if (c.getCapacite() < occupants) {
				return CodeResponse.COMPLET;
			}
			return RequeteSql.executer(con, "UPDATE chambre SET no = ?, prix = ?, capacite = ? WHERE no = ?", c.getNo(),
					c.getPrix(), c.getCapacite(), no);
		});
	}

	/**
	 * Change le referent d'une chambre.
	 *
	 * @param no  numero de la chambre
	 * @param num numero du nouveau referent ({@code null} ou vide pour aucun)
	 * @return 1 si mise a jour, 0 si chambre inexistante, {@link CodeResponse#CONTRAINTE_FK}
	 *         si l'eleve n'existe pas, autre code negatif en cas d'erreur
	 */
	public static int updateOccupantChambre(int no, String num) {
		return RequeteSql.ecrire("updateOccupantChambre", "UPDATE chambre SET num = ? WHERE no = ?",
				RequeteSql.nullSiVide(num), no);
	}

	/**
	 * Change le prix d'une chambre.
	 *
	 * @param no   numero de la chambre
	 * @param prix nouveau prix
	 * @return 1 si mise a jour, 0 si chambre inexistante, code negatif en cas d'erreur
	 */
	public static int updatePrixChambre(int no, double prix) {
		return RequeteSql.ecrire("updatePrixChambre", "UPDATE chambre SET prix = ? WHERE no = ?", prix, no);
	}

	/**
	 * Supprime une chambre. Ses occupants sont conserves, sans chambre ({@code ON DELETE SET NULL}).
	 *
	 * @param no numero de la chambre
	 * @return 1 si supprimee, 0 si inexistante, code negatif en cas d'erreur
	 */
	public static int deleteChambreByNo(int no) {
		return RequeteSql.ecrire("deleteChambreByNo", "DELETE FROM chambre WHERE no = ?", no);
	}
}
