package com.s4m.jee.ecole.inter.metier;

import java.sql.SQLException;
import java.util.ArrayList;

import javax.servlet.http.HttpServletRequest;

import com.s4m.jee.ecole.beans.Eleve;
import com.s4m.jee.ecole.dao.EleveDao;


public class EleveMetier {

	public static String processAddEleve(HttpServletRequest request) {

		String pagejsp = "/WEB-INF/error.jsp";
		String addornot = "not added";
		String num = request.getParameter("numelev"); // a partir de chaque formulaire HTML/XHTML/JSTL/JSP

		Eleve elevToFind = EleveDao.getEleveByNum(num);

		if (elevToFind != null) {
			String nom = request.getParameter("nomelev"); // a partir de chaque formulaire HTML/XHTML/JSTL/JSP
			int age = Integer.parseInt(request.getParameter("agelev")); // a partir de chaque formulaire
																		// HTML/XHTML/JSTL/JSP
			String adresse = request.getParameter("adresselev"); // a partir de chaque formulaire
																	// HTML/XHTML/JSTL/JSP
			Eleve elnew = new Eleve(num, 0, nom, age, adresse);
			int code = EleveDao.addEleve(elnew);
			System.out.println("COde de l'op�ration : " + code);
			if (code == 1) {
				addornot = "Student " + elnew.getNom() + " added with success !!";
			}
			request.setAttribute("txtconfirmationadd", addornot);
			pagejsp = "/confirmationadd.jsp";
		} else {
			request.setAttribute("txterro", "Erreur Eleve Existant");
			pagejsp = "/addeleve.jsp";
		}
		return pagejsp;
	}

	public static String processGetEleveBynum(HttpServletRequest request) {
		String pagejsp = "/WEB-INF/error.jsp";
		String numelev = request.getParameter("numelev");
		String foundornot = "L'eleve ("+ numelev + ")not found";
		Eleve erecup = EleveDao.getEleveByNum(numelev);
		if (erecup != null) {
			foundornot = "L'eleve ("+ erecup.getNum() + "," +  erecup.getNom() +") is found";
		}
		request.setAttribute("txtresult", foundornot);
		pagejsp = "/foundornot.jsp";
		return pagejsp;
	}

	public static String processDeleteEleve(HttpServletRequest request) {
		// TODO Auto-generated method stub
		return null;
	}

	public static String processGetAllEleves(HttpServletRequest request) {
		String pagejsp = "/WEB-INF/error.jsp";
		ArrayList<Eleve> allelev ;
		allelev = EleveDao.getAllEleves();
			if(allelev !=null) {
				request.setAttribute("allelevs", allelev);
			}
			else {
				request.setAttribute("allelevs", null);
			}
	
		pagejsp = "/alleleves.jsp";
		return pagejsp;
	}

	public static String processUpdateEleve(HttpServletRequest request) {
		// TODO Auto-generated method stub
		return null;
	}
	
	//To develop other cases

}
