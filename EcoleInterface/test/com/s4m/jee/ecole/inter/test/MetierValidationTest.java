package com.s4m.jee.ecole.inter.test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.function.Function;

import javax.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.s4m.jee.ecole.inter.metier.AdminMetier;
import com.s4m.jee.ecole.inter.metier.ChambreMetier;
import com.s4m.jee.ecole.inter.metier.EleveMetier;
import com.s4m.jee.ecole.inter.metier.InscritMetier;
import com.s4m.jee.ecole.inter.metier.LivreMetier;
import com.s4m.jee.ecole.inter.metier.MetierSupport;
import com.s4m.jee.ecole.inter.metier.UvMetier;
import com.s4m.jee.ecole.inter.metier.Validation;
import com.s4m.jee.ecole.inter.metier.Vues;

/**
 * Tests de validation des saisies, sans base de donnees : les regles de {@link Validation}
 * et le rejet des saisies invalides par les classes metier AVANT tout appel aux DAO.
 */
@DisplayName("Validation des saisies (sans base de donnees)")
class MetierValidationTest {

	/** Execute un traitement metier sur une requete factice et retourne la requete. */
	private static RequeteFactice executer(Function<HttpServletRequest, String> traitement, String pageAttendue,
			String... parametres) {
		RequeteFactice r = RequeteFactice.avec(parametres);
		String page = traitement.apply(r.requete());
		assertEquals(pageAttendue, page, "page retournee");
		assertNotNull(r.erreur(), "un message d'erreur doit etre pose");
		return r;
	}

	// refus avec redirection vers une action
	private static String vers(String action, Object... parametres) {
		return MetierSupport.REDIRECTION + MetierSupport.lien(action, parametres);
	}

	@Nested
	@DisplayName("Classe Validation")
	class RegleValidation {

		@Test
		@DisplayName("Champs vides : null, chaine vide et espaces sont consideres comme vides")
		void champsVides() {
			assertAll(
					() -> assertTrue(Validation.estVide(null)),
					() -> assertTrue(Validation.estVide("")),
					() -> assertTrue(Validation.estVide("   ")),
					() -> assertFalse(Validation.estVide(" a ")),
					() -> assertNull(Validation.nettoyer("  ")),
					() -> assertEquals("abc", Validation.nettoyer("  abc ")));
		}

		@Test
		@DisplayName("parseEntier : saisies non entieres -> null, sans exception")
		void parseEntier() {
			assertAll(
					() -> assertEquals(12, Validation.parseEntier(" 12 ")),
					() -> assertEquals(-3, Validation.parseEntier("-3")),
					() -> assertNull(Validation.parseEntier(null)),
					() -> assertNull(Validation.parseEntier("")),
					() -> assertNull(Validation.parseEntier("abc")),
					() -> assertNull(Validation.parseEntier("12.5")),
					() -> assertNull(Validation.parseEntier("99999999999")));
		}

		@Test
		@DisplayName("parseDecimal : virgule acceptee, NaN / Infinity / texte rejetes")
		void parseDecimal() {
			assertAll(
					() -> assertEquals(12.5, Validation.parseDecimal("12,5")),
					() -> assertEquals(12.5, Validation.parseDecimal("12.5")),
					() -> assertNull(Validation.parseDecimal("NaN")),
					() -> assertNull(Validation.parseDecimal("Infinity")),
					() -> assertNull(Validation.parseDecimal("douze")),
					() -> assertNull(Validation.parseDecimal(null)));
		}

		@Test
		@DisplayName("Age : negatif et hors TINYINT refuses, bornes 1 et 127 acceptees")
		void age() {
			assertAll(
					() -> assertFalse(Validation.ageValide(-5)),
					() -> assertFalse(Validation.ageValide(0)),
					() -> assertTrue(Validation.ageValide(1)),
					() -> assertTrue(Validation.ageValide(127)),
					() -> assertFalse(Validation.ageValide(128)));
		}

