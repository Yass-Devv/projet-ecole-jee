package com.s4m.jee.ecole.wrappers;

import java.util.ArrayList;
import java.util.List;

import com.s4m.jee.ecole.beans.Chambre;

/**
 * Wrapper du resultat d'une lecture multiple de chambres par {@link com.s4m.jee.ecole.dao.ChambreDao}
 * (methodes {@code getAll...} et recherches retournant plusieurs lignes).
 *
 * <ul>
 *   <li>{@link CodeResponse#SUCCES} (1) : la liste contient au moins un element ;</li>
 *   <li>{@link CodeResponse#AUCUN_RESULTAT} (0) : la liste est vide (mais non {@code null}) ;</li>
 *   <li>code negatif : erreur, la liste est {@code null}.</li>
 * </ul>
 */
public class ChambresWrap {

	/** Liste lue en base : vide si aucun resultat, {@code null} en cas d'erreur. */
	private List<Chambre> chambres;

	/** Code de retour de la lecture (voir {@link CodeResponse}). */
	private int codeResponse;

	/** Construit un wrapper vide : liste vide, code {@link CodeResponse#AUCUN_RESULTAT}. */
	public ChambresWrap() {
		this(new ArrayList<>(), CodeResponse.AUCUN_RESULTAT);
	}

	/**
	 * Construit un wrapper complet.
	 *
	 * @param chambres liste lue en base (vide si aucun resultat, {@code null} en cas d'erreur)
	 * @param codeResponse code de retour (voir {@link CodeResponse})
	 */
	public ChambresWrap(List<Chambre> chambres, int codeResponse) {
		this.chambres = chambres;
		this.codeResponse = codeResponse;
	}

	/**
	 * Retourne la liste lue en base.
	 *
	 * @return la liste (vide si code 0, {@code null} si code negatif)
	 */
	public List<Chambre> getChambres() {
		return chambres;
	}

	/**
	 * Modifie la liste portee par le wrapper.
	 *
	 * @param chambres la nouvelle liste
	 */
	public void setChambres(List<Chambre> chambres) {
		this.chambres = chambres;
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
		return "ChambresWrap [codeResponse=" + codeResponse + ", taille=" + (chambres == null ? "null" : chambres.size()) + "]";
	}
}
