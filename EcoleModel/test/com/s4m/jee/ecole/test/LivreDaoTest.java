package com.s4m.jee.ecole.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.s4m.jee.ecole.beans.Eleve;
import com.s4m.jee.ecole.beans.Livre;
import com.s4m.jee.ecole.dao.EleveDao;
import com.s4m.jee.ecole.dao.EmpruntDao;
import com.s4m.jee.ecole.dao.LivreDao;
import com.s4m.jee.ecole.wrappers.CodeResponse;
import com.s4m.jee.ecole.wrappers.LivreWrap;
import com.s4m.jee.ecole.wrappers.LivresWrap;

/**
 * Tests unitaires JUnit 5 de {@link LivreDao} (base MAMP {@code ecole} requise).
 */
@Tag("base")
@DisplayName("LivreDao")
class LivreDaoTest {

	private static final String COTE = "JU_LIV1";
	private static final String COTE_NOUVELLE = "JU_LIV2";
	private static final String TITRE = "Apprendre JUnit 5";
	private static final String LECTEUR = "JU_LV1";

	@BeforeEach
	void setUp() {
		nettoyer();
		assertEquals(1, EleveDao.setEleve(new Eleve(LECTEUR, 0, "JUnit Lecteur", 20, "1 rue des Livres")),
				"Fixture eleve non creee : MAMP est-il demarre ?");
		assertEquals(1, LivreDao.setLivre(new Livre(COTE, null, TITRE, null)));
	}

	@AfterEach
	void tearDown() {
		nettoyer();
	}

	// suppression dans l'ordre imposé par les clés étrangères (livre.num -> eleve)
	private static void nettoyer() {
		LivreDao.deleteLivreByCote(COTE);
		LivreDao.deleteLivreByCote(COTE_NOUVELLE);
		EleveDao.deleteEleveByNum(LECTEUR);
	}

	@Test
	@DisplayName("getLivreByCote : livre existant -> SUCCES et objet rempli")
	void getLivreByCoteSucces() {
		LivreWrap w = LivreDao.getLivreByCote(COTE);
		assertEquals(CodeResponse.SUCCES, w.getCodeResponse());
		assertNotNull(w.getLivre());
		assertEquals(TITRE, w.getLivre().getTitre());
		assertNull(w.getLivre().getNum());
		assertNull(w.getLivre().getDatepret());
	}

	@Test
	@DisplayName("getLivreByCote : livre inexistant -> AUCUN_RESULTAT et objet null")
	void getLivreByCoteIntrouvable() {
		LivreWrap w = LivreDao.getLivreByCote("JU_INEXISTANT");
		assertEquals(CodeResponse.AUCUN_RESULTAT, w.getCodeResponse());
		assertNull(w.getLivre());
	}

	@Test
	@DisplayName("Emprunt / retour : getLivresByEleve et getLivresDisponibles suivent l'etat du livre")
	void empruntEtRetour() {
		LivresWrap avant = LivreDao.getLivresByEleve(LECTEUR);
		assertEquals(CodeResponse.AUCUN_RESULTAT, avant.getCodeResponse());
		assertTrue(avant.getLivres().isEmpty());

		assertEquals(1, LivreDao.updateEmprunteurLivre(COTE, LECTEUR));
		LivreWrap emprunte = LivreDao.getLivreByCote(COTE);
		assertEquals(LECTEUR, emprunte.getLivre().getNum());
		assertNotNull(emprunte.getLivre().getDatepret());

		LivresWrap parEleve = LivreDao.getLivresByEleve(LECTEUR);
		assertEquals(CodeResponse.SUCCES, parEleve.getCodeResponse());
		assertEquals(1, parEleve.getLivres().size());

		LivresWrap dispo = LivreDao.getLivresDisponibles();
		assertTrue(dispo.getCodeResponse() >= 0);
		if (dispo.getCodeResponse() == CodeResponse.SUCCES) {
			assertFalse(dispo.getLivres().stream().anyMatch(l -> COTE.equals(l.getCote())));
		}

		assertEquals(1, LivreDao.updateEmprunteurLivre(COTE, null));
		LivreWrap rendu = LivreDao.getLivreByCote(COTE);
		assertNull(rendu.getLivre().getNum());
		assertNull(rendu.getLivre().getDatepret());
		assertTrue(LivreDao.getLivresDisponibles().getLivres().stream().anyMatch(l -> COTE.equals(l.getCote())));
	}

