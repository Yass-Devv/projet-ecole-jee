package com.s4m.jee.ecole.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.s4m.jee.ecole.beans.Utilisateur;
import com.s4m.jee.ecole.wrappers.CodeResponse;
import com.s4m.jee.ecole.wrappers.ResultatWrap;

/** Acces aux comptes de l'application (table {@code utilisateur}). */
public final class UtilisateurDao {

	private static final String SELECT = "SELECT * FROM utilisateur";

	private UtilisateurDao() {
	}

	private static Utilisateur mapUtilisateur(ResultSet rs) throws SQLException {
		return new Utilisateur(rs.getInt("id"), rs.getString("login"), rs.getString("mot_de_passe"),
				rs.getString("role"), rs.getTimestamp("date_creation"));
	}

	/**
	 * Recherche un compte par son identifiant de connexion.
	 *
	 * @param login identifiant
	 * @return resultat de code 1, 0 (inconnu) ou negatif
	 */
	public static ResultatWrap<Utilisateur> getByLogin(String login) {
		return RequeteSql.un("getByLogin", UtilisateurDao::mapUtilisateur, ResultatWrap<Utilisateur>::new,
				SELECT + " WHERE login = ?", login);
	}

	/**
	 * Retourne tous les comptes.
	 *
	 * @return resultat de code 1, 0 ou negatif
	 */
	public static ResultatWrap<List<Utilisateur>> getAll() {
		return RequeteSql.liste("getAllUtilisateurs", UtilisateurDao::mapUtilisateur,
				ResultatWrap<List<Utilisateur>>::new, SELECT + " ORDER BY role, login");
	}

	/**
	 * Cree un compte.
	 *
	 * @param login     identifiant de connexion
	 * @param empreinte mot de passe deja hache
	 * @param role      {@link Utilisateur#ADMIN} ou {@link Utilisateur#USER}
	 * @return 1 si cree, {@link CodeResponse#DOUBLON} si l'identifiant est pris, autre code negatif sinon
	 */
	public static int creer(String login, String empreinte, String role) {
		return RequeteSql.ecrire("creerUtilisateur",
				"INSERT INTO utilisateur (login, mot_de_passe, role) VALUES (?, ?, ?)", login, empreinte, role);
	}

	/**
	 * Change le role d'un compte.
	 *
	 * @param login identifiant
	 * @param role  nouveau role
	 * @return 1 si modifie, 0 si inconnu, code negatif en cas d'erreur
	 */
	public static int changerRole(String login, String role) {
		return RequeteSql.ecrire("changerRole", "UPDATE utilisateur SET role = ? WHERE login = ?", role, login);
	}

	/**
	 * Remplace le mot de passe d'un compte.
	 *
	 * @param login     identifiant
	 * @param empreinte nouveau mot de passe deja hache
	 * @return 1 si modifie, 0 si inconnu, code negatif en cas d'erreur
	 */
	public static int changerMotDePasse(String login, String empreinte) {
		return RequeteSql.ecrire("changerMotDePasse", "UPDATE utilisateur SET mot_de_passe = ? WHERE login = ?",
				empreinte, login);
	}

	/**
	 * Supprime un compte.
	 *
	 * @param login identifiant
	 * @return 1 si supprime, 0 si inconnu, code negatif en cas d'erreur
	 */
	public static int supprimer(String login) {
		return RequeteSql.ecrire("supprimerUtilisateur", "DELETE FROM utilisateur WHERE login = ?", login);
	}
}
