package com.s4m.jee.ecole.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.s4m.jee.ecole.beans.Inscrit;
import com.s4m.jee.ecole.utils.DBAction;
import com.s4m.jee.ecole.wrappers.CodeResponse;
import com.s4m.jee.ecole.wrappers.InscritWrap;
import com.s4m.jee.ecole.wrappers.InscritsWrap;

/**
 * Acces aux donnees de la table {@code inscrit} (inscriptions des eleves aux UV).
 *
 * <p><b>Lectures</b> : retournent un {@link InscritWrap} ou un {@link InscritsWrap} dont le
 * {@code codeResponse} vaut 1 (trouve), 0 (aucun resultat) ou un code negatif (erreur).</p>
 *
 * <p><b>Ecritures</b> : retournent le nombre de lignes affectees (0 si aucune ligne ne
 * correspondait) ou un code negatif : {@link CodeResponse#ERREUR_SQL},
 * {@link CodeResponse#ERREUR_CONNEXION}, {@link CodeResponse#DOUBLON},
 * {@link CodeResponse#CONTRAINTE_FK} ou {@link CodeResponse#ERREUR_TECHNIQUE}.</p>
 *
 * <p>Contraintes : {@code inscrit.code} reference {@code uv.code} et {@code inscrit.num}
 * reference {@code eleve.num}.</p>
 */
public class InscritDao {

	/** Classe utilitaire : toutes les methodes sont statiques. */
	public InscritDao() {
	}

	// lecture d'une ligne
	private static Inscrit mapInscrit(ResultSet rs) throws SQLException {
		Double note = rs.getDouble("note");
		if (rs.wasNull()) {
			note = null;
		}
		return new Inscrit(rs.getString("code"), rs.getString("num"), note);
	}

