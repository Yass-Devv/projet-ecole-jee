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
	 * Representation textuelle de l'UV.
	 *
	 * @return tous les attributs de l'UV
	 */
	@Override
	public String toString() {
		return "Uv [code=" + code + ", nbh=" + nbh + ", coord=" + coord + "]";
	}
}
