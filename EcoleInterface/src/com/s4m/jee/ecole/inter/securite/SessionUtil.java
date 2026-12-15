package com.s4m.jee.ecole.inter.securite;

import java.security.SecureRandom;
import java.util.Base64;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import com.s4m.jee.ecole.beans.Utilisateur;

/** Donnees gardees en session : utilisateur connecte, jeton CSRF et message a afficher apres redirection. */
public final class SessionUtil {

	/** Attribut : {@link Utilisateur} connecte. */
	public static final String UTILISATEUR = "utilisateur";
	/** Attribut et champ de formulaire : jeton CSRF. */
	public static final String CSRF = "csrf";
	/** Attribut : message de succes, affiche une seule fois. */
	public static final String FLASH_SUCCES = "flashSucces";
	/** Attribut : message d'erreur, affiche une seule fois. */
	public static final String FLASH_ERREUR = "flashErreur";
	/** Attribut : page demandee avant la connexion. */
	public static final String CIBLE = "cible";

	private SessionUtil() {
	}

	/**
	 * Ouvre une session neuve pour un utilisateur. L'ancienne session est detruite, ce qui empeche
	 * la reutilisation d'un identifiant de session connu avant la connexion.
	 *
	 * @param request     requete de connexion
	 * @param utilisateur utilisateur authentifie
	 */
	public static void ouvrir(HttpServletRequest request, Utilisateur utilisateur) {
		fermer(request);
		HttpSession session = request.getSession(true);
		session.setAttribute(UTILISATEUR, utilisateur);
		session.setAttribute(CSRF, nouveauJeton());
	}

	/**
	 * Detruit la session.
	 *
	 * @param request requete courante
	 */
	public static void fermer(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		if (session != null) {
			session.invalidate();
		}
	}

	/**
	 * Retourne l'utilisateur connecte.
	 *
	 * @param request requete courante
	 * @return l'utilisateur, {@code null} si personne n'est connecte
	 */
	public static Utilisateur utilisateur(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		return session == null ? null : (Utilisateur) session.getAttribute(UTILISATEUR);
	}

	/**
	 * Verifie le jeton CSRF d'un formulaire : il prouve que le formulaire vient de notre site.
	 *
	 * @param request requete POST
	 * @return {@code true} si le jeton envoye est celui de la session
	 */
	public static boolean jetonValide(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		Object attendu = session == null ? null : session.getAttribute(CSRF);
		return attendu != null && attendu.equals(request.getParameter(CSRF));
	}

	/**
	 * Cree le jeton CSRF de la session s'il n'existe pas (page de connexion).
	 *
	 * @param request requete courante
	 */
	public static void preparerJeton(HttpServletRequest request) {
		HttpSession session = request.getSession(true);
		if (session.getAttribute(CSRF) == null) {
			session.setAttribute(CSRF, nouveauJeton());
		}
	}

	private static String nouveauJeton() {
		byte[] octets = new byte[32];
		new SecureRandom().nextBytes(octets);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(octets);
	}
}
