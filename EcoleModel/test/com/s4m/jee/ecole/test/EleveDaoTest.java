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

import com.s4m.jee.ecole.beans.Chambre;
import com.s4m.jee.ecole.beans.Eleve;
import com.s4m.jee.ecole.beans.Inscrit;
import com.s4m.jee.ecole.beans.Livre;
import com.s4m.jee.ecole.beans.Uv;
import com.s4m.jee.ecole.dao.ChambreDao;
import com.s4m.jee.ecole.dao.EleveDao;
import com.s4m.jee.ecole.dao.InscritDao;
import com.s4m.jee.ecole.dao.LivreDao;
import com.s4m.jee.ecole.dao.UvDao;
import com.s4m.jee.ecole.wrappers.CodeResponse;
import com.s4m.jee.ecole.wrappers.EleveWrap;
import com.s4m.jee.ecole.wrappers.ElevesWrap;

/**
 * Tests unitaires JUnit 5 de {@link EleveDao} (base MAMP {@code ecole} requise).
 */
@Tag("base")
@DisplayName("EleveDao")
class EleveDaoTest {

	private static final int CHAMBRE = 9901;
	private static final int CHAMBRE_INEXISTANTE = 987654;
	private static final String NUM = "JU_EL1";
	private static final String NUM_RENOMME = "JU_EL2";
	private static final String NUM_NOUVEAU = "JU_EL3";
	private static final String LIVRE = "JU_LIV_EL";
	private static final String UV = "JU_UV_EL";
	private static final int AGE = 111; // age improbable pour isoler les donnees de test

	@BeforeEach
	void setUp() {
		nettoyer();
		assertEquals(1, ChambreDao.setChambre(new Chambre(CHAMBRE, null, 250.0)),
				"Fixture chambre non creee : MAMP est-il demarre ?");
		assertEquals(1, EleveDao.setEleve(new Eleve(NUM, CHAMBRE, "JUnit Eleve", AGE, "1 rue JUnit")));
	}

	@AfterEach
	void tearDown() {
		nettoyer();
	}

	// suppression dans l'ordre imposé par les clés étrangères
	private static void nettoyer() {
		LivreDao.deleteLivreByCote(LIVRE);
		InscritDao.deleteInscrit(UV, NUM);
		UvDao.deleteUvByCode(UV);
		ChambreDao.updateOccupantChambre(CHAMBRE, null);
		EleveDao.deleteEleveByNum(NUM);
		EleveDao.deleteEleveByNum(NUM_RENOMME);
		EleveDao.deleteEleveByNum(NUM_NOUVEAU);
		ChambreDao.deleteChambreByNo(CHAMBRE);
	}

	@Test
	@DisplayName("getEleveByNum : eleve existant -> SUCCES et objet rempli")
	void getEleveByNumSucces() {
		EleveWrap w = EleveDao.getEleveByNum(NUM);
		assertEquals(CodeResponse.SUCCES, w.getCodeResponse());
		assertNotNull(w.getEleve());
		assertEquals("JUnit Eleve", w.getEleve().getNom());
		assertEquals(CHAMBRE, w.getEleve().getNo());
		assertEquals(AGE, w.getEleve().getAge());
		assertEquals("1 rue JUnit", w.getEleve().getAdresse());
	}

	@Test
	@DisplayName("getEleveByNum : eleve inexistant -> AUCUN_RESULTAT et objet null")
	void getEleveByNumIntrouvable() {
		EleveWrap w = EleveDao.getEleveByNum("JU_INEXISTANT");
		assertEquals(CodeResponse.AUCUN_RESULTAT, w.getCodeResponse());
		assertNull(w.getEleve());
	}

	@Test
	@DisplayName("getEleveByNom : SUCCES si trouve, AUCUN_RESULTAT sinon")
	void getEleveByNom() {
		EleveWrap w = EleveDao.getEleveByNom("JUnit Eleve");
		assertEquals(CodeResponse.SUCCES, w.getCodeResponse());
		assertEquals(NUM, w.getEleve().getNum());
		assertEquals(CodeResponse.AUCUN_RESULTAT, EleveDao.getEleveByNom("Nom JUnit Inexistant").getCodeResponse());
	}

	@Test
	@DisplayName("getEleveByChambre : SUCCES pour la chambre occupee, AUCUN_RESULTAT sinon")
	void getEleveByChambre() {
		EleveWrap w = EleveDao.getEleveByChambre(CHAMBRE);
		assertEquals(CodeResponse.SUCCES, w.getCodeResponse());
		assertEquals(NUM, w.getEleve().getNum());
		EleveWrap vide = EleveDao.getEleveByChambre(CHAMBRE_INEXISTANTE);
		assertEquals(CodeResponse.AUCUN_RESULTAT, vide.getCodeResponse());
		assertNull(vide.getEleve());
	}

	@Test
	@DisplayName("getElevesByAge : SUCCES avec liste, AUCUN_RESULTAT avec liste vide non null")
	void getElevesByAge() {
		ElevesWrap w = EleveDao.getElevesByAge(AGE);
		assertEquals(CodeResponse.SUCCES, w.getCodeResponse());
		assertEquals(1, w.getEleves().size());
		assertEquals(NUM, w.getEleves().get(0).getNum());

		ElevesWrap vide = EleveDao.getElevesByAge(-1);
		assertEquals(CodeResponse.AUCUN_RESULTAT, vide.getCodeResponse());
		assertNotNull(vide.getEleves());
		assertTrue(vide.getEleves().isEmpty());
	}

