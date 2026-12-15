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

import com.s4m.jee.ecole.beans.Uv;
import com.s4m.jee.ecole.dao.InscritDao;
import com.s4m.jee.ecole.dao.UvDao;
import com.s4m.jee.ecole.wrappers.CodeResponse;
import com.s4m.jee.ecole.wrappers.UvWrap;
import com.s4m.jee.ecole.wrappers.UvsWrap;

/**
 * Traitements metier des unites de valeur (UV).
 *
 * <p>Parametres : {@code code}, {@code intitule}, {@code nbh}, {@code credits}, {@code capacite},
 * {@code coord} ; {@code ancien} en modification.</p>
 */
public class UvMetier {

	/** Longueur maximale du coordinateur (VARCHAR(255)). */
	public static final int COORD_MAX = 255;
	/** Longueur maximale de l'intitule (VARCHAR(150)). */
	public static final int INTITULE_MAX = 150;
	private static final String OBLIGATOIRE = "Le code de l'UV est obligatoire (100 caractères maximum).";

	private UvMetier() {
	}

	/**
	 * Liste les UV, avec recherche et tri.
	 *
	 * @param request requete
	 * @return vue a afficher
	 */
	public static String processGetAllUvs(HttpServletRequest request) {
		UvsWrap w = UvDao.rechercherUvs(request.getParameter("q"), request.getParameter("tri"),
				MetierSupport.decroissant(request));
		if (w.getCodeResponse() < 0) {
			return erreurTechnique(request, "liste des UV", w.getCodeResponse());
		}
		request.setAttribute("lesUvs", w.getUvs());
		return Vues.UVS;
	}

	/**
	 * Affiche la fiche d'une UV et ses inscrits.
	 *
	 * @param request requete (parametre {@code code})
	 * @return vue a afficher
	 */
	public static String processGetUvByCode(HttpServletRequest request) {
		return avecUv(request, "consultation d'une UV", u -> {
			request.setAttribute("lesInscrits", InscritDao.getInscritsByUv(u.getCode()).getInscrits());
			return Vues.UV;
		});
	}

	/**
	 * Affiche le formulaire d'ajout.
	 *
	 * @param request requete
	 * @return vue a afficher
	 */
	public static String processNewUv(HttpServletRequest request) {
		return Vues.UV_FORM;
	}

	/**
	 * Affiche le formulaire de modification pre-rempli.
	 *
	 * @param request requete (parametre {@code code})
	 * @return vue a afficher
	 */
	public static String processEditUv(HttpServletRequest request) {
		return avecUv(request, "modification d'une UV", u -> Vues.UV_FORM);
	}

	/**
	 * Ajoute une UV.
	 *
	 * @param request requete
	 * @return redirection vers sa fiche, ou formulaire en cas d'erreur
	 */
	public static String processAddUv(HttpServletRequest request) {
		Uv u = lire(request);
		return u == null ? Vues.UV_FORM : conclure(request, UvDao.setUv(u), u, "ajoutée");
	}

	/**
	 * Modifie une UV ; un nouveau code est repercute sur les inscriptions.
	 *
	 * @param request requete
	 * @return redirection vers sa fiche, ou formulaire en cas d'erreur
	 */
	public static String processUpdateUv(HttpServletRequest request) {
		String ancien = lireId(request, "ancien");
		if (ancien == null) {
			return echec(request, OBLIGATOIRE, lien("alluvs"));
		}
		Uv u = lire(request);
		return u == null ? Vues.UV_FORM : conclure(request, UvDao.updateUv(ancien, u), u, "modifiée");
	}

