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
import com.s4m.jee.ecole.wrappers.UvWrap;
import com.s4m.jee.ecole.wrappers.UvsWrap;

/**
 * Tests unitaires JUnit 5 de {@link UvDao} (base MAMP {@code ecole} requise).
 */
@Tag("base")
@DisplayName("UvDao")
class UvDaoTest {

	private static final String CODE = "JU_UV1";
	private static final String CODE_NOUVEAU = "JU_UV2";
	private static final String COORD = "JUnit Coordinateur";
	private static final String ELEVE = "JU_UVE1";

	@BeforeEach
	void setUp() {
		nettoyer();
		assertEquals(1, UvDao.setUv(new Uv(CODE, 20, COORD)), "Fixture UV non creee : MAMP est-il demarre ?");
	}

	@AfterEach
	void tearDown() {
		nettoyer();
	}

	// suppression dans l'ordre imposé par les clés étrangères (inscrit -> uv, eleve)
	private static void nettoyer() {
		InscritDao.deleteInscrit(CODE, ELEVE);
		EleveDao.deleteEleveByNum(ELEVE);
		UvDao.deleteUvByCode(CODE);
		UvDao.deleteUvByCode(CODE_NOUVEAU);
	}

	@Test
	@DisplayName("getUvByCode : UV existante -> SUCCES et objet rempli")
	void getUvByCodeSucces() {
		UvWrap w = UvDao.getUvByCode(CODE);
		assertEquals(CodeResponse.SUCCES, w.getCodeResponse());
		assertNotNull(w.getUv());
		assertEquals(20, w.getUv().getNbh());
		assertEquals(COORD, w.getUv().getCoord());
	}

	@Test
	@DisplayName("getUvByCode : UV inexistante -> AUCUN_RESULTAT et objet null")
	void getUvByCodeIntrouvable() {
		UvWrap w = UvDao.getUvByCode("JU_INEXISTANT");
		assertEquals(CodeResponse.AUCUN_RESULTAT, w.getCodeResponse());
		assertNull(w.getUv());
	}

	@Test
	@DisplayName("getUvsByCoord : SUCCES si coordinateur connu, AUCUN_RESULTAT avec liste vide sinon")
	void getUvsByCoord() {
		UvsWrap w = UvDao.getUvsByCoord(COORD);
		assertEquals(CodeResponse.SUCCES, w.getCodeResponse());
		assertEquals(1, w.getUvs().size());

		UvsWrap vide = UvDao.getUvsByCoord("Coordinateur JUnit Inexistant");
		assertEquals(CodeResponse.AUCUN_RESULTAT, vide.getCodeResponse());
		assertNotNull(vide.getUvs());
		assertTrue(vide.getUvs().isEmpty());
	}

	@Test
	@DisplayName("getAllUvs : SUCCES et contient l'UV de test")
	void getAllUvs() {
		UvsWrap w = UvDao.getAllUvs();
		assertEquals(CodeResponse.SUCCES, w.getCodeResponse());
		assertTrue(w.getUvs().stream().anyMatch(u -> CODE.equals(u.getCode())));
	}

	@Test
	@DisplayName("setUv : nouvelle UV sans coordinateur -> 1 et coord NULL")
	void setUvSucces() {
		assertEquals(1, UvDao.setUv(new Uv(CODE_NOUVEAU, 5, null)));
		UvWrap w = UvDao.getUvByCode(CODE_NOUVEAU);
		assertEquals(CodeResponse.SUCCES, w.getCodeResponse());
		assertNull(w.getUv().getCoord());
	}

	@Test
	@DisplayName("setUv : code deja existant -> DOUBLON, l'original est inchange")
	void setUvDoublon() {
		assertEquals(CodeResponse.DOUBLON, UvDao.setUv(new Uv(CODE, 1, null)));
		assertEquals(20, UvDao.getUvByCode(CODE).getUv().getNbh());
	}

	@Test
	@DisplayName("setUv : nbh hors limites TINYINT (200) -> ERREUR_SQL")
	void setUvValeurHorsLimites() {
		assertEquals(CodeResponse.ERREUR_SQL, UvDao.setUv(new Uv(CODE_NOUVEAU, 200, null)));
		assertEquals(CodeResponse.AUCUN_RESULTAT, UvDao.getUvByCode(CODE_NOUVEAU).getCodeResponse());
	}

	@Test
	@DisplayName("updateNbhUv / updateCoordUv : 1 et valeurs modifiees, 0 si UV inexistante")
	void updates() {
		assertEquals(1, UvDao.updateNbhUv(CODE, 35));
		assertEquals(35, UvDao.getUvByCode(CODE).getUv().getNbh());

		assertEquals(1, UvDao.updateCoordUv(CODE, null));
		assertNull(UvDao.getUvByCode(CODE).getUv().getCoord());

		assertEquals(0, UvDao.updateNbhUv("JU_INEXISTANT", 1));
		assertEquals(0, UvDao.updateCoordUv("JU_INEXISTANT", "x"));
	}

	@Test
	@DisplayName("deleteUvByCode : les inscriptions partent en cascade, l'eleve reste")
	void deleteUvReferencee() {
		assertEquals(1, EleveDao.setEleve(new Eleve(ELEVE, 0, "JUnit Etudiant", 21, "x")));
		assertEquals(1, InscritDao.setInscrit(new Inscrit(CODE, ELEVE, null)));
		assertEquals(1, UvDao.deleteUvByCode(CODE));
		assertEquals(CodeResponse.AUCUN_RESULTAT, InscritDao.getInscritsByEleve(ELEVE).getCodeResponse());
		assertEquals(CodeResponse.SUCCES, EleveDao.getEleveByNum(ELEVE).getCodeResponse());
	}

	@Test
	@DisplayName("deleteUvByCode : 1 si supprimee, 0 si inexistante")
	void deleteUvSucces() {
		assertEquals(1, UvDao.deleteUvByCode(CODE));
		assertEquals(CodeResponse.AUCUN_RESULTAT, UvDao.getUvByCode(CODE).getCodeResponse());
		assertEquals(0, UvDao.deleteUvByCode(CODE));
	}
}
