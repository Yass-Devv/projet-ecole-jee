package com.s4m.jee.ecole.inter.controleur;

import java.util.function.Function;

import javax.servlet.http.HttpServletRequest;

/**
 * Une action du controleur.
 *
 * @param traitement traitement metier ; retourne la vue, ou une adresse prefixee par {@code redirect:}
 * @param ecriture   {@code true} si l'action modifie des donnees : elle n'est acceptee qu'en POST
 * @param admin      {@code true} si l'action est reservee aux administrateurs
 */
public record Route(Function<HttpServletRequest, String> traitement, boolean ecriture, boolean admin) {

	/**
	 * Action de consultation, ouverte a tout utilisateur connecte.
	 *
	 * @param t traitement metier
	 * @return la route
	 */
	static Route lecture(Function<HttpServletRequest, String> t) {
		return new Route(t, false, false);
	}

	/**
	 * Page reservee aux administrateurs (formulaires, tableau de bord).
	 *
	 * @param t traitement metier
	 * @return la route
	 */
	static Route pageAdmin(Function<HttpServletRequest, String> t) {
		return new Route(t, false, true);
	}

	/**
	 * Modification de donnees, reservee aux administrateurs et au POST.
	 *
	 * @param t traitement metier
	 * @return la route
	 */
	static Route ecriture(Function<HttpServletRequest, String> t) {
		return new Route(t, true, true);
	}
}
