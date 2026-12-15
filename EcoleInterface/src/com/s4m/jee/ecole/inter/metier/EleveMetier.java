package com.s4m.jee.ecole.inter.metier;

import java.util.ArrayList;

import javax.servlet.http.HttpServletRequest;

import com.s4m.jee.ecole.beans.Eleve;
import com.s4m.jee.ecole.dao.EleveDao;
import com.s4m.jee.ecole.wrappers.CodeResponse;
import com.s4m.jee.ecole.wrappers.EleveWrap;
import com.s4m.jee.ecole.wrappers.ElevesWrap;


public class EleveMetier {

	private static final String PAGE_ERREUR = "/WEB-INF/error.jsp";

	// prepare la page d'erreur technique (codeResponse < 0)
	private static String erreurTechnique(HttpServletRequest request, String operation, int codeResponse) {
		request.setAttribute("txterreur", "Erreur technique lors de l'operation \"" + operation
				+ "\" (codeResponse = " + codeResponse + "). Verifiez que le serveur MySQL (MAMP) est demarre.");
		return PAGE_ERREUR;
	}

	public static String processAddEleve(HttpServletRequest request) {

		String pagejsp = PAGE_ERREUR;
		String addornot = "not added";
		String num = request.getParameter("numelev"); // a partir de chaque formulaire HTML/XHTML/JSTL/JSP

		// validations des saisies AVANT tout acces a la base
		if (!Validation.identifiantValide(num)) {
			request.setAttribute("txterro", "Le numero de l'eleve est obligatoire (100 caracteres maximum)");
			return "/addeleve.jsp";
		}
		num = num.trim();
		String nom = Validation.nettoyer(request.getParameter("nomelev")); // a partir de chaque formulaire HTML/XHTML/JSTL/JSP
		if (nom == null || !Validation.longueurValide(nom, 50)) {
			request.setAttribute("txterro", "Le nom de l'eleve est obligatoire (50 caracteres maximum)");
			return "/addeleve.jsp";
		}
		Integer age = Validation.parseEntier(request.getParameter("agelev")); // a partir de chaque formulaire
		if (age == null) {
			request.setAttribute("txterro", "L'age doit etre un nombre entier");
			return "/addeleve.jsp";
		}
		if (!Validation.ageValide(age)) {
			request.setAttribute("txterro", "L'age doit etre compris entre " + Validation.AGE_MIN + " et " + Validation.AGE_MAX);
			return "/addeleve.jsp";
		}
		String adresse = Validation.nettoyer(request.getParameter("adresselev")); // a partir de chaque formulaire
		if (!Validation.longueurValide(adresse, 200)) {
			request.setAttribute("txterro", "L'adresse ne doit pas depasser 200 caracteres");
			return "/addeleve.jsp";
		}

		EleveWrap elevToFind = EleveDao.getEleveByNum(num);

		// ajout uniquement si l'eleve n'existe pas encore (codeResponse == 0)
		if (elevToFind.getCodeResponse() == CodeResponse.AUCUN_RESULTAT) {
			Eleve elnew = new Eleve(num, 0, nom, age, adresse);
			int code = EleveDao.setEleve(elnew);
			System.out.println("Code de l'operation : " + code);
			if (code == 1) {
				addornot = "Student " + elnew.getNom() + " added with success !!";
			} else if (code == CodeResponse.DOUBLON) {
				request.setAttribute("txterro", "Erreur Eleve Existant");
				return "/addeleve.jsp";
			} else if (code < 0) {
				return erreurTechnique(request, "ajout d'un eleve", code);
			}
			request.setAttribute("txtconfirmationadd", addornot);
			pagejsp = "/confirmationadd.jsp";
		} else if (elevToFind.getCodeResponse() == CodeResponse.SUCCES) {
			request.setAttribute("txterro", "Erreur Eleve Existant");
			pagejsp = "/addeleve.jsp";
		} else {
			pagejsp = erreurTechnique(request, "ajout d'un eleve", elevToFind.getCodeResponse());
		}
		return pagejsp;
	}