		@Test
		@DisplayName("Note : hors bornes 0-20 refusee, bornes 0 et 20 acceptees")
		void note() {
			assertAll(
					() -> assertFalse(Validation.noteValide(-0.5)),
					() -> assertTrue(Validation.noteValide(0.0)),
					() -> assertTrue(Validation.noteValide(20.0)),
					() -> assertFalse(Validation.noteValide(20.01)));
		}

		@Test
		@DisplayName("Nombre d'heures : 0 et > 127 refuses, bornes 1 et 127 acceptees")
		void nbh() {
			assertAll(
					() -> assertFalse(Validation.nbhValide(0)),
					() -> assertTrue(Validation.nbhValide(1)),
					() -> assertTrue(Validation.nbhValide(127)),
					() -> assertFalse(Validation.nbhValide(128)));
		}

		@Test
		@DisplayName("Prix et numero de chambre strictement positifs")
		void prixEtNumero() {
			assertAll(
					() -> assertFalse(Validation.prixValide(0)),
					() -> assertFalse(Validation.prixValide(-10)),
					() -> assertTrue(Validation.prixValide(0.01)),
					() -> assertFalse(Validation.prixValide(Validation.PRIX_MAX + 1)),
					() -> assertFalse(Validation.numeroChambreValide(0)),
					() -> assertTrue(Validation.numeroChambreValide(1)));
		}

		@Test
		@DisplayName("Identifiants : obligatoires et 100 caracteres maximum")
		void identifiants() {
			assertAll(
					() -> assertFalse(Validation.identifiantValide(null)),
					() -> assertFalse(Validation.identifiantValide("  ")),
					() -> assertTrue(Validation.identifiantValide("A".repeat(100))),
					() -> assertFalse(Validation.identifiantValide("A".repeat(101))));
		}
	}

	@Nested
	@DisplayName("Comptes et bornes")
	class Comptes {

		@Test
		@DisplayName("Identifiants et mots de passe")
		void regles() {
			assertAll(
					() -> assertTrue(Validation.loginValide("yassin.b-2")),
					() -> assertFalse(Validation.loginValide("ab")),
					() -> assertFalse(Validation.loginValide("<script>")),
					() -> assertFalse(Validation.loginValide(null)),
					() -> assertTrue(Validation.motDePasseValide("abcdefg1")),
					() -> assertFalse(Validation.motDePasseValide("abcdefgh")),
					() -> assertFalse(Validation.motDePasseValide("12345678")),
					() -> assertFalse(Validation.motDePasseValide("abc1")),
					() -> assertTrue(Validation.entre(1, 1, 20)),
					() -> assertFalse(Validation.entre(21, 1, 20)));
		}

		@Test
		@DisplayName("Creation refusee si l'identifiant ou le mot de passe est invalide")
		void creationInvalide() {
			executer(AdminMetier::processAddCompte, vers("comptes"), "login", "a b", "motdepasse", "Valide123");
			executer(AdminMetier::processAddCompte, vers("comptes"), "login", "valide", "motdepasse", "court");
		}

		@Test
		@DisplayName("Un administrateur ne peut ni supprimer son compte ni changer son role")
		void protectionDeSoi() {
			for (Function<HttpServletRequest, String> f : List.<Function<HttpServletRequest, String>>of(
					AdminMetier::processDeleteCompte, AdminMetier::processChangerRole)) {
				RequeteFactice r = RequeteFactice.avec("login", "TESTEUR", "confirmer", "oui", "role", "USER")
						.connecte("ADMIN");
				assertEquals(vers("comptes"), f.apply(r.requete()));
				assertTrue(r.erreur().contains("votre propre"));
			}
		}
	}

	@Nested
	@DisplayName("EleveMetier")
	class Eleve {

		@ParameterizedTest(name = "age \"{0}\" refuse")
		@ValueSource(strings = { "-5", "0", "128", "abc", "", "12.5" })
		@DisplayName("Age negatif, nul, trop grand ou non numerique refuse (ajout et modification)")
		void ageInvalide(String age) {
			executer(EleveMetier::processAddEleve, Vues.ELEVE_FORM, "numelev", "X1", "nomelev", "Test", "agelev", age);
			executer(EleveMetier::processUpdateEleve, Vues.ELEVE_FORM, "ancien", "X1", "numelev", "X1", "nomelev", "Test",
					"agelev", age);
		}

