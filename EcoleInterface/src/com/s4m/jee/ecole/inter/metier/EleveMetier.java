package com.s4m.jee.ecole.inter.metier;

import static com.s4m.jee.ecole.inter.metier.MetierSupport.echec;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.erreurSaisie;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.erreurTechnique;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.lien;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.lireId;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.succes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.s4m.jee.ecole.beans.Eleve;
import com.s4m.jee.ecole.beans.Inscrit;
import com.s4m.jee.ecole.beans.Livre;
import com.s4m.jee.ecole.dao.ChambreDao;
import com.s4m.jee.ecole.dao.EleveDao;
import com.s4m.jee.ecole.dao.EmpruntDao;
import com.s4m.jee.ecole.dao.InscritDao;
import com.s4m.jee.ecole.dao.LivreDao;
import com.s4m.jee.ecole.wrappers.CodeResponse;
import com.s4m.jee.ecole.wrappers.EleveWrap;
import com.s4m.jee.ecole.wrappers.ElevesWrap;

/**
 * Traitements metier des eleves.
 *
 * <p>Parametres : {@code numelev}, {@code nomelev}, {@code agelev}, {@code adresselev} ; en
 * modification, {@code ancien} est le numero avant changement.</p>
 */
public class EleveMetier {

	private static final String OBLIGATOIRE = "Le numéro de l'élève est obligatoire (100 caractères maximum).";
	private static final int NOM_MAX = 50;
	private static final int ADRESSE_MAX = 200;

	private EleveMetier() {
	}

	/**
	 * Liste les eleves, avec recherche ({@code q}) et tri ({@code tri}, {@code ordre}).
	 *
	 * @param request requete
	 * @return vue a afficher
	 */
	public static String processGetAllEleves(HttpServletRequest request) {
		ElevesWrap w = EleveDao.rechercherEleves(request.getParameter("q"), request.getParameter("tri"),
				MetierSupport.decroissant(request));
		if (w.getCodeResponse() < 0) {
			return erreurTechnique(request, "liste des élèves", w.getCodeResponse());
		}
		request.setAttribute("lesEleves", w.getEleves());
		return Vues.ELEVES;
	}

	/**
	 * Affiche la fiche d'un eleve : informations, chambre, livres, inscriptions, historique.
	 *
	 * @param request requete (parametre {@code numelev})
	 * @return vue a afficher
	 */
	public static String processGetEleveBynum(HttpServletRequest request) {
		return avecEleve(request, "consultation d'un élève", eleve -> {
			String num = eleve.getNum();
			request.setAttribute("sesLivres", LivreDao.getLivresByEleve(num).getLivres());
			request.setAttribute("sesInscriptions", InscritDao.getInscritsByEleve(num).getInscrits());
			request.setAttribute("historique", EmpruntDao.getEmpruntsByEleve(num).getValeur());
			request.setAttribute("chambresLibres", ChambreDao.rechercherChambres(null, true, null, false).getChambres());
			return Vues.ELEVE;
		});
	}

	/**
	 * Affiche le formulaire d'ajout.
	 *
	 * @param request requete
	 * @return vue a afficher
	 */
	public static String processNewEleve(HttpServletRequest request) {
		return Vues.ELEVE_FORM;
	}

	/**
	 * Affiche le formulaire de modification pre-rempli.
	 *
	 * @param request requete (parametre {@code numelev})
	 * @return vue a afficher
	 */
	public static String processEditEleve(HttpServletRequest request) {
		return avecEleve(request, "modification d'un élève", eleve -> Vues.ELEVE_FORM);
	}

	/**
	 * Ajoute un eleve.
	 *
	 * @param request requete
	 * @return redirection vers sa fiche, ou formulaire en cas d'erreur
	 */
	public static String processAddEleve(HttpServletRequest request) {
		Eleve e = lire(request);
		if (e == null) {
			return Vues.ELEVE_FORM;
		}
		return conclure(request, EleveDao.setEleve(e), e, "ajouté");
	}

	/**
	 * Modifie un eleve ; un nouveau numero est repercute sur les elements lies.
	 *
	 * @param request requete
	 * @return redirection vers sa fiche, ou formulaire en cas d'erreur
	 */
	public static String processUpdateEleve(HttpServletRequest request) {
		String ancien = lireId(request, "ancien");
		if (ancien == null) {
			return echec(request, OBLIGATOIRE, lien("alleleves"));
		}
		Eleve e = lire(request);
		if (e == null) {
			return Vues.ELEVE_FORM;
		}
		return conclure(request, EleveDao.updateEleve(ancien, e), e, "modifié");
	}

