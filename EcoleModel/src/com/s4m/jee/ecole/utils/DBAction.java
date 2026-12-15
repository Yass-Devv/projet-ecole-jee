package com.s4m.jee.ecole.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.s4m.jee.ecole.wrappers.CodeResponse;

/**
 * Classe utilitaire de gestion de la connexion JDBC a la base MySQL {@code ecole} (MAMP).
 *
 * <p>Parametres de connexion : {@code jdbc:mysql://localhost:8889/ecole}, utilisateur
 * {@code root}, mot de passe {@code root}.</p>
 *
 * <p>Utilisation type dans un DAO :</p>
 * <pre>
 * if (DBAction.DBConnexion() != null) {
 *     return CodeResponse.ERREUR_CONNEXION;   // serveur injoignable
 * }
 * try (PreparedStatement ps = DBAction.getCon().prepareStatement(sql)) {
 *     ...
 * } catch (SQLException e) {
 *     return DBAction.codeErreur(e, "nomMethode");
 * } finally {
 *     DBAction.DBClose();
 * }
 * </pre>
 *
 * @author Taha RIDENE
 */
public class DBAction {

	/** Code d'erreur MySQL : entree en double pour une cle primaire ou unique. */
	public static final int MYSQL_DOUBLON = 1062;

	/** Code d'erreur MySQL : suppression / modification d'une ligne parente encore referencee. */
	public static final int MYSQL_FK_PARENT = 1451;

	/** Code d'erreur MySQL : ajout / modification d'une ligne enfant vers un parent inexistant. */
	public static final int MYSQL_FK_ENFANT = 1452;

	private static final String dbPath = "jdbc:mysql://localhost:8889/ecole?useUnicode=true&characterEncoding=UTF-8";
	private static final String user = "root";
	private static final String password = "root";
	private static Connection con = null;
	private static Statement stm = null;
	private static ResultSet res = null;
	private static int erreur;

	/** Classe utilitaire : toutes les methodes sont statiques. */
	public DBAction() {
	}

	/**
	 * Ouvre la connexion a la base MAMP.
	 *
	 * @return {@code null} si la connexion est etablie, sinon l'exception rencontree.
	 *         Dans ce dernier cas {@code con} et {@code stm} sont remis a {@code null} :
	 *         les DAO doivent tester ce retour avant d'utiliser {@link #getCon()}.
	 */
	public static Exception DBConnexion() {
		try {
			Class.forName("com.mysql.jdbc.Driver");
			con = DriverManager.getConnection(dbPath, user, password);
			stm = con.createStatement();
			erreur = 0;
			return null;
		} catch (Exception e) {
			System.out.println("ERROR in Connexion to " + dbPath + " :" + e.getMessage());
			// on ne garde pas une ancienne connexion fermee / invalide
			DBClose();
			erreur = -1;
			return e;
		}
	}

	/**
	 * Ferme proprement le statement et la connexion, sans {@link NullPointerException}
	 * si la connexion n'a pas pu etre ouverte.
	 *
	 * @return 0 si la derniere connexion avait reussi, -1 sinon
	 */
	public static int DBClose() {
		try {
			if (stm != null) {
				stm.close();
			}
			if (con != null) {
				con.close();
			}
		} catch (Exception e) {
			System.out.println("ERROR in Connexion closure to " + dbPath + " : " + e.getMessage());
		} finally {
			stm = null;
			con = null;
		}

		return erreur;
	}

	/**
	 * Traduit une {@link SQLException} MySQL en code de retour {@link CodeResponse}.
	 *
	 * @param e          l'exception levee par le pilote JDBC
	 * @param nomMethode nom de la methode DAO appelante (pour la trace console)
	 * @return {@link CodeResponse#DOUBLON} (code MySQL 1062),
	 *         {@link CodeResponse#CONTRAINTE_FK} (codes MySQL 1451 et 1452)
	 *         ou {@link CodeResponse#ERREUR_SQL} pour toute autre erreur
	 */
	public static int codeErreur(SQLException e, String nomMethode) {
		switch (e.getErrorCode()) {
		case MYSQL_DOUBLON:
			return CodeResponse.DOUBLON;
		case MYSQL_FK_PARENT:
		case MYSQL_FK_ENFANT:
			return CodeResponse.CONTRAINTE_FK;
		default:
			System.out.println("Erreur " + nomMethode + " : " + e.getMessage());
			return CodeResponse.ERREUR_SQL;
		}
	}

	/**
	 * Retourne la connexion courante.
	 *
	 * @return la connexion ouverte par {@link #DBConnexion()}, ou {@code null} si aucune
	 */
	public static Connection getCon() {
		return con;
	}

	/**
	 * Remplace la connexion courante.
	 *
	 * @param con la nouvelle connexion
	 */
	public static void setCon(Connection con) {
		DBAction.con = con;
	}

	/**
	 * Retourne le statement courant.
	 *
	 * @return le statement cree a l'ouverture de la connexion, ou {@code null} si aucun
	 */
	public static Statement getStm() {
		return stm;
	}

	/**
	 * Remplace le statement courant.
	 *
	 * @param stm le nouveau statement
	 */
	public static void setStm(Statement stm) {
		DBAction.stm = stm;
	}

	/**
	 * Retourne le dernier ResultSet memorise.
	 *
	 * @return le ResultSet memorise, ou {@code null}
	 */
	public static ResultSet getRes() {
		return res;
	}

	/**
	 * Memorise un ResultSet.
	 *
	 * @param res le ResultSet a memoriser
	 */
	public static void setRes(ResultSet res) {
		DBAction.res = res;
	}
}
