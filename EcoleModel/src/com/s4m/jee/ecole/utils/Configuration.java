package com.s4m.jee.ecole.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Parametres de l'application, lus en dehors du code.
 *
 * <p>Pour chaque cle, la premiere valeur trouvee est retenue :</p>
 * <ol>
 *   <li>variable d'environnement ({@code ecole.db.url} devient {@code ECOLE_DB_URL}) ;</li>
 *   <li>propriete systeme ({@code -Decole.db.url=...}) ;</li>
 *   <li>fichier {@code ecole-<profil>.properties} du classpath.</li>
 * </ol>
 * <p>Le profil est {@code dev} (MAMP) par defaut ; {@code ECOLE_PROFIL=prod} selectionne la production.</p>
 */
public final class Configuration {

	/** Cle : URL JDBC de la base. */
	public static final String DB_URL = "ecole.db.url";
	/** Cle : utilisateur de la base. */
	public static final String DB_USER = "ecole.db.user";
	/** Cle : mot de passe de la base. */
	public static final String DB_PASSWORD = "ecole.db.password";
	/** Cle : profil actif. */
	public static final String PROFIL = "ecole.profil";

	private static final Properties FICHIER = charger(profil());

	private Configuration() {
	}

	/**
	 * Profil actif.
	 *
	 * @return {@code dev} par defaut
	 */
	public static String profil() {
		String p = externe(PROFIL);
		return p == null ? "dev" : p;
	}

	/**
	 * Lit un parametre.
	 *
	 * @param cle nom du parametre
	 * @return sa valeur, ou {@code null} s'il n'est defini nulle part
	 */
	public static String lire(String cle) {
		String valeur = externe(cle);
		return valeur != null ? valeur : FICHIER.getProperty(cle);
	}

	/**
	 * Nom de la variable d'environnement associee a une cle.
	 *
	 * @param cle nom du parametre
	 * @return nom en majuscules, points remplaces par des soulignes
	 */
	static String variable(String cle) {
		return cle.toUpperCase(java.util.Locale.ROOT).replace('.', '_');
	}

	private static String externe(String cle) {
		String env = System.getenv(variable(cle));
		return env != null && !env.isEmpty() ? env : System.getProperty(cle);
	}

	private static Properties charger(String profil) {
		Properties p = new Properties();
		String nom = "/ecole-" + profil + ".properties";
		try (InputStream in = Configuration.class.getResourceAsStream(nom)) {
			if (in == null) {
				System.out.println("Fichier de configuration absent : " + nom);
			} else {
				p.load(in);
			}
		} catch (IOException e) {
			System.out.println("Lecture impossible de " + nom + " : " + e.getMessage());
		}
		return p;
	}
}
