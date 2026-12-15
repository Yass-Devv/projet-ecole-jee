package com.s4m.jee.ecole.beans;

/**
 * Bean representant une chambre (table {@code chambre}).
 *
 * <p>Cle primaire : {@code no}. Cle etrangere : {@code num} vers {@code eleve.num}
 * ({@code null} = chambre libre).</p>
 */
public class Chambre {
	/** Numero identifiant de la chambre (cle primaire). */
	private int no;
	/** Numero de l'eleve occupant, {@code null} si la chambre est libre. */
	private String num;
	/** Prix de location de la chambre. */
	private double prix;

	/** Construit une chambre vide. */
	public Chambre() {
	}

	/**
	 * Construit une chambre complete.
	 *
	 * @param no   numero de la chambre
	 * @param num  numero de l'eleve occupant ({@code null} si libre)
	 * @param prix prix de location
	 */
	public Chambre(int no, String num, double prix) {
		this.no = no;
		this.num = num;
		this.prix = prix;
	}

	/**
	 * Retourne le numero de la chambre.
	 *
	 * @return le numero identifiant
	 */
	public int getNo() {
		return no;
	}

	/**
	 * Modifie le numero de la chambre.
	 *
	 * @param no le nouveau numero
	 */
	public void setNo(int no) {
		this.no = no;
	}

	/**
	 * Retourne le numero de l'eleve occupant.
	 *
	 * @return le numero de l'occupant, {@code null} si la chambre est libre
	 */
	public String getNum() {
		return num;
	}

	/**
	 * Modifie l'eleve occupant.
	 *
	 * @param num le numero du nouvel occupant ({@code null} pour liberer la chambre)
	 */
	public void setNum(String num) {
		this.num = num;
	}

	/**
	 * Retourne le prix de location.
	 *
	 * @return le prix
	 */
	public double getPrix() {
		return prix;
	}

	/**
	 * Modifie le prix de location.
	 *
	 * @param prix le nouveau prix
	 */
	public void setPrix(double prix) {
		this.prix = prix;
	}

	/**
	 * Representation textuelle de la chambre.
	 *
	 * @return tous les attributs de la chambre
	 */
	@Override
	public String toString() {
		return "Chambre [no=" + no + ", num=" + num + ", prix=" + prix + "]";
	}
}
