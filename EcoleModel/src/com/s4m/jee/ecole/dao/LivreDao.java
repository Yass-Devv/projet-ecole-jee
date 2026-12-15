package com.s4m.jee.ecole.dao;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.s4m.jee.ecole.beans.Livre;
import com.s4m.jee.ecole.wrappers.CodeResponse;
import com.s4m.jee.ecole.wrappers.LivreWrap;
import com.s4m.jee.ecole.wrappers.LivresWrap;

/**
 * Acces aux donnees de la table {@code livre}.
 *
 * <p><b>Lectures</b> : retournent un {@link LivreWrap} ou un {@link LivresWrap} dont le
 * {@code codeResponse} vaut 1 (trouve), 0 (aucun resultat) ou un code negatif (erreur).</p>
 *
 * <p><b>Ecritures</b> : retournent le nombre de lignes affectees (0 si aucune ligne ne
 * correspondait) ou un code negatif de {@link CodeResponse}.</p>
 *
 * <p>{@code livre.num} est l'emprunteur actuel ; chaque pret est aussi conserve dans la table
 * {@code emprunt} (voir {@link EmpruntDao}).</p>
 */
public class LivreDao {

	private static final String SELECT = "SELECT * FROM livre";

	/** Classe utilitaire : toutes les methodes sont statiques. */
	public LivreDao() {
	}

	private static Livre mapLivre(ResultSet rs) throws SQLException {
		return new Livre(rs.getString("cote"), rs.getString("num"), rs.getString("titre"), rs.getDate("datepret"));
	}

	private static LivresWrap getListe(String nom, String suite, Object... params) {
		return RequeteSql.liste(nom, LivreDao::mapLivre, LivresWrap::new, SELECT + suite, params);
	}

	/**
	 * Recherche un livre par sa cote.
	 *
	 * @param cote cote du livre
	 * @return wrapper : code 1 et le livre si trouve, 0 si inexistant, negatif en cas d'erreur
	 */
	public static LivreWrap getLivreByCote(String cote) {
		return RequeteSql.un("getLivreByCote", LivreDao::mapLivre, LivreWrap::new, SELECT + " WHERE cote = ?", cote);
	}

	/**
	 * Recherche les livres actuellement empruntes par un eleve.
	 *
	 * @param num numero de l'eleve emprunteur
	 * @return wrapper de liste (code 1, 0 ou negatif)
	 */
	public static LivresWrap getLivresByEleve(String num) {
		return getListe("getLivresByEleve", " WHERE num = ? ORDER BY titre", num);
	}

	/**
	 * Retourne les livres disponibles (non empruntes).
	 *
	 * @return wrapper de liste (code 1, 0 ou negatif)
	 */
	public static LivresWrap getLivresDisponibles() {
		return rechercherLivres(null, "disponible", null, false);
	}

	/**
	 * Retourne tous les livres.
	 *
	 * @return wrapper de liste (code 1, 0 ou negatif)
	 */
	public static LivresWrap getAllLivres() {
		return rechercherLivres(null, null, null, false);
	}

	/**
	 * Recherche les livres dont la cote ou le titre contient un texte.
	 *
	 * @param texte       texte recherche (vide = tous)
	 * @param etat        {@code disponible}, {@code emprunte}, ou autre valeur pour tous
	 * @param tri         colonne de tri : titre (defaut), cote, num ou datepret
	 * @param decroissant {@code true} pour l'ordre inverse
	 * @return wrapper de liste (code 1, 0 ou negatif)
	 */
	public static LivresWrap rechercherLivres(String texte, String etat, String tri, boolean decroissant) {
		String motif = RequeteSql.contient(texte);
		String filtre = "disponible".equals(etat) ? " AND num IS NULL"
				: "emprunte".equals(etat) ? " AND num IS NOT NULL" : "";
		return getListe("rechercherLivres", " WHERE (cote LIKE ? OR titre LIKE ?)" + filtre
				+ RequeteSql.trier(tri, decroissant, "titre", "cote", "num", "datepret"), motif, motif);
	}

