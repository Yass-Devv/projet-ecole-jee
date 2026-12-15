package com.s4m.jee.ecole.wrappers;

import java.util.ArrayList;
import java.util.List;

import com.s4m.jee.ecole.beans.Inscrit;

/**
 * Wrapper du resultat d'une lecture multiple d'inscriptions par {@link com.s4m.jee.ecole.dao.InscritDao}
 * (methodes {@code getAll...} et recherches retournant plusieurs lignes).
 *
 * <ul>
 *   <li>{@link CodeResponse#SUCCES} (1) : la liste contient au moins un element ;</li>
 *   <li>{@link CodeResponse#AUCUN_RESULTAT} (0) : la liste est vide (mais non {@code null}) ;</li>
 *   <li>code negatif : erreur, la liste est {@code null}.</li>
 * </ul>
 */
public class InscritsWrap {

	/** Liste lue en base : vide si aucun resultat, {@code null} en cas d'erreur. */
	private List<Inscrit> inscrits;

	/** Code de retour de la lecture (voir {@link CodeResponse}). */
	private int codeResponse;

	/** Construit un wrapper vide : liste vide, code {@link CodeResponse#AUCUN_RESULTAT}. */
	public InscritsWrap() {
		this(new ArrayList<>(), CodeResponse.AUCUN_RESULTAT);
	}

	/**
	 * Construit un wrapper complet.
	 *
	 * @param inscrits liste lue en base (vide si aucun resultat, {@code null} en cas d'erreur)
	 * @param codeResponse code de retour (voir {@link CodeResponse})
	 */
	public InscritsWrap(List<Inscrit> inscrits, int codeResponse) {
		this.inscrits = inscrits;
		this.codeResponse = codeResponse;
	}

	/**
	 * Retourne la liste lue en base.
	 *
	 * @return la liste (vide si code 0, {@code null} si code negatif)
	 */
	public List<Inscrit> getInscrits() {
		return inscrits;
	}

	/**
	 * Modifie la liste portee par le wrapper.
	 *
	 * @param inscrits la nouvelle liste
	 */
	public void setInscrits(List<Inscrit> inscrits) {
		this.inscrits = inscrits;
	}

	/**
	 * Retourne le code de retour de la lecture.
	 *
	 * @return 1 si liste non vide, 0 si liste vide, negatif en cas d'erreur
	 */
	public int getCodeResponse() {
		return codeResponse;
	}

	/**
	 * Modifie le code de retour.
	 *
	 * @param codeResponse le nouveau code (voir {@link CodeResponse})
	 */
	public void setCodeResponse(int codeResponse) {
		this.codeResponse = codeResponse;
	}

	/**
	 * Representation textuelle du wrapper.
	 *
	 * @return le code de retour et la taille de la liste
	 */
	@Override
	public String toString() {
		return "InscritsWrap [codeResponse=" + codeResponse + ", taille=" + (inscrits == null ? "null" : inscrits.size()) + "]";
	}
}
