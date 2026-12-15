package com.s4m.jee.ecole.test;

import com.s4m.jee.ecole.beans.Chambre;
import com.s4m.jee.ecole.beans.Eleve;
import com.s4m.jee.ecole.dao.ChambreDao;
import com.s4m.jee.ecole.dao.EleveDao;
import com.s4m.jee.ecole.wrappers.ChambreWrap;
import com.s4m.jee.ecole.wrappers.ChambresWrap;
import com.s4m.jee.ecole.wrappers.CodeResponse;

/** Essai en console de ChambreDao : affiche SUCCÈS ou ÉCHEC pour chaque opération. */
public class ChambreTest {

    private ChambreTest() {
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
		System.out.println("========== TEST CHAMBRE DAO ==========");

		// nettoyage et création d'un élève
		ChambreDao.deleteChambreByNo(999);
		EleveDao.deleteEleveByNum("TESTCH");
		EleveDao.setEleve(new Eleve("TESTCH", 0, "Occupant Test", 23, "2 rue des Chambres"));

		// ajout d'une chambre libre
		int ajout = ChambreDao.setChambre(new Chambre(999, null, 450.0));
		System.out.println("1. setChambre : " + ok(ajout > 0));
		System.out.println("   Ajout en doublon refusé : " + ok(ChambreDao.setChambre(new Chambre(999, null, 1.0)) == CodeResponse.DOUBLON));

		// recherche par no
		ChambreWrap wTrouvee = ChambreDao.getChambreByNo(999);
		System.out.println("2. getChambreByNo : " + ok(wTrouvee.getCodeResponse() == CodeResponse.SUCCES)
				+ " -> " + wTrouvee.getChambre());

		// mise à jour du prix
		ChambreDao.updatePrixChambre(999, 480.0);
		ChambreWrap wPrix = ChambreDao.getChambreByNo(999);
		System.out.println("3. updatePrixChambre : " + ok(wPrix.getCodeResponse() == CodeResponse.SUCCES
				&& wPrix.getChambre().getPrix() == 480.0) + " -> " + wPrix.getChambre());

		// chambre non occupée présente dans la liste
		System.out.println("\n--- 4. getChambresNonOccupees ---");
		ChambresWrap wLibres = ChambreDao.getChambresNonOccupees();
		boolean libre = false;
		if (wLibres.getCodeResponse() == CodeResponse.SUCCES) {
			for (Chambre c : wLibres.getChambres()) {
				System.out.println(c);
				if (c.getNo() == 999) {
					libre = true;
				}
			}
		}
		System.out.println("   Chambre 999 libre (code 1) : " + ok(libre));

		// attribution d'un occupant
		ChambreDao.updateOccupantChambre(999, "TESTCH");
		ChambreWrap wOccupee = ChambreDao.getChambreByNo(999);
		System.out.println("\n5. updateOccupantChambre : " + ok(wOccupee.getCodeResponse() == CodeResponse.SUCCES
				&& "TESTCH".equals(wOccupee.getChambre().getNum())));

		// recherche par occupant
		ChambreWrap wOcc = ChambreDao.getChambreByOccupant("TESTCH");
		System.out.println("6. getChambreByOccupant : " + ok(wOcc.getCodeResponse() == CodeResponse.SUCCES
				&& wOcc.getChambre().getNo() == 999) + " -> " + wOcc.getChambre());

		// libération de la chambre
		ChambreDao.updateOccupantChambre(999, null);
		ChambreWrap wLiberee = ChambreDao.getChambreByNo(999);
		System.out.println("7. updateOccupantChambre (libération) : " + ok(wLiberee.getCodeResponse() == CodeResponse.SUCCES
				&& wLiberee.getChambre().getNum() == null));
		System.out.println("   getChambreByOccupant (plus d'occupant) -> code 0 : "
				+ ok(ChambreDao.getChambreByOccupant("TESTCH").getCodeResponse() == CodeResponse.AUCUN_RESULTAT));

		// chambres avec prix > 300
		System.out.println("\n--- 8. getChambresPrixSuperieur(300) ---");
		ChambresWrap wCheres = ChambreDao.getChambresPrixSuperieur(300.0);
		boolean prixOk = wCheres.getCodeResponse() == CodeResponse.SUCCES;
		if (prixOk) {
			for (Chambre c : wCheres.getChambres()) {
				System.out.println(c);
				if (c.getPrix() <= 300.0) {
					prixOk = false;
				}
			}
		}
		System.out.println("   Tous les prix > 300 (code 1) : " + ok(prixOk));
		ChambresWrap wAucune = ChambreDao.getChambresPrixSuperieur(1_000_000_000.0);
		System.out.println("   getChambresPrixSuperieur(1e9) -> code 0 et liste vide : "
				+ ok(wAucune.getCodeResponse() == CodeResponse.AUCUN_RESULTAT && wAucune.getChambres().isEmpty()));

		// toutes les chambres
		System.out.println("\n--- 9. getAllChambres ---");
		ChambresWrap wToutes = ChambreDao.getAllChambres();
		System.out.println("   codeResponse = " + wToutes.getCodeResponse() + " : " + ok(wToutes.getCodeResponse() == CodeResponse.SUCCES));
		if (wToutes.getCodeResponse() == CodeResponse.SUCCES) {
			for (Chambre c : wToutes.getChambres()) {
				System.out.println(c);
			}
		}

		// nettoyage final
		int suppr = ChambreDao.deleteChambreByNo(999);
		System.out.println("\n10. deleteChambreByNo : " + ok(suppr > 0));
		ChambreWrap wSuppr = ChambreDao.getChambreByNo(999);
		System.out.println("11. Chambre supprimée introuvable (code 0) : "
				+ ok(wSuppr.getCodeResponse() == CodeResponse.AUCUN_RESULTAT && wSuppr.getChambre() == null));
		EleveDao.deleteEleveByNum("TESTCH");
	}
}
