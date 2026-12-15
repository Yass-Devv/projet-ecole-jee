package com.s4m.jee.ecole.inter.metier;

import static com.s4m.jee.ecole.inter.metier.MetierSupport.confirmation;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.erreurSaisie;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.erreurTechnique;
import static com.s4m.jee.ecole.inter.metier.MetierSupport.resultat;

import java.util.ArrayList;

import javax.servlet.http.HttpServletRequest;

import com.s4m.jee.ecole.beans.Chambre;
import com.s4m.jee.ecole.dao.ChambreDao;
import com.s4m.jee.ecole.dao.EleveDao;
import com.s4m.jee.ecole.wrappers.ChambreWrap;
import com.s4m.jee.ecole.wrappers.ChambresWrap;
import com.s4m.jee.ecole.wrappers.CodeResponse;
import com.s4m.jee.ecole.wrappers.EleveWrap;

/**
 * Traitements metier des chambres.
 *
 * <p>Parametres de formulaire : {@code no} (numero), {@code prix}, {@code num} (occupant).
 * Attributs poses : {@code laChambre}, {@code lesChambres} et les messages de {@link MetierSupport}.</p>
 */
public class ChambreMetier {

	/** Page de gestion (formulaires + resultat). */
	public static final String PAGE = "/chambre.jsp";
	/** Page de liste. */
	public static final String PAGE_LISTE = "/chambres.jsp";

	private ChambreMetier() {
	}

	// lecture et validation du numéro de chambre (null si invalide)
	private static Integer lireNumero(HttpServletRequest request) {
		Integer no = Validation.parseEntier(request.getParameter("no"));
		return (no != null && Validation.numeroChambreValide(no)) ? no : null;
	}

	/**
	 * Ajoute une chambre (occupant facultatif).
	 *
	 * @param request requete (parametres {@code no}, {@code prix}, {@code num} facultatif)
	 * @return page a afficher
	 */
	public static String processAddChambre(HttpServletRequest request) {
		Integer no = lireNumero(request);
		if (no == null) {
			return erreurSaisie(request, "Le numero de chambre doit etre un entier strictement positif.", PAGE);
		}
		Double prix = Validation.parseDecimal(request.getParameter("prix"));
		if (prix == null || !Validation.prixValide(prix)) {
			return erreurSaisie(request, "Le prix doit etre un nombre strictement positif (max "
					+ (int) Validation.PRIX_MAX + ").", PAGE);
		}
		String num = Validation.nettoyer(request.getParameter("num"));
		if (num != null && !Validation.identifiantValide(num)) {
			return erreurSaisie(request, "Numero d'occupant trop long.", PAGE);
		}

		int code = ChambreDao.setChambre(new Chambre(no, num, prix));
		if (code == 1) {
			return confirmation(request, "Chambre " + no + " ajoutee (prix " + prix + ").", PAGE);
		}
		if (code == CodeResponse.DOUBLON) {
			return erreurSaisie(request, "La chambre " + no + " existe deja.", PAGE);
		}
		if (code == CodeResponse.CONTRAINTE_FK) {
			return erreurSaisie(request, "L'eleve occupant " + num + " n'existe pas.", PAGE);
		}
		return erreurTechnique(request, "ajout d'une chambre", code);
	}

	/**
	 * Recherche une chambre par son numero.
	 *
	 * @param request requete (parametre {@code no})
	 * @return page a afficher (attribut {@code laChambre} si trouvee)
	 */
	public static String processGetChambreByNo(HttpServletRequest request) {
		Integer no = lireNumero(request);
		if (no == null) {
			return erreurSaisie(request, "Le numero de chambre doit etre un entier strictement positif.", PAGE);
		}
		ChambreWrap w = ChambreDao.getChambreByNo(no);
		if (w.getCodeResponse() == CodeResponse.SUCCES) {
			request.setAttribute("laChambre", w.getChambre());
			return resultat(request, "Chambre " + no + " trouvee.", PAGE);
		}
		if (w.getCodeResponse() == CodeResponse.AUCUN_RESULTAT) {
			return erreurSaisie(request, "La chambre " + no + " est introuvable.", PAGE);
		}
		return erreurTechnique(request, "recherche d'une chambre", w.getCodeResponse());
	}

	/**
	 * Liste toutes les chambres.
	 *
	 * @param request requete
	 * @return page de liste (attribut {@code lesChambres}, liste vide si aucune chambre)
	 */
	public static String processGetAllChambres(HttpServletRequest request) {
		ChambresWrap w = ChambreDao.getAllChambres();
		if (w.getCodeResponse() < 0) {
			return erreurTechnique(request, "liste des chambres", w.getCodeResponse());
		}
		request.setAttribute(MetierSupport.ATTR_TITRE_LISTE, "Toutes les chambres");
		if (w.getCodeResponse() == CodeResponse.AUCUN_RESULTAT) {
			request.setAttribute("lesChambres", new ArrayList<Chambre>());
			return resultat(request, "Aucune chambre enregistree.", PAGE_LISTE);
		}
		request.setAttribute("lesChambres", w.getChambres());
		return PAGE_LISTE;
	}

