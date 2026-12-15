package com.s4m.jee.ecole.inter.securite;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Bloque un identifiant pendant une minute apres cinq mots de passe faux de suite. */
public final class LimiteConnexion {

	/** Cree un compteur vide. */
	public LimiteConnexion() {
		super();
	}

	/** Nombre d'echecs avant blocage. */
	public static final int MAX_ECHECS = 5;
	private static final long DUREE_MS = 60_000;
	private static final int MAX_ENTREES = 10_000;

	private record Echecs(int nombre, long dernier) {
	}

	private final Map<String, Echecs> echecs = new ConcurrentHashMap<>();

	/**
	 * Indique si un identifiant est bloque.
	 *
	 * @param login      identifiant saisi
	 * @param maintenant heure courante en millisecondes
	 * @return {@code true} s'il faut refuser la tentative
	 */
	public boolean estBloque(String login, long maintenant) {
		Echecs e = echecs.get(cle(login));
		return e != null && e.nombre() >= MAX_ECHECS && maintenant - e.dernier() < DUREE_MS;
	}

	/**
	 * Enregistre un echec.
	 *
	 * @param login      identifiant saisi
	 * @param maintenant heure courante en millisecondes
	 */
	public void echec(String login, long maintenant) {
		if (echecs.size() > MAX_ENTREES) {
			echecs.values().removeIf(e -> maintenant - e.dernier() > DUREE_MS);
		}
		echecs.merge(cle(login), new Echecs(1, maintenant), (ancien, nouveau) -> new Echecs(
				maintenant - ancien.dernier() > DUREE_MS ? 1 : ancien.nombre() + 1, maintenant));
	}

	/**
	 * Oublie les echecs d'un identifiant apres une connexion reussie.
	 *
	 * @param login identifiant
	 */
	public void succes(String login) {
		echecs.remove(cle(login));
	}

	private static String cle(String login) {
		return login == null ? "" : login.trim().toLowerCase(Locale.ROOT);
	}
}