	@Test
	@DisplayName("getAllLivres : SUCCES et contient le livre de test")
	void getAllLivres() {
		LivresWrap w = LivreDao.getAllLivres();
		assertEquals(CodeResponse.SUCCES, w.getCodeResponse());
		assertTrue(w.getLivres().stream().anyMatch(l -> COTE.equals(l.getCote())));
	}

	@Test
	@DisplayName("setLivre : cote deja existante -> DOUBLON, l'original est inchange")
	void setLivreDoublon() {
		assertEquals(CodeResponse.DOUBLON, LivreDao.setLivre(new Livre(COTE, null, "Autre titre", null)));
		assertEquals(TITRE, LivreDao.getLivreByCote(COTE).getLivre().getTitre());
	}

	@Test
	@DisplayName("setLivre : emprunteur inexistant -> CONTRAINTE_FK (MySQL 1452)")
	void setLivreEmprunteurInexistant() {
		assertEquals(CodeResponse.CONTRAINTE_FK, LivreDao.setLivre(new Livre(COTE_NOUVELLE, "JU_INEXISTANT", "x", null)));
		assertEquals(CodeResponse.AUCUN_RESULTAT, LivreDao.getLivreByCote(COTE_NOUVELLE).getCodeResponse());
	}

	@Test
	@DisplayName("updateEmprunteurLivre : eleve inexistant -> CONTRAINTE_FK, livre inchange")
	void updateEmprunteurInexistant() {
		assertEquals(CodeResponse.CONTRAINTE_FK, LivreDao.updateEmprunteurLivre(COTE, "JU_INEXISTANT"));
		assertNull(LivreDao.getLivreByCote(COTE).getLivre().getNum());
	}

	@Test
	@DisplayName("emprunter : un livre deja emprunte est refuse (CONFLIT)")
	void doubleEmprunt() {
		assertEquals(1, LivreDao.updateEmprunteurLivre(COTE, LECTEUR));
		assertEquals(CodeResponse.CONFLIT, LivreDao.emprunter(COTE, LECTEUR));
		assertEquals(1, EmpruntDao.getEmpruntsByLivre(COTE).getValeur().size(), "un seul emprunt enregistre");
	}

	@Test
	@DisplayName("Historique : l'emprunt est ouvert, cloture au retour, et suit un changement de cote")
	void historique() {
		assertEquals(CodeResponse.AUCUN_RESULTAT, EmpruntDao.getEmpruntsByLivre(COTE).getCodeResponse());
		assertEquals(1, LivreDao.emprunter(COTE, LECTEUR));
		assertNull(EmpruntDao.getEmpruntsByLivre(COTE).getValeur().get(0).getDateRetour());
		assertEquals(1, LivreDao.rendre(COTE));
		assertNotNull(EmpruntDao.getEmpruntsByEleve(LECTEUR).getValeur().get(0).getDateRetour());

		assertEquals(1, LivreDao.updateLivre(COTE, new Livre(COTE_NOUVELLE, null, "Nouveau titre", null)));
		assertEquals(1, EmpruntDao.getEmpruntsByLivre(COTE_NOUVELLE).getValeur().size());
		assertEquals(1, LivreDao.deleteLivreByCote(COTE_NOUVELLE));
		assertEquals(CodeResponse.AUCUN_RESULTAT, EmpruntDao.getEmpruntsByEleve(LECTEUR).getCodeResponse());
	}

	@Test
	@DisplayName("updateTitreLivre : 1 et titre modifie, 0 si livre inexistant")
	void updateTitreLivre() {
		assertEquals(1, LivreDao.updateTitreLivre(COTE, "Maîtriser JUnit 5"));
		assertEquals("Maîtriser JUnit 5", LivreDao.getLivreByCote(COTE).getLivre().getTitre());
		assertEquals(0, LivreDao.updateTitreLivre("JU_INEXISTANT", "x"));
	}

	@Test
	@DisplayName("deleteLivreByCote : 1 si supprime, 0 si inexistant")
	void deleteLivreSucces() {
		assertEquals(1, LivreDao.deleteLivreByCote(COTE));
		assertEquals(CodeResponse.AUCUN_RESULTAT, LivreDao.getLivreByCote(COTE).getCodeResponse());
		assertEquals(0, LivreDao.deleteLivreByCote(COTE));
	}
}