	/**
	 * Supprime un eleve, apres confirmation des consequences.
	 *
	 * @param request requete (parametres {@code numelev}, {@code confirmer})
	 * @return page de confirmation ou redirection vers la liste
	 */
	public static String processDeleteEleve(HttpServletRequest request) {
		return avecEleve(request, "suppression d'un élève", eleve -> {
			String num = eleve.getNum();
			if (!MetierSupport.confirme(request)) {
				return MetierSupport.demanderConfirmation(request,
						"Supprimer l'élève " + eleve.getNom() + " (" + num + ") ?", consequences(eleve),
						"deleteelevebynum", Map.of("numelev", num), lien("getelevebynum", "numelev", num));
			}
			int code = EleveDao.deleteEleveByNum(num);
			return code < 0 ? erreurTechnique(request, "suppression d'un élève", code)
					: succes(request, "L'élève " + eleve.getNom() + " a été supprimé.", lien("alleleves"));
		});
	}

	// effets de la cascade, montres avant la suppression
	private static List<String> consequences(Eleve eleve) {
		List<String> l = new ArrayList<>();
		if (eleve.getNo() > 0) {
			l.add("Sa place dans la chambre " + eleve.getNo() + " sera libérée.");
		}
		List<Livre> livres = LivreDao.getLivresByEleve(eleve.getNum()).getLivres();
		if (livres != null && !livres.isEmpty()) {
			l.add(livres.size() + " livre(s) emprunté(s) redeviendront disponibles.");
		}
		List<Inscrit> inscrits = InscritDao.getInscritsByEleve(eleve.getNum()).getInscrits();
		if (inscrits != null && !inscrits.isEmpty()) {
			l.add(inscrits.size() + " inscription(s) et leurs notes seront supprimées.");
		}
		return l;
	}

	// lit et valide le formulaire ; null (avec un message) si une saisie est incorrecte
	private static Eleve lire(HttpServletRequest request) {
		String num = lireId(request, "numelev");
		String nom = Validation.nettoyer(request.getParameter("nomelev"));
		Integer age = Validation.parseEntier(request.getParameter("agelev"));
		String adresse = Validation.nettoyer(request.getParameter("adresselev"));
		String erreur = null;
		if (num == null) {
			erreur = OBLIGATOIRE;
		} else if (nom == null || !Validation.longueurValide(nom, NOM_MAX)) {
			erreur = "Le nom est obligatoire (" + NOM_MAX + " caractères maximum).";
		} else if (age == null || !Validation.ageValide(age)) {
			erreur = "L'âge doit être un nombre entier entre " + Validation.AGE_MIN + " et " + Validation.AGE_MAX + ".";
		} else if (!Validation.longueurValide(adresse, ADRESSE_MAX)) {
			erreur = "L'adresse ne doit pas dépasser " + ADRESSE_MAX + " caractères.";
		}
		if (erreur != null) {
			erreurSaisie(request, erreur, Vues.ELEVE_FORM);
			return null;
		}
		return new Eleve(num, 0, nom, age, adresse);
	}

	private static String conclure(HttpServletRequest request, int code, Eleve e, String fait) {
		switch (code) {
		case 1:
			return succes(request, "L'élève " + e.getNom() + " a été " + fait + ".",
					lien("getelevebynum", "numelev", e.getNum()));
		case CodeResponse.AUCUN_RESULTAT:
			return echec(request, "Cet élève n'existe plus.", lien("alleleves"));
		case CodeResponse.DOUBLON:
			return erreurSaisie(request, "Le numéro " + e.getNum() + " est déjà utilisé par un autre élève.",
					Vues.ELEVE_FORM);
		default:
			return erreurTechnique(request, "enregistrement d'un élève", code);
		}
	}

	// charge l'eleve demande, puis execute la suite ; gere l'absence et les erreurs
	private static String avecEleve(HttpServletRequest request, String operation,
			java.util.function.Function<Eleve, String> suite) {
		String num = lireId(request, "numelev");
		if (num == null) {
			return echec(request, OBLIGATOIRE, lien("alleleves"));
		}
		EleveWrap w = EleveDao.getEleveByNum(num);
		if (w.getCodeResponse() < 0) {
			return erreurTechnique(request, operation, w.getCodeResponse());
		}
		if (w.getCodeResponse() == CodeResponse.AUCUN_RESULTAT) {
			return echec(request, "L'élève " + num + " est introuvable.", lien("alleleves"));
		}
		request.setAttribute("lEleve", w.getEleve());
		return suite.apply(w.getEleve());
	}
}
