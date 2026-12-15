package com.s4m.jee.ecole.inter.test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import javax.servlet.annotation.WebServlet;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.s4m.jee.ecole.inter.controleur.ControleurPrincipal;
import com.s4m.jee.ecole.inter.metier.ChambreMetier;
import com.s4m.jee.ecole.inter.metier.MetierSupport;

/**
 * Tests de l'aiguillage du controleur unique : table de routage, normalisation de
 * {@code idaction}, redirection si action absente, page d'erreur si action inconnue.
 * Aucun acces a la base : les requetes simulees sont rejetees par la validation metier.
 */
@DisplayName("ControleurPrincipal : aiguillage des actions")
class ControleurRouteTest {

	/** Les 29 actions exigees par le sujet. */
	private static final String[] ACTIONS = {
			"addeleve", "getelevebynum", "alleleves", "updateeleve", "deleteEleveBynum",
			"addchambre", "getchambrebyno", "allchambres", "updatechambre", "deletechambrebyno",
			"addlivre", "getlivrebycote", "alllivres", "livresdispo", "emprunterlivre", "rendrelivre", "deletelivrebycote",
			"adduv", "getuvbycode", "alluvs", "updateuv", "deleteuvbycode",
			"addinscrit", "getinscrit", "allinscrits", "inscritsbyeleve", "inscritsbyuv", "updatenote", "deleteinscrit" };

	/** Execute le controleur (via service(), comme Tomcat) sur une requete factice. */
	private static RequeteFactice appeler(String... parametres) throws Exception {
		RequeteFactice r = RequeteFactice.avec(parametres);
		ControleurPrincipal servlet = new ControleurPrincipal();
		servlet.init(r.config());
		servlet.service(r.requete(), r.reponse());
		return r;
	}

	@ParameterizedTest(name = "{0}")
	@ValueSource(strings = {
			"addeleve", "getelevebynum", "alleleves", "updateeleve", "deleteEleveBynum",
			"addchambre", "getchambrebyno", "allchambres", "updatechambre", "deletechambrebyno",
			"addlivre", "getlivrebycote", "alllivres", "livresdispo", "emprunterlivre", "rendrelivre", "deletelivrebycote",
			"adduv", "getuvbycode", "alluvs", "updateuv", "deleteuvbycode",
			"addinscrit", "getinscrit", "allinscrits", "inscritsbyeleve", "inscritsbyuv", "updatenote", "deleteinscrit" })
	@DisplayName("Chaque action du sujet est routee vers un traitement metier")
	void actionRoutee(String action) {
		assertNotNull(ControleurPrincipal.trouverTraitement(action), action);
	}

	@Test
	@DisplayName("La table de routage contient les 29 actions + l'alias historique getalleleves")
	void tableComplete() {
		assertEquals(ACTIONS.length + 1, ControleurPrincipal.actionsDisponibles().size());
		for (String a : ACTIONS) {
			assertTrue(ControleurPrincipal.actionsDisponibles().contains(a.toLowerCase()), a);
		}
		assertTrue(ControleurPrincipal.actionsDisponibles().contains("getalleleves"));
	}

	@Test
	@DisplayName("idaction insensible a la casse et aux espaces (compatibilite addEleve, getallEleves)")
	void normalisation() {
		assertEquals("addeleve", ControleurPrincipal.normaliser("  addEleve "));
		assertEquals("", ControleurPrincipal.normaliser(null));
		assertSame(ControleurPrincipal.trouverTraitement("addchambre"), ControleurPrincipal.trouverTraitement("ADDChambre"));
		assertNotNull(ControleurPrincipal.trouverTraitement("getallEleves"));
		assertNotNull(ControleurPrincipal.trouverTraitement("deleteEleveBynum"));
	}

	@ParameterizedTest(name = "\"{0}\" -> aucun traitement")
	@NullAndEmptySource
	@ValueSource(strings = { "   ", "inconnue", "addeleves", "drop table" })
	@DisplayName("Action absente, vide ou inconnue : aucun traitement")
	void actionInconnue(String action) {
		assertNull(ControleurPrincipal.trouverTraitement(action));
	}

	@Test
	@DisplayName("Servlet mappee sur /ControleurPrincipal et /MainServlet")
	void mappingAnnotation() {
		WebServlet ws = ControleurPrincipal.class.getAnnotation(WebServlet.class);
		assertNotNull(ws);
		assertArrayEquals(new String[] { "/ControleurPrincipal", "/MainServlet" }, ws.urlPatterns());
	}

	@ParameterizedTest(name = "idaction=\"{0}\" -> redirection")
	@NullAndEmptySource
	@ValueSource(strings = { "   " })
	@DisplayName("idaction absent ou vide : redirection vers /index.jsp, sans forward")
	void redirectionAccueil(String action) throws Exception {
		RequeteFactice r = action == null ? appeler() : appeler("idaction", action);
		assertEquals(RequeteFactice.CONTEXTE + ControleurPrincipal.PAGE_INDEX, r.redirection);
		assertNull(r.pageForward);
	}

	@Test
	@DisplayName("idaction inconnu : forward vers /WEB-INF/error.jsp avec message explicite")
	void forwardErreur() throws Exception {
		RequeteFactice r = appeler("idaction", "actionPirate");
		assertEquals(MetierSupport.PAGE_ERREUR, r.pageForward);
		assertNull(r.redirection);
		assertTrue(((String) r.attributs.get(MetierSupport.ATTR_ERREUR_TECHNIQUE)).contains("actionPirate"));
	}

	@Test
	@DisplayName("Action connue : forward vers la JSP retournee par le metier (addchambre, prix invalide)")
	void forwardMetier() throws Exception {
		RequeteFactice r = appeler("idaction", "AddChambre", "no", "12", "prix", "-5");
		assertEquals(ChambreMetier.PAGE, r.pageForward);
		assertNotNull(r.erreurSaisie());
	}

	@Test
	@DisplayName("Action historique addEleve (casse d'origine) : forward vers /addeleve.jsp")
	void actionHistorique() throws Exception {
		RequeteFactice r = appeler("idaction", "addEleve", "numelev", "X", "nomelev", "Y", "agelev", "-1");
		assertEquals("/addeleve.jsp", r.pageForward);
	}
}
