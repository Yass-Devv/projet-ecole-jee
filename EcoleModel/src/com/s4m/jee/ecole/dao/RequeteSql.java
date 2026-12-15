package com.s4m.jee.ecole.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

import com.s4m.jee.ecole.utils.DBAction;
import com.s4m.jee.ecole.wrappers.CodeResponse;

/**
 * Execution des requetes SQL, commune a tous les DAO : ouverture et fermeture de la connexion,
 * parametres, conversion des exceptions en codes {@link CodeResponse}.
 */
final class RequeteSql {

	private RequeteSql() {
	}

	/**
	 * Lit un seul objet.
	 *
	 * @param <T>     type du bean
	 * @param <W>     type du wrapper
	 * @param nom     nom de la methode appelante (trace console)
	 * @param mappeur lecture d'une ligne
	 * @param wrapper construction du wrapper (bean ou {@code null}, code)
	 * @param sql     requete
	 * @param params  parametres de la requete
	 * @return wrapper de code 1 (trouve), 0 (aucun resultat) ou negatif (erreur)
	 */
	static <T, W> W un(String nom, MappeurLigne<T> mappeur, BiFunction<T, Integer, W> wrapper, String sql,
			Object... params) {
		return RequeteSql.<T, W>liste(nom, mappeur,
				(l, code) -> wrapper.apply(l == null || l.isEmpty() ? null : l.get(0), code), sql, params);
	}

	/**
	 * Lit une liste d'objets.
	 *
	 * @param <T>     type du bean
	 * @param <W>     type du wrapper
	 * @param nom     nom de la methode appelante (trace console)
	 * @param mappeur lecture d'une ligne
	 * @param wrapper construction du wrapper (liste ou {@code null} en cas d'erreur, code)
	 * @param sql     requete
	 * @param params  parametres de la requete
	 * @return wrapper de code 1 (liste non vide), 0 (liste vide) ou negatif (erreur)
	 */
	static <T, W> W liste(String nom, MappeurLigne<T> mappeur, BiFunction<List<T>, Integer, W> wrapper, String sql,
			Object... params) {
		if (DBAction.DBConnexion() != null) {
			return wrapper.apply(null, CodeResponse.ERREUR_CONNEXION);
		}
		try (PreparedStatement ps = preparer(DBAction.getCon(), sql, params); ResultSet rs = ps.executeQuery()) {
			List<T> lignes = new ArrayList<>();
			while (rs.next()) {
				lignes.add(mappeur.lire(rs));
			}
			return wrapper.apply(lignes, lignes.isEmpty() ? CodeResponse.AUCUN_RESULTAT : CodeResponse.SUCCES);
		} catch (SQLException e) {
			System.out.println("Erreur " + nom + " : " + e.getMessage());
			return wrapper.apply(null, CodeResponse.ERREUR_SQL);
		} catch (RuntimeException e) {
			System.out.println("Erreur technique " + nom + " : " + e);
			return wrapper.apply(null, CodeResponse.ERREUR_TECHNIQUE);
		} finally {
			DBAction.DBClose();
		}
	}

	/**
	 * Execute une seule requete d'ecriture.
	 *
	 * @param nom    nom de la methode appelante (trace console)
	 * @param sql    requete INSERT, UPDATE ou DELETE
	 * @param params parametres de la requete
	 * @return nombre de lignes affectees, ou code negatif
	 */
	static int ecrire(String nom, String sql, Object... params) {
		return transaction(nom, con -> executer(con, sql, params));
	}

	/**
	 * Execute plusieurs requetes en tout ou rien : validation si tout reussit, annulation si une
	 * exception survient ou si l'operation retourne un code negatif.
	 *
	 * @param nom       nom de la methode appelante (trace console)
	 * @param operation requetes a executer
	 * @return resultat de l'operation, ou code negatif
	 */
	static int transaction(String nom, OperationSql operation) {
		if (DBAction.DBConnexion() != null) {
			return CodeResponse.ERREUR_CONNEXION;
		}
		Connection con = DBAction.getCon();
		try {
			con.setAutoCommit(false);
			int resultat = operation.executer(con);
			if (resultat < 0) {
				con.rollback();
			} else {
				con.commit();
			}
			return resultat;
		} catch (SQLException e) {
			annuler(con);
			return DBAction.codeErreur(e, nom);
		} catch (RuntimeException e) {
			annuler(con);
			System.out.println("Erreur technique " + nom + " : " + e);
			return CodeResponse.ERREUR_TECHNIQUE;
		} finally {
			DBAction.DBClose();
		}
	}

	/**
	 * Execute une requete d'ecriture dans une transaction en cours.
	 *
	 * @param con    connexion de la transaction
	 * @param sql    requete
	 * @param params parametres
	 * @return nombre de lignes affectees
	 * @throws SQLException en cas d'erreur SQL
	 */
	static int executer(Connection con, String sql, Object... params) throws SQLException {
		try (PreparedStatement ps = preparer(con, sql, params)) {
			return ps.executeUpdate();
		}
	}

	/**
	 * Lit la premiere colonne de la premiere ligne dans une transaction en cours.
	 *
	 * @param con    connexion de la transaction
	 * @param sql    requete
	 * @param params parametres
	 * @return la valeur en texte dans un tableau d'un element, ou {@code null} s'il n'y a aucune ligne
	 * @throws SQLException en cas d'erreur SQL
	 */
	static String[] valeur(Connection con, String sql, Object... params) throws SQLException {
		try (PreparedStatement ps = preparer(con, sql, params); ResultSet rs = ps.executeQuery()) {
			return rs.next() ? new String[] { rs.getString(1) } : null;
		}
	}

	/**
	 * Clause ORDER BY sure : la colonne est choisie dans une liste blanche, jamais recopiee de la saisie.
	 *
	 * @param tri       colonne demandee
	 * @param decroissant ordre inverse
	 * @param colonnes  colonnes autorisees ; la premiere est utilisee par defaut
	 * @return clause a ajouter a la requete
	 */
	static String trier(String tri, boolean decroissant, String... colonnes) {
		String colonne = colonnes[0];
		for (String c : colonnes) {
			if (c.equals(tri)) {
				colonne = c;
			}
		}
		return " ORDER BY " + colonne + (decroissant ? " DESC" : " ASC");
	}

	/**
	 * Motif LIKE "contient", avec echappement des caracteres speciaux.
	 *
	 * @param texte texte recherche (peut etre {@code null})
	 * @return motif, {@code %} si le texte est vide
	 */
	static String contient(String texte) {
		if (texte == null || texte.trim().isEmpty()) {
			return "%";
		}
		return "%" + texte.trim().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
	}

	/**
	 * Chaine vide enregistree comme {@code NULL}.
	 *
	 * @param s texte
	 * @return {@code null} si le texte est vide
	 */
	static String nullSiVide(String s) {
		return s == null || s.trim().isEmpty() ? null : s;
	}

	private static PreparedStatement preparer(Connection con, String sql, Object... params) throws SQLException {
		PreparedStatement ps = con.prepareStatement(sql);
		for (int i = 0; i < params.length; i++) {
			ps.setObject(i + 1, params[i]);
		}
		return ps;
	}

	private static void annuler(Connection con) {
		try {
			con.rollback();
		} catch (SQLException e) {
			System.out.println("Annulation impossible : " + e.getMessage());
		}
	}
}
