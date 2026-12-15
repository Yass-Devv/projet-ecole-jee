package com.s4m.jee.ecole.inter.test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.function.Function;

import javax.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.s4m.jee.ecole.inter.metier.ChambreMetier;
import com.s4m.jee.ecole.inter.metier.EleveMetier;
import com.s4m.jee.ecole.inter.metier.InscritMetier;
import com.s4m.jee.ecole.inter.metier.LivreMetier;
import com.s4m.jee.ecole.inter.metier.UvMetier;
import com.s4m.jee.ecole.inter.metier.Validation;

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
		assertNotNull(r.erreurSaisie(), "un message txterro doit etre pose");
		return r;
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
	@DisplayName("EleveMetier")
	class Eleve {

		@ParameterizedTest(name = "age \"{0}\" refuse")
		@ValueSource(strings = { "-5", "0", "128", "abc", "", "12.5" })
		@DisplayName("Ajout : age negatif, nul, trop grand ou non numerique refuse")
		void ageInvalide(String age) {
			executer(EleveMetier::processAddEleve, "/addeleve.jsp",
					"numelev", "X1", "nomelev", "Test", "agelev", age, "adresselev", "rue");
		}

		@Test
		@DisplayName("Ajout : numero ou nom vide refuse")
		void champsObligatoires() {
			executer(EleveMetier::processAddEleve, "/addeleve.jsp", "numelev", " ", "nomelev", "Test", "agelev", "20");
			executer(EleveMetier::processAddEleve, "/addeleve.jsp", "numelev", "X1", "nomelev", "", "agelev", "20");
		}

		@Test
		@DisplayName("Recherche / suppression / mise a jour sans numero : message, pas d'acces base")
		void numeroAbsent() {
			for (Function<HttpServletRequest, String> f : java.util.List.<Function<HttpServletRequest, String>>of(
					EleveMetier::processGetEleveBynum, EleveMetier::processDeleteEleve, EleveMetier::processUpdateEleve)) {
				RequeteFactice r = RequeteFactice.avec("numelev", "");
				assertEquals("/foundornot.jsp", f.apply(r.requete()));
				assertTrue(((String) r.attributs.get("txtresult")).contains("obligatoire"));
			}
		}
	}

	@Nested
	@DisplayName("ChambreMetier")
	class Chambre {

		@ParameterizedTest(name = "prix \"{0}\" refuse")
		@ValueSource(strings = { "0", "-10", "abc", "", "NaN" })
		@DisplayName("Ajout : prix nul, negatif ou non numerique refuse")
		void prixInvalide(String prix) {
			RequeteFactice r = executer(ChambreMetier::processAddChambre, ChambreMetier.PAGE, "no", "50", "prix", prix);
			assertTrue(r.erreurSaisie().contains("prix"));
		}

		@ParameterizedTest(name = "numero \"{0}\" refuse")
		@ValueSource(strings = { "0", "-1", "abc", "" })
		@DisplayName("Ajout / recherche / suppression : numero de chambre invalide refuse")
		void numeroInvalide(String no) {
			executer(ChambreMetier::processAddChambre, ChambreMetier.PAGE, "no", no, "prix", "100");
			executer(ChambreMetier::processGetChambreByNo, ChambreMetier.PAGE, "no", no);
			executer(ChambreMetier::processDeleteChambre, ChambreMetier.PAGE, "no", no);
		}

		@Test
		@DisplayName("Modification : rien a modifier, ou prix invalide, refuse")
		void modificationInvalide() {
			executer(ChambreMetier::processUpdateChambre, ChambreMetier.PAGE, "no", "1");
			executer(ChambreMetier::processUpdateChambre, ChambreMetier.PAGE, "no", "1", "prix", "-3");
		}
	}

	@Nested
	@DisplayName("LivreMetier")
	class Livre {

		@Test
		@DisplayName("Ajout : cote vide, titre vide ou trop long refuse")
		void ajoutInvalide() {
			executer(LivreMetier::processAddLivre, LivreMetier.PAGE, "cote", "", "titre", "Titre");
			executer(LivreMetier::processAddLivre, LivreMetier.PAGE, "cote", "C1", "titre", "  ");
			executer(LivreMetier::processAddLivre, LivreMetier.PAGE, "cote", "C1", "titre", "T".repeat(101));
		}

		@Test
		@DisplayName("Emprunt sans eleve, retour / suppression sans cote : refuse")
		void operationsSansIdentifiant() {
			executer(LivreMetier::processEmprunterLivre, LivreMetier.PAGE, "cote", "C1", "num", "");
			executer(LivreMetier::processRendreLivre, LivreMetier.PAGE, "cote", "");
			executer(LivreMetier::processDeleteLivre, LivreMetier.PAGE);
			executer(LivreMetier::processGetLivreByCote, LivreMetier.PAGE, "cote", " ");
		}
	}

	@Nested
	@DisplayName("UvMetier")
	class Uv {

		@ParameterizedTest(name = "nbh \"{0}\" refuse")
		@ValueSource(strings = { "0", "128", "200", "-4", "dix", "" })
		@DisplayName("Ajout : nbh hors 1-127 (TINYINT) ou non numerique refuse")
		void nbhInvalide(String nbh) {
			RequeteFactice r = executer(UvMetier::processAddUv, UvMetier.PAGE, "code", "UV1", "nbh", nbh);
			assertTrue(r.erreurSaisie().contains("heures"));
		}

		@Test
		@DisplayName("Ajout : code vide ou coordinateur trop long refuse")
		void ajoutInvalide() {
			executer(UvMetier::processAddUv, UvMetier.PAGE, "code", "", "nbh", "10");
			executer(UvMetier::processAddUv, UvMetier.PAGE, "code", "UV1", "nbh", "10", "coord", "c".repeat(256));
		}

		@Test
		@DisplayName("Modification : nbh invalide ou rien a modifier refuse")
		void modificationInvalide() {
			executer(UvMetier::processUpdateUv, UvMetier.PAGE, "code", "UV1", "nbh", "300");
			executer(UvMetier::processUpdateUv, UvMetier.PAGE, "code", "UV1");
		}
	}

	@Nested
	@DisplayName("InscritMetier")
	class Inscrit {

		@ParameterizedTest(name = "note \"{0}\" refusee")
		@ValueSource(strings = { "-1", "20.5", "21", "abc", "NaN" })
		@DisplayName("Note hors bornes 0-20 ou non numerique refusee (ajout et mise a jour)")
		void noteInvalide(String note) {
			RequeteFactice r = executer(InscritMetier::processUpdateNote, InscritMetier.PAGE,
					"code", "UV1", "num", "E1", "note", note);
			assertTrue(r.erreurSaisie().contains("note"));
			executer(InscritMetier::processAddInscrit, InscritMetier.PAGE, "code", "UV1", "num", "E1", "note", note);
		}

		@Test
		@DisplayName("Cle composite incomplete refusee pour toutes les operations")
		void cleIncomplete() {
			executer(InscritMetier::processAddInscrit, InscritMetier.PAGE, "code", "UV1");
			executer(InscritMetier::processGetInscrit, InscritMetier.PAGE, "num", "E1");
			executer(InscritMetier::processUpdateNote, InscritMetier.PAGE, "code", "", "num", "E1", "note", "10");
			executer(InscritMetier::processDeleteInscrit, InscritMetier.PAGE, "code", "UV1", "num", " ");
			executer(InscritMetier::processGetInscritsByEleve, InscritMetier.PAGE);
			executer(InscritMetier::processGetInscritsByUv, InscritMetier.PAGE, "code", "");
		}
	}
}
