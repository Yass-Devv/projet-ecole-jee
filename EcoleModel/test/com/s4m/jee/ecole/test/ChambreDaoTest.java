package com.s4m.jee.ecole.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.s4m.jee.ecole.beans.Chambre;
import com.s4m.jee.ecole.beans.Eleve;
import com.s4m.jee.ecole.dao.ChambreDao;
import com.s4m.jee.ecole.dao.EleveDao;
import com.s4m.jee.ecole.wrappers.ChambreWrap;
import com.s4m.jee.ecole.wrappers.ChambresWrap;
import com.s4m.jee.ecole.wrappers.CodeResponse;

/**
 * Tests unitaires JUnit 5 de {@link ChambreDao} (base MAMP {@code ecole} requise).
 */
@DisplayName("ChambreDao")
class ChambreDaoTest {

	private static final int CHAMBRE = 9911;
	private static final int CHAMBRE_NOUVELLE = 9912;
	private static final int CHAMBRE_INEXISTANTE = 987654;
	private static final double PRIX = 451.5;
	private static final String OCCUPANT = "JU_CH1";
	private static final String RESIDENT = "JU_CH2";

	@BeforeEach
	void setUp() {
		nettoyer();
		assertEquals(1, ChambreDao.setChambre(new Chambre(CHAMBRE, null, PRIX)),
				"Fixture chambre non creee : MAMP est-il demarre ?");
		assertEquals(1, EleveDao.setEleve(new Eleve(OCCUPANT, 0, "JUnit Occupant", 22, "1 rue JUnit")));
	}

	@AfterEach
	void tearDown() {
		nettoyer();
	}

	// suppression dans l'ordre imposé par les clés étrangères (chambre.num <-> eleve.no)
	private static void nettoyer() {
		ChambreDao.updateOccupantChambre(CHAMBRE, null);
		ChambreDao.updateOccupantChambre(CHAMBRE_NOUVELLE, null);
		EleveDao.deleteEleveByNum(RESIDENT);
		EleveDao.deleteEleveByNum(OCCUPANT);
		ChambreDao.deleteChambreByNo(CHAMBRE);
		ChambreDao.deleteChambreByNo(CHAMBRE_NOUVELLE);
	}

	@Test
	@DisplayName("getChambreByNo : chambre existante -> SUCCES et objet rempli")
	void getChambreByNoSucces() {
		ChambreWrap w = ChambreDao.getChambreByNo(CHAMBRE);
		assertEquals(CodeResponse.SUCCES, w.getCodeResponse());
		assertNotNull(w.getChambre());
		assertEquals(PRIX, w.getChambre().getPrix(), 0.001);
		assertNull(w.getChambre().getNum());
	}

	@Test
	@DisplayName("getChambreByNo : chambre inexistante -> AUCUN_RESULTAT et objet null")
	void getChambreByNoIntrouvable() {
		ChambreWrap w = ChambreDao.getChambreByNo(CHAMBRE_INEXISTANTE);
		assertEquals(CodeResponse.AUCUN_RESULTAT, w.getCodeResponse());
		assertNull(w.getChambre());
	}

	@Test
	@DisplayName("getChambreByOccupant : AUCUN_RESULTAT puis SUCCES apres attribution")
	void getChambreByOccupant() {
		assertEquals(CodeResponse.AUCUN_RESULTAT, ChambreDao.getChambreByOccupant(OCCUPANT).getCodeResponse());
		assertEquals(1, ChambreDao.updateOccupantChambre(CHAMBRE, OCCUPANT));
		ChambreWrap w = ChambreDao.getChambreByOccupant(OCCUPANT);
		assertEquals(CodeResponse.SUCCES, w.getCodeResponse());
		assertEquals(CHAMBRE, w.getChambre().getNo());
	}

	@Test
	@DisplayName("getChambresPrixSuperieur : SUCCES si au moins une, AUCUN_RESULTAT avec liste vide sinon")
	void getChambresPrixSuperieur() {
		ChambresWrap w = ChambreDao.getChambresPrixSuperieur(PRIX - 1);
		assertEquals(CodeResponse.SUCCES, w.getCodeResponse());
		assertTrue(w.getChambres().stream().allMatch(c -> c.getPrix() > PRIX - 1));
		assertTrue(w.getChambres().stream().anyMatch(c -> c.getNo() == CHAMBRE));

		ChambresWrap vide = ChambreDao.getChambresPrixSuperieur(1_000_000_000.0);
		assertEquals(CodeResponse.AUCUN_RESULTAT, vide.getCodeResponse());
		assertNotNull(vide.getChambres());
		assertTrue(vide.getChambres().isEmpty());
	}