		@Test
		@DisplayName("Numero vide, nom vide ou trop long, adresse trop longue refuses")
		void champs() {
			executer(EleveMetier::processAddEleve, Vues.ELEVE_FORM, "numelev", " ", "nomelev", "Test", "agelev", "20");
			executer(EleveMetier::processAddEleve, Vues.ELEVE_FORM, "numelev", "X1", "nomelev", "", "agelev", "20");
			executer(EleveMetier::processAddEleve, Vues.ELEVE_FORM, "numelev", "X1", "nomelev", "N".repeat(51), "agelev",
					"20");
			executer(EleveMetier::processAddEleve, Vues.ELEVE_FORM, "numelev", "X1", "nomelev", "Test", "agelev", "20",
					"adresselev", "a".repeat(201));
		}

		@Test
		@DisplayName("Fiche, modification et suppression sans numero : retour a la liste")
		void numeroAbsent() {
			executer(EleveMetier::processGetEleveBynum, vers("alleleves"), "numelev", "");
			executer(EleveMetier::processEditEleve, vers("alleleves"));
			executer(EleveMetier::processUpdateEleve, vers("alleleves"), "numelev", "X1");
			executer(EleveMetier::processDeleteEleve, vers("alleleves"), "numelev", " ");
		}
	}

	@Nested
	@DisplayName("ChambreMetier")
	class Chambre {

		@ParameterizedTest(name = "prix \"{0}\" refuse")
		@ValueSource(strings = { "0", "-10", "abc", "", "NaN" })
		@DisplayName("Prix nul, negatif ou non numerique refuse")
		void prixInvalide(String prix) {
			RequeteFactice r = executer(ChambreMetier::processAddChambre, Vues.CHAMBRE_FORM, "no", "50", "prix", prix,
					"capacite", "2");
			assertTrue(r.erreur().contains("prix"));
		}

		@ParameterizedTest(name = "capacite \"{0}\" refusee")
		@ValueSource(strings = { "0", "-1", "21", "deux", "" })
		@DisplayName("Capacite hors 1-20 refusee")
		void capaciteInvalide(String capacite) {
			executer(ChambreMetier::processAddChambre, Vues.CHAMBRE_FORM, "no", "50", "prix", "100", "capacite",
					capacite);
		}

		@ParameterizedTest(name = "numero \"{0}\" refuse")
		@ValueSource(strings = { "0", "-1", "abc", "" })
		@DisplayName("Numero de chambre invalide refuse partout")
		void numeroInvalide(String no) {
			executer(ChambreMetier::processAddChambre, Vues.CHAMBRE_FORM, "no", no, "prix", "100", "capacite", "1");
			executer(ChambreMetier::processGetChambreByNo, vers("allchambres"), "no", no);
			executer(ChambreMetier::processUpdateChambre, vers("allchambres"), "ancien", no);
			executer(ChambreMetier::processDeleteChambre, vers("allchambres"), "no", no);
			executer(ChambreMetier::processAffecterChambre, vers("allchambres"), "no", no, "num", "E1");
		}

		@Test
		@DisplayName("Affectation et liberation sans eleve refusees")
		void sansEleve() {
			executer(ChambreMetier::processAffecterChambre, vers("allchambres"), "no", "1", "num", "");
			executer(ChambreMetier::processLibererChambre, vers("allchambres"), "no", "1");
		}
	}

	@Nested
	@DisplayName("LivreMetier")
	class Livre {

		@Test
		@DisplayName("Cote vide, titre vide ou trop long refuse")
		void ajoutInvalide() {
			executer(LivreMetier::processAddLivre, Vues.LIVRE_FORM, "cote", "", "titre", "Titre");
			executer(LivreMetier::processAddLivre, Vues.LIVRE_FORM, "cote", "C1", "titre", "  ");
			executer(LivreMetier::processUpdateLivre, Vues.LIVRE_FORM, "ancien", "C1", "cote", "C1", "titre",
					"T".repeat(101));
		}

