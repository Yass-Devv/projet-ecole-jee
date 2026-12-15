package com.s4m.jee.ecole.wrappers;

import com.s4m.jee.ecole.beans.Inscrit;

/**
 * Wrapper du resultat d'une lecture unitaire d'une inscription par {@link com.s4m.jee.ecole.dao.InscritDao}.
 *
 * <p>Associe l'objet {@link Inscrit} lu en base a un code de retour :</p>
 * <ul>
 *   <li>{@link CodeResponse#SUCCES} (1) : l'objet a ete trouve, {@link #getInscrit()} est non {@code null} ;</li>
 *   <li>{@link CodeResponse#AUCUN_RESULTAT} (0) : aucune ligne en base, l'objet est {@code null} ;</li>
 *   <li>code negatif ({@link CodeResponse#ERREUR_SQL}, {@link CodeResponse#ERREUR_CONNEXION},
 *       {@link CodeResponse#ERREUR_TECHNIQUE}) : erreur, l'objet est {@code null}.</li>
 * </ul>
 */
public class InscritWrap {

	/** Objet lu en base, ou {@code null} si non trouve / en erreur. */
	private Inscrit inscrit;

	/** Code de retour de la lecture (voir {@link CodeResponse}). */
	private int codeResponse;

	/** Construit un wrapper vide : objet {@code null}, code {@link CodeResponse#AUCUN_RESULTAT}. */
	public InscritWrap() {
		this(null, CodeResponse.AUCUN_RESULTAT);
	}

	/**
	 * Construit un wrapper complet.
	 *
	 * @param inscrit objet lu en base (ou {@code null})
	 * @param codeResponse code de retour (voir {@link CodeResponse})
	 */
	public InscritWrap(Inscrit inscrit, int codeResponse) {
		this.inscrit = inscrit;
		this.codeResponse = codeResponse;
	}

	/**
	 * Retourne l'objet lu en base.
	 *
	 * @return l'objet, ou {@code null} si le code n'est pas {@link CodeResponse#SUCCES}
	 */
	public Inscrit getInscrit() {
		return inscrit;
	}

	/**
	 * Modifie l'objet porte par le wrapper.
	 *
	 * @param inscrit le nouvel objet
	 */
	public void setInscrit(Inscrit inscrit) {
		this.inscrit = inscrit;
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
		return "InscritWrap [codeResponse=" + codeResponse + ", inscrit=" + inscrit + "]";
	}
}
