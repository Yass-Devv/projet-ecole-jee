package com.s4m.jee.ecole.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.s4m.jee.ecole.beans.Chambre;
import com.s4m.jee.ecole.utils.DBAction;
import com.s4m.jee.ecole.wrappers.ChambreWrap;
import com.s4m.jee.ecole.wrappers.ChambresWrap;
import com.s4m.jee.ecole.wrappers.CodeResponse;

/**
 * Acces aux donnees de la table {@code chambre}.
 *
 * <p><b>Lectures</b> : retournent un {@link ChambreWrap} ou un {@link ChambresWrap} dont le
 * {@code codeResponse} vaut 1 (trouve), 0 (aucun resultat) ou un code negatif (erreur).</p>
 *
 * <p><b>Ecritures</b> : retournent le nombre de lignes affectees (0 si aucune ligne ne
 * correspondait) ou un code negatif : {@link CodeResponse#ERREUR_SQL},
 * {@link CodeResponse#ERREUR_CONNEXION}, {@link CodeResponse#DOUBLON},
 * {@link CodeResponse#CONTRAINTE_FK} ou {@link CodeResponse#ERREUR_TECHNIQUE}.</p>
 *
 * <p>Contraintes : {@code chambre.num} reference {@code eleve.num} ; une chambre est
 * referencee par {@code eleve.no} (suppression bloquee tant qu'un eleve y est rattache).</p>
 */
public class ChambreDao {

	/** Classe utilitaire : toutes les methodes sont statiques. */
	public ChambreDao() {
	}

	// lecture d'une ligne
	private static Chambre mapChambre(ResultSet rs) throws SQLException {
		return new Chambre(rs.getInt("no"), rs.getString("num"), rs.getDouble("prix"));
	}