		@Test
		@DisplayName("Emprunt sans eleve, retour et suppression sans cote refuses")
		void sansIdentifiant() {
			executer(LivreMetier::processEmprunterLivre, vers("getlivrebycote", "cote", "C 1&x"), "cote", "C 1&x", "num",
					"");
			executer(LivreMetier::processRendreLivre, vers("alllivres"), "cote", "");
			executer(LivreMetier::processDeleteLivre, vers("alllivres"));
			executer(LivreMetier::processGetLivreByCote, vers("alllivres"), "cote", " ");
		}

		@Test
		@DisplayName("Les valeurs placees dans une adresse sont encodees")
		void lienEncode() {
			assertEquals("/ControleurPrincipal?idaction=x&cote=C+1%26x%3D%C3%A9", MetierSupport.lien("x", "cote", "C 1&x=é"));
		}
	}

	@Nested
	@DisplayName("UvMetier")
	class Uv {

		@ParameterizedTest(name = "nbh \"{0}\" refuse")
		@ValueSource(strings = { "0", "128", "200", "-4", "dix", "" })
		@DisplayName("Nombre d'heures hors 1-127 ou non numerique refuse")
		void nbhInvalide(String nbh) {
			RequeteFactice r = executer(UvMetier::processAddUv, Vues.UV_FORM, "code", "UV1", "intitule", "Java", "nbh",
					nbh, "credits", "3", "capacite", "20");
			assertTrue(r.erreur().contains("heures"));
		}

		@Test
		@DisplayName("Code, intitule, credits, capacite et responsable controles")
		void champs() {
			executer(UvMetier::processAddUv, Vues.UV_FORM, "code", "", "intitule", "Java");
			executer(UvMetier::processAddUv, Vues.UV_FORM, "code", "UV1", "intitule", " ");
			executer(UvMetier::processAddUv, Vues.UV_FORM, "code", "UV1", "intitule", "J", "nbh", "10", "credits", "61",
					"capacite", "20");
			executer(UvMetier::processAddUv, Vues.UV_FORM, "code", "UV1", "intitule", "J", "nbh", "10", "credits", "3",
					"capacite", "0");
			executer(UvMetier::processAddUv, Vues.UV_FORM, "code", "UV1", "intitule", "J", "nbh", "10", "credits", "3",
					"capacite", "20", "coord", "c".repeat(256));
			executer(UvMetier::processUpdateUv, vers("alluvs"), "code", "UV1");
		}
	}

	@Nested
	@DisplayName("InscritMetier")
	class Inscrit {

		@ParameterizedTest(name = "note \"{0}\" refusee")
		@ValueSource(strings = { "-1", "20.5", "21", "abc", "NaN" })
		@DisplayName("Note hors 0-20 ou non numerique refusee (ajout et modification)")
		void noteInvalide(String note) {
			RequeteFactice r = executer(InscritMetier::processUpdateNote, vers("getinscrit", "code", "UV1", "num", "E1"),
					"code", "UV1", "num", "E1", "note", note);
			assertTrue(r.erreur().contains("note"));
			executer(InscritMetier::processAddInscrit, vers("newinscrit", "code", "UV1", "num", "E1"), "code", "UV1",
					"num", "E1", "note", note);
		}

		@Test
		@DisplayName("Cle (UV, eleve) incomplete refusee pour toutes les operations")
		void cleIncomplete() {
			executer(InscritMetier::processAddInscrit, vers("newinscrit"), "code", "UV1");
			executer(InscritMetier::processGetInscrit, vers("allinscrits"), "num", "E1");
			executer(InscritMetier::processUpdateNote, vers("allinscrits"), "code", "", "num", "E1", "note", "10");
			executer(InscritMetier::processDeleteInscrit, vers("allinscrits"), "code", "UV1", "num", " ");
			executer(InscritMetier::processGetInscritsByEleve, vers("allinscrits"));
			executer(InscritMetier::processGetInscritsByUv, vers("allinscrits"), "code", "");
		}
	}
}