	// lecture d'une seule inscription : 1 = trouvé, 0 = aucun résultat, < 0 = erreur
	private static InscritWrap getUn(String query, String nomMethode, Object... params) {
		if (DBAction.DBConnexion() != null) {
			return new InscritWrap(null, CodeResponse.ERREUR_CONNEXION);
		}
		try (PreparedStatement ps = DBAction.getCon().prepareStatement(query)) {
			for (int i = 0; i < params.length; i++) {
				ps.setObject(i + 1, params[i]);
			}
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return new InscritWrap(mapInscrit(rs), CodeResponse.SUCCES);
				}
				return new InscritWrap(null, CodeResponse.AUCUN_RESULTAT);
			}
		} catch (SQLException e) {
			System.out.println("Erreur " + nomMethode + " : " + e.getMessage());
			return new InscritWrap(null, CodeResponse.ERREUR_SQL);
		} catch (RuntimeException e) {
			System.out.println("Erreur technique " + nomMethode + " : " + e);
			return new InscritWrap(null, CodeResponse.ERREUR_TECHNIQUE);
		} finally {
			DBAction.DBClose();
		}
	}

	// lecture d'une liste : 1 = liste non vide, 0 = liste vide, < 0 = erreur (liste null)
	private static InscritsWrap getListe(String query, String nomMethode, Object... params) {
		if (DBAction.DBConnexion() != null) {
			return new InscritsWrap(null, CodeResponse.ERREUR_CONNEXION);
		}
		try (PreparedStatement ps = DBAction.getCon().prepareStatement(query)) {
			for (int i = 0; i < params.length; i++) {
				ps.setObject(i + 1, params[i]);
			}
			List<Inscrit> liste = new ArrayList<>();
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					liste.add(mapInscrit(rs));
				}
			}
			return new InscritsWrap(liste, liste.isEmpty() ? CodeResponse.AUCUN_RESULTAT : CodeResponse.SUCCES);
		} catch (SQLException e) {
			System.out.println("Erreur " + nomMethode + " : " + e.getMessage());
			return new InscritsWrap(null, CodeResponse.ERREUR_SQL);
		} catch (RuntimeException e) {
			System.out.println("Erreur technique " + nomMethode + " : " + e);
			return new InscritsWrap(null, CodeResponse.ERREUR_TECHNIQUE);
		} finally {
			DBAction.DBClose();
		}
	}

	/**
	 * Recherche une inscription par sa cle (UV, eleve).
	 *
	 * @param code code de l'UV
	 * @param num  numero de l'eleve
	 * @return wrapper : code 1 et l'inscription si trouvee, 0 si inexistante,
	 *         negatif en cas d'erreur
	 */
	public static InscritWrap getInscrit(String code, String num) {
		return getUn("SELECT * FROM inscrit WHERE code = ? AND num = ?", "getInscrit", code, num);
	}

	/**
	 * Retourne les inscriptions d'un eleve.
	 *
	 * @param num numero de l'eleve
	 * @return wrapper : code 1 et la liste si au moins une inscription, 0 et liste vide sinon,
	 *         negatif et liste {@code null} en cas d'erreur
	 */
	public static InscritsWrap getInscritsByEleve(String num) {
		return getListe("SELECT * FROM inscrit WHERE num = ?", "getInscritsByEleve", num);
	}

	/**
	 * Retourne les inscriptions a une UV.
	 *
	 * @param code code de l'UV
	 * @return wrapper : code 1 et la liste si au moins une inscription, 0 et liste vide sinon,
	 *         negatif et liste {@code null} en cas d'erreur
	 */
	public static InscritsWrap getInscritsByUv(String code) {
		return getListe("SELECT * FROM inscrit WHERE code = ?", "getInscritsByUv", code);
	}

	/**
	 * Supprime une inscription.
	 *
	 * @param code code de l'UV
	 * @param num  numero de l'eleve
	 * @return 1 si supprimee, 0 si inexistante, code negatif en cas d'erreur
	 */
	public static int deleteInscrit(String code, String num) {
		if (DBAction.DBConnexion() != null) {
			return CodeResponse.ERREUR_CONNEXION;
		}
		try (PreparedStatement ps = DBAction.getCon().prepareStatement("DELETE FROM inscrit WHERE code = ? AND num = ?")) {
			ps.setString(1, code);
			ps.setString(2, num);
			return ps.executeUpdate();
		} catch (SQLException e) {
			return DBAction.codeErreur(e, "deleteInscrit");
		} catch (RuntimeException e) {
			System.out.println("Erreur technique deleteInscrit : " + e);
			return CodeResponse.ERREUR_TECHNIQUE;
		} finally {
			DBAction.DBClose();
		}
	}

	/**
	 * Change la note d'une inscription.
	 *
	 * @param code code de l'UV
	 * @param num  numero de l'eleve
	 * @param note nouvelle note ({@code null} pour effacer la note)
	 * @return 1 si mise a jour, 0 si inscription inexistante, code negatif en cas d'erreur
	 */
	public static int updateNoteInscrit(String code, String num, Double note) {
		if (DBAction.DBConnexion() != null) {
			return CodeResponse.ERREUR_CONNEXION;
		}
		try (PreparedStatement ps = DBAction.getCon().prepareStatement("UPDATE inscrit SET note = ? WHERE code = ? AND num = ?")) {
			if (note == null) {
				ps.setNull(1, Types.FLOAT);
			} else {
				ps.setDouble(1, note);
			}
			ps.setString(2, code);
			ps.setString(3, num);
			return ps.executeUpdate();
		} catch (SQLException e) {
			return DBAction.codeErreur(e, "updateNoteInscrit");
		} catch (RuntimeException e) {
			System.out.println("Erreur technique updateNoteInscrit : " + e);
			return CodeResponse.ERREUR_TECHNIQUE;
		} finally {
			DBAction.DBClose();
		}
	}

	/**
	 * Ajoute une inscription. Une note {@code null} est enregistree comme {@code NULL}.
	 *
	 * @param i inscription a ajouter
	 * @return 1 si ajoutee, {@link CodeResponse#DOUBLON} si l'eleve est deja inscrit a cette UV,
	 *         {@link CodeResponse#CONTRAINTE_FK} si l'UV ou l'eleve n'existe pas,
	 *         autre code negatif en cas d'erreur
	 */
	public static int setInscrit(Inscrit i) {
		if (DBAction.DBConnexion() != null) {
			return CodeResponse.ERREUR_CONNEXION;
		}
		try (PreparedStatement ps = DBAction.getCon().prepareStatement("INSERT INTO inscrit (code, num, note) VALUES (?, ?, ?)")) {
			ps.setString(1, i.getCode());
			ps.setString(2, i.getNum());
			if (i.getNote() == null) {
				ps.setNull(3, Types.FLOAT);
			} else {
				ps.setDouble(3, i.getNote());
			}
			return ps.executeUpdate();
		} catch (SQLException e) {
			return DBAction.codeErreur(e, "setInscrit");
		} catch (RuntimeException e) {
			System.out.println("Erreur technique setInscrit : " + e);
			return CodeResponse.ERREUR_TECHNIQUE;
		} finally {
			DBAction.DBClose();
		}
	}

	/**
	 * Retourne toutes les inscriptions.
	 *
	 * @return wrapper : code 1 et la liste si au moins une inscription, 0 et liste vide sinon,
	 *         negatif et liste {@code null} en cas d'erreur
	 */
	public static InscritsWrap getAllInscrits() {
		return getListe("SELECT * FROM inscrit", "getAllInscrits");
	}
}
