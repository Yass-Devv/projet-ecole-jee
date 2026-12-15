package com.s4m.jee.ecole.inter.metier;

import static com.s4m.jee.ecole.inter.metier.MetierSupport.confirmation;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.erreurSaisie;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.erreurTechnique;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.resultat;

import java.util.ArrayList;

import javax.servlet.http.HttpServletRequest;

import com.s4m.jee.ecole.beans.Uv;
import com.s4m.jee.ecole.dao.UvDao;
import com.s4m.jee.ecole.wrappers.CodeResponse;
import com.s4m.jee.ecole.wrappers.UvWrap;
import com.s4m.jee.ecole.wrappers.UvsWrap;

/**
 * Traitements metier des unites de valeur (UV).
 *
 * <p>Parametres de formulaire : {@code code}, {@code nbh} (1 a 127), {@code coord} (facultatif).
 * Attributs poses : {@code laUv}, {@code lesUvs} et les messages de {@link MetierSupport}.</p>
 */
public class UvMetier {

	/** Page de gestion (formulaires + resultat). */
	public static final String PAGE = "/uv.jsp";
	/** Page de liste. */
	public static final String PAGE_LISTE = "/uvs.jsp";
	/** Longueur maximale du coordinateur (VARCHAR(255)). */
	public static final int COORD_MAX = 255;
	private static final String MSG_NBH = "Le nombre d'heures doit etre un entier entre "
			+ Validation.NBH_MIN + " et " + Validation.NBH_MAX + ".";

	private UvMetier() {
	}

	// lecture du code (null si invalide)
	private static String lireCode(HttpServletRequest request) {
		String code = request.getParameter("code");
		return Validation.identifiantValide(code) ? code.trim() : null;
	}

	// lecture du nombre d'heures (null si invalide)
	private static Integer lireNbh(String saisie) {
		Integer nbh = Validation.parseEntier(saisie);
		return (nbh != null && Validation.nbhValide(nbh)) ? nbh : null;
	}

	/**
	 * Ajoute une UV.
	 *
	 * @param request requete (parametres {@code code}, {@code nbh}, {@code coord} facultatif)
	 * @return page a afficher
	 */
	public static String processAddUv(HttpServletRequest request) {
		String code = lireCode(request);
		if (code == null) {
			return erreurSaisie(request, "Le code de l'UV est obligatoire (100 caracteres maximum).", PAGE);
		}
		Integer nbh = lireNbh(request.getParameter("nbh"));
		if (nbh == null) {
			return erreurSaisie(request, MSG_NBH, PAGE);
		}
		String coord = Validation.nettoyer(request.getParameter("coord"));
		if (!Validation.longueurValide(coord, COORD_MAX)) {
			return erreurSaisie(request, "Le coordinateur ne doit pas depasser " + COORD_MAX + " caracteres.", PAGE);
		}
		int res = UvDao.setUv(new Uv(code, nbh, coord));
		if (res == 1) {
			return confirmation(request, "UV " + code + " ajoutee (" + nbh + " h).", PAGE);
		}
		if (res == CodeResponse.DOUBLON) {
			return erreurSaisie(request, "L'UV " + code + " existe deja.", PAGE);
		}
		return erreurTechnique(request, "ajout d'une UV", res);
	}

	/**
	 * Recherche une UV par son code.
	 *
	 * @param request requete (parametre {@code code})
	 * @return page a afficher (attribut {@code laUv} si trouvee)
	 */
	public static String processGetUvByCode(HttpServletRequest request) {
		String code = lireCode(request);
		if (code == null) {
			return erreurSaisie(request, "Le code de l'UV est obligatoire.", PAGE);
		}
		UvWrap w = UvDao.getUvByCode(code);
		if (w.getCodeResponse() == CodeResponse.SUCCES) {
			request.setAttribute("laUv", w.getUv());
			return resultat(request, "UV " + code + " trouvee.", PAGE);
		}
		if (w.getCodeResponse() == CodeResponse.AUCUN_RESULTAT) {
			return erreurSaisie(request, "L'UV " + code + " est introuvable.", PAGE);
		}
		return erreurTechnique(request, "recherche d'une UV", w.getCodeResponse());
	}

