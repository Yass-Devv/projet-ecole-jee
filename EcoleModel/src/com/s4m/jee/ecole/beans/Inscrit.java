package com.s4m.jee.ecole.beans;

/**
 * Bean representant l'inscription d'un eleve a une UV (table {@code inscrit}).
 *
 * <p>Cle primaire composee : ({@code code}, {@code num}). Cles etrangeres :
 * {@code code} vers {@code uv.code} et {@code num} vers {@code eleve.num}.</p>
 */
public class Inscrit {
	/** Code de l'UV (cle etrangere vers {@code uv.code}). */
	private String code;
	/** Numero de l'eleve inscrit (cle etrangere vers {@code eleve.num}). */
	private String num;
	/** Note obtenue, {@code null} si pas encore notee. */
	private Double note;

	/** Nom de l'eleve (renseigne a la lecture). */
	private String nomEleve;
	/** Intitule de l'UV (renseigne a la lecture). */
	private String intituleUv;

	/** Construit une inscription vide. */
	public Inscrit() {
	}

	/**
	 * Construit une inscription complete.
	 *
	 * @param code code de l'UV
	 * @param num  numero de l'eleve
	 * @param note note obtenue ({@code null} si pas encore notee)
	 */
	public Inscrit(String code, String num, Double note) {
		this.code = code;
		this.num = num;
		this.note = note;
	}

	/**
	 * Retourne le code de l'UV.
	 *
	 * @return le code de l'UV
	 */
	public String getCode() {
		return code;
	}

	/**
	 * Modifie le code de l'UV.
	 *
	 * @param code le nouveau code d'UV
	 */
	public void setCode(String code) {
		this.code = code;
	}

	/**
	 * Retourne le numero de l'eleve inscrit.
	 *
	 * @return le numero de l'eleve
	 */
	public String getNum() {
		return num;
	}

	/**
	 * Modifie le numero de l'eleve inscrit.
	 *
	 * @param num le nouveau numero d'eleve
	 */
	public void setNum(String num) {
		this.num = num;
	}

	/**
	 * Retourne la note obtenue.
	 *
	 * @return la note, {@code null} si pas encore notee
	 */
	public Double getNote() {
		return note;
	}

	/**
	 * Modifie la note obtenue.
	 *
	 * @param note la nouvelle note ({@code null} pour effacer la note)
	 */
	public void setNote(Double note) {
		this.note = note;
	}


	/**
	 * Retourne le nom de l'eleve.
	 *
	 * @return le nom de l'eleve
	 */
	public String getNomEleve() {
		return nomEleve;
	}

	/**
	 * Modifie le nom de l'eleve.
	 *
	 * @param nomEleve nouvelle valeur
	 */
	public void setNomEleve(String nomEleve) {
		this.nomEleve = nomEleve;
	}

	/**
	 * Retourne l'intitule de l'UV.
	 *
	 * @return l'intitule de l'UV
	 */
	public String getIntituleUv() {
		return intituleUv;
	}

	/**
	 * Modifie l'intitule de l'UV.
	 *
	 * @param intituleUv nouvelle valeur
	 */
	public void setIntituleUv(String intituleUv) {
		this.intituleUv = intituleUv;
	}

	/**
	 * Representation textuelle de l'inscription.
	 *
	 * @return tous les attributs de l'inscription
	 */
	@Override
	public String toString() {
		return "Inscrit [code=" + code + ", num=" + num + ", note=" + note + "]";
	}
}
