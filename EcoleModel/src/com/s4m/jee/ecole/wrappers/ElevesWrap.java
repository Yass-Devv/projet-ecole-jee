package com.s4m.jee.ecole.wrappers;

import java.util.ArrayList;
import java.util.List;

import com.s4m.jee.ecole.beans.Eleve;

/**
 * Wrapper du resultat d'une lecture multiple d'eleves par {@link com.s4m.jee.ecole.dao.EleveDao}
 * (methodes {@code getAll...} et recherches retournant plusieurs lignes).
 *
 * <ul>
 *   <li>{@link CodeResponse#SUCCES} (1) : la liste contient au moins un element ;</li>
 *   <li>{@link CodeResponse#AUCUN_RESULTAT} (0) : la liste est vide (mais non {@code null}) ;</li>
 *   <li>code negatif : erreur, la liste est {@code null}.</li>
 * </ul>
 */
public class ElevesWrap {

	/** Liste lue en base : vide si aucun resultat, {@code null} en cas d'erreur. */
	private List<Eleve> eleves;

	/** Code de retour de la lecture (voir {@link CodeResponse}). */
	private int codeResponse;

	/** Construit un wrapper vide : liste vide, code {@link CodeResponse#AUCUN_RESULTAT}. */
	public ElevesWrap() {
		this(new ArrayList<>(), CodeResponse.AUCUN_RESULTAT);
	}

	/**
	 * Construit un wrapper complet.
	 *
	 * @param eleves liste lue en base (vide si aucun resultat, {@code null} en cas d'erreur)
	 * @param codeResponse code de retour (voir {@link CodeResponse})
	 */
	public ElevesWrap(List<Eleve> eleves, int codeResponse) {
		this.eleves = eleves;
		this.codeResponse = codeResponse;
	}

	/**
	 * Retourne la liste lue en base.
	 *
	 * @return la liste (vide si code 0, {@code null} si code negatif)
	 */
	public List<Eleve> getEleves() {
		return eleves;
	}

	/**
	 * Modifie la liste portee par le wrapper.
	 *
	 * @param eleves la nouvelle liste
	 */
	public void setEleves(List<Eleve> eleves) {
		this.eleves = eleves;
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
		return "ElevesWrap [codeResponse=" + codeResponse + ", taille=" + (eleves == null ? "null" : eleves.size()) + "]";
	}
}
