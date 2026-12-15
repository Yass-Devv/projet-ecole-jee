package com.s4m.jee.ecole.dao;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.s4m.jee.ecole.beans.Inscrit;
import com.s4m.jee.ecole.wrappers.CodeResponse;
import com.s4m.jee.ecole.wrappers.InscritWrap;
import com.s4m.jee.ecole.wrappers.InscritsWrap;

/**
 * Acces aux donnees de la table {@code inscrit} (inscriptions des eleves aux UV, relation N-N).
 *
 * <p><b>Lectures</b> : retournent un {@link InscritWrap} ou un {@link InscritsWrap} dont le
 * {@code codeResponse} vaut 1 (trouve), 0 (aucun resultat) ou un code negatif (erreur).</p>
 *
 * <p><b>Ecritures</b> : retournent le nombre de lignes affectees (0 si aucune ligne ne
 * correspondait) ou un code negatif de {@link CodeResponse}.</p>
 */
public class InscritDao {

	private static final String SELECT = "SELECT i.*, e.nom, u.intitule FROM inscrit i"
			+ " JOIN eleve e ON e.num = i.num JOIN uv u ON u.code = i.code";

	/** Classe utilitaire : toutes les methodes sont statiques. */
	public InscritDao() {
	}

	private static Inscrit mapInscrit(ResultSet rs) throws SQLException {
		Double note = rs.getDouble("note");
		if (rs.wasNull()) { // a lire juste apres la note
			note = null;
		}
		Inscrit i = new Inscrit(rs.getString("code"), rs.getString("num"), note);
		i.setNomEleve(rs.getString("nom"));
		i.setIntituleUv(rs.getString("intitule"));
		return i;
	}

	private static InscritsWrap getListe(String nom, String suite, Object... params) {
		return RequeteSql.liste(nom, InscritDao::mapInscrit, InscritsWrap::new, SELECT + suite, params);
	}

	/**
	 * Recherche une inscription par sa cle (UV, eleve).
	 *
	 * @param code code de l'UV
	 * @param num  numero de l'eleve
	 * @return wrapper : code 1 et l'inscription si trouvee, 0 si inexistante, negatif en cas d'erreur
	 */
	public static InscritWrap getInscrit(String code, String num) {
		return RequeteSql.un("getInscrit", InscritDao::mapInscrit, InscritWrap::new,
				SELECT + " WHERE i.code = ? AND i.num = ?", code, num);
	}

	/**
	 * Retourne les inscriptions d'un eleve.
	 *
	 * @param num numero de l'eleve
	 * @return wrapper de liste (code 1, 0 ou negatif)
	 */
	public static InscritsWrap getInscritsByEleve(String num) {
		return getListe("getInscritsByEleve", " WHERE i.num = ? ORDER BY i.code", num);
	}

	/**
	 * Retourne les inscriptions a une UV.
	 *
	 * @param code code de l'UV
	 * @return wrapper de liste (code 1, 0 ou negatif)
	 */
	public static InscritsWrap getInscritsByUv(String code) {
		return getListe("getInscritsByUv", " WHERE i.code = ? ORDER BY e.nom", code);
	}

	/**
	 * Retourne toutes les inscriptions.
	 *
	 * @return wrapper de liste (code 1, 0 ou negatif)
	 */
	public static InscritsWrap getAllInscrits() {
		return rechercherInscrits(null, null, null, false);
	}

	/**
	 * Recherche les inscriptions dont l'UV ou l'eleve contient un texte.
	 *
	 * @param texte       texte recherche (vide = toutes)
	 * @param etat        {@code note}, {@code nonnote}, ou autre valeur pour toutes
	 * @param tri         colonne de tri : code (defaut), nom ou note
	 * @param decroissant {@code true} pour l'ordre inverse
	 * @return wrapper de liste (code 1, 0 ou negatif)
	 */
	public static InscritsWrap rechercherInscrits(String texte, String etat, String tri, boolean decroissant) {
		String motif = RequeteSql.contient(texte);
		String filtre = "note".equals(etat) ? " AND i.note IS NOT NULL"
				: "nonnote".equals(etat) ? " AND i.note IS NULL" : "";
		return getListe("rechercherInscrits",
				" WHERE (i.code LIKE ? OR i.num LIKE ? OR e.nom LIKE ? OR COALESCE(u.intitule, '') LIKE ?)" + filtre
						+ RequeteSql.trier(tri, decroissant, "code", "nom", "note"),
				motif, motif, motif, motif);
	}

	/**
	 * Ajoute une inscription, sans depasser la capacite de l'UV (ligne verrouillee pendant la
	 * transaction). Une note {@code null} est enregistree comme {@code NULL}.
	 *
	 * @param i inscription a ajouter
	 * @return 1 si ajoutee, {@link CodeResponse#DOUBLON} si l'eleve est deja inscrit a cette UV,
	 *         {@link CodeResponse#COMPLET} si l'UV est pleine,
	 *         {@link CodeResponse#CONTRAINTE_FK} si l'UV ou l'eleve n'existe pas
	 */
	public static int setInscrit(Inscrit i) {
		return RequeteSql.transaction("setInscrit", con -> {
			String[] capacite = RequeteSql.valeur(con, "SELECT capacite FROM uv WHERE code = ? FOR UPDATE", i.getCode());
			int lignes = RequeteSql.executer(con, "INSERT INTO inscrit (code, num, note) VALUES (?, ?, ?)", i.getCode(),
					i.getNum(), i.getNote());
			int inscrits = Integer
					.parseInt(RequeteSql.valeur(con, "SELECT COUNT(*) FROM inscrit WHERE code = ?", i.getCode())[0]);
			// un code negatif annule l'insertion
			return inscrits > Integer.parseInt(capacite[0]) ? CodeResponse.COMPLET : lignes;
		});
	}

	/**
	 * Change la note d'une inscription.
	 *
	 * @param code code de l'UV
	 * @param num  numero de l'eleve
	 * @param note nouvelle note ({@code null} pour effacer la note)
	 * @return 1 si mise a jour, 0 si inscription inexistante, code negatif en cas d'erreur
	 */
	public static int updateNoteInscrit(String code, String num, Double note) {
		return RequeteSql.ecrire("updateNoteInscrit", "UPDATE inscrit SET note = ? WHERE code = ? AND num = ?", note,
				code, num);
	}

	/**
	 * Supprime une inscription.
	 *
	 * @param code code de l'UV
	 * @param num  numero de l'eleve
	 * @return 1 si supprimee, 0 si inexistante, code negatif en cas d'erreur
	 */
	public static int deleteInscrit(String code, String num) {
		return RequeteSql.ecrire("deleteInscrit", "DELETE FROM inscrit WHERE code = ? AND num = ?", code, num);
	}
}
