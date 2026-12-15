package com.s4m.jee.ecole.inter.metier;

import static com.s4m.jee.ecole.inter.metier.MetierSupport.echec;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.erreurSaisie;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.erreurTechnique;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.lien;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.lireId;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.succes;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

import javax.servlet.http.HttpServletRequest;

import com.s4m.jee.ecole.beans.Livre;
import com.s4m.jee.ecole.dao.EleveDao;
import com.s4m.jee.ecole.dao.EmpruntDao;
import com.s4m.jee.ecole.dao.LivreDao;
import com.s4m.jee.ecole.wrappers.CodeResponse;
import com.s4m.jee.ecole.wrappers.LivreWrap;
import com.s4m.jee.ecole.wrappers.LivresWrap;

/**
 * Traitements metier des livres et de leurs emprunts.
 *
 * <p>Parametres : {@code cote}, {@code titre} ; {@code ancien} en modification ; {@code num}
 * (emprunteur) pour un emprunt.</p>
 */
public class LivreMetier {

	/** Longueur maximale d'un titre (VARCHAR(100)). */
	public static final int TITRE_MAX = 100;
	private static final String OBLIGATOIRE = "La cote est obligatoire (100 caractères maximum).";

	private LivreMetier() {
	}

	/**
	 * Liste les livres, avec recherche, filtre {@code etat} et tri.
	 *
	 * @param request requete
	 * @return vue a afficher
	 */
	public static String processGetAllLivres(HttpServletRequest request) {
		return liste(request, request.getParameter("etat"));
	}

	/**
	 * Liste les livres disponibles.
	 *
	 * @param request requete
	 * @return vue a afficher
	 */
	public static String processGetLivresDisponibles(HttpServletRequest request) {
		return liste(request, "disponible");
	}

	private static String liste(HttpServletRequest request, String etat) {
		LivresWrap w = LivreDao.rechercherLivres(request.getParameter("q"), etat, request.getParameter("tri"),
				MetierSupport.decroissant(request));
		if (w.getCodeResponse() < 0) {
			return erreurTechnique(request, "liste des livres", w.getCodeResponse());
		}
		request.setAttribute("etat", etat);
		request.setAttribute("lesLivres", w.getLivres());
		return Vues.LIVRES;
	}

	/**
	 * Affiche la fiche d'un livre et l'historique de ses emprunts.
	 *
	 * @param request requete (parametre {@code cote})
	 * @return vue a afficher
	 */
	public static String processGetLivreByCote(HttpServletRequest request) {
		return avecLivre(request, "consultation d'un livre", l -> {
			request.setAttribute("historique", EmpruntDao.getEmpruntsByLivre(l.getCote()).getValeur());
			request.setAttribute("lesEleves", EleveDao.getAllEleves().getEleves());
			return Vues.LIVRE;
		});
	}

	/**
	 * Affiche le formulaire d'ajout.
	 *
	 * @param request requete
	 * @return vue a afficher
	 */
	public static String processNewLivre(HttpServletRequest request) {
		return Vues.LIVRE_FORM;
	}

	/**
	 * Affiche le formulaire de modification pre-rempli.
	 *
	 * @param request requete (parametre {@code cote})
	 * @return vue a afficher
	 */
	public static String processEditLivre(HttpServletRequest request) {
		return avecLivre(request, "modification d'un livre", l -> Vues.LIVRE_FORM);
	}

	/**
	 * Ajoute un livre disponible.
	 *
	 * @param request requete
	 * @return redirection vers sa fiche, ou formulaire en cas d'erreur
	 */
	public static String processAddLivre(HttpServletRequest request) {
		Livre l = lire(request);
		return l == null ? Vues.LIVRE_FORM : conclure(request, LivreDao.setLivre(l), l, "ajouté");
	}

	/**
	 * Modifie un livre ; une nouvelle cote est repercutee sur l'historique.
	 *
	 * @param request requete
	 * @return redirection vers sa fiche, ou formulaire en cas d'erreur
	 */
	public static String processUpdateLivre(HttpServletRequest request) {
		String ancien = lireId(request, "ancien");
		if (ancien == null) {
			return echec(request, OBLIGATOIRE, lien("alllivres"));
		}
		Livre l = lire(request);
		return l == null ? Vues.LIVRE_FORM : conclure(request, LivreDao.updateLivre(ancien, l), l, "modifié");
	}

