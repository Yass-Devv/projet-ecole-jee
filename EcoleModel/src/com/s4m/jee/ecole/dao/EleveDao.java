package com.s4m.jee.ecole.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;

import com.s4m.jee.ecole.beans.Eleve;
import com.s4m.jee.ecole.utils.DBAction;

public class EleveDao {

    // lecture d'une ligne
    private static Eleve mapEleve(ResultSet rs) throws SQLException {
        return new Eleve(rs.getString("num"), rs.getInt("no"), rs.getString("nom"), rs.getInt("age"), rs.getString("adresse"));
    }

    // récupérer un élève par son numéro
    public static Eleve getEleveByNum(String num) {
        Eleve e = null;
        try {
            DBAction.DBConnexion();
            Connection con = DBAction.getCon();
            PreparedStatement ps = con.prepareStatement("SELECT * FROM eleve WHERE num = ?");
            ps.setString(1, num);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                e = mapEleve(rs);
            }
        } catch (SQLException ex) {
            System.out.println("Erreur getEleveByNum : " + ex.getMessage());
        } finally {
            DBAction.DBClose();
        }
        return e;
    }

    // récupérer un élève par son nom
    public static Eleve getEleveByNom(String nom) {
        Eleve e = null;
        try {
            DBAction.DBConnexion();
            Connection con = DBAction.getCon();
            PreparedStatement ps = con.prepareStatement("SELECT * FROM eleve WHERE nom = ?");
            ps.setString(1, nom);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                e = mapEleve(rs);
            }
        } catch (SQLException ex) {
            System.out.println("Erreur getEleveByNom : " + ex.getMessage());
        } finally {
            DBAction.DBClose();
        }
        return e;
    }

    // récupérer l'élève logé dans une chambre
    public static Eleve getEleveByChambre(int no) {
        Eleve e = null;
        try {
            DBAction.DBConnexion();
            Connection con = DBAction.getCon();
            PreparedStatement ps = con.prepareStatement("SELECT * FROM eleve WHERE no = ?");
            ps.setInt(1, no);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                e = mapEleve(rs);
            }
        } catch (SQLException ex) {
            System.out.println("Erreur getEleveByChambre : " + ex.getMessage());
        } finally {
            DBAction.DBClose();
        }
        return e;
    }

    // supprimer un élève par son numéro
    public static int deleteEleveByNum(String num) {
        int nb = 0;
        try {
            DBAction.DBConnexion();
            Connection con = DBAction.getCon();
            PreparedStatement ps = con.prepareStatement("DELETE FROM eleve WHERE num = ?");
            ps.setString(1, num);
            nb = ps.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("Erreur deleteEleveByNum : " + ex.getMessage());
        } finally {
            DBAction.DBClose();
        }
        return nb;
    }

    // mettre à jour l'adresse d'un élève
    public static int updateAdresseEleve(String num, String adresse) {
        int nb = 0;
        try {
            DBAction.DBConnexion();
            Connection con = DBAction.getCon();
            PreparedStatement ps = con.prepareStatement("UPDATE eleve SET adresse = ? WHERE num = ?");
            ps.setString(1, adresse);
            ps.setString(2, num);
            nb = ps.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("Erreur updateAdresseEleve : " + ex.getMessage());
        } finally {
            DBAction.DBClose();
        }
        return nb;
    }

    // changer le numéro d'un élève
    public static int updateNumEleve(String oldNum, String newNum) {
        int nb = 0;
        try {
            DBAction.DBConnexion();
            Connection con = DBAction.getCon();
            PreparedStatement ps = con.prepareStatement("UPDATE eleve SET num = ? WHERE num = ?");
            ps.setString(1, newNum);
            ps.setString(2, oldNum);
            nb = ps.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("Erreur updateNumEleve : " + ex.getMessage());
        } finally {
            DBAction.DBClose();
        }
        return nb;
    }

    // ajouter un élève
    public static int setEleve(Eleve e) {
        int nb = 0;
        try {
            DBAction.DBConnexion();
            Connection con = DBAction.getCon();
            PreparedStatement ps = con.prepareStatement("INSERT INTO eleve (num, no, nom, age, adresse) VALUES (?, ?, ?, ?, ?)");
            ps.setString(1, e.getNum());
            if (e.getNo() <= 0) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, e.getNo());
            }
            ps.setString(3, e.getNom());
            ps.setInt(4, e.getAge());
            ps.setString(5, e.getAdresse());
            nb = ps.executeUpdate();
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                nb = -2; // doublon
            } else {
                System.out.println("Erreur setEleve : " + ex.getMessage());
            }
        } finally {
            DBAction.DBClose();
        }
        return nb;
    }

    // récupérer les élèves ayant un âge donné
    public static ArrayList<Eleve> getElevesByAge(int age) {
        ArrayList<Eleve> liste = new ArrayList<>();
        try {
            DBAction.DBConnexion();
            Connection con = DBAction.getCon();
            PreparedStatement ps = con.prepareStatement("SELECT * FROM eleve WHERE age = ?");
            ps.setInt(1, age);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                liste.add(mapEleve(rs));
            }
        } catch (SQLException ex) {
            System.out.println("Erreur getElevesByAge : " + ex.getMessage());
        } finally {
            DBAction.DBClose();
        }
        return liste;
    }

    // récupérer tous les élèves
    public static ArrayList<Eleve> getAllEleves() {
        ArrayList<Eleve> liste = new ArrayList<>();
        try {
            DBAction.DBConnexion();
            Connection con = DBAction.getCon();
            PreparedStatement ps = con.prepareStatement("SELECT * FROM eleve");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                liste.add(mapEleve(rs));
            }
        } catch (SQLException ex) {
            System.out.println("Erreur getAllEleves : " + ex.getMessage());
        } finally {
            DBAction.DBClose();
        }
        return liste;
    }

	public static int addEleve(Eleve elnew) {
		// TODO Auto-generated method stub
		return 0;
	}
}
