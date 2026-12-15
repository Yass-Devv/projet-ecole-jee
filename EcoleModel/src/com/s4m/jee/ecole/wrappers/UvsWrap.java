package com.s4m.jee.ecole.wrappers;

import java.util.ArrayList;
import java.util.List;

import com.s4m.jee.ecole.beans.Uv;

/**
 * Wrapper du resultat d'une lecture multiple d'UV par {@link com.s4m.jee.ecole.dao.UvDao}
 * (methodes {@code getAll...} et recherches retournant plusieurs lignes).
 *
 * <ul>
 *   <li>{@link CodeResponse#SUCCES} (1) : la liste contient au moins un element ;</li>
 *   <li>{@link CodeResponse#AUCUN_RESULTAT} (0) : la liste est vide (mais non {@code null}) ;</li>
 *   <li>code negatif : erreur, la liste est {@code null}.</li>
 * </ul>
 */
public class UvsWrap {

	/** Liste lue en base : vide si aucun resultat, {@code null} en cas d'erreur. */
	private List<Uv> uvs;

	/** Code de retour de la lecture (voir {@link CodeResponse}). */
	private int codeResponse;

	/** Construit un wrapper vide : liste vide, code {@link CodeResponse#AUCUN_RESULTAT}. */
	public UvsWrap() {
		this(new ArrayList<>(), CodeResponse.AUCUN_RESULTAT);
	}

	/**
	 * Construit un wrapper complet.
	 *
	 * @param uvs liste lue en base (vide si aucun resultat, {@code null} en cas d'erreur)
	 * @param codeResponse code de retour (voir {@link CodeResponse})
	 */
	public UvsWrap(List<Uv> uvs, int codeResponse) {
		this.uvs = uvs;
		this.codeResponse = codeResponse;
	}

	/**
	 * Retourne la liste lue en base.
	 *
	 * @return la liste (vide si code 0, {@code null} si code negatif)
	 */
	public List<Uv> getUvs() {
		return uvs;
	}

	/**
	 * Modifie la liste portee par le wrapper.
	 *
	 * @param uvs la nouvelle liste
	 */
	public void setUvs(List<Uv> uvs) {
		this.uvs = uvs;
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
		return "UvsWrap [codeResponse=" + codeResponse + ", taille=" + (uvs == null ? "null" : uvs.size()) + "]";
	}
}
