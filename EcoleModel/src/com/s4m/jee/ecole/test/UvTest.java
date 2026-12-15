package com.s4m.jee.ecole.test;

import com.s4m.jee.ecole.beans.Uv;
import com.s4m.jee.ecole.dao.UvDao;
import com.s4m.jee.ecole.wrappers.CodeResponse;
import com.s4m.jee.ecole.wrappers.UvWrap;
import com.s4m.jee.ecole.wrappers.UvsWrap;

/** Essai en console de UvDao : affiche SUCCÈS ou ÉCHEC pour chaque opération. */
public class UvTest {

    private UvTest() {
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
		System.out.println("========== TEST UV DAO ==========");

		// nettoyage préventif
		UvDao.deleteUvByCode("TEST_UV");

		// ajout d'une UV
		int ajout = UvDao.setUv(new Uv("TEST_UV", 20, "Mr TEST"));
		System.out.println("1. setUv : " + ok(ajout > 0));
		System.out.println("   Ajout en doublon refusé : " + ok(UvDao.setUv(new Uv("TEST_UV", 1, null)) == CodeResponse.DOUBLON));

		// recherche par code
		UvWrap w = UvDao.getUvByCode("TEST_UV");
		System.out.println("2. getUvByCode : " + ok(w.getCodeResponse() == CodeResponse.SUCCES) + " -> " + w.getUv());

		// recherche par coordinateur
		UvsWrap parCoord = UvDao.getUvsByCoord("Mr TEST");
		System.out.println("3. getUvsByCoord : " + ok(parCoord.getCodeResponse() == CodeResponse.SUCCES
				&& parCoord.getUvs().size() == 1));
		UvsWrap coordInconnu = UvDao.getUvsByCoord("Coordinateur Inexistant");
		System.out.println("   getUvsByCoord (inconnu) -> code 0 et liste vide : "
				+ ok(coordInconnu.getCodeResponse() == CodeResponse.AUCUN_RESULTAT && coordInconnu.getUvs().isEmpty()));

		// mise à jour du nombre d'heures
		UvDao.updateNbhUv("TEST_UV", 35);
		UvWrap wNbh = UvDao.getUvByCode("TEST_UV");
		System.out.println("4. updateNbhUv : " + ok(wNbh.getCodeResponse() == CodeResponse.SUCCES
				&& wNbh.getUv().getNbh() == 35));

		// suppression du coordinateur
		UvDao.updateCoordUv("TEST_UV", null);
		UvWrap wCoord = UvDao.getUvByCode("TEST_UV");
		System.out.println("5. updateCoordUv (NULL) : " + ok(wCoord.getCodeResponse() == CodeResponse.SUCCES
				&& wCoord.getUv().getCoord() == null) + " -> " + wCoord.getUv());

		// liste de toutes les UV
		System.out.println("\n--- 6. getAllUvs ---");
		UvsWrap toutes = UvDao.getAllUvs();
		System.out.println("   codeResponse = " + toutes.getCodeResponse() + " : " + ok(toutes.getCodeResponse() == CodeResponse.SUCCES));
		if (toutes.getCodeResponse() == CodeResponse.SUCCES) {
			for (Uv uv : toutes.getUvs()) {
				System.out.println(uv);
			}
		}

		// nettoyage final
		int suppr = UvDao.deleteUvByCode("TEST_UV");
		UvWrap wSuppr = UvDao.getUvByCode("TEST_UV");
		System.out.println("\n7. deleteUvByCode : " + ok(suppr > 0
				&& wSuppr.getCodeResponse() == CodeResponse.AUCUN_RESULTAT && wSuppr.getUv() == null));
	}
}
