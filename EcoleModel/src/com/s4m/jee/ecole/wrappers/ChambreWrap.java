package com.s4m.jee.ecole.wrappers;

import com.s4m.jee.ecole.beans.Chambre;

/**
 * Wrapper du resultat d'une lecture unitaire d'une chambre par {@link com.s4m.jee.ecole.dao.ChambreDao}.
 *
 * <p>Associe l'objet {@link Chambre} lu en base a un code de retour :</p>
 * <ul>
 *   <li>{@link CodeResponse#SUCCES} (1) : l'objet a ete trouve, {@link #getChambre()} est non {@code null} ;</li>
 *   <li>{@link CodeResponse#AUCUN_RESULTAT} (0) : aucune ligne en base, l'objet est {@code null} ;</li>
 *   <li>code negatif ({@link CodeResponse#ERREUR_SQL}, {@link CodeResponse#ERREUR_CONNEXION},
 *       {@link CodeResponse#ERREUR_TECHNIQUE}) : erreur, l'objet est {@code null}.</li>
 * </ul>
 */
public class ChambreWrap {

	/** Objet lu en base, ou {@code null} si non trouve / en erreur. */
	private Chambre chambre;

	/** Code de retour de la lecture (voir {@link CodeResponse}). */
	private int codeResponse;

	/** Construit un wrapper vide : objet {@code null}, code {@link CodeResponse#AUCUN_RESULTAT}. */
	public ChambreWrap() {
		this(null, CodeResponse.AUCUN_RESULTAT);
	}

	/**
	 * Construit un wrapper complet.
	 *
	 * @param chambre objet lu en base (ou {@code null})
	 * @param codeResponse code de retour (voir {@link CodeResponse})
	 */
	public ChambreWrap(Chambre chambre, int codeResponse) {
		this.chambre = chambre;
		this.codeResponse = codeResponse;
	}

	/**
	 * Retourne l'objet lu en base.
	 *
	 * @return l'objet, ou {@code null} si le code n'est pas {@link CodeResponse#SUCCES}
	 */
	public Chambre getChambre() {
		return chambre;
	}

	/**
	 * Modifie l'objet porte par le wrapper.
	 *
	 * @param chambre le nouvel objet
	 */
	public void setChambre(Chambre chambre) {
		this.chambre = chambre;
	}

	/**
	 * Retourne le code de retour de la lecture.
	 *
	 * @return 1 si trouve, 0 si aucun resultat, negatif en cas d'erreur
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
	 * @return le code de retour et l'objet porte
	 */
	@Override
	public String toString() {
		return "ChambreWrap [codeResponse=" + codeResponse + ", chambre=" + chambre + "]";
	}
}
