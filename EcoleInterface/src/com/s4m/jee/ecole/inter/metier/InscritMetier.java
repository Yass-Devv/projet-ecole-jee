package com.s4m.jee.ecole.inter.metier;

import static com.s4m.jee.ecole.inter.metier.MetierSupport.confirmation;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.erreurSaisie;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.erreurTechnique;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.resultat;

import java.util.ArrayList;

import javax.servlet.http.HttpServletRequest;

import com.s4m.jee.ecole.beans.Inscrit;
import com.s4m.jee.ecole.dao.EleveDao;
import com.s4m.jee.ecole.dao.InscritDao;
import com.s4m.jee.ecole.dao.UvDao;
import com.s4m.jee.ecole.wrappers.CodeResponse;
import com.s4m.jee.ecole.wrappers.EleveWrap;
import com.s4m.jee.ecole.wrappers.InscritWrap;
import com.s4m.jee.ecole.wrappers.InscritsWrap;
import com.s4m.jee.ecole.wrappers.UvWrap;

/**
 * Traitements metier des inscriptions d'eleves aux UV.
 *
 * <p>Parametres de formulaire : {@code code} (UV), {@code num} (eleve), {@code note}
 * (0 a 20, vide = non note). Attributs poses : {@code lInscrit}, {@code lesInscrits}
 * et les messages de {@link MetierSupport}.</p>
 */
public class InscritMetier {

	/** Page de gestion (formulaires + resultat). */
	public static final String PAGE = "/inscrit.jsp";
	/** Page de liste. */
	public static final String PAGE_LISTE = "/inscrits.jsp";
	private static final String MSG_NOTE = "La note doit etre un nombre entre 0 et 20 (laisser vide si non note).";

	private InscritMetier() {
	}

	// lecture d'un identifiant obligatoire (null si invalide)
	private static String lireId(HttpServletRequest request, String nom) {
		String v = request.getParameter(nom);
		return Validation.identifiantValide(v) ? v.trim() : null;
	}

	/**
	 * Resultat de la lecture d'une note : {@code valide} faux si la saisie est incorrecte,
	 * {@code note} null si la saisie est vide (non note).
	 */
	private static final class Note {
		final boolean valide;
		final Double note;

		Note(boolean valide, Double note) {
			this.valide = valide;
			this.note = note;
		}
	}

	// lecture d'une note facultative
	private static Note lireNote(String saisie) {
		if (Validation.estVide(saisie)) {
			return new Note(true, null);
		}
		Double note = Validation.parseDecimal(saisie);
		return (note != null && Validation.noteValide(note)) ? new Note(true, note) : new Note(false, null);
	}

	/**
	 * Inscrit un eleve a une UV, apres verification de l'existence de l'eleve et de l'UV.
	 *
	 * @param request requete (parametres {@code code}, {@code num}, {@code note} facultative)
	 * @return page a afficher
	 */
	public static String processAddInscrit(HttpServletRequest request) {
		String code = lireId(request, "code");
		String num = lireId(request, "num");
		if (code == null || num == null) {
			return erreurSaisie(request, "Le code de l'UV et le numero de l'eleve sont obligatoires.", PAGE);
		}
		Note note = lireNote(request.getParameter("note"));
		if (!note.valide) {
			return erreurSaisie(request, MSG_NOTE, PAGE);
		}
		EleveWrap eleve = EleveDao.getEleveByNum(num);
		if (eleve.getCodeResponse() == CodeResponse.AUCUN_RESULTAT) {
			return erreurSaisie(request, "L'eleve " + num + " n'existe pas.", PAGE);
		}
		if (eleve.getCodeResponse() < 0) {
			return erreurTechnique(request, "verification de l'eleve", eleve.getCodeResponse());
		}
		UvWrap uv = UvDao.getUvByCode(code);
		if (uv.getCodeResponse() == CodeResponse.AUCUN_RESULTAT) {
			return erreurSaisie(request, "L'UV " + code + " n'existe pas.", PAGE);
		}
		if (uv.getCodeResponse() < 0) {
			return erreurTechnique(request, "verification de l'UV", uv.getCodeResponse());
		}
		int res = InscritDao.setInscrit(new Inscrit(code, num, note.note));
		if (res == 1) {
			return confirmation(request, "Eleve " + eleve.getEleve().getNom() + " inscrit a l'UV " + code + ".", PAGE);
		}
		if (res == CodeResponse.DOUBLON) {
			return erreurSaisie(request, "L'eleve " + num + " est deja inscrit a l'UV " + code + ".", PAGE);
		}
		if (res == CodeResponse.CONTRAINTE_FK) {
			return erreurSaisie(request, "L'eleve ou l'UV n'existe plus (contrainte de cle etrangere).", PAGE);
		}
		return erreurTechnique(request, "inscription", res);
	}

