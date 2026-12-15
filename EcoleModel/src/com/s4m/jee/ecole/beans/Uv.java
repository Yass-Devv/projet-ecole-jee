package com.s4m.jee.ecole.beans;

/**
 * Bean representant une unite de valeur / d'enseignement (table {@code uv}).
 *
 * <p>Cle primaire : {@code code}.</p>
 */
public class Uv {
	/** Code identifiant l'UV (cle primaire). */
	private String code;
	/** Nombre d'heures de cours (TINYINT en base : 0 a 127). */
	private int nbh;
	/** Nom du coordinateur, {@code null} si aucun. */
	private String coord;

	/** Intitule, {@code null} si non renseigne. */
	private String intitule;
	/** Nombre de credits. */
	private int credits;
	/** Nombre maximal d'inscrits. */
	private int capacite = 30;
	/** Nombre d'inscrits (calcule a la lecture). */
	private int inscrits;

	/** Construit une UV vide. */
	public Uv() {
	}

	/**
	 * Construit une UV complete.
	 *
	 * @param code  code de l'UV
	 * @param nbh   nombre d'heures de cours
	 * @param coord coordinateur ({@code null} si aucun)
	 */
	public Uv(String code, int nbh, String coord) {
		this.code = code;
		this.nbh = nbh;
		this.coord = coord;
	}

	/**
	 * Retourne le code de l'UV.
	 *
	 * @return le code
	 */
	public String getCode() {
		return code;
	}

	/**
	 * Modifie le code de l'UV.
	 *
	 * @param code le nouveau code
	 */
	public void setCode(String code) {
		this.code = code;
	}

	/**
	 * Retourne le nombre d'heures de cours.
	 *
	 * @return le nombre d'heures
	 */
	public int getNbh() {
		return nbh;
	}

	/**
	 * Modifie le nombre d'heures de cours.
	 *
	 * @param nbh le nouveau nombre d'heures
	 */
	public void setNbh(int nbh) {
		this.nbh = nbh;
	}

	/**
	 * Retourne le coordinateur de l'UV.
	 *
	 * @return le coordinateur, {@code null} si aucun
	 */
	public String getCoord() {
		return coord;
	}

	/**
	 * Modifie le coordinateur de l'UV.
	 *
	 * @param coord le nouveau coordinateur ({@code null} si aucun)
	 */
	public void setCoord(String coord) {
		this.coord = coord;
	}

	/**
	 * Construit une UV avec toutes ses informations.
	 *
	 * @param code     code de l'UV
	 * @param nbh      nombre d'heures de cours
	 * @param coord    coordinateur ({@code null} si aucun)
	 * @param intitule intitule ({@code null} si non renseigne)
	 * @param credits  nombre de credits
	 * @param capacite nombre maximal d'inscrits
	 */
	public Uv(String code, int nbh, String coord, String intitule, int credits, int capacite) {
		this(code, nbh, coord);
		this.intitule = intitule;
		this.credits = credits;
		this.capacite = capacite;
	}

	/**
	 * Retourne l'intitule.
	 *
	 * @return l'intitule
	 */
	public String getIntitule() {
		return intitule;
	}

	/**
	 * Modifie l'intitule.
	 *
	 * @param intitule nouvelle valeur
	 */
	public void setIntitule(String intitule) {
		this.intitule = intitule;
	}

	/**
	 * Retourne le nombre de credits.
	 *
	 * @return le nombre de credits
	 */
	public int getCredits() {
		return credits;
	}

	/**
	 * Modifie le nombre de credits.
	 *
	 * @param credits nouvelle valeur
	 */
	public void setCredits(int credits) {
		this.credits = credits;
	}

	/**
	 * Retourne le nombre maximal d'inscrits.
	 *
	 * @return le nombre maximal d'inscrits
	 */
	public int getCapacite() {
		return capacite;
	}

	/**
	 * Modifie le nombre maximal d'inscrits.
	 *
	 * @param capacite nouvelle valeur
	 */
	public void setCapacite(int capacite) {
		this.capacite = capacite;
	}

	/**
	 * Retourne le nombre d'inscrits.
	 *
	 * @return le nombre d'inscrits
	 */
	public int getInscrits() {
		return inscrits;
	}

	/**
	 * Modifie le nombre d'inscrits.
	 *
	 * @param inscrits nouvelle valeur
	 */
	public void setInscrits(int inscrits) {
		this.inscrits = inscrits;
	}

	/**
	 * Indique s'il ne reste aucune place.
	 *
	 * @return {@code true} si l'UV est pleine
	 */
	public boolean isComplete() {
		return inscrits >= capacite;
	}

	/**
	 * Representation textuelle de l'UV.
	 *
	 * @return tous les attributs de l'UV
	 */
	@Override
	public String toString() {
		return "Uv [code=" + code + ", nbh=" + nbh + ", coord=" + coord + "]";
	}
}
