package com.s4m.jee.ecole.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.s4m.jee.ecole.beans.Statistiques;
import com.s4m.jee.ecole.beans.Utilisateur;
import com.s4m.jee.ecole.dao.StatistiquesDao;
import com.s4m.jee.ecole.dao.UtilisateurDao;
import com.s4m.jee.ecole.utils.MotDePasse;
import com.s4m.jee.ecole.wrappers.CodeResponse;

/** Comptes, mots de passe et statistiques (base requise). */
@Tag("base")
@DisplayName("Utilisateurs et statistiques")
class UtilisateurTest {

	private static final String LOGIN = "ju_compte";

	@BeforeEach
	@AfterEach
	void nettoyer() {
		UtilisateurDao.supprimer(LOGIN);
	}

	@Test
	@DisplayName("Mot de passe : sel different a chaque fois, verification, empreinte illisible refusee")
	void motDePasse() {
		String empreinte = MotDePasse.hacher("Secret123");
		assertNotEquals(empreinte, MotDePasse.hacher("Secret123"));
		assertFalse(empreinte.contains("Secret123"));
		assertTrue(MotDePasse.verifier("Secret123", empreinte));
		assertFalse(MotDePasse.verifier("secret123", empreinte));
		assertFalse(MotDePasse.verifier(null, empreinte));
		assertFalse(MotDePasse.verifier("x", "pas:une-empreinte"));
		assertFalse(MotDePasse.verifier("x", "a:b:c"));
	}

	@Test
	@DisplayName("Compte : creation, doublon, changement de role et de mot de passe, suppression")
	void compte() {
		assertEquals(1, UtilisateurDao.creer(LOGIN, MotDePasse.hacher("Ancien123"), Utilisateur.USER));
		assertEquals(CodeResponse.DOUBLON, UtilisateurDao.creer(LOGIN, "x", Utilisateur.USER));
		assertFalse(UtilisateurDao.getByLogin(LOGIN).getValeur().isAdmin());

		assertEquals(1, UtilisateurDao.changerRole(LOGIN, Utilisateur.ADMIN));
		assertEquals(1, UtilisateurDao.changerMotDePasse(LOGIN, MotDePasse.hacher("Nouveau123")));
		Utilisateur u = UtilisateurDao.getByLogin(LOGIN).getValeur();
		assertTrue(u.isAdmin());
		assertTrue(MotDePasse.verifier("Nouveau123", u.getMotDePasse()));

		assertEquals(1, UtilisateurDao.supprimer(LOGIN));
		assertEquals(CodeResponse.AUCUN_RESULTAT, UtilisateurDao.getByLogin(LOGIN).getCodeResponse());
	}

	@Test
	@DisplayName("Comptes de demonstration : les mots de passe documentes fonctionnent")
	void comptesDeDemonstration() {
		assertTrue(MotDePasse.verifier("Admin2026!", UtilisateurDao.getByLogin("admin").getValeur().getMotDePasse()));
		assertTrue(MotDePasse.verifier("Eleve2026!", UtilisateurDao.getByLogin("eleve").getValeur().getMotDePasse()));
	}

	@Test
	@DisplayName("Statistiques : les valeurs sont coherentes entre elles")
	void statistiques() {
		Statistiques s = StatistiquesDao.calculer().getValeur();
		assertTrue(s.getLoges() <= s.getPlaces());
		assertTrue(s.getEmpruntes() <= s.getLivres());
		assertTrue(s.getTauxOccupation() >= 0 && s.getTauxOccupation() <= 100);
	}
}
