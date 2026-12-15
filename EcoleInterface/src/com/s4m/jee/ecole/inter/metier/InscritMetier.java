package com.s4m.jee.ecole.inter.metier;

import static com.s4m.jee.ecole.inter.metier.MetierSupport.echec;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.erreurTechnique;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.lien;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.lireId;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.succes;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

import javax.servlet.http.HttpServletRequest;

import com.s4m.jee.ecole.beans.Inscrit;
import com.s4m.jee.ecole.dao.EleveDao;
import com.s4m.jee.ecole.dao.InscritDao;
import com.s4m.jee.ecole.dao.UvDao;
import com.s4m.jee.ecole.wrappers.CodeResponse;
import com.s4m.jee.ecole.wrappers.ElevesWrap;
import com.s4m.jee.ecole.wrappers.InscritWrap;
import com.s4m.jee.ecole.wrappers.InscritsWrap;

/**
 * Traitements metier des inscriptions aux UV.
 *
 * <p>Parametres : {@code code} (UV), {@code num} (eleve), {@code note} (0 a 20, vide = non note).</p>
 */
public class InscritMetier {

	private static final String CLE = "Choisissez une UV et un élève.";
	private static final String NOTE = "La note doit être un nombre entre 0 et 20, ou rester vide.";

	private InscritMetier() {
	}

	/**
	 * Liste les inscriptions, avec recherche, filtre {@code etat} (note, nonnote) et tri.
	 *
	 * @param request requete
	 * @return vue a afficher
	 */
	public static String processGetAllInscrits(HttpServletRequest request) {
		return liste(request, InscritDao.rechercherInscrits(request.getParameter("q"), request.getParameter("etat"),
				request.getParameter("tri"), MetierSupport.decroissant(request)), "Inscriptions");
	}

	/**
	 * Liste les inscriptions d'un eleve.
	 *
	 * @param request requete (parametre {@code num})
	 * @return vue a afficher
	 */
	public static String processGetInscritsByEleve(HttpServletRequest request) {
		String num = lireId(request, "num");
		return num == null ? echec(request, CLE, lien("allinscrits"))
				: liste(request, InscritDao.getInscritsByEleve(num), "Inscriptions de l'élève " + num);
	}

	/**
	 * Liste les inscrits d'une UV.
	 *
	 * @param request requete (parametre {@code code})
	 * @return vue a afficher
	 */
	public static String processGetInscritsByUv(HttpServletRequest request) {
		String code = lireId(request, "code");
		return code == null ? echec(request, CLE, lien("allinscrits"))
				: liste(request, InscritDao.getInscritsByUv(code), "Inscrits à l'UV " + code);
	}

	private static String liste(HttpServletRequest request, InscritsWrap w, String titre) {
		if (w.getCodeResponse() < 0) {
			return erreurTechnique(request, "liste des inscriptions", w.getCodeResponse());
		}
		request.setAttribute(MetierSupport.ATTR_TITRE_LISTE, titre);
		request.setAttribute("lesInscrits", w.getInscrits());
		return Vues.INSCRITS;
	}

	/**
	 * Affiche une inscription et sa note.
	 *
	 * @param request requete (parametres {@code code}, {@code num})
	 * @return vue a afficher
	 */
	public static String processGetInscrit(HttpServletRequest request) {
		return avecInscrit(request, "consultation d'une inscription", i -> Vues.INSCRIT);
	}

	/**
	 * Affiche le formulaire d'inscription, avec les listes d'eleves et d'UV.
	 *
	 * @param request requete ({@code code} et {@code num} pre-selectionnent les listes)
	 * @return vue a afficher
	 */
	public static String processNewInscrit(HttpServletRequest request) {
		ElevesWrap eleves = EleveDao.getAllEleves();
		if (eleves.getCodeResponse() < 0) {
			return erreurTechnique(request, "nouvelle inscription", eleves.getCodeResponse());
		}
		request.setAttribute("lesEleves", eleves.getEleves());
		request.setAttribute("lesUvs", UvDao.getAllUvs().getUvs());
		return Vues.INSCRIT_FORM;
	}

