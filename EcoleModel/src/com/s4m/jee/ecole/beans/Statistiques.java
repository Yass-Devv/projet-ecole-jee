package com.s4m.jee.ecole.beans;
/** Chiffres affiches sur le tableau de bord. */
public class Statistiques {

	/** Cree des statistiques a zero. */
	public Statistiques() {
		super();
	}
	private int eleves;
	private int loges;
	private int chambres;
	private int places;
	private int livres;
	private int empruntes;
	private int uvs;
	private int inscriptions;
	private int nonNotees;
	private Double moyenne;

	/**
	 * Retourne le nombre d'eleves.
	 *
	 * @return le nombre d'eleves
	 */
	public int getEleves() {
		return eleves;
	}

	/**
	 * Modifie le nombre d'eleves.
	 *
	 * @param eleves nouvelle valeur
	 */
	public void setEleves(int eleves) {
		this.eleves = eleves;
	}

	/**
	 * Retourne le nombre d'eleves loges.
	 *
	 * @return le nombre d'eleves loges
	 */
	public int getLoges() {
		return loges;
	}

	/**
	 * Modifie le nombre d'eleves loges.
	 *
	 * @param loges nouvelle valeur
	 */
	public void setLoges(int loges) {
		this.loges = loges;
	}

	/**
	 * Retourne le nombre de chambres.
	 *
	 * @return le nombre de chambres
	 */
	public int getChambres() {
		return chambres;
	}

	/**
	 * Modifie le nombre de chambres.
	 *
	 * @param chambres nouvelle valeur
	 */
	public void setChambres(int chambres) {
		this.chambres = chambres;
	}

	/**
	 * Retourne le nombre total de places.
	 *
	 * @return le nombre total de places
	 */
	public int getPlaces() {
		return places;
	}

	/**
	 * Modifie le nombre total de places.
	 *
	 * @param places nouvelle valeur
	 */
	public void setPlaces(int places) {
		this.places = places;
	}

	/**
	 * Retourne le nombre de livres.
	 *
	 * @return le nombre de livres
	 */
	public int getLivres() {
		return livres;
	}

	/**
	 * Modifie le nombre de livres.
	 *
	 * @param livres nouvelle valeur
	 */
	public void setLivres(int livres) {
		this.livres = livres;
	}

	/**
	 * Retourne le nombre de livres empruntes.
	 *
	 * @return le nombre de livres empruntes
	 */
	public int getEmpruntes() {
		return empruntes;
	}

	/**
	 * Modifie le nombre de livres empruntes.
	 *
	 * @param empruntes nouvelle valeur
	 */
	public void setEmpruntes(int empruntes) {
		this.empruntes = empruntes;
	}

	/**
	 * Retourne le nombre d'UV.
	 *
	 * @return le nombre d'UV
	 */
	public int getUvs() {
		return uvs;
	}

	/**
	 * Modifie le nombre d'UV.
	 *
	 * @param uvs nouvelle valeur
	 */
	public void setUvs(int uvs) {
		this.uvs = uvs;
	}

	/**
	 * Retourne le nombre d'inscriptions.
	 *
	 * @return le nombre d'inscriptions
	 */
	public int getInscriptions() {
		return inscriptions;
	}

	/**
	 * Modifie le nombre d'inscriptions.
	 *
	 * @param inscriptions nouvelle valeur
	 */
	public void setInscriptions(int inscriptions) {
		this.inscriptions = inscriptions;
	}

	/**
	 * Retourne le nombre d'inscriptions sans note.
	 *
	 * @return le nombre d'inscriptions sans note
	 */
	public int getNonNotees() {
		return nonNotees;
	}

	/**
	 * Modifie le nombre d'inscriptions sans note.
	 *
	 * @param nonNotees nouvelle valeur
	 */
	public void setNonNotees(int nonNotees) {
		this.nonNotees = nonNotees;
	}

	/**
	 * Retourne la moyenne generale ({@code null} sans note).
	 *
	 * @return la moyenne generale ({@code null} sans note)
	 */
	public Double getMoyenne() {
		return moyenne;
	}

	/**
	 * Modifie la moyenne generale ({@code null} sans note).
	 *
	 * @param moyenne nouvelle valeur
	 */
	public void setMoyenne(Double moyenne) {
		this.moyenne = moyenne;
	}

	/**
	 * Taux d'occupation des chambres.
	 *
	 * @return pourcentage entier, 0 s'il n'y a aucune place
	 */
	public int getTauxOccupation() {
		return places == 0 ? 0 : 100 * loges / places;
	}

	/**
	 * Part des livres actuellement empruntes.
	 *
	 * @return pourcentage entier, 0 s'il n'y a aucun livre
	 */
	public int getTauxEmprunt() {
		return livres == 0 ? 0 : 100 * empruntes / livres;
	}
}
