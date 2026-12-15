package com.s4m.jee.ecole.inter.metier;

import static com.s4m.jee.ecole.inter.metier.MetierSupport.confirmation;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.erreurSaisie;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.erreurTechnique;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.resultat;

import java.util.ArrayList;

import javax.servlet.http.HttpServletRequest;

import com.s4m.jee.ecole.beans.Livre;
import com.s4m.jee.ecole.dao.EleveDao;
import com.s4m.jee.ecole.dao.LivreDao;
import com.s4m.jee.ecole.wrappers.CodeResponse;
import com.s4m.jee.ecole.wrappers.EleveWrap;
import com.s4m.jee.ecole.wrappers.LivreWrap;
import com.s4m.jee.ecole.wrappers.LivresWrap;

/**
 * Traitements metier des livres (ajout, recherche, emprunt, retour, suppression).
 *
 * <p>Parametres de formulaire : {@code cote}, {@code titre}, {@code num} (emprunteur).
 * Attributs poses : {@code leLivre}, {@code lesLivres} et les messages de {@link MetierSupport}.</p>
 */
public class LivreMetier {

	/** Page de gestion (formulaires + resultat). */
	public static final String PAGE = "/livre.jsp";
	/** Page de liste. */
	public static final String PAGE_LISTE = "/livres.jsp";
	/** Longueur maximale d'un titre (VARCHAR(100)). */
	public static final int TITRE_MAX = 100;

	private LivreMetier() {
	}

	// lecture de la cote (null si invalide)
	private static String lireCote(HttpServletRequest request) {
		String cote = request.getParameter("cote");
		return Validation.identifiantValide(cote) ? cote.trim() : null;
	}

	// recherche du livre : pose un message et retourne null si absent ou en erreur
	private static Livre chercher(HttpServletRequest request, String cote, String operation, String[] page) {
		LivreWrap w = LivreDao.getLivreByCote(cote);
		if (w.getCodeResponse() == CodeResponse.SUCCES) {
			return w.getLivre();
		}
		page[0] = w.getCodeResponse() == CodeResponse.AUCUN_RESULTAT
				? erreurSaisie(request, "Le livre " + cote + " est introuvable.", PAGE)
				: erreurTechnique(request, operation, w.getCodeResponse());
		return null;
	}

	/**
	 * Ajoute un livre disponible.
	 *
	 * @param request requete (parametres {@code cote}, {@code titre})
	 * @return page a afficher
	 */
	public static String processAddLivre(HttpServletRequest request) {
		String cote = lireCote(request);
		if (cote == null) {
			return erreurSaisie(request, "La cote est obligatoire (100 caracteres maximum).", PAGE);
		}
		String titre = Validation.nettoyer(request.getParameter("titre"));
		if (titre == null) {
			return erreurSaisie(request, "Le titre est obligatoire.", PAGE);
		}
		if (!Validation.longueurValide(titre, TITRE_MAX)) {
			return erreurSaisie(request, "Le titre ne doit pas depasser " + TITRE_MAX + " caracteres.", PAGE);
		}
		int code = LivreDao.setLivre(new Livre(cote, null, titre, null));
		if (code == 1) {
			return confirmation(request, "Livre " + cote + " \"" + titre + "\" ajoute.", PAGE);
		}
		if (code == CodeResponse.DOUBLON) {
			return erreurSaisie(request, "Un livre de cote " + cote + " existe deja.", PAGE);
		}
		return erreurTechnique(request, "ajout d'un livre", code);
	}

	/**
	 * Recherche un livre par sa cote.
	 *
	 * @param request requete (parametre {@code cote})
	 * @return page a afficher (attribut {@code leLivre} si trouve)
	 */
	public static String processGetLivreByCote(HttpServletRequest request) {
		String cote = lireCote(request);
		if (cote == null) {
			return erreurSaisie(request, "La cote est obligatoire.", PAGE);
		}
		String[] page = new String[1];
		Livre livre = chercher(request, cote, "recherche d'un livre", page);
		if (livre == null) {
			return page[0];
		}
		request.setAttribute("leLivre", livre);
		return resultat(request, "Livre " + cote + " trouve.", PAGE);
	}

	// liste commune aux deux listings
	private static String liste(HttpServletRequest request, LivresWrap w, String titre, String vide) {
		if (w.getCodeResponse() < 0) {
			return erreurTechnique(request, titre, w.getCodeResponse());
		}
		request.setAttribute(MetierSupport.ATTR_TITRE_LISTE, titre);
		if (w.getCodeResponse() == CodeResponse.AUCUN_RESULTAT) {
			request.setAttribute("lesLivres", new ArrayList<Livre>());
			return resultat(request, vide, PAGE_LISTE);
		}
		request.setAttribute("lesLivres", w.getLivres());
		return PAGE_LISTE;
	}

