package com.s4m.jee.ecole.test;

import com.s4m.jee.ecole.beans.Eleve;
import com.s4m.jee.ecole.beans.Inscrit;
import com.s4m.jee.ecole.beans.Uv;
import com.s4m.jee.ecole.dao.EleveDao;
import com.s4m.jee.ecole.dao.InscritDao;
import com.s4m.jee.ecole.dao.UvDao;
import com.s4m.jee.ecole.wrappers.CodeResponse;
import com.s4m.jee.ecole.wrappers.InscritWrap;
import com.s4m.jee.ecole.wrappers.InscritsWrap;

/** Essai en console de InscritDao : affiche SUCCÈS ou ÉCHEC pour chaque opération. */
public class InscritTest {

    private InscritTest() {
    }


	// affichage du résultat
	private static String ok(boolean b) {
		return b ? "SUCCÈS" : "ÉCHEC";
	}

	/**
	 * Lance les essais.
	 *
	 * @param args non utilisé
	 */
	public static void main(String[] args) {
		System.out.println("========== TEST INSCRIT DAO ==========");

		// nettoyage et création de l'UV et de l'élève
		InscritDao.deleteInscrit("TEST_UVI", "TESTINS");
		EleveDao.deleteEleveByNum("TESTINS");
		UvDao.deleteUvByCode("TEST_UVI");
		UvDao.setUv(new Uv("TEST_UVI", 12, "Mme TEST"));
		EleveDao.setEleve(new Eleve("TESTINS", 0, "Inscrit Test", 24, "3 rue des Notes"));

		// aucune inscription avant l'ajout
		System.out.println("0. getInscritsByEleve avant ajout -> code 0 : "
				+ ok(InscritDao.getInscritsByEleve("TESTINS").getCodeResponse() == CodeResponse.AUCUN_RESULTAT));

		// inscription sans note
		int ajout = InscritDao.setInscrit(new Inscrit("TEST_UVI", "TESTINS", null));
		System.out.println("1. setInscrit (note NULL) : " + ok(ajout > 0));
		System.out.println("   Ajout en doublon refusé : " + ok(InscritDao.setInscrit(new Inscrit("TEST_UVI", "TESTINS", 1.0)) == CodeResponse.DOUBLON));

		// recherche de l'inscription
		InscritWrap w = InscritDao.getInscrit("TEST_UVI", "TESTINS");
		System.out.println("2. getInscrit : " + ok(w.getCodeResponse() == CodeResponse.SUCCES
				&& w.getInscrit().getNote() == null) + " -> " + w.getInscrit());

		// attribution d'une note
		InscritDao.updateNoteInscrit("TEST_UVI", "TESTINS", 15.5);
		InscritWrap wNote = InscritDao.getInscrit("TEST_UVI", "TESTINS");
		System.out.println("3. updateNoteInscrit : " + ok(wNote.getCodeResponse() == CodeResponse.SUCCES
				&& wNote.getInscrit().getNote() != null && wNote.getInscrit().getNote() == 15.5) + " -> " + wNote.getInscrit());

		// inscriptions de l'élève
		InscritsWrap parEleve = InscritDao.getInscritsByEleve("TESTINS");
		System.out.println("4. getInscritsByEleve : " + ok(parEleve.getCodeResponse() == CodeResponse.SUCCES
				&& parEleve.getInscrits().size() == 1));

		// inscrits à l'UV
		InscritsWrap parUv = InscritDao.getInscritsByUv("TEST_UVI");
		System.out.println("5. getInscritsByUv : " + ok(parUv.getCodeResponse() == CodeResponse.SUCCES
				&& parUv.getInscrits().size() == 1));

		// note remise à NULL
		InscritDao.updateNoteInscrit("TEST_UVI", "TESTINS", null);
		InscritWrap wNull = InscritDao.getInscrit("TEST_UVI", "TESTINS");
		System.out.println("6. updateNoteInscrit (NULL) : " + ok(wNull.getCodeResponse() == CodeResponse.SUCCES
				&& wNull.getInscrit().getNote() == null));

		// toutes les inscriptions
		System.out.println("\n--- 7. getAllInscrits ---");
		InscritsWrap tous = InscritDao.getAllInscrits();
		System.out.println("   codeResponse = " + tous.getCodeResponse() + " : " + ok(tous.getCodeResponse() == CodeResponse.SUCCES));
		if (tous.getCodeResponse() == CodeResponse.SUCCES) {
			for (Inscrit ins : tous.getInscrits()) {
				System.out.println(ins);
			}
		}

		// nettoyage final
		int suppr = InscritDao.deleteInscrit("TEST_UVI", "TESTINS");
		InscritWrap wSuppr = InscritDao.getInscrit("TEST_UVI", "TESTINS");
		System.out.println("\n8. deleteInscrit : " + ok(suppr > 0
				&& wSuppr.getCodeResponse() == CodeResponse.AUCUN_RESULTAT && wSuppr.getInscrit() == null));
		EleveDao.deleteEleveByNum("TESTINS");
		UvDao.deleteUvByCode("TEST_UVI");
	}
}