	/**
	 * Ajoute un livre. Un emprunteur ou une date {@code null} sont enregistres comme {@code NULL}.
	 *
	 * @param l livre a ajouter
	 * @return 1 si ajoute, {@link CodeResponse#DOUBLON} si la cote existe deja,
	 *         {@link CodeResponse#CONTRAINTE_FK} si l'emprunteur n'existe pas, autre code negatif sinon
	 */
	public static int setLivre(Livre l) {
		return RequeteSql.ecrire("setLivre", "INSERT INTO livre (cote, num, titre, datepret) VALUES (?, ?, ?, ?)",
				l.getCote(), RequeteSql.nullSiVide(l.getNum()), l.getTitre(), l.getDatepret());
	}

	/**
	 * Modifie la cote et le titre d'un livre.
	 *
	 * @param cote cote actuelle
	 * @param l    nouvelles valeurs (une nouvelle cote est repercutee sur l'historique)
	 * @return 1 si modifie, 0 si inexistant, {@link CodeResponse#DOUBLON} si la cote est deja prise
	 */
	public static int updateLivre(String cote, Livre l) {
		return RequeteSql.ecrire("updateLivre", "UPDATE livre SET cote = ?, titre = ? WHERE cote = ?", l.getCote(),
				l.getTitre(), cote);
	}

	/**
	 * Change le titre d'un livre.
	 *
	 * @param cote  cote du livre
	 * @param titre nouveau titre
	 * @return 1 si mis a jour, 0 si livre inexistant, code negatif en cas d'erreur
	 */
	public static int updateTitreLivre(String cote, String titre) {
		return RequeteSql.ecrire("updateTitreLivre", "UPDATE livre SET titre = ? WHERE cote = ?", titre, cote);
	}

	/**
	 * Enregistre un emprunt (eleve renseigne) ou un retour (eleve vide).
	 *
	 * @param cote cote du livre
	 * @param num  numero de l'eleve emprunteur ({@code null} ou vide pour un retour)
	 * @return resultat de {@link #emprunter} ou de {@link #rendre}
	 */
	public static int updateEmprunteurLivre(String cote, String num) {
		return RequeteSql.nullSiVide(num) == null ? rendre(cote) : emprunter(cote, num);
	}

	/**
	 * Prete un livre disponible et l'ajoute a l'historique. Le livre est verrouille pendant la
	 * transaction : il ne peut pas etre emprunte deux fois en meme temps.
	 *
	 * @param cote cote du livre
	 * @param num  numero de l'eleve
	 * @return 1 si prete, 0 si livre inexistant, {@link CodeResponse#CONFLIT} s'il est deja emprunte,
	 *         {@link CodeResponse#CONTRAINTE_FK} si l'eleve n'existe pas
	 */
	public static int emprunter(String cote, String num) {
		return RequeteSql.transaction("emprunter", con -> {
			String[] emprunteur = RequeteSql.valeur(con, "SELECT num FROM livre WHERE cote = ? FOR UPDATE", cote);
			if (emprunteur == null) {
				return CodeResponse.AUCUN_RESULTAT;
			}
			if (emprunteur[0] != null) {
				return CodeResponse.CONFLIT;
			}
			RequeteSql.executer(con, "UPDATE livre SET num = ?, datepret = NOW() WHERE cote = ?", num, cote);
			return RequeteSql.executer(con, "INSERT INTO emprunt (cote, num) VALUES (?, ?)", cote, num);
		});
	}

	/**
	 * Enregistre le retour d'un livre et cloture l'emprunt dans l'historique.
	 *
	 * @param cote cote du livre
	 * @return 1 si le livre existe, 0 sinon, code negatif en cas d'erreur
	 */
	public static int rendre(String cote) {
		return RequeteSql.transaction("rendre", con -> {
			RequeteSql.executer(con, "UPDATE emprunt SET date_retour = NOW() WHERE cote = ? AND date_retour IS NULL",
					cote);
			return RequeteSql.executer(con, "UPDATE livre SET num = NULL, datepret = NULL WHERE cote = ?", cote);
		});
	}

	/**
	 * Supprime un livre et son historique d'emprunts ({@code ON DELETE CASCADE}).
	 *
	 * @param cote cote du livre
	 * @return 1 si supprime, 0 si inexistant, code negatif en cas d'erreur
	 */
	public static int deleteLivreByCote(String cote) {
		return RequeteSql.ecrire("deleteLivreByCote", "DELETE FROM livre WHERE cote = ?", cote);
	}
}