	/**
	 * Liste toutes les UV.
	 *
	 * @param request requete
	 * @return page de liste (attribut {@code lesUvs})
	 */
	public static String processGetAllUvs(HttpServletRequest request) {
		UvsWrap w = UvDao.getAllUvs();
		if (w.getCodeResponse() < 0) {
			return erreurTechnique(request, "liste des UV", w.getCodeResponse());
		}
		request.setAttribute(MetierSupport.ATTR_TITRE_LISTE, "Toutes les UV");
		if (w.getCodeResponse() == CodeResponse.AUCUN_RESULTAT) {
			request.setAttribute("lesUvs", new ArrayList<Uv>());
			return resultat(request, "Aucune UV enregistree.", PAGE_LISTE);
		}
		request.setAttribute("lesUvs", w.getUvs());
		return PAGE_LISTE;
	}

	/**
	 * Modifie une UV : nombre d'heures (si {@code nbh} est renseigne) et/ou coordinateur
	 * (si le parametre {@code coord} est present ; vide = aucun coordinateur).
	 *
	 * @param request requete (parametres {@code code}, {@code nbh}, {@code coord})
	 * @return page a afficher
	 */
	public static String processUpdateUv(HttpServletRequest request) {
		String code = lireCode(request);
		if (code == null) {
			return erreurSaisie(request, "Le code de l'UV est obligatoire.", PAGE);
		}
		String nbhSaisi = request.getParameter("nbh");
		boolean majNbh = !Validation.estVide(nbhSaisi);
		Integer nbh = lireNbh(nbhSaisi);
		if (majNbh && nbh == null) {
			return erreurSaisie(request, MSG_NBH, PAGE);
		}
		String coordSaisi = request.getParameter("coord");
		boolean majCoord = coordSaisi != null;
		String coord = Validation.nettoyer(coordSaisi);
		if (!Validation.longueurValide(coord, COORD_MAX)) {
			return erreurSaisie(request, "Le coordinateur ne doit pas depasser " + COORD_MAX + " caracteres.", PAGE);
		}
		if (!majNbh && !majCoord) {
			return erreurSaisie(request, "Rien a modifier : renseignez un nombre d'heures ou un coordinateur.", PAGE);
		}

		UvWrap w = UvDao.getUvByCode(code);
		if (w.getCodeResponse() == CodeResponse.AUCUN_RESULTAT) {
			return erreurSaisie(request, "L'UV " + code + " est introuvable.", PAGE);
		}
		if (w.getCodeResponse() < 0) {
			return erreurTechnique(request, "modification d'une UV", w.getCodeResponse());
		}
		StringBuilder bilan = new StringBuilder("UV " + code + " :");
		if (majNbh) {
			int res = UvDao.updateNbhUv(code, nbh);
			if (res < 0) {
				return erreurTechnique(request, "modification des heures", res);
			}
			bilan.append(" ").append(nbh).append(" h ;");
		}
		if (majCoord) {
			int res = UvDao.updateCoordUv(code, coord);
			if (res < 0) {
				return erreurTechnique(request, "modification du coordinateur", res);
			}
			bilan.append(coord == null ? " plus de coordinateur ;" : " coordinateur " + coord + " ;");
		}
		request.setAttribute("laUv", UvDao.getUvByCode(code).getUv());
		return resultat(request, bilan.substring(0, bilan.length() - 2) + ".", PAGE);
	}

	/**
	 * Supprime une UV (refusee avec {@link CodeResponse#CONTRAINTE_FK} si des eleves y sont inscrits).
	 *
	 * @param request requete (parametre {@code code})
	 * @return page a afficher
	 */
	public static String processDeleteUv(HttpServletRequest request) {
		String code = lireCode(request);
		if (code == null) {
			return erreurSaisie(request, "Le code de l'UV est obligatoire.", PAGE);
		}
		int res = UvDao.deleteUvByCode(code);
		if (res == 1) {
			return resultat(request, "UV " + code + " supprimee.", PAGE);
		}
		if (res == 0) {
			return erreurSaisie(request, "L'UV " + code + " est introuvable.", PAGE);
		}
		if (res == CodeResponse.CONTRAINTE_FK) {
			return erreurSaisie(request, "Suppression impossible : des eleves sont inscrits a l'UV " + code
					+ ". Desinscrivez-les d'abord.", PAGE);
		}
		return erreurTechnique(request, "suppression d'une UV", res);
	}
}