	/**
	 * Liste tous les livres.
	 *
	 * @param request requete
	 * @return page de liste (attribut {@code lesLivres})
	 */
	public static String processGetAllLivres(HttpServletRequest request) {
		return liste(request, LivreDao.getAllLivres(), "Tous les livres", "Aucun livre enregistre.");
	}

	/**
	 * Liste les livres disponibles (non empruntes).
	 *
	 * @param request requete
	 * @return page de liste (attribut {@code lesLivres})
	 */
	public static String processGetLivresDisponibles(HttpServletRequest request) {
		return liste(request, LivreDao.getLivresDisponibles(), "Livres disponibles", "Aucun livre disponible.");
	}

	/**
	 * Enregistre l'emprunt d'un livre disponible par un eleve existant (date du jour).
	 *
	 * @param request requete (parametres {@code cote}, {@code num})
	 * @return page a afficher
	 */
	public static String processEmprunterLivre(HttpServletRequest request) {
		String cote = lireCote(request);
		if (cote == null) {
			return erreurSaisie(request, "La cote est obligatoire.", PAGE);
		}
		String num = Validation.nettoyer(request.getParameter("num"));
		if (num == null || !Validation.identifiantValide(num)) {
			return erreurSaisie(request, "Le numero de l'eleve emprunteur est obligatoire.", PAGE);
		}
		String[] page = new String[1];
		Livre livre = chercher(request, cote, "emprunt d'un livre", page);
		if (livre == null) {
			return page[0];
		}
		if (livre.getNum() != null) {
			return erreurSaisie(request, "Le livre " + cote + " est deja emprunte par " + livre.getNum() + ".", PAGE);
		}
		EleveWrap eleve = EleveDao.getEleveByNum(num);
		if (eleve.getCodeResponse() == CodeResponse.AUCUN_RESULTAT) {
			return erreurSaisie(request, "L'eleve " + num + " n'existe pas.", PAGE);
		}
		if (eleve.getCodeResponse() < 0) {
			return erreurTechnique(request, "verification de l'eleve", eleve.getCodeResponse());
		}
		int code = LivreDao.updateEmprunteurLivre(cote, num);
		if (code == 1) {
			request.setAttribute("leLivre", LivreDao.getLivreByCote(cote).getLivre());
			return resultat(request, "Livre " + cote + " emprunte par " + eleve.getEleve().getNom() + ".", PAGE);
		}
		if (code == CodeResponse.CONTRAINTE_FK) {
			return erreurSaisie(request, "L'eleve " + num + " n'existe pas.", PAGE);
		}
		return erreurTechnique(request, "emprunt d'un livre", code);
	}

	/**
	 * Enregistre le retour d'un livre (emprunteur et date remis a {@code null}).
	 *
	 * @param request requete (parametre {@code cote})
	 * @return page a afficher
	 */
	public static String processRendreLivre(HttpServletRequest request) {
		String cote = lireCote(request);
		if (cote == null) {
			return erreurSaisie(request, "La cote est obligatoire.", PAGE);
		}
		String[] page = new String[1];
		Livre livre = chercher(request, cote, "retour d'un livre", page);
		if (livre == null) {
			return page[0];
		}
		if (livre.getNum() == null) {
			return erreurSaisie(request, "Le livre " + cote + " n'est pas emprunte.", PAGE);
		}
		int code = LivreDao.updateEmprunteurLivre(cote, null);
		if (code == 1) {
			request.setAttribute("leLivre", LivreDao.getLivreByCote(cote).getLivre());
			return resultat(request, "Livre " + cote + " rendu par " + livre.getNum() + ".", PAGE);
		}
		return erreurTechnique(request, "retour d'un livre", code);
	}

	/**
	 * Supprime un livre (refuse s'il est en cours d'emprunt).
	 *
	 * @param request requete (parametre {@code cote})
	 * @return page a afficher
	 */
	public static String processDeleteLivre(HttpServletRequest request) {
		String cote = lireCote(request);
		if (cote == null) {
			return erreurSaisie(request, "La cote est obligatoire.", PAGE);
		}
		String[] page = new String[1];
		Livre livre = chercher(request, cote, "suppression d'un livre", page);
		if (livre == null) {
			return page[0];
		}
		if (livre.getNum() != null) {
			return erreurSaisie(request, "Le livre " + cote + " est emprunte par " + livre.getNum()
					+ " : enregistrez son retour avant de le supprimer.", PAGE);
		}
		int code = LivreDao.deleteLivreByCote(cote);
		if (code == 1) {
			return resultat(request, "Livre " + cote + " supprime.", PAGE);
		}
		if (code == 0) {
			return erreurSaisie(request, "Le livre " + cote + " est introuvable.", PAGE);
		}
		return erreurTechnique(request, "suppression d'un livre", code);
	}
}
