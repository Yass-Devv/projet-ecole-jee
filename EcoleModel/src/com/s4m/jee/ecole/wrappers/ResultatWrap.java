package com.s4m.jee.ecole.wrappers;

/**
 * Wrapper generique : une valeur (bean ou liste) et son code de retour.
 *
 * @param <T> type de la valeur
 */
public class ResultatWrap<T> {

	private final T valeur;
	private final int codeResponse;

	/**
	 * Construit un resultat.
	 *
	 * @param valeur       valeur lue, {@code null} si absente ou en cas d'erreur
	 * @param codeResponse code de {@link CodeResponse}
	 */
	public ResultatWrap(T valeur, int codeResponse) {
		this.valeur = valeur;
		this.codeResponse = codeResponse;
	}

	/**
	 * Retourne la valeur lue.
	 *
	 * @return la valeur, {@code null} si absente ou en cas d'erreur
	 */
	public T getValeur() {
		return valeur;
	}

	/**
	 * Retourne le code de retour.
	 *
	 * @return un code de {@link CodeResponse}
	 */
	public int getCodeResponse() {
		return codeResponse;
	}
}
