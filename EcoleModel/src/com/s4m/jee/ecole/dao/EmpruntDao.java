package com.s4m.jee.ecole.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.s4m.jee.ecole.beans.Emprunt;
import com.s4m.jee.ecole.wrappers.ResultatWrap;

/** Lecture de l'historique des emprunts (table {@code emprunt}, alimentee par {@link LivreDao}). */
public final class EmpruntDao {

	private static final String SELECT = "SELECT m.*, l.titre, e.nom FROM emprunt m"
			+ " JOIN livre l ON l.cote = m.cote JOIN eleve e ON e.num = m.num WHERE ";
	private static final String TRI = " ORDER BY m.date_emprunt DESC, m.id DESC";

	private EmpruntDao() {
	}

	private static Emprunt mapEmprunt(ResultSet rs) throws SQLException {
		return new Emprunt(rs.getString("cote"), rs.getString("titre"), rs.getString("num"), rs.getString("nom"),
				rs.getTimestamp("date_emprunt"), rs.getTimestamp("date_retour"));
	}

	/**
	 * Historique d'un livre, du plus recent au plus ancien.
	 *
	 * @param cote cote du livre
	 * @return resultat de code 1, 0 (aucun emprunt) ou negatif
	 */
	public static ResultatWrap<List<Emprunt>> getEmpruntsByLivre(String cote) {
		return RequeteSql.liste("getEmpruntsByLivre", EmpruntDao::mapEmprunt, ResultatWrap<List<Emprunt>>::new,
				SELECT + "m.cote = ?" + TRI, cote);
	}

	/**
	 * Historique d'un eleve, du plus recent au plus ancien.
	 *
	 * @param num numero de l'eleve
	 * @return resultat de code 1, 0 (aucun emprunt) ou negatif
	 */
	public static ResultatWrap<List<Emprunt>> getEmpruntsByEleve(String num) {
		return RequeteSql.liste("getEmpruntsByEleve", EmpruntDao::mapEmprunt, ResultatWrap<List<Emprunt>>::new,
				SELECT + "m.num = ?" + TRI, num);
	}
}
