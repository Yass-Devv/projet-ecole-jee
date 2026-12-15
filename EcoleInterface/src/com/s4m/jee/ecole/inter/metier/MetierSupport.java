package com.s4m.jee.ecole.inter.metier;

import javax.servlet.http.HttpServletRequest;

import com.s4m.jee.ecole.wrappers.CodeResponse;

/**
 * Outils communs aux classes metier : noms des attributs de requete, page d'erreur
 * et traduction des codes {@link CodeResponse} en messages lisibles.
 */
public final class MetierSupport {

	/** Page d'erreur technique. */
	public static final String PAGE_ERREUR = "/WEB-INF/error.jsp";

	/** Attribut : message de succes d'un ajout. */
	public static final String ATTR_CONFIRMATION = "txtconfirmationadd";
	/** Attribut : message d'information / resultat. */
	public static final String ATTR_RESULTAT = "txtresult";
	/** Attribut : message d'erreur de saisie ou de regle metier. */
	public static final String ATTR_ERREUR_SAISIE = "txterro";
	/** Attribut : message d'erreur technique (affiche par error.jsp). */
	public static final String ATTR_ERREUR_TECHNIQUE = "txterreur";
	/** Attribut : titre d'une page de liste. */
	public static final String ATTR_TITRE_LISTE = "titreListe";

	private MetierSupport() {
	}

	/**
	 * Libelle d'un code de retour.
	 *
	 * @param code code {@link CodeResponse} ou nombre de lignes affectees
	 * @return description lisible du code
	 */
	public static String libelle(int code) {
		switch (code) {
		case CodeResponse.SUCCES:
			return "succes";
		case CodeResponse.AUCUN_RESULTAT:
			return "aucun resultat";
		case CodeResponse.ERREUR_SQL:
			return "erreur SQL";
		case CodeResponse.ERREUR_CONNEXION:
			return "connexion a la base impossible (MAMP est-il demarre ?)";
		case CodeResponse.DOUBLON:
			return "doublon (cle deja existante)";
		case CodeResponse.CONTRAINTE_FK:
			return "contrainte de cle etrangere";
		case CodeResponse.ERREUR_TECHNIQUE:
			return "erreur technique inattendue";
		default:
			return "code " + code;
		}
	}

	/**
	 * Prepare la page d'erreur technique.
	 *
	 * @param request   requete courante
	 * @param operation operation en echec (pour le message)
	 * @param code      code de retour du DAO
	 * @return {@link #PAGE_ERREUR}
	 */
	public static String erreurTechnique(HttpServletRequest request, String operation, int code) {
		request.setAttribute(ATTR_ERREUR_TECHNIQUE, "Erreur lors de l'operation \"" + operation + "\" : "
				+ libelle(code) + " (codeResponse = " + code + ").");
		return PAGE_ERREUR;
	}

	/**
	 * Pose un message d'erreur de saisie et retourne la page a afficher.
	 *
	 * @param request requete courante
	 * @param message message destine a l'utilisateur
	 * @param page    page a afficher (formulaire)
	 * @return {@code page}
	 */
	public static String erreurSaisie(HttpServletRequest request, String message, String page) {
		request.setAttribute(ATTR_ERREUR_SAISIE, message);
		return page;
	}

	/**
	 * Pose un message de resultat et retourne la page a afficher.
	 *
	 * @param request requete courante
	 * @param message message destine a l'utilisateur
	 * @param page    page a afficher
	 * @return {@code page}
	 */
	public static String resultat(HttpServletRequest request, String message, String page) {
		request.setAttribute(ATTR_RESULTAT, message);
		return page;
	}

	/**
	 * Pose un message de confirmation d'ajout et retourne la page a afficher.
	 *
	 * @param request requete courante
	 * @param message message destine a l'utilisateur
	 * @param page    page a afficher
	 * @return {@code page}
	 */
	public static String confirmation(HttpServletRequest request, String message, String page) {
		request.setAttribute(ATTR_CONFIRMATION, message);
		return page;
	}
}
