package com.s4m.jee.ecole.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.s4m.jee.ecole.beans.Eleve;
import com.s4m.jee.ecole.beans.Inscrit;
import com.s4m.jee.ecole.beans.Uv;
import com.s4m.jee.ecole.dao.EleveDao;
import com.s4m.jee.ecole.dao.InscritDao;
import com.s4m.jee.ecole.dao.UvDao;
import com.s4m.jee.ecole.wrappers.CodeResponse;
import com.s4m.jee.ecole.wrappers.InscritWrap;
import com.s4m.jee.ecole.wrappers.InscritsWrap;

/**
 * Tests unitaires JUnit 5 de {@link InscritDao} (base MAMP {@code ecole} requise).
 */
@Tag("base")
@DisplayName("InscritDao")
class InscritDaoTest {

	private static final String UV = "JU_UVI";
	private static final String ELEVE = "JU_INS1";
	private static final String ELEVE_SANS_INSCRIPTION = "JU_INS2";

	@BeforeEach
	void setUp() {
		nettoyer();
		assertEquals(1, UvDao.setUv(new Uv(UV, 12, "JUnit Coord")), "Fixture UV non creee : MAMP est-il demarre ?");
		assertEquals(1, EleveDao.setEleve(new Eleve(ELEVE, 0, "JUnit Inscrit", 24, "3 rue des Notes")));
		assertEquals(1, EleveDao.setEleve(new Eleve(ELEVE_SANS_INSCRIPTION, 0, "JUnit Libre", 24, "x")));
		assertEquals(1, InscritDao.setInscrit(new Inscrit(UV, ELEVE, null)));
	}

	@AfterEach
	void tearDown() {
		nettoyer();
	}

	// suppression dans l'ordre imposé par les clés étrangères (inscrit -> uv, eleve)
	private static void nettoyer() {
		InscritDao.deleteInscrit(UV, ELEVE);
		InscritDao.deleteInscrit(UV, ELEVE_SANS_INSCRIPTION);
		EleveDao.deleteEleveByNum(ELEVE);
		EleveDao.deleteEleveByNum(ELEVE_SANS_INSCRIPTION);
		UvDao.deleteUvByCode(UV);
	}

	@Test
	@DisplayName("getInscrit : inscription existante -> SUCCES, note NULL conservee")
	void getInscritSucces() {
		InscritWrap w = InscritDao.getInscrit(UV, ELEVE);
		assertEquals(CodeResponse.SUCCES, w.getCodeResponse());
		assertNotNull(w.getInscrit());
		assertNull(w.getInscrit().getNote());
	}

	@Test
	@DisplayName("getInscrit : inscription inexistante -> AUCUN_RESULTAT et objet null")
	void getInscritIntrouvable() {
		InscritWrap w = InscritDao.getInscrit(UV, ELEVE_SANS_INSCRIPTION);
		assertEquals(CodeResponse.AUCUN_RESULTAT, w.getCodeResponse());
		assertNull(w.getInscrit());
	}

	@Test
	@DisplayName("getInscritsByEleve / getInscritsByUv : SUCCES si inscriptions, AUCUN_RESULTAT avec liste vide sinon")
	void listesParEleveEtParUv() {
		InscritsWrap parEleve = InscritDao.getInscritsByEleve(ELEVE);
		assertEquals(CodeResponse.SUCCES, parEleve.getCodeResponse());
		assertEquals(1, parEleve.getInscrits().size());

		InscritsWrap parUv = InscritDao.getInscritsByUv(UV);
		assertEquals(CodeResponse.SUCCES, parUv.getCodeResponse());
		assertEquals(1, parUv.getInscrits().size());

		InscritsWrap vide = InscritDao.getInscritsByEleve(ELEVE_SANS_INSCRIPTION);
		assertEquals(CodeResponse.AUCUN_RESULTAT, vide.getCodeResponse());
		assertNotNull(vide.getInscrits());
		assertTrue(vide.getInscrits().isEmpty());

		assertEquals(CodeResponse.AUCUN_RESULTAT, InscritDao.getInscritsByUv("JU_INEXISTANT").getCodeResponse());
	}