	/**
	 * Prete un livre disponible a un eleve.
	 *
	 * @param request requete (parametres {@code cote}, {@code num})
	 * @return redirection vers la fiche du livre
	 */
	public static String processEmprunterLivre(HttpServletRequest request) {
		String cote = lireId(request, "cote");
		String num = lireId(request, "num");
		if (cote == null) {
			return echec(request, OBLIGATOIRE, lien("alllivres"));
		}
		String fiche = lien("getlivrebycote", "cote", cote);
		if (num == null) {
			return echec(request, "Choisissez l'élève emprunteur.", fiche);
		}
		int code = LivreDao.emprunter(cote, num);
		switch (code) {
		case 1:
			return succes(request, "Le livre " + cote + " est prêté à l'élève " + num + ".", fiche);
		case CodeResponse.AUCUN_RESULTAT:
			return echec(request, "Le livre " + cote + " est introuvable.", lien("alllivres"));
		case CodeResponse.CONFLIT:
			return echec(request, "Ce livre est déjà emprunté.", fiche);
		case CodeResponse.CONTRAINTE_FK:
			return echec(request, "L'élève " + num + " n'existe pas.", fiche);
		default:
			return erreurTechnique(request, "emprunt d'un livre", code);
		}
	}

	/**
	 * Enregistre le retour d'un livre.
	 *
	 * @param request requete (parametre {@code cote})
	 * @return redirection vers la fiche du livre
	 */
	public static String processRendreLivre(HttpServletRequest request) {
		return avecLivre(request, "retour d'un livre", l -> {
			String fiche = lien("getlivrebycote", "cote", l.getCote());
			if (l.getNum() == null) {
				return echec(request, "Ce livre n'est pas emprunté.", fiche);
			}
			int code = LivreDao.rendre(l.getCote());
			return code < 0 ? erreurTechnique(request, "retour d'un livre", code)
					: succes(request, "Le retour du livre " + l.getCote() + " est enregistré.", fiche);
		});
	}

	/**
	 * Supprime un livre, apres confirmation. Refuse si le livre est emprunte.
	 *
	 * @param request requete (parametres {@code cote}, {@code confirmer})
	 * @return page de confirmation ou redirection
	 */
	public static String processDeleteLivre(HttpServletRequest request) {
		return avecLivre(request, "suppression d'un livre", l -> {
			String fiche = lien("getlivrebycote", "cote", l.getCote());
			if (l.getNum() != null) {
				return echec(request, "Ce livre est emprunté par " + l.getNum() + " : enregistrez d'abord son retour.",
						fiche);
			}
			if (!MetierSupport.confirme(request)) {
				return MetierSupport.demanderConfirmation(request, "Supprimer le livre « " + l.getTitre() + " » ?",
						List.of("L'historique de ses emprunts sera aussi supprimé."), "deletelivrebycote",
						Map.of("cote", l.getCote()), fiche);
			}
			int code = LivreDao.deleteLivreByCote(l.getCote());
			return code < 0 ? erreurTechnique(request, "suppression d'un livre", code)
					: succes(request, "Le livre « " + l.getTitre() + " » a été supprimé.", lien("alllivres"));
		});
	}

	private static Livre lire(HttpServletRequest request) {
		String cote = lireId(request, "cote");
		String titre = Validation.nettoyer(request.getParameter("titre"));
		if (cote == null) {
			erreurSaisie(request, OBLIGATOIRE, Vues.LIVRE_FORM);
			return null;
		}
		if (titre == null || !Validation.longueurValide(titre, TITRE_MAX)) {
			erreurSaisie(request, "Le titre est obligatoire (" + TITRE_MAX + " caractères maximum).", Vues.LIVRE_FORM);
			return null;
		}
		return new Livre(cote, null, titre, null);
	}

	private static String conclure(HttpServletRequest request, int code, Livre l, String fait) {
		switch (code) {
		case 1:
			return succes(request, "Le livre « " + l.getTitre() + " » a été " + fait + ".",
					lien("getlivrebycote", "cote", l.getCote()));
		case CodeResponse.AUCUN_RESULTAT:
			return echec(request, "Ce livre n'existe plus.", lien("alllivres"));
		case CodeResponse.DOUBLON:
			return erreurSaisie(request, "La cote " + l.getCote() + " est déjà utilisée.", Vues.LIVRE_FORM);
		default:
			return erreurTechnique(request, "enregistrement d'un livre", code);
		}
	}

	private static String avecLivre(HttpServletRequest request, String operation, Function<Livre, String> suite) {
		String cote = lireId(request, "cote");
		if (cote == null) {
			return echec(request, OBLIGATOIRE, lien("alllivres"));
		}
		LivreWrap w = LivreDao.getLivreByCote(cote);
		if (w.getCodeResponse() < 0) {
			return erreurTechnique(request, operation, w.getCodeResponse());
		}
		if (w.getCodeResponse() == CodeResponse.AUCUN_RESULTAT) {
			return echec(request, "Le livre " + cote + " est introuvable.", lien("alllivres"));
		}
		request.setAttribute("leLivre", w.getLivre());
		return suite.apply(w.getLivre());
	}
}
