package com.s4m.jee.ecole.inter.test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
import com.s4m.jee.ecole.inter.controleur.Route;
import com.s4m.jee.ecole.inter.metier.MetierSupport;
import com.s4m.jee.ecole.inter.metier.Vues;

/** Aiguillage du controleur : routes, roles, methode HTTP, redirections. Aucun acces a la base. */
@DisplayName("ControleurPrincipal : aiguillage et droits")
class ControleurRouteTest {

	private static RequeteFactice appeler(RequeteFactice r) throws Exception {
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
	@DisplayName("Chaque action du sujet est routee")
	void actionRoutee(String action) {
		assertNotNull(ControleurPrincipal.trouverRoute(action), action);
	}

	@Test
	@DisplayName("Toute action qui ajoute, modifie ou supprime exige un POST et le role administrateur")
	void ecrituresProtegees() {
		for (String action : ControleurPrincipal.actionsDisponibles()) {
			if (action.matches("(add|update|delete|affecter|liberer|emprunter|rendre|changer|reset).*")) {
				Route route = ControleurPrincipal.trouverRoute(action);
				assertTrue(route.ecriture() && route.admin(), action);
			}
		}
	}

	@Test
	@DisplayName("idaction insensible a la casse et aux espaces")
	void normalisation() {
		assertEquals("addeleve", ControleurPrincipal.normaliser("  addEleve "));
		assertEquals("", ControleurPrincipal.normaliser(null));
		assertSame(ControleurPrincipal.trouverRoute("addchambre"), ControleurPrincipal.trouverRoute("ADDChambre"));
	}

	@ParameterizedTest(name = "\"{0}\" -> aucune route")
	@NullAndEmptySource
	@ValueSource(strings = { "   ", "inconnue", "addeleves", "drop table" })
	@DisplayName("Action absente, vide ou inconnue : aucune route")
	void actionInconnue(String action) {
		assertNull(ControleurPrincipal.trouverRoute(action));
	}

	@Test
	@DisplayName("Servlet mappee sur /ControleurPrincipal et /MainServlet")
	void mappingAnnotation() {
		WebServlet ws = ControleurPrincipal.class.getAnnotation(WebServlet.class);
		assertArrayEquals(new String[] { "/ControleurPrincipal", "/MainServlet" }, ws.urlPatterns());
	}

	@Test
	@DisplayName("idaction absent : redirection vers l'accueil")
	void redirectionAccueil() throws Exception {
		RequeteFactice r = appeler(RequeteFactice.avec().connecte("USER"));
		assertEquals(RequeteFactice.CONTEXTE + ControleurPrincipal.PAGE_INDEX, r.redirection);
		assertNull(r.pageForward);
	}

	@Test
	@DisplayName("idaction inconnu : page d'erreur et code 404")
	void inconnue() throws Exception {
		RequeteFactice r = appeler(RequeteFactice.avec("idaction", "actionPirate").connecte("ADMIN"));
		assertEquals(Vues.ERREUR, r.pageForward);
		assertEquals(404, r.statut);
		assertTrue(((String) r.attributs.get(MetierSupport.ATTR_ERREUR_TECHNIQUE)).contains("actionPirate"));
	}

	@Test
	@DisplayName("Un simple utilisateur ne peut ni modifier ni ouvrir l'administration : 403")
	void droits() throws Exception {
		for (String action : new String[] { "deleteelevebynum", "neweleve", "tableaubord", "comptes" }) {
			RequeteFactice r = appeler(RequeteFactice.avec("idaction", action).connecte("USER").post());
			assertEquals(403, r.statut, action);
			assertEquals(Vues.ERREUR, r.pageForward);
		}
	}

	@Test
	@DisplayName("Une modification envoyee en GET est refusee : 405")
	void ecritureEnGet() throws Exception {
		assertEquals(405, appeler(RequeteFactice.avec("idaction", "addeleve").connecte("ADMIN")).statut);
	}

	@Test
	@DisplayName("Saisie invalide : le formulaire est reaffiche, sans redirection")
	void formulaireReaffiche() throws Exception {
		RequeteFactice r = appeler(
				RequeteFactice.avec("idaction", "AddChambre", "no", "12", "prix", "-5").connecte("ADMIN").post());
		assertEquals(Vues.CHAMBRE_FORM, r.pageForward);
		assertNull(r.redirection);
		assertNotNull(r.erreur());
	}

	@Test
	@DisplayName("Apres un POST, le navigateur est redirige")
	void redirectionApresPost() throws Exception {
		RequeteFactice r = appeler(
				RequeteFactice.avec("idaction", "emprunterlivre", "cote", "C1").connecte("ADMIN").post());
		assertEquals(RequeteFactice.CONTEXTE + MetierSupport.lien("getlivrebycote", "cote", "C1"), r.redirection);
		assertNull(r.pageForward);
		assertFalse(r.erreur().isEmpty());
	}
}
