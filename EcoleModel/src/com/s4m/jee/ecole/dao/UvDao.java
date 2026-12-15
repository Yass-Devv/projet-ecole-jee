package com.s4m.jee.ecole.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.s4m.jee.ecole.beans.Uv;
import com.s4m.jee.ecole.utils.DBAction;
import com.s4m.jee.ecole.wrappers.CodeResponse;
import com.s4m.jee.ecole.wrappers.UvWrap;
import com.s4m.jee.ecole.wrappers.UvsWrap;

/**
 * Acces aux donnees de la table {@code uv}.
 *
 * <p><b>Lectures</b> : retournent un {@link UvWrap} ou un {@link UvsWrap} dont le
 * {@code codeResponse} vaut 1 (trouve), 0 (aucun resultat) ou un code negatif (erreur).</p>
 *
 * <p><b>Ecritures</b> : retournent le nombre de lignes affectees (0 si aucune ligne ne
 * correspondait) ou un code negatif : {@link CodeResponse#ERREUR_SQL},
 * {@link CodeResponse#ERREUR_CONNEXION}, {@link CodeResponse#DOUBLON},
 * {@link CodeResponse#CONTRAINTE_FK} ou {@link CodeResponse#ERREUR_TECHNIQUE}.</p>
 *
 * <p>Contrainte : une UV est referencee par {@code inscrit.code} (suppression bloquee tant
 * qu'un eleve y est inscrit).</p>
 */
public class UvDao {

	/** Classe utilitaire : toutes les methodes sont statiques. */
	public UvDao() {
	}

	// lecture d'une ligne
	private static Uv mapUv(ResultSet rs) throws SQLException {
		return new Uv(rs.getString("code"), rs.getInt("nbh"), rs.getString("coord"));
	}

