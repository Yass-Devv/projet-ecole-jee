package com.s4m.jee.ecole.inter.securite;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Passage oblige de toutes les requetes : encodage UTF-8, en-tetes de securite, session
 * obligatoire et jeton CSRF sur chaque POST. Le role est verifie par le controleur, qui connait
 * l'action demandee.
 */
@WebFilter("/*")
public class FiltreSecurite implements Filter {

	/** Constructeur par defaut (instancie par le conteneur de servlets). */
	public FiltreSecurite() {
		super();
	}

	/** Adresse de la page de connexion. */
	public static final String CONNEXION = "/Connexion";

	@Override
	public void init(FilterConfig config) {
		// aucun parametre
	}

	@Override
	public void destroy() {
		// aucune ressource a liberer
	}

	@Override
	public void doFilter(ServletRequest req, ServletResponse rep, FilterChain chaine)
			throws IOException, ServletException {
		HttpServletRequest request = (HttpServletRequest) req;
		HttpServletResponse response = (HttpServletResponse) rep;
		request.setCharacterEncoding("UTF-8");
		response.setHeader("X-Content-Type-Options", "nosniff");
		response.setHeader("X-Frame-Options", "DENY");
		response.setHeader("Referrer-Policy", "same-origin");
		response.setHeader("Content-Security-Policy",
				"default-src 'self'; frame-ancestors 'none'; form-action 'self'; base-uri 'self'");

		String chemin = request.getServletPath();
		if (chemin.startsWith("/resources/")) {
			chaine.doFilter(req, rep);
			return;
		}
		// les pages privees ne doivent pas rester dans le cache apres la deconnexion
		response.setHeader("Cache-Control", "no-store");

		if (!CONNEXION.equals(chemin) && SessionUtil.utilisateur(request) == null) {
			memoriserCible(request);
			response.sendRedirect(request.getContextPath() + CONNEXION);
			return;
		}
		if ("POST".equals(request.getMethod()) && !SessionUtil.jetonValide(request)) {
			if (CONNEXION.equals(chemin)) { // session expiree pendant la saisie
				response.sendRedirect(request.getContextPath() + CONNEXION);
			} else {
				response.sendError(HttpServletResponse.SC_FORBIDDEN);
			}
			return;
		}
		chaine.doFilter(req, rep);
	}

	// seule une page du controleur, en GET, est rouverte apres la connexion
	private static void memoriserCible(HttpServletRequest request) {
		if ("GET".equals(request.getMethod()) && "/ControleurPrincipal".equals(request.getServletPath())
				&& request.getQueryString() != null) {
			request.getSession(true).setAttribute(SessionUtil.CIBLE,
					"/ControleurPrincipal?" + request.getQueryString());
		}
	}
}
