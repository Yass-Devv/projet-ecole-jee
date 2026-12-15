package com.s4m.jee.ecole.inter.controleur;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.s4m.jee.ecole.beans.Utilisateur;
import com.s4m.jee.ecole.dao.UtilisateurDao;
import com.s4m.jee.ecole.inter.metier.MetierSupport;
import com.s4m.jee.ecole.inter.metier.Validation;
import com.s4m.jee.ecole.inter.metier.Vues;
import com.s4m.jee.ecole.inter.securite.LimiteConnexion;
import com.s4m.jee.ecole.inter.securite.SessionUtil;
import com.s4m.jee.ecole.utils.MotDePasse;
import com.s4m.jee.ecole.wrappers.ResultatWrap;

/**
 * Connexion, deconnexion et preference d'affichage.
 *
 * <p>Deux cookies sont utilises, aucun ne contient de mot de passe :</p>
 * <ul>
 *   <li>{@value #COOKIE_IDENTIFIANT} : identifiant pre-rempli, 30 jours, si la case est cochee ;</li>
 *   <li>{@value #COOKIE_THEME} : theme clair ou sombre, un an.</li>
 * </ul>
 */
@WebServlet(urlPatterns = { "/Connexion", "/Deconnexion", "/Theme" })
public class ServletConnexion extends HttpServlet {
	private static final long serialVersionUID = 1L;

	/** Cookie : identifiant a pre-remplir. */
	public static final String COOKIE_IDENTIFIANT = "ecole_identifiant";
	/** Cookie : theme d'affichage. */
	public static final String COOKIE_THEME = "ecole_theme";
	private static final int TRENTE_JOURS = 30 * 24 * 3600;
	private static final int UN_AN = 365 * 24 * 3600;

	/** Empreinte comparee quand l'identifiant est inconnu : la reponse prend le meme temps. */
	private static final String EMPREINTE_FACTICE = MotDePasse.hacher("compte inexistant");

	private final transient LimiteConnexion limite = new LimiteConnexion();

	/** Constructeur par defaut (instancie par le conteneur de servlets). */
	public ServletConnexion() {
		super();
	}

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		if (!"/Connexion".equals(request.getServletPath()) || SessionUtil.utilisateur(request) != null) {
			response.sendRedirect(request.getContextPath() + ControleurPrincipal.PAGE_INDEX);
			return;
		}
		afficher(request, response);
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		switch (request.getServletPath()) {
		case "/Deconnexion":
			SessionUtil.fermer(request);
			response.sendRedirect(request.getContextPath() + "/Connexion");
			break;
		case "/Theme":
			boolean sombre = "sombre".equals(request.getParameter("theme"));
			deposer(request, response, COOKIE_THEME, sombre ? "sombre" : "clair", UN_AN);
			response.sendRedirect(request.getContextPath() + ControleurPrincipal.PAGE_INDEX);
			break;
		default:
			connecter(request, response);
		}
	}

	private void connecter(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		String login = Validation.nettoyer(request.getParameter("login"));
		String motDePasse = request.getParameter("motdepasse");
		long maintenant = System.currentTimeMillis();
		if (login == null || Validation.estVide(motDePasse)) {
			refuser(request, response, "Saisissez votre identifiant et votre mot de passe.");
			return;
		}
		if (limite.estBloque(login, maintenant)) {
			refuser(request, response, "Trop de tentatives. Réessayez dans une minute.");
			return;
		}
		ResultatWrap<Utilisateur> w = UtilisateurDao.getByLogin(login);
		if (w.getCodeResponse() < 0) {
			refuser(request, response, "Connexion impossible : " + MetierSupport.libelle(w.getCodeResponse()) + ".");
			return;
		}
		Utilisateur u = w.getValeur();
		if (!MotDePasse.verifier(motDePasse, u == null ? EMPREINTE_FACTICE : u.getMotDePasse()) || u == null) {
			limite.echec(login, maintenant);
			refuser(request, response, "Identifiant ou mot de passe incorrect.");
			return;
		}
		limite.succes(login);
		boolean retenir = request.getParameter("retenir") != null;
		deposer(request, response, COOKIE_IDENTIFIANT, retenir ? u.getLogin() : "", retenir ? TRENTE_JOURS : 0);

		Object cible = request.getSession(true).getAttribute(SessionUtil.CIBLE);
		SessionUtil.ouvrir(request, u);
		response.sendRedirect(
				request.getContextPath() + (cible == null ? ControleurPrincipal.PAGE_INDEX : cible.toString()));
	}

	private void refuser(HttpServletRequest request, HttpServletResponse response, String message)
			throws ServletException, IOException {
		request.setAttribute(MetierSupport.ATTR_ERREUR_SAISIE, message);
		afficher(request, response);
	}

	private void afficher(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		SessionUtil.preparerJeton(request);
		getServletContext().getRequestDispatcher(Vues.CONNEXION).forward(request, response);
	}

	private static void deposer(HttpServletRequest request, HttpServletResponse response, String nom, String valeur,
			int duree) {
		Cookie cookie = new Cookie(nom, valeur);
		cookie.setMaxAge(duree);
		cookie.setHttpOnly(true);
		cookie.setSecure(request.isSecure());
		cookie.setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
		response.addCookie(cookie);
	}
}
