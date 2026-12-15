package com.s4m.jee.ecole.beans;

import java.sql.Timestamp;
/** Compte de l'application. */
public class Utilisateur {
	/** Role : gestion complete. */
	public static final String ADMIN = "ADMIN";
	/** Role : consultation seule. */
	public static final String USER = "USER";

	private final int id;
	private final String login;
	private final String motDePasse;
	private final String role;
	private final Timestamp dateCreation;

	/**
	 * Construit l'objet complet.
	 *
	 * @param id l'identifiant technique
	 * @param login l'identifiant de connexion
	 * @param motDePasse l'empreinte du mot de passe
	 * @param role le role
	 * @param dateCreation la date de creation
	 */
	public Utilisateur(int id, String login, String motDePasse, String role, Timestamp dateCreation) {
		this.id = id;
		this.login = login;
		this.motDePasse = motDePasse;
		this.role = role;
		this.dateCreation = dateCreation;
	}

	/**
	 * Retourne l'identifiant technique.
	 *
	 * @return l'identifiant technique
	 */
	public int getId() {
		return id;
	}

	/**
	 * Retourne l'identifiant de connexion.
	 *
	 * @return l'identifiant de connexion
	 */
	public String getLogin() {
		return login;
	}

	/**
	 * Retourne l'empreinte du mot de passe.
	 *
	 * @return l'empreinte du mot de passe
	 */
	public String getMotDePasse() {
		return motDePasse;
	}

	/**
	 * Retourne le role.
	 *
	 * @return le role
	 */
	public String getRole() {
		return role;
	}

	/**
	 * Retourne la date de creation.
	 *
	 * @return la date de creation
	 */
	public Timestamp getDateCreation() {
		return dateCreation;
	}

	/**
	 * Indique si le compte est administrateur.
	 *
	 * @return {@code true} pour le role {@link #ADMIN}
	 */
	public boolean isAdmin() {
		return ADMIN.equals(role);
	}
}
