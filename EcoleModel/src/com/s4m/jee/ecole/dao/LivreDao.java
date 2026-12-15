package com.s4m.jee.ecole.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.s4m.jee.ecole.beans.Livre;
import com.s4m.jee.ecole.utils.DBAction;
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
 * correspondait) ou un code negatif : {@link CodeResponse#ERREUR_SQL},
 * {@link CodeResponse#ERREUR_CONNEXION}, {@link CodeResponse#DOUBLON},
 * {@link CodeResponse#CONTRAINTE_FK} ou {@link CodeResponse#ERREUR_TECHNIQUE}.</p>
 *
 * <p>Contrainte : {@code livre.num} (emprunteur) reference {@code eleve.num}.</p>
 */
public class LivreDao {

	/** Classe utilitaire : toutes les methodes sont statiques. */
	public LivreDao() {
	}

	// lecture d'une ligne
	private static Livre mapLivre(ResultSet rs) throws SQLException {
		return new Livre(rs.getString("cote"), rs.getString("num"), rs.getString("titre"), rs.getDate("datepret"));
	}

	// lecture d'un seul livre : 1 = trouvé, 0 = aucun résultat, < 0 = erreur
	private static LivreWrap getUn(String query, String nomMethode, Object... params) {
		if (DBAction.DBConnexion() != null) {
			return new LivreWrap(null, CodeResponse.ERREUR_CONNEXION);
		}
		try (PreparedStatement ps = DBAction.getCon().prepareStatement(query)) {
			for (int i = 0; i < params.length; i++) {
				ps.setObject(i + 1, params[i]);
			}
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return new LivreWrap(mapLivre(rs), CodeResponse.SUCCES);
				}
				return new LivreWrap(null, CodeResponse.AUCUN_RESULTAT);
			}
		} catch (SQLException e) {
			System.out.println("Erreur " + nomMethode + " : " + e.getMessage());
			return new LivreWrap(null, CodeResponse.ERREUR_SQL);
		} catch (RuntimeException e) {
			System.out.println("Erreur technique " + nomMethode + " : " + e);
			return new LivreWrap(null, CodeResponse.ERREUR_TECHNIQUE);
		} finally {
			DBAction.DBClose();
		}
	}

	// lecture d'une liste : 1 = liste non vide, 0 = liste vide, < 0 = erreur (liste null)
	private static LivresWrap getListe(String query, String nomMethode, Object... params) {
		if (DBAction.DBConnexion() != null) {
			return new LivresWrap(null, CodeResponse.ERREUR_CONNEXION);
		}
		try (PreparedStatement ps = DBAction.getCon().prepareStatement(query)) {
			for (int i = 0; i < params.length; i++) {
				ps.setObject(i + 1, params[i]);
			}
			List<Livre> liste = new ArrayList<>();
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					liste.add(mapLivre(rs));
				}
			}
			return new LivresWrap(liste, liste.isEmpty() ? CodeResponse.AUCUN_RESULTAT : CodeResponse.SUCCES);
		} catch (SQLException e) {
			System.out.println("Erreur " + nomMethode + " : " + e.getMessage());
			return new LivresWrap(null, CodeResponse.ERREUR_SQL);
		} catch (RuntimeException e) {
			System.out.println("Erreur technique " + nomMethode + " : " + e);
			return new LivresWrap(null, CodeResponse.ERREUR_TECHNIQUE);
		} finally {
			DBAction.DBClose();
		}
	}

	/**
	 * Recherche un livre par sa cote.
	 *
	 * @param cote cote du livre
	 * @return wrapper : code 1 et le livre si trouve, 0 si inexistant, negatif en cas d'erreur
	 */
	public static LivreWrap getLivreByCote(String cote) {
		return getUn("SELECT * FROM livre WHERE cote = ?", "getLivreByCote", cote);
	}

	/**
	 * Recherche les livres empruntes par un eleve.
	 *
	 * @param num numero de l'eleve emprunteur
	 * @return wrapper : code 1 et la liste si au moins un livre, 0 et liste vide sinon,
	 *         negatif et liste {@code null} en cas d'erreur
	 */
	public static LivresWrap getLivresByEleve(String num) {
		return getListe("SELECT * FROM livre WHERE num = ?", "getLivresByEleve", num);
	}

	/**
	 * Supprime un livre par sa cote.
	 *
	 * @param cote cote du livre
	 * @return 1 si supprime, 0 si inexistant, code negatif en cas d'erreur
	 */
	public static int deleteLivreByCote(String cote) {
		if (DBAction.DBConnexion() != null) {
			return CodeResponse.ERREUR_CONNEXION;
		}
		try (PreparedStatement ps = DBAction.getCon().prepareStatement("DELETE FROM livre WHERE cote = ?")) {
			ps.setString(1, cote);
			return ps.executeUpdate();
		} catch (SQLException e) {
			return DBAction.codeErreur(e, "deleteLivreByCote");
		} catch (RuntimeException e) {
			System.out.println("Erreur technique deleteLivreByCote : " + e);
			return CodeResponse.ERREUR_TECHNIQUE;
		} finally {
			DBAction.DBClose();
		}
	}

	/**
	 * Enregistre un emprunt (date du pret = date du jour) ou un retour de livre.
	 *
	 * @param cote cote du livre
	 * @param num  numero de l'eleve emprunteur ({@code null} ou vide pour un retour)
	 * @return 1 si mis a jour, 0 si livre inexistant, {@link CodeResponse#CONTRAINTE_FK} si
	 *         l'eleve n'existe pas, autre code negatif en cas d'erreur
	 */
	public static int updateEmprunteurLivre(String cote, String num) {
		if (DBAction.DBConnexion() != null) {
			return CodeResponse.ERREUR_CONNEXION;
		}
		boolean retour = num == null || num.trim().isEmpty();
		String sql = retour
				? "UPDATE livre SET num = NULL, datepret = NULL WHERE cote = ?"
				: "UPDATE livre SET num = ?, datepret = CURRENT_DATE WHERE cote = ?";
		try (PreparedStatement ps = DBAction.getCon().prepareStatement(sql)) {
			if (retour) {
				ps.setString(1, cote);
			} else {
				ps.setString(1, num);
				ps.setString(2, cote);
			}
			return ps.executeUpdate();
		} catch (SQLException e) {
			return DBAction.codeErreur(e, "updateEmprunteurLivre");
		} catch (RuntimeException e) {
			System.out.println("Erreur technique updateEmprunteurLivre : " + e);
			return CodeResponse.ERREUR_TECHNIQUE;
		} finally {
			DBAction.DBClose();
		}
	}

	/**
	 * Change le titre d'un livre.
	 *
	 * @param cote  cote du livre
	 * @param titre nouveau titre
	 * @return 1 si mis a jour, 0 si livre inexistant, code negatif en cas d'erreur
	 */
	public static int updateTitreLivre(String cote, String titre) {
		if (DBAction.DBConnexion() != null) {
			return CodeResponse.ERREUR_CONNEXION;
		}
		try (PreparedStatement ps = DBAction.getCon().prepareStatement("UPDATE livre SET titre = ? WHERE cote = ?")) {
			ps.setString(1, titre);
			ps.setString(2, cote);
			return ps.executeUpdate();
		} catch (SQLException e) {
			return DBAction.codeErreur(e, "updateTitreLivre");
		} catch (RuntimeException e) {
			System.out.println("Erreur technique updateTitreLivre : " + e);
			return CodeResponse.ERREUR_TECHNIQUE;
		} finally {
			DBAction.DBClose();
		}
	}

	/**
	 * Ajoute un livre. Un emprunteur ou une date {@code null} sont enregistres comme {@code NULL}.
	 *
	 * @param l livre a ajouter
	 * @return 1 si ajoute, {@link CodeResponse#DOUBLON} si la cote existe deja,
	 *         {@link CodeResponse#CONTRAINTE_FK} si l'emprunteur n'existe pas,
	 *         autre code negatif en cas d'erreur
	 */
	public static int setLivre(Livre l) {
		if (DBAction.DBConnexion() != null) {
			return CodeResponse.ERREUR_CONNEXION;
		}
		try (PreparedStatement ps = DBAction.getCon().prepareStatement("INSERT INTO livre (cote, num, titre, datepret) VALUES (?, ?, ?, ?)")) {
			ps.setString(1, l.getCote());
			if (l.getNum() == null || l.getNum().trim().isEmpty()) {
				ps.setNull(2, Types.VARCHAR);
			} else {
				ps.setString(2, l.getNum());
			}
			ps.setString(3, l.getTitre());
			if (l.getDatepret() == null) {
				ps.setNull(4, Types.DATE);
			} else {
				ps.setDate(4, l.getDatepret());
			}
			return ps.executeUpdate();
		} catch (SQLException e) {
			return DBAction.codeErreur(e, "setLivre");
		} catch (RuntimeException e) {
			System.out.println("Erreur technique setLivre : " + e);
			return CodeResponse.ERREUR_TECHNIQUE;
		} finally {
			DBAction.DBClose();
		}
	}

	/**
	 * Retourne les livres disponibles (non empruntes).
	 *
	 * @return wrapper : code 1 et la liste si au moins un livre, 0 et liste vide sinon,
	 *         negatif et liste {@code null} en cas d'erreur
	 */
	public static LivresWrap getLivresDisponibles() {
		return getListe("SELECT * FROM livre WHERE num IS NULL", "getLivresDisponibles");
	}

	/**
	 * Retourne tous les livres.
	 *
	 * @return wrapper : code 1 et la liste si au moins un livre, 0 et liste vide sinon,
	 *         negatif et liste {@code null} en cas d'erreur
	 */
	public static LivresWrap getAllLivres() {
		return getListe("SELECT * FROM livre", "getAllLivres");
	}
}
