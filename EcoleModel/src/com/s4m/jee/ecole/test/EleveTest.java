package com.s4m.jee.ecole.test;

import com.s4m.jee.ecole.beans.Chambre;
import com.s4m.jee.ecole.beans.Eleve;
import com.s4m.jee.ecole.dao.ChambreDao;
import com.s4m.jee.ecole.dao.EleveDao;
import com.s4m.jee.ecole.wrappers.CodeResponse;
import com.s4m.jee.ecole.wrappers.EleveWrap;
import com.s4m.jee.ecole.wrappers.ElevesWrap;

/** Essai en console de EleveDao : affiche SUCCÈS ou ÉCHEC pour chaque opération. */
public class EleveTest {

    private EleveTest() {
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
        System.out.println("========== TEST ELEVE DAO ==========");

        // nettoyage et création d'une chambre
        EleveDao.deleteEleveByNum("TESTEL1");
        EleveDao.deleteEleveByNum("TESTEL2");
        EleveDao.deleteEleveByNum("TESTEL3");
        ChambreDao.deleteChambreByNo(998);
        ChambreDao.setChambre(new Chambre(998, null, 300.0));

        // ajout d'un élève logé en chambre 998
        int nb = EleveDao.setEleve(new Eleve("TESTEL1", 998, "Test Eleve", 77, "Rue de la belle étoile"));
        System.out.println("1. setEleve (avec chambre) : " + ok(nb == 1));
        System.out.println("   Ajout en doublon refusé : " + ok(EleveDao.setEleve(new Eleve("TESTEL1", 0, "X", 1, "X")) == CodeResponse.DOUBLON));

        // ajout d'un élève sans chambre
        nb = EleveDao.setEleve(new Eleve("TESTEL3", 0, "Sans Chambre", 77, "Rue d'ailleurs"));
        EleveWrap w3 = EleveDao.getEleveByNum("TESTEL3");
        System.out.println("2. setEleve (sans chambre, no NULL) : "
                + ok(nb == 1 && w3.getCodeResponse() == CodeResponse.SUCCES && w3.getEleve().getNo() == 0));

        // recherche par numéro
        EleveWrap w = EleveDao.getEleveByNum("TESTEL1");
        System.out.println("3. getEleveByNum : " + ok(w.getCodeResponse() == CodeResponse.SUCCES && w.getEleve() != null)
                + " (codeResponse=" + w.getCodeResponse() + ")");
        if (w.getCodeResponse() == CodeResponse.SUCCES) w.getEleve().affiche();

        // recherche d'un élève inexistant
        EleveWrap wAbsent = EleveDao.getEleveByNum("INEXISTANT");
        System.out.println("   getEleveByNum (inexistant) -> code 0 : "
                + ok(wAbsent.getCodeResponse() == CodeResponse.AUCUN_RESULTAT && wAbsent.getEleve() == null));

        // recherche par nom
        EleveWrap wNom = EleveDao.getEleveByNom("Test Eleve");
        System.out.println("4. getEleveByNom : "
                + ok(wNom.getCodeResponse() == CodeResponse.SUCCES && "TESTEL1".equals(wNom.getEleve().getNum())));

        // recherche par chambre
        EleveWrap wCh = EleveDao.getEleveByChambre(998);
        System.out.println("5. getEleveByChambre(998) : "
                + ok(wCh.getCodeResponse() == CodeResponse.SUCCES && "TESTEL1".equals(wCh.getEleve().getNum())));

        // mise à jour de l'adresse
        EleveDao.updateAdresseEleve("TESTEL1", "Nouvelle Adresse 123");
        EleveWrap wAdr = EleveDao.getEleveByNum("TESTEL1");
        System.out.println("6. updateAdresseEleve : " + ok(wAdr.getCodeResponse() == CodeResponse.SUCCES
                && "Nouvelle Adresse 123".equals(wAdr.getEleve().getAdresse())));

        // changement de numéro
        EleveDao.updateNumEleve("TESTEL1", "TESTEL2");
        System.out.println("7. updateNumEleve : "
                + ok(EleveDao.getEleveByNum("TESTEL1").getCodeResponse() == CodeResponse.AUCUN_RESULTAT
                        && EleveDao.getEleveByNum("TESTEL2").getCodeResponse() == CodeResponse.SUCCES));

        // élèves de 77 ans
        System.out.println("\n--- 8. getElevesByAge(77) ---");
        ElevesWrap wAge = EleveDao.getElevesByAge(77);
        if (wAge.getCodeResponse() == CodeResponse.SUCCES) {
            for (Eleve el : wAge.getEleves()) {
                el.affiche();
            }
        }
        System.out.println("   2 élèves trouvés (code 1) : "
                + ok(wAge.getCodeResponse() == CodeResponse.SUCCES && wAge.getEleves().size() == 2));
        ElevesWrap wAgeVide = EleveDao.getElevesByAge(-1);
        System.out.println("   getElevesByAge(-1) -> code 0 et liste vide : "
                + ok(wAgeVide.getCodeResponse() == CodeResponse.AUCUN_RESULTAT && wAgeVide.getEleves().isEmpty()));

        // liste complète
        System.out.println("\n--- 9. getAllEleves ---");
        ElevesWrap tous = EleveDao.getAllEleves();
        System.out.println("   codeResponse = " + tous.getCodeResponse() + " : " + ok(tous.getCodeResponse() == CodeResponse.SUCCES));
        if (tous.getCodeResponse() == CodeResponse.SUCCES) {
            for (Eleve el : tous.getEleves()) {
                System.out.println(el.getNum() + " - " + el.getNom());
            }
        }

        // suppression et nettoyage
        int suppr = EleveDao.deleteEleveByNum("TESTEL2");
        System.out.println("\n10. deleteEleveByNum : "
                + ok(suppr == 1 && EleveDao.getEleveByNum("TESTEL2").getCodeResponse() == CodeResponse.AUCUN_RESULTAT));
        EleveDao.deleteEleveByNum("TESTEL3");
        ChambreDao.deleteChambreByNo(998);
    }
}
