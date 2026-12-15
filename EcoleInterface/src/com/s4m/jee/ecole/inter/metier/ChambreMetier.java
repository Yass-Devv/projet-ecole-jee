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

import com.s4m.jee.ecole.beans.Chambre;
import com.s4m.jee.ecole.dao.ChambreDao;
import com.s4m.jee.ecole.dao.EleveDao;
import com.s4m.jee.ecole.wrappers.ChambreWrap;
import com.s4m.jee.ecole.wrappers.ChambresWrap;
import com.s4m.jee.ecole.wrappers.CodeResponse;

/**
 * Traitements metier des chambres.
 *
 * <p>Parametres : {@code no}, {@code prix}, {@code capacite} ; {@code ancien} en modification ;
 * {@code num} (eleve) pour une affectation.</p>
 */
public class ChambreMetier {

	private static final String NUMERO = "Le numéro de chambre doit être un entier strictement positif.";

	private ChambreMetier() {
	}

	/**
	 * Liste les chambres, avec recherche, filtre {@code etat=libre} et tri.
	 *
	 * @param request requete
	 * @return vue a afficher
	 */
	public static String processGetAllChambres(HttpServletRequest request) {
		ChambresWrap w = ChambreDao.rechercherChambres(request.getParameter("q"),
				"libre".equals(request.getParameter("etat")), request.getParameter("tri"),
				MetierSupport.decroissant(request));
		if (w.getCodeResponse() < 0) {
			return erreurTechnique(request, "liste des chambres", w.getCodeResponse());
		}
		request.setAttribute("lesChambres", w.getChambres());
		return Vues.CHAMBRES;
	}

	/**
	 * Affiche la fiche d'une chambre et ses occupants.
	 *
	 * @param request requete (parametre {@code no})
	 * @return vue a afficher
	 */
	public static String processGetChambreByNo(HttpServletRequest request) {
		return avecChambre(request, "consultation d'une chambre", c -> {
			request.setAttribute("occupants", EleveDao.getElevesByChambre(c.getNo()).getEleves());
			request.setAttribute("lesEleves", EleveDao.getAllEleves().getEleves());
			return Vues.CHAMBRE;
		});
	}

	/**
	 * Affiche le formulaire d'ajout.
	 *
	 * @param request requete
	 * @return vue a afficher
	 */
	public static String processNewChambre(HttpServletRequest request) {
		return Vues.CHAMBRE_FORM;
	}

	/**
	 * Affiche le formulaire de modification pre-rempli.
	 *
	 * @param request requete (parametre {@code no})
	 * @return vue a afficher
	 */
	public static String processEditChambre(HttpServletRequest request) {
		return avecChambre(request, "modification d'une chambre", c -> Vues.CHAMBRE_FORM);
	}

	/**
	 * Ajoute une chambre.
	 *
	 * @param request requete
	 * @return redirection vers sa fiche, ou formulaire en cas d'erreur
	 */
	public static String processAddChambre(HttpServletRequest request) {
		Chambre c = lire(request);
		return c == null ? Vues.CHAMBRE_FORM : conclure(request, ChambreDao.setChambre(c), c, "ajoutée");
	}

	/**
	 * Modifie une chambre ; un nouveau numero est repercute sur ses occupants.
	 *
	 * @param request requete
	 * @return redirection vers sa fiche, ou formulaire en cas d'erreur
	 */
	public static String processUpdateChambre(HttpServletRequest request) {
		Integer ancien = lireNumero(request, "ancien");
		if (ancien == null) {
			return echec(request, NUMERO, lien("allchambres"));
		}
		Chambre c = lire(request);
		return c == null ? Vues.CHAMBRE_FORM : conclure(request, ChambreDao.updateChambre(ancien, c), c, "modifiée");
	}

	/**
	 * Supprime une chambre, apres confirmation.
	 *
	 * @param request requete (parametres {@code no}, {@code confirmer})
	 * @return page de confirmation ou redirection vers la liste
	 */
	public static String processDeleteChambre(HttpServletRequest request) {
		return avecChambre(request, "suppression d'une chambre", c -> {
			if (!MetierSupport.confirme(request)) {
				List<String> effets = c.getOccupants() == 0 ? List.of()
						: List.of(c.getOccupants() + " élève(s) resteront inscrits à l'école, mais sans chambre.");
				return MetierSupport.demanderConfirmation(request, "Supprimer la chambre " + c.getNo() + " ?", effets,
						"deletechambrebyno", Map.of("no", String.valueOf(c.getNo())),
						lien("getchambrebyno", "no", c.getNo()));
			}
			int code = ChambreDao.deleteChambreByNo(c.getNo());
			return code < 0 ? erreurTechnique(request, "suppression d'une chambre", code)
					: succes(request, "La chambre " + c.getNo() + " a été supprimée.", lien("allchambres"));
		});
	}