	/**
	 * Supprime une UV, apres confirmation.
	 *
	 * @param request requete (parametres {@code code}, {@code confirmer})
	 * @return page de confirmation ou redirection vers la liste
	 */
	public static String processDeleteUv(HttpServletRequest request) {
		return avecUv(request, "suppression d'une UV", u -> {
			if (!MetierSupport.confirme(request)) {
				List<String> effets = u.getInscrits() == 0 ? List.of()
						: List.of(u.getInscrits() + " inscription(s) et leurs notes seront supprimées.");
				return MetierSupport.demanderConfirmation(request, "Supprimer l'UV " + u.getCode() + " ?", effets,
						"deleteuvbycode", Map.of("code", u.getCode()), lien("getuvbycode", "code", u.getCode()));
			}
			int code = UvDao.deleteUvByCode(u.getCode());
			return code < 0 ? erreurTechnique(request, "suppression d'une UV", code)
					: succes(request, "L'UV " + u.getCode() + " a été supprimée.", lien("alluvs"));
		});
	}

	private static Uv lire(HttpServletRequest request) {
		String code = lireId(request, "code");
		String intitule = Validation.nettoyer(request.getParameter("intitule"));
		String coord = Validation.nettoyer(request.getParameter("coord"));
		Integer nbh = Validation.parseEntier(request.getParameter("nbh"));
		Integer credits = Validation.parseEntier(request.getParameter("credits"));
		Integer capacite = Validation.parseEntier(request.getParameter("capacite"));
		String erreur = null;
		if (code == null) {
			erreur = OBLIGATOIRE;
		} else if (intitule == null || !Validation.longueurValide(intitule, INTITULE_MAX)) {
			erreur = "L'intitulé est obligatoire (" + INTITULE_MAX + " caractères maximum).";
		} else if (nbh == null || !Validation.nbhValide(nbh)) {
			erreur = "Le nombre d'heures doit être un entier entre " + Validation.NBH_MIN + " et " + Validation.NBH_MAX
					+ ".";
		} else if (credits == null || !Validation.entre(credits, 0, Validation.CREDITS_MAX)) {
			erreur = "Les crédits doivent être un entier entre 0 et " + Validation.CREDITS_MAX + ".";
		} else if (capacite == null || !Validation.entre(capacite, 1, Validation.CAPACITE_UV_MAX)) {
			erreur = "La capacité doit être un entier entre 1 et " + Validation.CAPACITE_UV_MAX + ".";
		} else if (!Validation.longueurValide(coord, COORD_MAX)) {
			erreur = "Le responsable ne doit pas dépasser " + COORD_MAX + " caractères.";
		}
		if (erreur != null) {
			erreurSaisie(request, erreur, Vues.UV_FORM);
			return null;
		}
		return new Uv(code, nbh, coord, intitule, credits, capacite);
	}

	private static String conclure(HttpServletRequest request, int code, Uv u, String fait) {
		switch (code) {
		case 1:
			return succes(request, "L'UV " + u.getCode() + " a été " + fait + ".",
					lien("getuvbycode", "code", u.getCode()));
		case CodeResponse.AUCUN_RESULTAT:
			return echec(request, "Cette UV n'existe plus.", lien("alluvs"));
		case CodeResponse.DOUBLON:
			return erreurSaisie(request, "Le code " + u.getCode() + " est déjà utilisé.", Vues.UV_FORM);
		case CodeResponse.COMPLET:
			return erreurSaisie(request, "La capacité ne peut pas être inférieure au nombre d'inscrits actuels.",
					Vues.UV_FORM);
		default:
			return erreurTechnique(request, "enregistrement d'une UV", code);
		}
	}

	private static String avecUv(HttpServletRequest request, String operation, Function<Uv, String> suite) {
		String code = lireId(request, "code");
		if (code == null) {
			return echec(request, OBLIGATOIRE, lien("alluvs"));
		}
		UvWrap w = UvDao.getUvByCode(code);
		if (w.getCodeResponse() < 0) {
			return erreurTechnique(request, operation, w.getCodeResponse());
		}
		if (w.getCodeResponse() == CodeResponse.AUCUN_RESULTAT) {
			return echec(request, "L'UV " + code + " est introuvable.", lien("alluvs"));
		}
		request.setAttribute("lUv", w.getUv());
		return suite.apply(w.getUv());
	}
}