	/**
	 * Inscrit un eleve a une UV.
	 *
	 * @param request requete
	 * @return redirection vers la fiche de l'UV, ou vers le formulaire en cas d'erreur
	 */
	public static String processAddInscrit(HttpServletRequest request) {
		String code = lireId(request, "code");
		String num = lireId(request, "num");
		if (code == null || num == null) {
			return echec(request, CLE, lien("newinscrit"));
		}
		String formulaire = lien("newinscrit", "code", code, "num", num);
		String saisie = request.getParameter("note");
		if (noteIncorrecte(saisie)) {
			return echec(request, NOTE, formulaire);
		}
		int res = InscritDao.setInscrit(new Inscrit(code, num, Validation.parseDecimal(saisie)));
		switch (res) {
		case 1:
			return succes(request, "L'élève " + num + " est inscrit à l'UV " + code + ".",
					lien("getuvbycode", "code", code));
		case CodeResponse.DOUBLON:
			return echec(request, "L'élève " + num + " est déjà inscrit à l'UV " + code + ".", formulaire);
		case CodeResponse.COMPLET:
			return echec(request, "L'UV " + code + " est complète.", formulaire);
		case CodeResponse.CONTRAINTE_FK:
			return echec(request, "Cette UV ou cet élève n'existe pas.", lien("newinscrit"));
		default:
			return erreurTechnique(request, "inscription", res);
		}
	}

	/**
	 * Enregistre ou efface la note d'une inscription.
	 *
	 * @param request requete (parametres {@code code}, {@code num}, {@code note})
	 * @return redirection vers l'inscription
	 */
	public static String processUpdateNote(HttpServletRequest request) {
		String code = lireId(request, "code");
		String num = lireId(request, "num");
		if (code == null || num == null) {
			return echec(request, CLE, lien("allinscrits"));
		}
		String fiche = lien("getinscrit", "code", code, "num", num);
		String saisie = request.getParameter("note");
		if (noteIncorrecte(saisie)) {
			return echec(request, NOTE, fiche);
		}
		Double note = Validation.parseDecimal(saisie);
		int res = InscritDao.updateNoteInscrit(code, num, note);
		if (res < 0) {
			return erreurTechnique(request, "enregistrement d'une note", res);
		}
		if (res == 0) {
			return echec(request, "Cette inscription n'existe pas.", lien("allinscrits"));
		}
		return succes(request, note == null ? "La note a été effacée." : "La note " + note + "/20 est enregistrée.",
				fiche);
	}

	/**
	 * Annule une inscription, apres confirmation.
	 *
	 * @param request requete (parametres {@code code}, {@code num}, {@code confirmer})
	 * @return page de confirmation ou redirection vers l'UV
	 */
	public static String processDeleteInscrit(HttpServletRequest request) {
		return avecInscrit(request, "annulation d'une inscription", i -> {
			if (!MetierSupport.confirme(request)) {
				return MetierSupport.demanderConfirmation(request,
						"Désinscrire " + i.getNomEleve() + " de l'UV " + i.getCode() + " ?",
						i.getNote() == null ? List.of() : List.of("Sa note (" + i.getNote() + "/20) sera supprimée."),
						"deleteinscrit", Map.of("code", i.getCode(), "num", i.getNum()),
						lien("getinscrit", "code", i.getCode(), "num", i.getNum()));
			}
			int res = InscritDao.deleteInscrit(i.getCode(), i.getNum());
			return res < 0 ? erreurTechnique(request, "annulation d'une inscription", res)
					: succes(request, i.getNomEleve() + " n'est plus inscrit à l'UV " + i.getCode() + ".",
							lien("getuvbycode", "code", i.getCode()));
		});
	}

	private static boolean noteIncorrecte(String saisie) {
		if (Validation.estVide(saisie)) {
			return false;
		}
		Double note = Validation.parseDecimal(saisie);
		return note == null || !Validation.noteValide(note);
	}

	private static String avecInscrit(HttpServletRequest request, String operation, Function<Inscrit, String> suite) {
		String code = lireId(request, "code");
		String num = lireId(request, "num");
		if (code == null || num == null) {
			return echec(request, CLE, lien("allinscrits"));
		}
		InscritWrap w = InscritDao.getInscrit(code, num);
		if (w.getCodeResponse() < 0) {
			return erreurTechnique(request, operation, w.getCodeResponse());
		}
		if (w.getCodeResponse() == CodeResponse.AUCUN_RESULTAT) {
			return echec(request, "L'élève " + num + " n'est pas inscrit à l'UV " + code + ".", lien("allinscrits"));
		}
		request.setAttribute("lInscrit", w.getInscrit());
		return suite.apply(w.getInscrit());
	}
}
