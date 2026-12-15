package com.s4m.jee.ecole.dao;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.s4m.jee.ecole.beans.Uv;
import com.s4m.jee.ecole.wrappers.CodeResponse;
import com.s4m.jee.ecole.wrappers.UvWrap;
import com.s4m.jee.ecole.wrappers.UvsWrap;

/**
 * Acces aux donnees de la table {@code uv}.
 *
 * <p><b>Lectures</b> : retournent un {@link UvWrap} ou un {@link UvsWrap} dont le
 * {@code codeResponse} vaut 1 (trouve), 0 (aucun resultat) ou un code negatif (erreur).</p>
 *
 * <p><b>Ecritures</b> : retournent le nombre de lignes affectees (0 si aucune ligne ne
 * correspondait) ou un code negatif de {@link CodeResponse}.</p>
 */
public class UvDao {

	private static final String SELECT = "SELECT * FROM (SELECT u.*,"
			+ " (SELECT COUNT(*) FROM inscrit i WHERE i.code = u.code) AS inscrits FROM uv u) v";

	/** Classe utilitaire : toutes les methodes sont statiques. */
	public UvDao() {
	}

	private static Uv mapUv(ResultSet rs) throws SQLException {
		Uv uv = new Uv(rs.getString("code"), rs.getInt("nbh"), rs.getString("coord"), rs.getString("intitule"),
				rs.getInt("credits"), rs.getInt("capacite"));
		uv.setInscrits(rs.getInt("inscrits"));
		return uv;
	}

	private static UvsWrap getListe(String nom, String suite, Object... params) {
		return RequeteSql.liste(nom, UvDao::mapUv, UvsWrap::new, SELECT + suite, params);
	}

	/**
	 * Recherche une UV par son code.
	 *
	 * @param code code de l'UV
	 * @return wrapper : code 1 et l'UV si trouvee, 0 si inexistante, negatif en cas d'erreur
	 */
	public static UvWrap getUvByCode(String code) {
		return RequeteSql.un("getUvByCode", UvDao::mapUv, UvWrap::new, SELECT + " WHERE code = ?", code);
	}

	/**
	 * Recherche les UV d'un coordinateur.
	 *
	 * @param coord nom exact du coordinateur
	 * @return wrapper de liste (code 1, 0 ou negatif)
	 */
	public static UvsWrap getUvsByCoord(String coord) {
		return getListe("getUvsByCoord", " WHERE coord = ? ORDER BY code", coord);
	}

	/**
	 * Retourne toutes les UV.
	 *
	 * @return wrapper de liste (code 1, 0 ou negatif)
	 */
	public static UvsWrap getAllUvs() {
		return rechercherUvs(null, null, false);
	}

	/**
	 * Recherche les UV dont le code, l'intitule ou le coordinateur contient un texte.
	 *
	 * @param texte       texte recherche (vide = toutes)
	 * @param tri         colonne de tri : code (defaut), intitule, nbh, credits, coord ou inscrits
	 * @param decroissant {@code true} pour l'ordre inverse
	 * @return wrapper de liste (code 1, 0 ou negatif)
	 */
	public static UvsWrap rechercherUvs(String texte, String tri, boolean decroissant) {
		String motif = RequeteSql.contient(texte);
		return getListe("rechercherUvs",
				" WHERE code LIKE ? OR COALESCE(intitule, '') LIKE ? OR COALESCE(coord, '') LIKE ?"
						+ RequeteSql.trier(tri, decroissant, "code", "intitule", "nbh", "credits", "coord", "inscrits"),
				motif, motif, motif);
	}

	/**
	 * Ajoute une UV. Un coordinateur {@code null} ou vide est enregistre comme {@code NULL}.
	 *
	 * @param u UV a ajouter
	 * @return 1 si ajoutee, {@link CodeResponse#DOUBLON} si le code existe deja,
	 *         {@link CodeResponse#ERREUR_SQL} si une valeur est invalide (ex. nbh hors limites)
	 */
	public static int setUv(Uv u) {
		return RequeteSql.ecrire("setUv",
				"INSERT INTO uv (code, nbh, coord, intitule, credits, capacite) VALUES (?, ?, ?, ?, ?, ?)", u.getCode(),
				u.getNbh(), RequeteSql.nullSiVide(u.getCoord()), RequeteSql.nullSiVide(u.getIntitule()), u.getCredits(),
				u.getCapacite());
	}

	/**
	 * Modifie toutes les informations d'une UV.
	 *
	 * @param code code actuel
	 * @param u    nouvelles valeurs (un nouveau code est repercute en cascade sur les inscriptions)
	 * @return 1 si modifiee, 0 si inexistante, {@link CodeResponse#COMPLET} si la nouvelle capacite est
	 *         inferieure au nombre d'inscrits, {@link CodeResponse#DOUBLON} si le code est deja pris
	 */
	public static int updateUv(String code, Uv u) {
		return RequeteSql.transaction("updateUv", con -> {
			if (RequeteSql.valeur(con, "SELECT code FROM uv WHERE code = ? FOR UPDATE", code) == null) {
				return CodeResponse.AUCUN_RESULTAT;
			}
			int inscrits = Integer
					.parseInt(RequeteSql.valeur(con, "SELECT COUNT(*) FROM inscrit WHERE code = ?", code)[0]);
			if (u.getCapacite() < inscrits) {
				return CodeResponse.COMPLET;
			}
			return RequeteSql.executer(con,
					"UPDATE uv SET code = ?, nbh = ?, coord = ?, intitule = ?, credits = ?, capacite = ? WHERE code = ?",
					u.getCode(), u.getNbh(), RequeteSql.nullSiVide(u.getCoord()), RequeteSql.nullSiVide(u.getIntitule()),
					u.getCredits(), u.getCapacite(), code);
		});
	}

	/**
	 * Change le nombre d'heures d'une UV.
	 *
	 * @param code code de l'UV
	 * @param nbh  nouveau nombre d'heures (0 a 127, colonne TINYINT)
	 * @return 1 si mise a jour, 0 si UV inexistante, {@link CodeResponse#ERREUR_SQL} si la
	 *         valeur est hors limites, autre code negatif en cas d'erreur
	 */
	public static int updateNbhUv(String code, int nbh) {
		return RequeteSql.ecrire("updateNbhUv", "UPDATE uv SET nbh = ? WHERE code = ?", nbh, code);
	}

	/**
	 * Change le coordinateur d'une UV.
	 *
	 * @param code  code de l'UV
	 * @param coord nouveau coordinateur ({@code null} ou vide pour aucun)
	 * @return 1 si mise a jour, 0 si UV inexistante, code negatif en cas d'erreur
	 */
	public static int updateCoordUv(String code, String coord) {
		return RequeteSql.ecrire("updateCoordUv", "UPDATE uv SET coord = ? WHERE code = ?",
				RequeteSql.nullSiVide(coord), code);
	}

	/**
	 * Supprime une UV et ses inscriptions ({@code ON DELETE CASCADE}).
	 *
	 * @param code code de l'UV
	 * @return 1 si supprimee, 0 si inexistante, code negatif en cas d'erreur
	 */
	public static int deleteUvByCode(String code) {
		return RequeteSql.ecrire("deleteUvByCode", "DELETE FROM uv WHERE code = ?", code);
	}
}