	@Test
	@DisplayName("getAllEleves : SUCCES et contient l'eleve de test")
	void getAllEleves() {
		ElevesWrap w = EleveDao.getAllEleves();
		assertEquals(CodeResponse.SUCCES, w.getCodeResponse());
		assertTrue(w.getEleves().stream().anyMatch(e -> NUM.equals(e.getNum())));
	}

	@Test
	@DisplayName("setEleve : nouvel eleve sans chambre -> 1 et no NULL (0 en Java)")
	void setEleveSucces() {
		assertEquals(1, EleveDao.setEleve(new Eleve(NUM_NOUVEAU, 0, "JUnit Nouveau", AGE, "2 rue JUnit")));
		EleveWrap w = EleveDao.getEleveByNum(NUM_NOUVEAU);
		assertEquals(CodeResponse.SUCCES, w.getCodeResponse());
		assertEquals(0, w.getEleve().getNo());
	}

	@Test
	@DisplayName("setEleve : numero deja existant -> DOUBLON, l'original est inchange")
	void setEleveDoublon() {
		assertEquals(CodeResponse.DOUBLON, EleveDao.setEleve(new Eleve(NUM, 0, "Autre", 1, "Ailleurs")));
		assertEquals("JUnit Eleve", EleveDao.getEleveByNum(NUM).getEleve().getNom());
	}

	@Test
	@DisplayName("setEleve : chambre inexistante -> CONTRAINTE_FK (MySQL 1452)")
	void setEleveChambreInexistante() {
		assertEquals(CodeResponse.CONTRAINTE_FK,
				EleveDao.setEleve(new Eleve(NUM_NOUVEAU, CHAMBRE_INEXISTANTE, "JUnit FK", AGE, "x")));
		assertEquals(CodeResponse.AUCUN_RESULTAT, EleveDao.getEleveByNum(NUM_NOUVEAU).getCodeResponse());
	}

	@Test
	@DisplayName("deleteEleveByNum : le livre emprunte redevient disponible")
	void deleteEleveReferenceParLivre() {
		assertEquals(1, LivreDao.setLivre(new Livre(LIVRE, null, "Livre JUnit", null)));
		assertEquals(1, LivreDao.emprunter(LIVRE, NUM));
		assertEquals(1, EleveDao.deleteEleveByNum(NUM));
		Livre livre = LivreDao.getLivreByCote(LIVRE).getLivre();
		assertNotNull(livre, "le livre doit etre conserve");
		assertNull(livre.getNum());
		assertNull(livre.getDatepret());
	}

	@Test
	@DisplayName("deleteEleveByNum : les inscriptions sont supprimees en cascade, pas l'UV")
	void deleteEleveReferenceParInscription() {
		assertEquals(1, UvDao.setUv(new Uv(UV, 10, null)));
		assertEquals(1, InscritDao.setInscrit(new Inscrit(UV, NUM, null)));
		assertEquals(1, EleveDao.deleteEleveByNum(NUM));
		assertEquals(CodeResponse.AUCUN_RESULTAT, InscritDao.getInscritsByUv(UV).getCodeResponse());
		assertEquals(CodeResponse.SUCCES, UvDao.getUvByCode(UV).getCodeResponse());
	}

	@Test
	@DisplayName("deleteEleveByNum : la place en chambre est liberee")
	void deleteEleveOccupantChambre() {
		assertEquals(1, ChambreDao.updateOccupantChambre(CHAMBRE, NUM));
		assertEquals(1, EleveDao.deleteEleveByNum(NUM));
		Chambre chambre = ChambreDao.getChambreByNo(CHAMBRE).getChambre();
		assertNull(chambre.getNum());
		assertEquals(0, chambre.getOccupants());
	}

	@Test
	@DisplayName("deleteEleveByNum : 1 si supprime, 0 si inexistant")
	void deleteEleveSucces() {
		assertEquals(1, EleveDao.deleteEleveByNum(NUM));
		assertEquals(CodeResponse.AUCUN_RESULTAT, EleveDao.getEleveByNum(NUM).getCodeResponse());
		assertEquals(0, EleveDao.deleteEleveByNum(NUM));
	}

	@Test
	@DisplayName("updateAdresseEleve : 1 et adresse modifiee, 0 si eleve inexistant")
	void updateAdresseEleve() {
		assertEquals(1, EleveDao.updateAdresseEleve(NUM, "Nouvelle adresse JUnit"));
		assertEquals("Nouvelle adresse JUnit", EleveDao.getEleveByNum(NUM).getEleve().getAdresse());
		assertEquals(0, EleveDao.updateAdresseEleve("JU_INEXISTANT", "x"));
	}

	@Test
	@DisplayName("updateNumEleve : renommage OK, DOUBLON si le nouveau numero existe deja")
	void updateNumEleve() {
		assertEquals(1, EleveDao.setEleve(new Eleve(NUM_NOUVEAU, 0, "JUnit Autre", AGE, "x")));
		assertEquals(CodeResponse.DOUBLON, EleveDao.updateNumEleve(NUM, NUM_NOUVEAU));

		assertEquals(1, EleveDao.updateNumEleve(NUM, NUM_RENOMME));
		assertEquals(CodeResponse.AUCUN_RESULTAT, EleveDao.getEleveByNum(NUM).getCodeResponse());
		assertEquals(CodeResponse.SUCCES, EleveDao.getEleveByNum(NUM_RENOMME).getCodeResponse());
	}
}
