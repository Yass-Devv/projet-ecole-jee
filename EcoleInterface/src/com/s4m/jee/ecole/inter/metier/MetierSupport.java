package com.s4m.jee.ecole.inter.metier;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.s4m.jee.ecole.inter.securite.SessionUtil;
import com.s4m.jee.ecole.wrappers.CodeResponse;

/** Outils communs aux classes metier : messages, redirections, traduction des codes {@link CodeResponse}. */
public final class MetierSupport {

	/** Prefixe d'un resultat qui demande une redirection plutot qu'un affichage. */
	public static final String REDIRECTION = "redirect:";
	/** Attribut : message d'erreur de saisie affiche au-dessus d'un formulaire. */
	public static final String ATTR_ERREUR_SAISIE = "txterro";
	/** Attribut : message affiche par la page d'erreur. */
	public static final String ATTR_ERREUR_TECHNIQUE = "txterreur";
	/** Attribut : titre d'une page de liste. */
	public static final String ATTR_TITRE_LISTE = "titreListe";

	private MetierSupport() {
	}

	/**
	 * Libelle d'un code de retour.
	 *
	 * @param code code {@link CodeResponse}
	 * @return description lisible du code
	 */
	public static String libelle(int code) {
		switch (code) {
		case CodeResponse.SUCCES:
			return "succès";
		case CodeResponse.AUCUN_RESULTAT:
			return "élément introuvable";
		case CodeResponse.ERREUR_SQL:
			return "la base a refusé l'opération";
		case CodeResponse.ERREUR_CONNEXION:
			return "la base de données est injoignable";
		case CodeResponse.DOUBLON:
			return "cet identifiant existe déjà";
		case CodeResponse.CONTRAINTE_FK:
			return "un élément lié n'existe pas";
		case CodeResponse.COMPLET:
			return "il n'y a plus de place";
		case CodeResponse.CONFLIT:
			return "l'élément est déjà attribué";
		default:
			return "erreur technique inattendue";
		}
	}

	/**
	 * Affiche la page d'erreur technique.
	 *
	 * @param request   requete courante
	 * @param operation operation en echec
	 * @param code      code de retour du DAO
	 * @return {@link Vues#ERREUR}
	 */
	public static String erreurTechnique(HttpServletRequest request, String operation, int code) {
		request.setAttribute(ATTR_ERREUR_TECHNIQUE,
				"Échec de l'opération « " + operation + " » : " + libelle(code) + " (code " + code + ").");
		return Vues.ERREUR;
	}

	/**
	 * Reaffiche un formulaire avec un message d'erreur ; les valeurs saisies sont conservees.
	 *
	 * @param request requete courante
	 * @param message message destine a l'utilisateur
	 * @param vue     formulaire a reafficher
	 * @return {@code vue}
	 */
	public static String erreurSaisie(HttpServletRequest request, String message, String vue) {
		request.setAttribute(ATTR_ERREUR_SAISIE, message);
		return vue;
	}

	/**
	 * Redirige avec un message de succes.
	 *
	 * @param request requete courante
	 * @param message message affiche sur la page suivante
	 * @param cible   adresse construite par {@link #lien}
	 * @return resultat de redirection
	 */
	public static String succes(HttpServletRequest request, String message, String cible) {
		request.getSession(true).setAttribute(SessionUtil.FLASH_SUCCES, message);
		return REDIRECTION + cible;
	}

	/**
	 * Redirige avec un message d'erreur.
	 *
	 * @param request requete courante
	 * @param message message affiche sur la page suivante
	 * @param cible   adresse construite par {@link #lien}
	 * @return resultat de redirection
	 */
	public static String echec(HttpServletRequest request, String message, String cible) {
		request.getSession(true).setAttribute(SessionUtil.FLASH_ERREUR, message);
		return REDIRECTION + cible;
	}

	/**
	 * Construit l'adresse d'une action ; les valeurs sont encodees.
	 *
	 * @param action     action du controleur
	 * @param parametres nom1, valeur1, nom2, valeur2...
	 * @return adresse relative a l'application
	 */
	public static String lien(String action, Object... parametres) {
		StringBuilder url = new StringBuilder("/ControleurPrincipal?idaction=").append(action);
		for (int i = 0; i + 1 < parametres.length; i += 2) {
			url.append('&').append(parametres[i]).append('=')
					.append(URLEncoder.encode(String.valueOf(parametres[i + 1]), StandardCharsets.UTF_8));
		}
		return url.toString();
	}

	/**
	 * Lit un identifiant obligatoire.
	 *
	 * @param request requete courante
	 * @param nom     nom du parametre
	 * @return identifiant sans espaces autour, ou {@code null} s'il est vide ou trop long
	 */
	public static String lireId(HttpServletRequest request, String nom) {
		String v = request.getParameter(nom);
		return Validation.identifiantValide(v) ? v.trim() : null;
	}

	/**
	 * Indique si la liste demandee est en ordre decroissant.
	 *
	 * @param request requete courante
	 * @return {@code true} si {@code ordre=desc}
	 */
	public static boolean decroissant(HttpServletRequest request) {
		return "desc".equals(request.getParameter("ordre"));
	}

	/**
	 * Indique si l'utilisateur a confirme une suppression.
	 *
	 * @param request requete courante
	 * @return {@code true} si {@code confirmer=oui}
	 */
	public static boolean confirme(HttpServletRequest request) {
		return "oui".equals(request.getParameter("confirmer"));
	}

	/**
	 * Affiche la page de confirmation d'une suppression.
	 *
	 * @param request      requete courante
	 * @param question     question posee
	 * @param consequences effets de la suppression sur les elements lies
	 * @param action       action a renvoyer si l'utilisateur confirme
	 * @param champs       parametres a renvoyer avec l'action
	 * @param annuler      adresse du bouton Annuler
	 * @return {@link Vues#CONFIRMATION}
	 */
	public static String demanderConfirmation(HttpServletRequest request, String question, List<String> consequences,
			String action, Map<String, String> champs, String annuler) {
		request.setAttribute("question", question);
		request.setAttribute("consequences", consequences);
		request.setAttribute("action", action);
		request.setAttribute("champs", champs);
		request.setAttribute("annuler", annuler);
		return Vues.CONFIRMATION;
	}
}