	@Test
	@DisplayName("getAllInscrits : SUCCES et contient l'inscription de test")
	void getAllInscrits() {
		InscritsWrap w = InscritDao.getAllInscrits();
		assertEquals(CodeResponse.SUCCES, w.getCodeResponse());
		assertTrue(w.getInscrits().stream().anyMatch(i -> UV.equals(i.getCode()) && ELEVE.equals(i.getNum())));
	}

	@Test
	@DisplayName("setInscrit : eleve deja inscrit a l'UV -> DOUBLON")
	void setInscritDoublon() {
		assertEquals(CodeResponse.DOUBLON, InscritDao.setInscrit(new Inscrit(UV, ELEVE, 10.0)));
		assertNull(InscritDao.getInscrit(UV, ELEVE).getInscrit().getNote(), "l'original doit etre inchange");
	}

	@Test
	@DisplayName("setInscrit : eleve inexistant -> CONTRAINTE_FK (MySQL 1452)")
	void setInscritEleveInexistant() {
		assertEquals(CodeResponse.CONTRAINTE_FK, InscritDao.setInscrit(new Inscrit(UV, "JU_INEXISTANT", null)));
	}

	@Test
	@DisplayName("setInscrit : UV inexistante -> CONTRAINTE_FK (MySQL 1452)")
	void setInscritUvInexistante() {
		assertEquals(CodeResponse.CONTRAINTE_FK, InscritDao.setInscrit(new Inscrit("JU_INEXISTANT", ELEVE_SANS_INSCRIPTION, null)));
		assertEquals(CodeResponse.AUCUN_RESULTAT, InscritDao.getInscritsByEleve(ELEVE_SANS_INSCRIPTION).getCodeResponse());
	}

	@Test
	@DisplayName("Suppression de l'eleve : ses inscriptions partent en cascade, l'UV reste")
	void suppressionParentsReferences() {
		assertEquals(1, EleveDao.deleteEleveByNum(ELEVE));
		assertEquals(CodeResponse.AUCUN_RESULTAT, InscritDao.getInscrit(UV, ELEVE).getCodeResponse());
		assertEquals(CodeResponse.SUCCES, UvDao.getUvByCode(UV).getCodeResponse());
	}

	@Test
	@DisplayName("setInscrit : UV pleine -> COMPLET, et l'insertion est annulee")
	void uvPleine() {
		assertEquals(1, UvDao.updateUv(UV, new Uv(UV, 10, null, "JUnit", 3, 1)));
		assertEquals(CodeResponse.COMPLET, InscritDao.setInscrit(new Inscrit(UV, ELEVE_SANS_INSCRIPTION, null)));
		assertEquals(CodeResponse.AUCUN_RESULTAT, InscritDao.getInscrit(UV, ELEVE_SANS_INSCRIPTION).getCodeResponse());
	}

	@Test
	@DisplayName("updateNoteInscrit : note 15.5 puis remise a NULL, 0 si inscription inexistante")
	void updateNoteInscrit() {
		assertEquals(1, InscritDao.updateNoteInscrit(UV, ELEVE, 15.5));
		assertEquals(15.5, InscritDao.getInscrit(UV, ELEVE).getInscrit().getNote(), 0.001);

		assertEquals(1, InscritDao.updateNoteInscrit(UV, ELEVE, null));
		assertNull(InscritDao.getInscrit(UV, ELEVE).getInscrit().getNote());

		assertEquals(0, InscritDao.updateNoteInscrit(UV, ELEVE_SANS_INSCRIPTION, 10.0));
	}

	@Test
	@DisplayName("deleteInscrit : 1 si supprimee, 0 si inexistante")
	void deleteInscritSucces() {
		assertEquals(1, InscritDao.deleteInscrit(UV, ELEVE));
		assertEquals(CodeResponse.AUCUN_RESULTAT, InscritDao.getInscrit(UV, ELEVE).getCodeResponse());
		assertEquals(0, InscritDao.deleteInscrit(UV, ELEVE));
	}
}