	// lecture d'une seule UV : 1 = trouvé, 0 = aucun résultat, < 0 = erreur
	private static UvWrap getUn(String query, String nomMethode, Object... params) {
		if (DBAction.DBConnexion() != null) {
			return new UvWrap(null, CodeResponse.ERREUR_CONNEXION);
		}
		try (PreparedStatement ps = DBAction.getCon().prepareStatement(query)) {
			for (int i = 0; i < params.length; i++) {
				ps.setObject(i + 1, params[i]);
			}
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return new UvWrap(mapUv(rs), CodeResponse.SUCCES);
				}
				return new UvWrap(null, CodeResponse.AUCUN_RESULTAT);
			}
		} catch (SQLException e) {
			System.out.println("Erreur " + nomMethode + " : " + e.getMessage());
			return new UvWrap(null, CodeResponse.ERREUR_SQL);
		} catch (RuntimeException e) {
			System.out.println("Erreur technique " + nomMethode + " : " + e);
			return new UvWrap(null, CodeResponse.ERREUR_TECHNIQUE);
		} finally {
			DBAction.DBClose();
		}
	}

	// lecture d'une liste : 1 = liste non vide, 0 = liste vide, < 0 = erreur (liste null)
	private static UvsWrap getListe(String query, String nomMethode, Object... params) {
		if (DBAction.DBConnexion() != null) {
			return new UvsWrap(null, CodeResponse.ERREUR_CONNEXION);
		}
		try (PreparedStatement ps = DBAction.getCon().prepareStatement(query)) {
			for (int i = 0; i < params.length; i++) {
				ps.setObject(i + 1, params[i]);
			}
			List<Uv> liste = new ArrayList<>();
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					liste.add(mapUv(rs));
				}
			}
			return new UvsWrap(liste, liste.isEmpty() ? CodeResponse.AUCUN_RESULTAT : CodeResponse.SUCCES);
		} catch (SQLException e) {
			System.out.println("Erreur " + nomMethode + " : " + e.getMessage());
			return new UvsWrap(null, CodeResponse.ERREUR_SQL);
		} catch (RuntimeException e) {
			System.out.println("Erreur technique " + nomMethode + " : " + e);
			return new UvsWrap(null, CodeResponse.ERREUR_TECHNIQUE);
		} finally {
			DBAction.DBClose();
		}
	}

	/**
	 * Recherche une UV par son code.
	 *
	 * @param code code de l'UV
	 * @return wrapper : code 1 et l'UV si trouvee, 0 si inexistante, negatif en cas d'erreur
	 */
	public static UvWrap getUvByCode(String code) {
		return getUn("SELECT * FROM uv WHERE code = ?", "getUvByCode", code);
	}

	/**
	 * Recherche les UV d'un coordinateur.
	 *
	 * @param coord nom exact du coordinateur
	 * @return wrapper : code 1 et la liste si au moins une UV, 0 et liste vide sinon,
	 *         negatif et liste {@code null} en cas d'erreur
	 */
	public static UvsWrap getUvsByCoord(String coord) {
		return getListe("SELECT * FROM uv WHERE coord = ?", "getUvsByCoord", coord);
	}

	/**
	 * Supprime une UV par son code.
	 *
	 * @param code code de l'UV
	 * @return 1 si supprimee, 0 si inexistante, {@link CodeResponse#CONTRAINTE_FK} si des
	 *         eleves y sont encore inscrits, autre code negatif en cas d'erreur
	 */
	public static int deleteUvByCode(String code) {
		if (DBAction.DBConnexion() != null) {
			return CodeResponse.ERREUR_CONNEXION;
		}
		try (PreparedStatement ps = DBAction.getCon().prepareStatement("DELETE FROM uv WHERE code = ?")) {
			ps.setString(1, code);
			return ps.executeUpdate();
		} catch (SQLException e) {
			return DBAction.codeErreur(e, "deleteUvByCode");
		} catch (RuntimeException e) {
			System.out.println("Erreur technique deleteUvByCode : " + e);
			return CodeResponse.ERREUR_TECHNIQUE;
		} finally {
			DBAction.DBClose();
		}
	}

	/**
	 * Change le nombre d'heures d'une UV.
	 *
	 * @param code code de l'UV
	 * @param nbh  nouveau nombre d'heures (0 a 127, colonne TINYINT)
	 * @return 1 si mise a jour, 0 si UV inexistante, {@link CodeResponse#ERREUR_SQL} si la
	 *         valeur est hors limites, autre code negatif en cas d'erreur
	 */
	public static int updateNbhUv(String code, int nbh) {
		if (DBAction.DBConnexion() != null) {
			return CodeResponse.ERREUR_CONNEXION;
		}
		try (PreparedStatement ps = DBAction.getCon().prepareStatement("UPDATE uv SET nbh = ? WHERE code = ?")) {
			ps.setInt(1, nbh);
			ps.setString(2, code);
			return ps.executeUpdate();
		} catch (SQLException e) {
			return DBAction.codeErreur(e, "updateNbhUv");
		} catch (RuntimeException e) {
			System.out.println("Erreur technique updateNbhUv : " + e);
			return CodeResponse.ERREUR_TECHNIQUE;
		} finally {
			DBAction.DBClose();
		}
	}

	/**
	 * Change le coordinateur d'une UV.
	 *
	 * @param code  code de l'UV
	 * @param coord nouveau coordinateur ({@code null} ou vide pour aucun)
	 * @return 1 si mise a jour, 0 si UV inexistante, code negatif en cas d'erreur
	 */
	public static int updateCoordUv(String code, String coord) {
		if (DBAction.DBConnexion() != null) {
			return CodeResponse.ERREUR_CONNEXION;
		}
		try (PreparedStatement ps = DBAction.getCon().prepareStatement("UPDATE uv SET coord = ? WHERE code = ?")) {
			if (coord == null || coord.trim().isEmpty()) {
				ps.setNull(1, Types.VARCHAR);
			} else {
				ps.setString(1, coord);
			}
			ps.setString(2, code);
			return ps.executeUpdate();
		} catch (SQLException e) {
			return DBAction.codeErreur(e, "updateCoordUv");
		} catch (RuntimeException e) {
			System.out.println("Erreur technique updateCoordUv : " + e);
			return CodeResponse.ERREUR_TECHNIQUE;
		} finally {
			DBAction.DBClose();
		}
	}

	/**
	 * Ajoute une UV. Un coordinateur {@code null} ou vide est enregistre comme {@code NULL}.
	 *
	 * @param u UV a ajouter
	 * @return 1 si ajoutee, {@link CodeResponse#DOUBLON} si le code existe deja,
	 *         {@link CodeResponse#ERREUR_SQL} si une valeur est invalide (ex. nbh hors limites),
	 *         autre code negatif en cas d'erreur
	 */
	public static int setUv(Uv u) {
		if (DBAction.DBConnexion() != null) {
			return CodeResponse.ERREUR_CONNEXION;
		}
		try (PreparedStatement ps = DBAction.getCon().prepareStatement("INSERT INTO uv (code, nbh, coord) VALUES (?, ?, ?)")) {
			ps.setString(1, u.getCode());
			ps.setInt(2, u.getNbh());
			if (u.getCoord() == null || u.getCoord().trim().isEmpty()) {
				ps.setNull(3, Types.VARCHAR);
			} else {
				ps.setString(3, u.getCoord());
			}
			return ps.executeUpdate();
		} catch (SQLException e) {
			return DBAction.codeErreur(e, "setUv");
		} catch (RuntimeException e) {
			System.out.println("Erreur technique setUv : " + e);
			return CodeResponse.ERREUR_TECHNIQUE;
		} finally {
			DBAction.DBClose();
		}
	}

	/**
	 * Retourne toutes les UV.
	 *
	 * @return wrapper : code 1 et la liste si au moins une UV, 0 et liste vide sinon,
	 *         negatif et liste {@code null} en cas d'erreur
	 */
	public static UvsWrap getAllUvs() {
		return getListe("SELECT * FROM uv", "getAllUvs");
	}
}
