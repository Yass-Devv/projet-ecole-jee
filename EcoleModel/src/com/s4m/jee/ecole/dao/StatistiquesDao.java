package com.s4m.jee.ecole.dao;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.s4m.jee.ecole.beans.Statistiques;
import com.s4m.jee.ecole.wrappers.ResultatWrap;

/** Chiffres du tableau de bord, calcules en une seule requete. */
public final class StatistiquesDao {

	private static final String SQL = "SELECT (SELECT COUNT(*) FROM eleve) AS eleves,"
			+ " (SELECT COUNT(*) FROM eleve WHERE no IS NOT NULL) AS loges,"
			+ " (SELECT COUNT(*) FROM chambre) AS chambres,"
			+ " (SELECT COALESCE(SUM(capacite), 0) FROM chambre) AS places,"
			+ " (SELECT COUNT(*) FROM livre) AS livres,"
			+ " (SELECT COUNT(*) FROM livre WHERE num IS NOT NULL) AS empruntes,"
			+ " (SELECT COUNT(*) FROM uv) AS uvs,"
			+ " (SELECT COUNT(*) FROM inscrit) AS inscriptions,"
			+ " (SELECT COUNT(*) FROM inscrit WHERE note IS NULL) AS nonNotees,"
			+ " (SELECT AVG(note) FROM inscrit) AS moyenne";

	private StatistiquesDao() {
	}

	private static Statistiques mapStatistiques(ResultSet rs) throws SQLException {
		Statistiques s = new Statistiques();
		s.setEleves(rs.getInt("eleves"));
		s.setLoges(rs.getInt("loges"));
		s.setChambres(rs.getInt("chambres"));
		s.setPlaces(rs.getInt("places"));
		s.setLivres(rs.getInt("livres"));
		s.setEmpruntes(rs.getInt("empruntes"));
		s.setUvs(rs.getInt("uvs"));
		s.setInscriptions(rs.getInt("inscriptions"));
		s.setNonNotees(rs.getInt("nonNotees"));
		double moyenne = rs.getDouble("moyenne");
		s.setMoyenne(rs.wasNull() ? null : moyenne);
		return s;
	}

	/**
	 * Calcule les statistiques de l'ecole.
	 *
	 * @return resultat de code 1 ou negatif
	 */
	public static ResultatWrap<Statistiques> calculer() {
		return RequeteSql.un("statistiques", StatistiquesDao::mapStatistiques, ResultatWrap<Statistiques>::new, SQL);
	}
}