	/**
	 * Modifie une chambre : prix (si le parametre {@code prix} est renseigne) et/ou occupant
	 * (si le parametre {@code num} est present ; vide = liberation de la chambre).
	 *
	 * @param request requete (parametres {@code no}, {@code prix}, {@code num})
	 * @return page a afficher
	 */
	public static String processUpdateChambre(HttpServletRequest request) {
		Integer no = lireNumero(request);
		if (no == null) {
			return erreurSaisie(request, "Le numero de chambre doit etre un entier strictement positif.", PAGE);
		}
		String prixSaisi = request.getParameter("prix");
		boolean majPrix = !Validation.estVide(prixSaisi);
		Double prix = Validation.parseDecimal(prixSaisi);
		if (majPrix && (prix == null || !Validation.prixValide(prix))) {
			return erreurSaisie(request, "Le prix doit etre un nombre strictement positif.", PAGE);
		}
		String numSaisi = request.getParameter("num");
		boolean majOccupant = numSaisi != null;
		String num = Validation.nettoyer(numSaisi);
		if (!majPrix && !majOccupant) {
			return erreurSaisie(request, "Rien a modifier : renseignez un prix ou un occupant.", PAGE);
		}

		ChambreWrap w = ChambreDao.getChambreByNo(no);
		if (w.getCodeResponse() == CodeResponse.AUCUN_RESULTAT) {
			return erreurSaisie(request, "La chambre " + no + " est introuvable.", PAGE);
		}
		if (w.getCodeResponse() < 0) {
			return erreurTechnique(request, "modification d'une chambre", w.getCodeResponse());
		}
		Chambre chambre = w.getChambre();

		StringBuilder bilan = new StringBuilder("Chambre " + no + " :");
		if (majOccupant) {
			if (num == null) {
				if (chambre.getNum() == null) {
					bilan.append(" deja libre ;");
				} else {
					int code = ChambreDao.updateOccupantChambre(no, null);
					if (code < 0) {
						return erreurTechnique(request, "liberation d'une chambre", code);
					}
					bilan.append(" liberee (ancien occupant ").append(chambre.getNum()).append(") ;");
				}
			} else {
				if (chambre.getNum() != null && !chambre.getNum().equals(num)) {
					return erreurSaisie(request, "La chambre " + no + " est deja occupee par " + chambre.getNum()
							+ " : liberez-la d'abord.", PAGE);
				}
				EleveWrap eleve = EleveDao.getEleveByNum(num);
				if (eleve.getCodeResponse() == CodeResponse.AUCUN_RESULTAT) {
					return erreurSaisie(request, "L'eleve " + num + " n'existe pas.", PAGE);
				}
				if (eleve.getCodeResponse() < 0) {
					return erreurTechnique(request, "verification de l'eleve", eleve.getCodeResponse());
				}
				ChambreWrap dejaLoge = ChambreDao.getChambreByOccupant(num);
				if (dejaLoge.getCodeResponse() == CodeResponse.SUCCES && dejaLoge.getChambre().getNo() != no) {
					return erreurSaisie(request, "L'eleve " + num + " occupe deja la chambre "
							+ dejaLoge.getChambre().getNo() + ".", PAGE);
				}
				int code = ChambreDao.updateOccupantChambre(no, num);
				if (code == CodeResponse.CONTRAINTE_FK) {
					return erreurSaisie(request, "L'eleve " + num + " n'existe pas.", PAGE);
				}
				if (code < 0) {
					return erreurTechnique(request, "affectation d'une chambre", code);
				}
				bilan.append(" affectee a ").append(num).append(" ;");
			}
		}
		if (majPrix) {
			int code = ChambreDao.updatePrixChambre(no, prix);
			if (code < 0) {
				return erreurTechnique(request, "modification du prix", code);
			}
			bilan.append(" prix passe a ").append(prix).append(" ;");
		}
		request.setAttribute("laChambre", ChambreDao.getChambreByNo(no).getChambre());
		return resultat(request, bilan.substring(0, bilan.length() - 2) + ".", PAGE);
	}

	/**
	 * Supprime une chambre. Refusee si elle est occupee ({@code chambre.num}) ou si un eleve y
	 * est rattache ({@code eleve.no}, code {@link CodeResponse#CONTRAINTE_FK}).
	 *
	 * @param request requete (parametre {@code no})
	 * @return page a afficher
	 */
	public static String processDeleteChambre(HttpServletRequest request) {
		Integer no = lireNumero(request);
		if (no == null) {
			return erreurSaisie(request, "Le numero de chambre doit etre un entier strictement positif.", PAGE);
		}
		ChambreWrap w = ChambreDao.getChambreByNo(no);
		if (w.getCodeResponse() == CodeResponse.AUCUN_RESULTAT) {
			return erreurSaisie(request, "La chambre " + no + " est introuvable.", PAGE);
		}
		if (w.getCodeResponse() < 0) {
			return erreurTechnique(request, "suppression d'une chambre", w.getCodeResponse());
		}
		if (w.getChambre().getNum() != null) {
			return erreurSaisie(request, "La chambre " + no + " est occupee par " + w.getChambre().getNum()
					+ " : liberez-la avant de la supprimer.", PAGE);
		}
		int code = ChambreDao.deleteChambreByNo(no);
		if (code == 1) {
			return resultat(request, "Chambre " + no + " supprimee.", PAGE);
		}
		if (code == CodeResponse.CONTRAINTE_FK) {
			return erreurSaisie(request, "Suppression impossible : un eleve est rattache a la chambre " + no
					+ " (contrainte de cle etrangere).", PAGE);
		}
		if (code == 0) {
			return erreurSaisie(request, "La chambre " + no + " est introuvable.", PAGE);
		}
		return erreurTechnique(request, "suppression d'une chambre", code);
	}
}
