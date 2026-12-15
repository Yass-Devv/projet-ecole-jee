package com.s4m.jee.ecole.beans;

import java.sql.Timestamp;
/** Un pret de l'historique des emprunts, en cours si {@code dateRetour} est {@code null}. */
public class Emprunt {
	private final String cote;
	private final String titre;
	private final String num;
	private final String nom;
	private final Timestamp dateEmprunt;
	private final Timestamp dateRetour;

	/**
	 * Construit l'objet complet.
	 *
	 * @param cote la cote du livre
	 * @param titre le titre du livre
	 * @param num le numero de l'emprunteur
	 * @param nom le nom de l'emprunteur
	 * @param dateEmprunt la date de l'emprunt
	 * @param dateRetour la date du retour
	 */
	public Emprunt(String cote, String titre, String num, String nom, Timestamp dateEmprunt, Timestamp dateRetour) {
		this.cote = cote;
		this.titre = titre;
		this.num = num;
		this.nom = nom;
		this.dateEmprunt = dateEmprunt;
		this.dateRetour = dateRetour;
	}

	/**
	 * Retourne la cote du livre.
	 *
	 * @return la cote du livre
	 */
	public String getCote() {
		return cote;
	}

	/**
	 * Retourne le titre du livre.
	 *
	 * @return le titre du livre
	 */
	public String getTitre() {
		return titre;
	}

	/**
	 * Retourne le numero de l'emprunteur.
	 *
	 * @return le numero de l'emprunteur
	 */
	public String getNum() {
		return num;
	}

	/**
	 * Retourne le nom de l'emprunteur.
	 *
	 * @return le nom de l'emprunteur
	 */
	public String getNom() {
		return nom;
	}

	/**
	 * Retourne la date de l'emprunt.
	 *
	 * @return la date de l'emprunt
	 */
	public Timestamp getDateEmprunt() {
		return dateEmprunt;
	}

	/**
	 * Retourne la date du retour.
	 *
	 * @return la date du retour
	 */
	public Timestamp getDateRetour() {
		return dateRetour;
	}
}