	/**
	 * Loge un eleve dans une chambre. Un eleve deja loge ne change de chambre que si
	 * {@code changement=oui}.
	 *
	 * @param request requete (parametres {@code no}, {@code num}, {@code changement}, {@code retour})
	 * @return redirection vers la fiche de la chambre ou de l'eleve
	 */
	public static String processAffecterChambre(HttpServletRequest request) {
		Integer no = lireNumero(request, "no");
		String num = lireId(request, "num");
		if (no == null || num == null) {
			return echec(request, "Choisissez une chambre et un élève.", lien("allchambres"));
		}
		String retour = retour(request, no, num);
		int code = EleveDao.affecterChambre(num, no, "oui".equals(request.getParameter("changement")));
		switch (code) {
		case 1:
			return succes(request, "L'élève " + num + " est logé dans la chambre " + no + ".", retour);
		case CodeResponse.AUCUN_RESULTAT:
			return echec(request, "La chambre ou l'élève n'existe pas.", lien("allchambres"));
		case CodeResponse.COMPLET:
			return echec(request, "La chambre " + no + " est complète.", retour);
		case CodeResponse.CONFLIT:
			return echec(request,
					"L'élève " + num + " a déjà une chambre. Cochez « changer de chambre » pour le déplacer.", retour);
		default:
			return erreurTechnique(request, "affectation d'une chambre", code);
		}
	}

	/**
	 * Libere la place d'un eleve.
	 *
	 * @param request requete (parametres {@code num}, {@code no}, {@code retour})
	 * @return redirection vers la fiche de la chambre ou de l'eleve
	 */
	public static String processLibererChambre(HttpServletRequest request) {
		Integer no = lireNumero(request, "no");
		String num = lireId(request, "num");
		if (no == null || num == null) {
			return echec(request, "Choisissez un élève à retirer de sa chambre.", lien("allchambres"));
		}
		int code = EleveDao.libererChambre(num);
		if (code < 0) {
			return erreurTechnique(request, "libération d'une chambre", code);
		}
		return succes(request, "L'élève " + num + " a quitté sa chambre.", retour(request, no, num));
	}

	private static String retour(HttpServletRequest request, int no, String num) {
		return "eleve".equals(request.getParameter("retour")) ? lien("getelevebynum", "numelev", num)
				: lien("getchambrebyno", "no", no);
	}

	private static Integer lireNumero(HttpServletRequest request, String nom) {
		Integer no = Validation.parseEntier(request.getParameter(nom));
		return no != null && Validation.numeroChambreValide(no) ? no : null;
	}

	private static Chambre lire(HttpServletRequest request) {
		Integer no = lireNumero(request, "no");
		Double prix = Validation.parseDecimal(request.getParameter("prix"));
		Integer capacite = Validation.parseEntier(request.getParameter("capacite"));
		String erreur = null;
		if (no == null) {
			erreur = NUMERO;
		} else if (prix == null || !Validation.prixValide(prix)) {
			erreur = "Le prix doit être un nombre strictement positif (maximum " + (int) Validation.PRIX_MAX + ").";
		} else if (capacite == null || !Validation.entre(capacite, 1, Validation.CAPACITE_CHAMBRE_MAX)) {
			erreur = "La capacité doit être un entier entre 1 et " + Validation.CAPACITE_CHAMBRE_MAX + ".";
		}
		if (erreur != null) {
			erreurSaisie(request, erreur, Vues.CHAMBRE_FORM);
			return null;
		}
		return new Chambre(no, null, prix, capacite);
	}

	private static String conclure(HttpServletRequest request, int code, Chambre c, String fait) {
		switch (code) {
		case 1:
			return succes(request, "La chambre " + c.getNo() + " a été " + fait + ".",
					lien("getchambrebyno", "no", c.getNo()));
		case CodeResponse.AUCUN_RESULTAT:
			return echec(request, "Cette chambre n'existe plus.", lien("allchambres"));
		case CodeResponse.DOUBLON:
			return erreurSaisie(request, "La chambre " + c.getNo() + " existe déjà.", Vues.CHAMBRE_FORM);
		case CodeResponse.COMPLET:
			return erreurSaisie(request, "La capacité ne peut pas être inférieure au nombre d'occupants actuels.",
					Vues.CHAMBRE_FORM);
		default:
			return erreurTechnique(request, "enregistrement d'une chambre", code);
		}
	}

	private static String avecChambre(HttpServletRequest request, String operation, Function<Chambre, String> suite) {
		Integer no = lireNumero(request, "no");
		if (no == null) {
			return echec(request, NUMERO, lien("allchambres"));
		}
		ChambreWrap w = ChambreDao.getChambreByNo(no);
		if (w.getCodeResponse() < 0) {
			return erreurTechnique(request, operation, w.getCodeResponse());
		}
		if (w.getCodeResponse() == CodeResponse.AUCUN_RESULTAT) {
			return echec(request, "La chambre " + no + " est introuvable.", lien("allchambres"));
		}
		request.setAttribute("laChambre", w.getChambre());
		return suite.apply(w.getChambre());
	}
}
