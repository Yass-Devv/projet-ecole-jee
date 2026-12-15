package com.s4m.jee.ecole.inter.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.s4m.jee.ecole.beans.Utilisateur;
import com.s4m.jee.ecole.inter.securite.FiltreSecurite;
import com.s4m.jee.ecole.inter.securite.LimiteConnexion;
import com.s4m.jee.ecole.inter.securite.SessionUtil;

/** Filtre de securite, session et limite de tentatives. Aucun acces a la base. */
@DisplayName("Securite")
class SecuriteTest {

	private static boolean passe(RequeteFactice r) throws Exception {
		boolean[] atteint = { false };
		new FiltreSecurite().doFilter(r.requete(), r.reponse(), (req, rep) -> atteint[0] = true);
		return atteint[0];
	}

	@Test
	@DisplayName("Sans session : redirection vers la connexion, sauf pour les ressources et la connexion")
	void sessionObligatoire() throws Exception {
		RequeteFactice r = RequeteFactice.avec("idaction", "alleleves");
		assertFalse(passe(r));
		assertEquals(RequeteFactice.CONTEXTE + FiltreSecurite.CONNEXION, r.redirection);

		RequeteFactice css = RequeteFactice.avec();
		css.chemin = "/resources/style.css";
		assertTrue(passe(css));
		RequeteFactice connexion = RequeteFactice.avec();
		connexion.chemin = FiltreSecurite.CONNEXION;
		assertTrue(passe(connexion));
	}

	@Test
	@DisplayName("POST sans jeton CSRF ou avec un faux jeton : 403")
	void csrf() throws Exception {
		RequeteFactice sans = RequeteFactice.avec().connecte("ADMIN").post();
		assertFalse(passe(sans));
		assertEquals(403, sans.statut);
		assertFalse(passe(RequeteFactice.avec("csrf", "faux").connecte("ADMIN").post()));
		assertTrue(passe(RequeteFactice.avec("csrf", "jeton").connecte("ADMIN").post()));
	}

	@Test
	@DisplayName("La connexion ouvre une session neuve avec un nouveau jeton ; la deconnexion la detruit")
	void session() {
		RequeteFactice r = RequeteFactice.avec();
		SessionUtil.preparerJeton(r.requete());
		Object avant = r.session.get(SessionUtil.CSRF);
		r.session.put("ancien", "valeur");

		SessionUtil.ouvrir(r.requete(), new Utilisateur(1, "a", "", Utilisateur.USER, null));
		assertNotEquals(avant, r.session.get(SessionUtil.CSRF));
		assertNull(r.session.get("ancien"));
		assertEquals("a", SessionUtil.utilisateur(r.requete()).getLogin());

		SessionUtil.fermer(r.requete());
		assertNull(SessionUtil.utilisateur(r.requete()));
	}

	@Test
	@DisplayName("Cinq echecs bloquent l'identifiant pendant une minute")
	void limite() {
		LimiteConnexion limite = new LimiteConnexion();
		for (int i = 0; i < LimiteConnexion.MAX_ECHECS; i++) {
			assertFalse(limite.estBloque("Admin", 1000));
			limite.echec("admin", 1000);
		}
		assertTrue(limite.estBloque(" ADMIN ", 1000));
		assertFalse(limite.estBloque("autre", 1000));
		assertFalse(limite.estBloque("admin", 62_000));
		limite.succes("admin");
		assertFalse(limite.estBloque("admin", 1000));
	}
}
