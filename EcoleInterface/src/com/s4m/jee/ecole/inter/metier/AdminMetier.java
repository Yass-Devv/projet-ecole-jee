package com.s4m.jee.ecole.inter.metier;

import static com.s4m.jee.ecole.inter.metier.MetierSupport.echec;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.erreurTechnique;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.lien;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.succes;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.s4m.jee.ecole.beans.Statistiques;
import com.s4m.jee.ecole.beans.Utilisateur;
import com.s4m.jee.ecole.dao.LivreDao;
import com.s4m.jee.ecole.dao.StatistiquesDao;
import com.s4m.jee.ecole.dao.UtilisateurDao;
import com.s4m.jee.ecole.dao.UvDao;
import com.s4m.jee.ecole.inter.securite.SessionUtil;
import com.s4m.jee.ecole.utils.MotDePasse;
import com.s4m.jee.ecole.wrappers.CodeResponse;
import com.s4m.jee.ecole.wrappers.ResultatWrap;

/** Accueil, tableau de bord et gestion des comptes. */
public class AdminMetier {

	private static final String COMPTES = lien("comptes");

	private AdminMetier() {
	}

	/**
	 * Affiche l'accueil avec les chiffres principaux.
	 *
	 * @param request requete
	 * @return vue a afficher
	 */
	public static String processAccueil(HttpServletRequest request) {
		return avecStatistiques(request, Vues.ACCUEIL);
	}

	/**
	 * Affiche le tableau de bord : statistiques, remplissage des UV, livres empruntes.
	 *
	 * @param request requete
	 * @return vue a afficher
	 */
	public static String processTableauBord(HttpServletRequest request) {
		request.setAttribute("lesUvs", UvDao.rechercherUvs(null, "inscrits", true).getUvs());
		request.setAttribute("livresEmpruntes", LivreDao.rechercherLivres(null, "emprunte", "datepret", false).getLivres());
		return avecStatistiques(request, Vues.TABLEAU_BORD);
	}

	private static String avecStatistiques(HttpServletRequest request, String vue) {
		ResultatWrap<Statistiques> w = StatistiquesDao.calculer();
		if (w.getCodeResponse() < 0) {
			return erreurTechnique(request, "calcul des statistiques", w.getCodeResponse());
		}
		request.setAttribute("stats", w.getValeur());
		return vue;
	}

	/**
	 * Liste les comptes.
	 *
	 * @param request requete
	 * @return vue a afficher
	 */
	public static String processComptes(HttpServletRequest request) {
		ResultatWrap<List<Utilisateur>> w = UtilisateurDao.getAll();
		if (w.getCodeResponse() < 0) {
			return erreurTechnique(request, "liste des comptes", w.getCodeResponse());
		}
		request.setAttribute("lesComptes", w.getValeur());
		return Vues.COMPTES;
	}

	/**
	 * Cree un compte.
	 *
	 * @param request requete (parametres {@code login}, {@code motdepasse}, {@code role})
	 * @return redirection vers la liste des comptes
	 */
	public static String processAddCompte(HttpServletRequest request) {
		String login = Validation.nettoyer(request.getParameter("login"));
		String motDePasse = request.getParameter("motdepasse");
		if (!Validation.loginValide(login)) {
			return echec(request, "L'identifiant doit contenir 3 à 50 lettres, chiffres, points ou tirets.", COMPTES);
		}
		if (!Validation.motDePasseValide(motDePasse)) {
			return echec(request, Validation.REGLE_MOT_DE_PASSE, COMPTES);
		}
		int code = UtilisateurDao.creer(login, MotDePasse.hacher(motDePasse), lireRole(request));
		return code == CodeResponse.DOUBLON ? echec(request, "L'identifiant " + login + " est déjà pris.", COMPTES)
				: conclure(request, code, "Le compte " + login + " a été créé.");
	}

	/**
	 * Change le role d'un compte.
	 *
	 * @param request requete (parametres {@code login}, {@code role})
	 * @return redirection vers la liste des comptes
	 */
	public static String processChangerRole(HttpServletRequest request) {
		String login = request.getParameter("login");
		if (estSoiMeme(request, login)) {
			return echec(request, "Vous ne pouvez pas changer votre propre rôle.", COMPTES);
		}
		return conclure(request, UtilisateurDao.changerRole(login, lireRole(request)),
				"Le rôle de " + login + " a été changé ; il s'appliquera à sa prochaine connexion.");
	}

	/**
	 * Remplace le mot de passe d'un compte.
	 *
	 * @param request requete (parametres {@code login}, {@code motdepasse})
	 * @return redirection vers la liste des comptes
	 */
	public static String processResetMotDePasse(HttpServletRequest request) {
		String login = request.getParameter("login");
		String motDePasse = request.getParameter("motdepasse");
		if (!Validation.motDePasseValide(motDePasse)) {
			return echec(request, Validation.REGLE_MOT_DE_PASSE, COMPTES);
		}
		return conclure(request, UtilisateurDao.changerMotDePasse(login, MotDePasse.hacher(motDePasse)),
				"Le mot de passe de " + login + " a été changé.");
	}

	/**
	 * Supprime un compte, apres confirmation. Un administrateur ne peut pas supprimer le sien, il
	 * reste donc toujours au moins un administrateur.
	 *
	 * @param request requete (parametres {@code login}, {@code confirmer})
	 * @return page de confirmation ou redirection vers la liste des comptes
	 */
	public static String processDeleteCompte(HttpServletRequest request) {
		String login = request.getParameter("login");
		if (Validation.estVide(login)) {
			return echec(request, "Choisissez un compte.", COMPTES);
		}
		if (estSoiMeme(request, login)) {
			return echec(request, "Vous ne pouvez pas supprimer votre propre compte.", COMPTES);
		}
		if (!MetierSupport.confirme(request)) {
			return MetierSupport.demanderConfirmation(request, "Supprimer le compte " + login + " ?", List.of(),
					"deletecompte", Map.of("login", login), COMPTES);
		}
		return conclure(request, UtilisateurDao.supprimer(login), "Le compte " + login + " a été supprimé.");
	}

	private static String lireRole(HttpServletRequest request) {
		return Utilisateur.ADMIN.equals(request.getParameter("role")) ? Utilisateur.ADMIN : Utilisateur.USER;
	}

	private static boolean estSoiMeme(HttpServletRequest request, String login) {
		Utilisateur u = SessionUtil.utilisateur(request);
		return u != null && u.getLogin().equalsIgnoreCase(login);
	}

	private static String conclure(HttpServletRequest request, int code, String message) {
		if (code < 0) {
			return erreurTechnique(request, "gestion des comptes", code);
		}
		return code == 0 ? echec(request, "Ce compte n'existe pas.", COMPTES) : succes(request, message, COMPTES);
	}
}
