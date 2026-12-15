package com.s4m.jee.ecole.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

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

/** Cascade des mises a jour, capacite des chambres et acces simultanes (base requise). */
@Tag("base")
@DisplayName("Cascade, capacite et concurrence")
class CascadeEtCapaciteTest {

	private static final int CHAMBRE = 9931;
	private static final int AUTRE = 9932;
	private static final int RENUMEROTEE = 9933;
	private static final String A = "JU_CA";
	private static final String B = "JU_CB";
	private static final String C = "JU_CC";
	private static final String RENOMME = "JU_CR";
	private static final String UV = "JU_UV_C";
	private static final String LIVRE = "JU_LIV_C";

	@BeforeEach
	void setUp() {
		nettoyer();
		assertEquals(1, ChambreDao.setChambre(new Chambre(CHAMBRE, null, 200, 2)), "La base est-elle demarree ?");
		assertEquals(1, ChambreDao.setChambre(new Chambre(AUTRE, null, 200, 1)));
		for (String num : List.of(A, B, C)) {
			assertEquals(1, EleveDao.setEleve(new Eleve(num, 0, "JUnit " + num, 20, "x")));
		}
		assertEquals(1, UvDao.setUv(new Uv(UV, 10, null)));
		assertEquals(1, LivreDao.setLivre(new Livre(LIVRE, null, "JUnit", null)));
	}

	@AfterEach
	void nettoyer() {
		List.of(A, B, C, RENOMME).forEach(EleveDao::deleteEleveByNum);
		List.of(CHAMBRE, AUTRE, RENUMEROTEE).forEach(ChambreDao::deleteChambreByNo);
		UvDao.deleteUvByCode(UV);
		LivreDao.deleteLivreByCote(LIVRE);
	}

	private static Chambre chambre(int no) {
		return ChambreDao.getChambreByNo(no).getChambre();
	}

	@Test
	@DisplayName("Changer le numero d'un eleve le change dans chambre, livre et inscrit")
	void miseAJourEnCascade() {
		assertEquals(1, EleveDao.affecterChambre(A, CHAMBRE, false));
		assertEquals(1, LivreDao.emprunter(LIVRE, A));
		assertEquals(1, InscritDao.setInscrit(new Inscrit(UV, A, 12.0)));

		assertEquals(1, EleveDao.updateEleve(A, new Eleve(RENOMME, 0, "Nouveau nom", 21, "y")));

		assertEquals(RENOMME, chambre(CHAMBRE).getNum());
		assertEquals(RENOMME, LivreDao.getLivreByCote(LIVRE).getLivre().getNum());
		assertEquals(12.0, InscritDao.getInscrit(UV, RENOMME).getInscrit().getNote());
		assertEquals(CHAMBRE, EleveDao.getEleveByNum(RENOMME).getEleve().getNo(), "la chambre est conservee");
	}

	@Test
	@DisplayName("Renumeroter une chambre suit ses occupants")
	void renumeroterChambre() {
		assertEquals(1, EleveDao.affecterChambre(A, CHAMBRE, false));
		assertEquals(1, ChambreDao.updateChambre(CHAMBRE, new Chambre(RENUMEROTEE, null, 300, 2)));
		assertEquals(RENUMEROTEE, EleveDao.getEleveByNum(A).getEleve().getNo());
	}

	@Test
	@DisplayName("La capacite n'est jamais depassee ni reduite sous le nombre d'occupants")
	void capacite() {
		assertEquals(1, EleveDao.affecterChambre(A, CHAMBRE, false));
		assertEquals(1, EleveDao.affecterChambre(B, CHAMBRE, false));
		assertEquals(CodeResponse.COMPLET, EleveDao.affecterChambre(C, CHAMBRE, false));
		assertEquals(2, chambre(CHAMBRE).getOccupants());
		assertEquals(CodeResponse.COMPLET, ChambreDao.updateChambre(CHAMBRE, new Chambre(CHAMBRE, null, 200, 1)));
	}

	@Test
	@DisplayName("Pas de double affectation ; un changement de chambre explicite libere l'ancienne")
	void changerDeChambre() {
		assertEquals(1, EleveDao.affecterChambre(A, CHAMBRE, false));
		assertEquals(CodeResponse.CONFLIT, EleveDao.affecterChambre(A, AUTRE, false));
		assertEquals(1, EleveDao.affecterChambre(A, AUTRE, true));
		assertEquals(0, chambre(CHAMBRE).getOccupants());
		assertNull(chambre(CHAMBRE).getNum());
		assertEquals(A, chambre(AUTRE).getNum());
	}

	@Test
	@DisplayName("Quand le referent part, un autre occupant le remplace")
	void referentRemplace() {
		assertEquals(1, EleveDao.affecterChambre(A, CHAMBRE, false));
		assertEquals(1, EleveDao.affecterChambre(B, CHAMBRE, false));
		assertEquals(1, EleveDao.libererChambre(A));
		assertEquals(B, chambre(CHAMBRE).getNum());
	}

	@Test
	@DisplayName("Recherche : filtre sur le nom, et une tentative d'injection ne trouve rien")
	void recherche() {
		assertEquals(3, EleveDao.rechercherEleves("JUnit JU_C", "age", true).getEleves().size());
		assertEquals(CodeResponse.AUCUN_RESULTAT, EleveDao.rechercherEleves("' OR '1'='1", null, false).getCodeResponse());
		assertEquals(CodeResponse.SUCCES,
				EleveDao.rechercherEleves("JU_C", "nom; DROP TABLE eleve", false).getCodeResponse());
	}

	@Test
	@DisplayName("Trois eleves demandent en meme temps la derniere place : un seul l'obtient")
	void concurrence() throws Exception {
		ExecutorService pool = Executors.newFixedThreadPool(3);
		try {
			List<Callable<Integer>> demandes = new ArrayList<>();
			for (String num : List.of(A, B, C)) {
				demandes.add(() -> EleveDao.affecterChambre(num, AUTRE, false));
			}
			int acceptees = 0;
			for (Future<Integer> f : pool.invokeAll(demandes)) {
				acceptees += f.get() == 1 ? 1 : 0;
			}
			assertEquals(1, acceptees);
			assertEquals(1, chambre(AUTRE).getOccupants());
		} finally {
			pool.shutdown();
		}
	}
}