	/**
	 * Recherche une inscription par sa cle composite (code, num).
	 *
	 * @param request requete (parametres {@code code}, {@code num})
	 * @return page a afficher (attribut {@code lInscrit} si trouvee)
	 */
	public static String processGetInscrit(HttpServletRequest request) {
		String code = lireId(request, "code");
		String num = lireId(request, "num");
		if (code == null || num == null) {
			return erreurSaisie(request, "Le code de l'UV et le numero de l'eleve sont obligatoires.", PAGE);
		}
		InscritWrap w = InscritDao.getInscrit(code, num);
		if (w.getCodeResponse() == CodeResponse.SUCCES) {
			request.setAttribute("lInscrit", w.getInscrit());
			return resultat(request, "Inscription de " + num + " a l'UV " + code + " trouvee.", PAGE);
		}
		if (w.getCodeResponse() == CodeResponse.AUCUN_RESULTAT) {
			return erreurSaisie(request, "L'eleve " + num + " n'est pas inscrit a l'UV " + code + ".", PAGE);
		}
		return erreurTechnique(request, "recherche d'une inscription", w.getCodeResponse());
	}

	// liste commune aux trois listings
	private static String liste(HttpServletRequest request, InscritsWrap w, String titre, String vide) {
		if (w.getCodeResponse() < 0) {
			return erreurTechnique(request, titre, w.getCodeResponse());
		}
		request.setAttribute(MetierSupport.ATTR_TITRE_LISTE, titre);
		if (w.getCodeResponse() == CodeResponse.AUCUN_RESULTAT) {
			request.setAttribute("lesInscrits", new ArrayList<Inscrit>());
			return resultat(request, vide, PAGE_LISTE);
		}
		request.setAttribute("lesInscrits", w.getInscrits());
		return PAGE_LISTE;
	}

	/**
	 * Liste les inscriptions d'un eleve.
	 *
	 * @param request requete (parametre {@code num})
	 * @return page de liste (attribut {@code lesInscrits})
	 */
	public static String processGetInscritsByEleve(HttpServletRequest request) {
		String num = lireId(request, "num");
		if (num == null) {
			return erreurSaisie(request, "Le numero de l'eleve est obligatoire.", PAGE);
		}
		return liste(request, InscritDao.getInscritsByEleve(num), "Inscriptions de l'eleve " + num,
				"L'eleve " + num + " n'est inscrit a aucune UV.");
	}

	/**
	 * Liste les inscrits a une UV.
	 *
	 * @param request requete (parametre {@code code})
	 * @return page de liste (attribut {@code lesInscrits})
	 */
	public static String processGetInscritsByUv(HttpServletRequest request) {
		String code = lireId(request, "code");
		if (code == null) {
			return erreurSaisie(request, "Le code de l'UV est obligatoire.", PAGE);
		}
		return liste(request, InscritDao.getInscritsByUv(code), "Inscrits a l'UV " + code,
				"Aucun eleve inscrit a l'UV " + code + ".");
	}

	/**
	 * Liste toutes les inscriptions.
	 *
	 * @param request requete
	 * @return page de liste (attribut {@code lesInscrits})
	 */
	public static String processGetAllInscrits(HttpServletRequest request) {
		return liste(request, InscritDao.getAllInscrits(), "Toutes les inscriptions", "Aucune inscription enregistree.");
	}

	/**
	 * Attribue une note (0 a 20) a une inscription ; une note vide remet l'inscription a "non note".
	 *
	 * @param request requete (parametres {@code code}, {@code num}, {@code note})
	 * @return page a afficher
	 */
	public static String processUpdateNote(HttpServletRequest request) {
		String code = lireId(request, "code");
		String num = lireId(request, "num");
		if (code == null || num == null) {
			return erreurSaisie(request, "Le code de l'UV et le numero de l'eleve sont obligatoires.", PAGE);
		}
		Note note = lireNote(request.getParameter("note"));
		if (!note.valide) {
			return erreurSaisie(request, MSG_NOTE, PAGE);
		}
		int res = InscritDao.updateNoteInscrit(code, num, note.note);
		if (res == 1) {
			request.setAttribute("lInscrit", InscritDao.getInscrit(code, num).getInscrit());
			return resultat(request, note.note == null
					? "Note de " + num + " en " + code + " effacee (non note)."
					: "Note de " + num + " en " + code + " : " + note.note + "/20.", PAGE);
		}
		if (res == 0) {
			return erreurSaisie(request, "L'eleve " + num + " n'est pas inscrit a l'UV " + code + ".", PAGE);
		}
		return erreurTechnique(request, "attribution d'une note", res);
	}

	/**
	 * Desinscrit un eleve d'une UV.
	 *
	 * @param request requete (parametres {@code code}, {@code num})
	 * @return page a afficher
	 */
	public static String processDeleteInscrit(HttpServletRequest request) {
		String code = lireId(request, "code");
		String num = lireId(request, "num");
		if (code == null || num == null) {
			return erreurSaisie(request, "Le code de l'UV et le numero de l'eleve sont obligatoires.", PAGE);
		}
		int res = InscritDao.deleteInscrit(code, num);
		if (res == 1) {
			return resultat(request, "Eleve " + num + " desinscrit de l'UV " + code + ".", PAGE);
		}
		if (res == 0) {
			return erreurSaisie(request, "L'eleve " + num + " n'est pas inscrit a l'UV " + code + ".", PAGE);
		}
		return erreurTechnique(request, "desinscription", res);
	}
}
