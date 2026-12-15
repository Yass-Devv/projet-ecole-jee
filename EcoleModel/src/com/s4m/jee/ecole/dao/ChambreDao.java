package com.s4m.jee.ecole.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.s4m.jee.ecole.beans.Chambre;
import com.s4m.jee.ecole.utils.DBAction;
import com.s4m.jee.ecole.wrappers.CodeResponse;
import com.s4m.jee.ecole.wrappers.ChambreWrap;
import com.s4m.jee.ecole.wrappers.ChambresWrap;

public class ChambreDao {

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

	// récupérer une chambre par son no
	public static ChambreWrap getChambreByNo(int no) {
		return getUn("SELECT * FROM chambre WHERE no = ?", "getChambreByNo", no);
	}

	// récupérer la chambre occupée par un élève
	public static ChambreWrap getChambreByOccupant(String num) {
		return getUn("SELECT * FROM chambre WHERE num = ?", "getChambreByOccupant", num);
	}

	// supprimer une chambre par son no
	public static int deleteChambreByNo(int no) {
		int nb = 0;
		try {
			if (DBAction.DBConnexion() != null) {
				return -1; // serveur injoignable
			}
			Connection con = DBAction.getCon();
			PreparedStatement ps = con.prepareStatement("DELETE FROM chambre WHERE no = ?");
			ps.setInt(1, no);
			nb = ps.executeUpdate();
		} catch (SQLException e) {
			System.out.println("Erreur deleteChambreByNo : " + e.getMessage());
		} finally {
			DBAction.DBClose();
		}
		return nb;
	}

	// changer l'occupant d'une chambre
	public static int updateOccupantChambre(int no, String num) {
		int nb = 0;
		try {
			if (DBAction.DBConnexion() != null) {
				return -1; // serveur injoignable
			}
			Connection con = DBAction.getCon();
			PreparedStatement ps = con.prepareStatement("UPDATE chambre SET num = ? WHERE no = ?");
			if (num == null || num.trim().isEmpty()) {
				ps.setNull(1, Types.VARCHAR);
			} else {
				ps.setString(1, num);
			}
			ps.setInt(2, no);
			nb = ps.executeUpdate();
		} catch (SQLException e) {
			System.out.println("Erreur updateOccupantChambre : " + e.getMessage());
		} finally {
			DBAction.DBClose();
		}
		return nb;
	}

	// changer le prix d'une chambre
	public static int updatePrixChambre(int no, double prix) {
		int nb = 0;
		try {
			if (DBAction.DBConnexion() != null) {
				return -1; // serveur injoignable
			}
			Connection con = DBAction.getCon();
			PreparedStatement ps = con.prepareStatement("UPDATE chambre SET prix = ? WHERE no = ?");
			ps.setDouble(1, prix);
			ps.setInt(2, no);
			nb = ps.executeUpdate();
		} catch (SQLException e) {
			System.out.println("Erreur updatePrixChambre : " + e.getMessage());
		} finally {
			DBAction.DBClose();
		}
		return nb;
	}

	// ajouter une chambre
	public static int setChambre(Chambre c) {
		int nb = 0;
		try {
			if (DBAction.DBConnexion() != null) {
				return -1; // serveur injoignable
			}
			Connection con = DBAction.getCon();
			PreparedStatement ps = con.prepareStatement("INSERT INTO chambre (no, num, prix) VALUES (?, ?, ?)");
			ps.setInt(1, c.getNo());
			if (c.getNum() == null || c.getNum().trim().isEmpty()) {
				ps.setNull(2, Types.VARCHAR);
			} else {
				ps.setString(2, c.getNum());
			}
			ps.setDouble(3, c.getPrix());
			nb = ps.executeUpdate();
		} catch (SQLException e) {
			if (e.getErrorCode() == 1062) {
				nb = -2; // doublon
			} else {
				System.out.println("Erreur setChambre : " + e.getMessage());
			}
		} finally {
			DBAction.DBClose();
		}
		return nb;
	}

	// récupérer les chambres dont le prix est supérieur à une valeur
	public static ChambresWrap getChambresPrixSuperieur(double prix) {
		return getListe("SELECT * FROM chambre WHERE prix > ?", "getChambresPrixSuperieur", prix);
	}

	// récupérer toutes les chambres
	public static ChambresWrap getAllChambres() {
		return getListe("SELECT * FROM chambre", "getAllChambres");
	}

	// récupérer les chambres non occupées
	public static ChambresWrap getChambresNonOccupees() {
		return getListe("SELECT * FROM chambre WHERE num IS NULL OR num = ''", "getChambresNonOccupees");
	}
}