	// lecture d'une seule chambre : 1 = trouvé, 0 = aucun résultat, < 0 = erreur
	private static ChambreWrap getUn(String query, String nomMethode, Object... params) {
		if (DBAction.DBConnexion() != null) {
			return new ChambreWrap(null, CodeResponse.ERREUR_CONNEXION);
		}
		try (PreparedStatement ps = DBAction.getCon().prepareStatement(query)) {
			for (int i = 0; i < params.length; i++) {
				ps.setObject(i + 1, params[i]);
			}
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return new ChambreWrap(mapChambre(rs), CodeResponse.SUCCES);
				}
				return new ChambreWrap(null, CodeResponse.AUCUN_RESULTAT);
			}
		} catch (SQLException e) {
			System.out.println("Erreur " + nomMethode + " : " + e.getMessage());
			return new ChambreWrap(null, CodeResponse.ERREUR_SQL);
		} catch (RuntimeException e) {
			System.out.println("Erreur technique " + nomMethode + " : " + e);
			return new ChambreWrap(null, CodeResponse.ERREUR_TECHNIQUE);
		} finally {
			DBAction.DBClose();
		}
	}

	// lecture d'une liste : 1 = liste non vide, 0 = liste vide, < 0 = erreur (liste null)
	private static ChambresWrap getListe(String query, String nomMethode, Object... params) {
		if (DBAction.DBConnexion() != null) {
			return new ChambresWrap(null, CodeResponse.ERREUR_CONNEXION);
		}
		try (PreparedStatement ps = DBAction.getCon().prepareStatement(query)) {
			for (int i = 0; i < params.length; i++) {
				ps.setObject(i + 1, params[i]);
			}
			List<Chambre> liste = new ArrayList<>();
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					liste.add(mapChambre(rs));
				}
			}
			return new ChambresWrap(liste, liste.isEmpty() ? CodeResponse.AUCUN_RESULTAT : CodeResponse.SUCCES);
		} catch (SQLException e) {
			System.out.println("Erreur " + nomMethode + " : " + e.getMessage());
			return new ChambresWrap(null, CodeResponse.ERREUR_SQL);
		} catch (RuntimeException e) {
			System.out.println("Erreur technique " + nomMethode + " : " + e);
			return new ChambresWrap(null, CodeResponse.ERREUR_TECHNIQUE);
		} finally {
			DBAction.DBClose();
		}
	}

	/**
	 * Recherche une chambre par son numero.
	 *
	 * @param no numero de la chambre
	 * @return wrapper : code 1 et la chambre si trouvee, 0 si inexistante, negatif en cas d'erreur
	 */
	public static ChambreWrap getChambreByNo(int no) {
		return getUn("SELECT * FROM chambre WHERE no = ?", "getChambreByNo", no);
	}

	/**
	 * Recherche la chambre occupee par un eleve.
	 *
	 * @param num numero de l'eleve occupant
	 * @return wrapper : code 1 et la chambre si trouvee, 0 si l'eleve n'occupe aucune chambre,
	 *         negatif en cas d'erreur
	 */
	public static ChambreWrap getChambreByOccupant(String num) {
		return getUn("SELECT * FROM chambre WHERE num = ?", "getChambreByOccupant", num);
	}

	/**
	 * Supprime une chambre par son numero.
	 *
	 * @param no numero de la chambre
	 * @return 1 si supprimee, 0 si inexistante, {@link CodeResponse#CONTRAINTE_FK} si un eleve
	 *         y est encore rattache ({@code eleve.no}), autre code negatif en cas d'erreur
	 */
	public static int deleteChambreByNo(int no) {
		if (DBAction.DBConnexion() != null) {
			return CodeResponse.ERREUR_CONNEXION;
		}
		try (PreparedStatement ps = DBAction.getCon().prepareStatement("DELETE FROM chambre WHERE no = ?")) {
			ps.setInt(1, no);
			return ps.executeUpdate();
		} catch (SQLException e) {
			return DBAction.codeErreur(e, "deleteChambreByNo");
		} catch (RuntimeException e) {
			System.out.println("Erreur technique deleteChambreByNo : " + e);
			return CodeResponse.ERREUR_TECHNIQUE;
		} finally {
			DBAction.DBClose();
		}
	}

	/**
	 * Change l'occupant d'une chambre.
	 *
	 * @param no  numero de la chambre
	 * @param num numero du nouvel occupant ({@code null} ou vide pour liberer la chambre)
	 * @return 1 si mise a jour, 0 si chambre inexistante, {@link CodeResponse#CONTRAINTE_FK}
	 *         si l'eleve n'existe pas, autre code negatif en cas d'erreur
	 */
	public static int updateOccupantChambre(int no, String num) {
		if (DBAction.DBConnexion() != null) {
			return CodeResponse.ERREUR_CONNEXION;
		}
		try (PreparedStatement ps = DBAction.getCon().prepareStatement("UPDATE chambre SET num = ? WHERE no = ?")) {
			if (num == null || num.trim().isEmpty()) {
				ps.setNull(1, Types.VARCHAR);
			} else {
				ps.setString(1, num);
			}
			ps.setInt(2, no);
			return ps.executeUpdate();
		} catch (SQLException e) {
			return DBAction.codeErreur(e, "updateOccupantChambre");
		} catch (RuntimeException e) {
			System.out.println("Erreur technique updateOccupantChambre : " + e);
			return CodeResponse.ERREUR_TECHNIQUE;
		} finally {
			DBAction.DBClose();
		}
	}

	/**
	 * Change le prix d'une chambre.
	 *
	 * @param no   numero de la chambre
	 * @param prix nouveau prix
	 * @return 1 si mise a jour, 0 si chambre inexistante, code negatif en cas d'erreur
	 */
	public static int updatePrixChambre(int no, double prix) {
		if (DBAction.DBConnexion() != null) {
			return CodeResponse.ERREUR_CONNEXION;
		}
		try (PreparedStatement ps = DBAction.getCon().prepareStatement("UPDATE chambre SET prix = ? WHERE no = ?")) {
			ps.setDouble(1, prix);
			ps.setInt(2, no);
			return ps.executeUpdate();
		} catch (SQLException e) {
			return DBAction.codeErreur(e, "updatePrixChambre");
		} catch (RuntimeException e) {
			System.out.println("Erreur technique updatePrixChambre : " + e);
			return CodeResponse.ERREUR_TECHNIQUE;
		} finally {
			DBAction.DBClose();
		}
	}

	/**
	 * Ajoute une chambre. Un occupant {@code null} ou vide est enregistre comme {@code NULL}.
	 *
	 * @param c chambre a ajouter
	 * @return 1 si ajoutee, {@link CodeResponse#DOUBLON} si le numero existe deja,
	 *         {@link CodeResponse#CONTRAINTE_FK} si l'occupant n'existe pas,
	 *         autre code negatif en cas d'erreur
	 */
	public static int setChambre(Chambre c) {
		if (DBAction.DBConnexion() != null) {
			return CodeResponse.ERREUR_CONNEXION;
		}
		try (PreparedStatement ps = DBAction.getCon().prepareStatement("INSERT INTO chambre (no, num, prix) VALUES (?, ?, ?)")) {
			ps.setInt(1, c.getNo());
			if (c.getNum() == null || c.getNum().trim().isEmpty()) {
				ps.setNull(2, Types.VARCHAR);
			} else {
				ps.setString(2, c.getNum());
			}
			ps.setDouble(3, c.getPrix());
			return ps.executeUpdate();
		} catch (SQLException e) {
			return DBAction.codeErreur(e, "setChambre");
		} catch (RuntimeException e) {
			System.out.println("Erreur technique setChambre : " + e);
			return CodeResponse.ERREUR_TECHNIQUE;
		} finally {
			DBAction.DBClose();
		}
	}

	/**
	 * Recherche les chambres dont le prix est strictement superieur a une valeur.
	 *
	 * @param prix prix plancher (exclu)
	 * @return wrapper : code 1 et la liste si au moins une chambre, 0 et liste vide sinon,
	 *         negatif et liste {@code null} en cas d'erreur
	 */
	public static ChambresWrap getChambresPrixSuperieur(double prix) {
		return getListe("SELECT * FROM chambre WHERE prix > ?", "getChambresPrixSuperieur", prix);
	}

	/**
	 * Retourne toutes les chambres.
	 *
	 * @return wrapper : code 1 et la liste si au moins une chambre, 0 et liste vide sinon,
	 *         negatif et liste {@code null} en cas d'erreur
	 */
	public static ChambresWrap getAllChambres() {
		return getListe("SELECT * FROM chambre", "getAllChambres");
	}

	/**
	 * Retourne les chambres libres (sans occupant).
	 *
	 * @return wrapper : code 1 et la liste si au moins une chambre libre, 0 et liste vide sinon,
	 *         negatif et liste {@code null} en cas d'erreur
	 */
	public static ChambresWrap getChambresNonOccupees() {
		return getListe("SELECT * FROM chambre WHERE num IS NULL OR num = ''", "getChambresNonOccupees");
	}
}