	public static String processGetEleveBynum(HttpServletRequest request) {
		String numelev = request.getParameter("numelev");
		String foundornot = "L'eleve ("+ numelev + ") not found";
		if (!Validation.identifiantValide(numelev)) {
			request.setAttribute("txtresult", "Le numero de l'eleve est obligatoire");
			return "/foundornot.jsp";
		}
		numelev = numelev.trim();
		EleveWrap erecup = EleveDao.getEleveByNum(numelev);
		if (erecup.getCodeResponse() < 0) {
			return erreurTechnique(request, "recherche d'un eleve", erecup.getCodeResponse());
		}
		if (erecup.getCodeResponse() == CodeResponse.SUCCES) {
			foundornot = "L'eleve ("+ erecup.getEleve().getNum() + "," +  erecup.getEleve().getNom() +") is found";
		}
		request.setAttribute("txtresult", foundornot);
		return "/foundornot.jsp";
	}

	public static String processDeleteEleve(HttpServletRequest request) {
		String numelev = request.getParameter("numelev");
		if (!Validation.identifiantValide(numelev)) {
			request.setAttribute("txtresult", "Le numero de l'eleve est obligatoire");
			return "/foundornot.jsp";
		}
		numelev = numelev.trim();
		EleveWrap erecup = EleveDao.getEleveByNum(numelev);
		if (erecup.getCodeResponse() < 0) {
			return erreurTechnique(request, "suppression d'un eleve", erecup.getCodeResponse());
		}
		String result;
		if (erecup.getCodeResponse() == CodeResponse.AUCUN_RESULTAT) {
			result = "L'eleve (" + numelev + ") n'existe pas : suppression impossible";
		} else {
			int code = EleveDao.deleteEleveByNum(numelev);
			if (code == 1) {
				result = "L'eleve (" + numelev + "," + erecup.getEleve().getNom() + ") a ete supprime";
			} else if (code == CodeResponse.CONTRAINTE_FK) {
				result = "L'eleve (" + numelev + ") ne peut pas etre supprime : il est encore rattache a une chambre,"
						+ " un livre emprunte ou une inscription (contrainte de cle etrangere)";
			} else if (code < 0) {
				return erreurTechnique(request, "suppression d'un eleve", code);
			} else {
				result = "L'eleve (" + numelev + ") n'a pas pu etre supprime";
			}
		}
		request.setAttribute("txtresult", result);
		return "/foundornot.jsp";
	}

	public static String processGetAllEleves(HttpServletRequest request) {
		ElevesWrap allelev = EleveDao.getAllEleves();
		if (allelev.getCodeResponse() < 0) {
			return erreurTechnique(request, "liste des eleves", allelev.getCodeResponse());
		}
		// code 1 : liste remplie ; code 0 : liste vide (tableau vide dans la JSP)
		request.setAttribute("allelevs", allelev.getCodeResponse() == CodeResponse.SUCCES
				? allelev.getEleves() : new ArrayList<Eleve>());
		return "/alleleves.jsp";
	}

	// mise a jour de l'adresse d'un eleve (parametres : numelev, adresselev)
	public static String processUpdateEleve(HttpServletRequest request) {
		String numelev = request.getParameter("numelev");
		String adresse = request.getParameter("adresselev");
		if (!Validation.identifiantValide(numelev)) {
			request.setAttribute("txtresult", "Le numero de l'eleve est obligatoire");
			return "/foundornot.jsp";
		}
		numelev = numelev.trim();
		if (Validation.estVide(adresse)) {
			request.setAttribute("txtresult", "Aucune nouvelle adresse fournie pour l'eleve (" + numelev + ")");
			return "/foundornot.jsp";
		}
		if (!Validation.longueurValide(adresse, 200)) {
			request.setAttribute("txtresult", "L'adresse ne doit pas depasser 200 caracteres");
			return "/foundornot.jsp";
		}
		adresse = adresse.trim();
		EleveWrap erecup = EleveDao.getEleveByNum(numelev);
		if (erecup.getCodeResponse() < 0) {
			return erreurTechnique(request, "mise a jour d'un eleve", erecup.getCodeResponse());
		}
		String result;
		if (erecup.getCodeResponse() == CodeResponse.AUCUN_RESULTAT) {
			result = "L'eleve (" + numelev + ") n'existe pas : mise a jour impossible";
		} else if (adresse == null || adresse.trim().isEmpty()) {
			result = "Aucune nouvelle adresse fournie pour l'eleve (" + numelev + ")";
		} else if (EleveDao.updateAdresseEleve(numelev, adresse) == 1) {
			result = "L'adresse de l'eleve (" + numelev + ") a ete mise a jour : " + adresse;
		} else {
			result = "L'eleve (" + numelev + ") n'a pas pu etre mis a jour";
		}
		request.setAttribute("txtresult", result);
		return "/foundornot.jsp";
	}

	//To develop other cases

}
