package com.s4m.jee.ecole.test;

import com.s4m.jee.ecole.beans.Eleve;
import com.s4m.jee.ecole.beans.Livre;
import com.s4m.jee.ecole.dao.EleveDao;
import com.s4m.jee.ecole.dao.LivreDao;
import com.s4m.jee.ecole.wrappers.CodeResponse;
import com.s4m.jee.ecole.wrappers.LivreWrap;
import com.s4m.jee.ecole.wrappers.LivresWrap;

/** Essai en console de LivreDao : affiche SUCCÈS ou ÉCHEC pour chaque opération. */
public class LivreTest {

    private LivreTest() {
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
		System.out.println("========== TEST LIVRE DAO ==========");

		// nettoyage et création d'un élève
		LivreDao.deleteLivreByCote("TEST01");
		EleveDao.deleteEleveByNum("TESTLIV");
		EleveDao.setEleve(new Eleve("TESTLIV", 0, "Lecteur Test", 20, "1 rue des Livres"));

		// insertion d'un livre disponible
		Livre monLivre = new Livre("TEST01", null, "Apprendre Java JEE", null);
		int resultatAjout = LivreDao.setLivre(monLivre);
		System.out.println("1. setLivre : " + ok(resultatAjout > 0));

		// recherche par cote
		LivreWrap wRecup = LivreDao.getLivreByCote("TEST01");
		System.out.println("2. getLivreByCote : " + ok(wRecup.getCodeResponse() == CodeResponse.SUCCES)
				+ " -> " + wRecup.getLivre());

		// modification du titre
		LivreDao.updateTitreLivre("TEST01", "Maîtriser Java JEE d'aujourd'hui");
		LivreWrap wTitre = LivreDao.getLivreByCote("TEST01");
		System.out.println("3. updateTitreLivre : " + ok(wTitre.getCodeResponse() == CodeResponse.SUCCES
				&& "Maîtriser Java JEE d'aujourd'hui".equals(wTitre.getLivre().getTitre()))
				+ " -> " + (wTitre.getLivre() == null ? null : wTitre.getLivre().getTitre()));

		// livres de l'élève avant emprunt
		System.out.println("   getLivresByEleve avant emprunt -> code 0 : "
				+ ok(LivreDao.getLivresByEleve("TESTLIV").getCodeResponse() == CodeResponse.AUCUN_RESULTAT));

		// emprunt par l'élève de test
		LivreDao.updateEmprunteurLivre("TEST01", "TESTLIV");
		LivreWrap wEmprunte = LivreDao.getLivreByCote("TEST01");
		Livre livreEmprunte = wEmprunte.getLivre();
		System.out.println("4. updateEmprunteurLivre (emprunt) : "
				+ ok(wEmprunte.getCodeResponse() == CodeResponse.SUCCES
						&& "TESTLIV".equals(livreEmprunte.getNum()) && livreEmprunte.getDatepret() != null)
				+ (livreEmprunte == null ? "" : " -> emprunté par " + livreEmprunte.getNum() + " le " + livreEmprunte.getDatepret()));

		// livres de l'élève
		LivresWrap wLivresEleve = LivreDao.getLivresByEleve("TESTLIV");
		System.out.println("5. getLivresByEleve(TESTLIV) : " + ok(wLivresEleve.getCodeResponse() == CodeResponse.SUCCES
				&& wLivresEleve.getLivres().size() == 1));
		if (wLivresEleve.getCodeResponse() == CodeResponse.SUCCES) {
			for (Livre l : wLivresEleve.getLivres()) {
				System.out.println("   - " + l);
			}
		}

		// le livre ne doit plus être disponible
		LivresWrap wDispo = LivreDao.getLivresDisponibles();
		boolean absent = wDispo.getCodeResponse() >= 0; // pas d'erreur technique
		if (wDispo.getCodeResponse() == CodeResponse.SUCCES) {
			for (Livre l : wDispo.getLivres()) {
				if ("TEST01".equals(l.getCote())) {
					absent = false;
				}
			}
		}
		System.out.println("6. getLivresDisponibles (TEST01 absent) : " + ok(absent));

		// retour du livre
		LivreDao.updateEmprunteurLivre("TEST01", null);
		LivreWrap wRendu = LivreDao.getLivreByCote("TEST01");
		Livre livreRendu = wRendu.getLivre();
		System.out.println("7. updateEmprunteurLivre (retour) : "
				+ ok(wRendu.getCodeResponse() == CodeResponse.SUCCES
						&& livreRendu.getNum() == null && livreRendu.getDatepret() == null)
				+ (livreRendu == null ? "" : " -> num=" + livreRendu.getNum() + ", date=" + livreRendu.getDatepret()));

		// liste des livres disponibles
		System.out.println("\n--- 8. Liste des livres disponibles ---");
		LivresWrap listeDispo = LivreDao.getLivresDisponibles();
		System.out.println("   codeResponse = " + listeDispo.getCodeResponse() + " : " + ok(listeDispo.getCodeResponse() == CodeResponse.SUCCES));
		if (listeDispo.getCodeResponse() == CodeResponse.SUCCES) {
			for (Livre l : listeDispo.getLivres()) {
				System.out.println("- " + l.getCote() + " : " + l.getTitre());
			}
		}

		// liste de tous les livres
		System.out.println("\n--- 9. Liste de tous les livres ---");
		LivresWrap tous = LivreDao.getAllLivres();
		System.out.println("   codeResponse = " + tous.getCodeResponse() + " : " + ok(tous.getCodeResponse() == CodeResponse.SUCCES));
		if (tous.getCodeResponse() == CodeResponse.SUCCES) {
			for (Livre l : tous.getLivres()) {
				System.out.println(l);
			}
		}

		// nettoyage final
		int resultatSuppr = LivreDao.deleteLivreByCote("TEST01");
		System.out.println("\n10. deleteLivreByCote : " + ok(resultatSuppr > 0));
		LivreWrap wSuppr = LivreDao.getLivreByCote("TEST01");
		System.out.println("11. Livre supprimé introuvable (code 0) : "
				+ ok(wSuppr.getCodeResponse() == CodeResponse.AUCUN_RESULTAT && wSuppr.getLivre() == null));
		EleveDao.deleteEleveByNum("TESTLIV");
	}
}