	@Test
	@DisplayName("getChambresNonOccupees / getAllChambres : SUCCES et contiennent la chambre de test")
	void listesChambres() {
		ChambresWrap libres = ChambreDao.getChambresNonOccupees();
		assertEquals(CodeResponse.SUCCES, libres.getCodeResponse());
		assertTrue(libres.getChambres().stream().anyMatch(c -> c.getNo() == CHAMBRE));

		ChambresWrap toutes = ChambreDao.getAllChambres();
		assertEquals(CodeResponse.SUCCES, toutes.getCodeResponse());
		assertTrue(toutes.getChambres().stream().anyMatch(c -> c.getNo() == CHAMBRE));
	}

	@Test
	@DisplayName("setChambre : nouvelle chambre -> 1")
	void setChambreSucces() {
		assertEquals(1, ChambreDao.setChambre(new Chambre(CHAMBRE_NOUVELLE, null, 99.0)));
		assertEquals(CodeResponse.SUCCES, ChambreDao.getChambreByNo(CHAMBRE_NOUVELLE).getCodeResponse());
	}

	@Test
	@DisplayName("setChambre : numero deja existant -> DOUBLON, l'original est inchange")
	void setChambreDoublon() {
		assertEquals(CodeResponse.DOUBLON, ChambreDao.setChambre(new Chambre(CHAMBRE, null, 1.0)));
		assertEquals(PRIX, ChambreDao.getChambreByNo(CHAMBRE).getChambre().getPrix(), 0.001);
	}

	@Test
	@DisplayName("setChambre : occupant inexistant -> CONTRAINTE_FK (MySQL 1452)")
	void setChambreOccupantInexistant() {
		assertEquals(CodeResponse.CONTRAINTE_FK, ChambreDao.setChambre(new Chambre(CHAMBRE_NOUVELLE, "JU_INEXISTANT", 99.0)));
		assertEquals(CodeResponse.AUCUN_RESULTAT, ChambreDao.getChambreByNo(CHAMBRE_NOUVELLE).getCodeResponse());
	}

	@Test
	@DisplayName("updateOccupantChambre : attribution, liberation, CONTRAINTE_FK si eleve inexistant")
	void updateOccupantChambre() {
		assertEquals(1, ChambreDao.updateOccupantChambre(CHAMBRE, OCCUPANT));
		assertEquals(OCCUPANT, ChambreDao.getChambreByNo(CHAMBRE).getChambre().getNum());

		assertEquals(CodeResponse.CONTRAINTE_FK, ChambreDao.updateOccupantChambre(CHAMBRE, "JU_INEXISTANT"));
		assertEquals(OCCUPANT, ChambreDao.getChambreByNo(CHAMBRE).getChambre().getNum());

		assertEquals(1, ChambreDao.updateOccupantChambre(CHAMBRE, null));
		assertNull(ChambreDao.getChambreByNo(CHAMBRE).getChambre().getNum());
	}

	@Test
	@DisplayName("updatePrixChambre : 1 et prix modifie, 0 si chambre inexistante")
	void updatePrixChambre() {
		assertEquals(1, ChambreDao.updatePrixChambre(CHAMBRE, 480.0));
		assertEquals(480.0, ChambreDao.getChambreByNo(CHAMBRE).getChambre().getPrix(), 0.001);
		assertEquals(0, ChambreDao.updatePrixChambre(CHAMBRE_INEXISTANTE, 1.0));
	}

	@Test
	@DisplayName("deleteChambreByNo : chambre referencee par eleve.no -> CONTRAINTE_FK (MySQL 1451)")
	void deleteChambreReferencee() {
		assertEquals(1, EleveDao.setEleve(new Eleve(RESIDENT, CHAMBRE, "JUnit Resident", 22, "x")));
		assertEquals(CodeResponse.CONTRAINTE_FK, ChambreDao.deleteChambreByNo(CHAMBRE));
		assertEquals(CodeResponse.SUCCES, ChambreDao.getChambreByNo(CHAMBRE).getCodeResponse(), "la chambre doit etre conservee");
	}

	@Test
	@DisplayName("deleteChambreByNo : 1 si supprimee, 0 si inexistante")
	void deleteChambreSucces() {
		assertEquals(1, ChambreDao.deleteChambreByNo(CHAMBRE));
		assertEquals(CodeResponse.AUCUN_RESULTAT, ChambreDao.getChambreByNo(CHAMBRE).getCodeResponse());
		assertEquals(0, ChambreDao.deleteChambreByNo(CHAMBRE));
	}
}
