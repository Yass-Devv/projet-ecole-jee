package com.s4m.jee.ecole.wrappers;

/**
 * Convention des codes de retour utilises par la couche DAO de l'application Ecole.
 *
 * <p>Ces codes sont utilises de deux manieres :</p>
 * <ul>
 *   <li><b>Methodes de lecture</b> ({@code get...}) : le code est porte par l'attribut
 *       {@code codeResponse} du Wrapper retourne ({@link EleveWrap}, {@link ElevesWrap}, ...).
 *       Il vaut {@link #SUCCES}, {@link #AUCUN_RESULTAT} ou un code d'erreur negatif ;
 *       en cas d'erreur, l'objet (ou la liste) du Wrapper est {@code null}.</li>
 *   <li><b>Methodes d'ecriture</b> ({@code set...}, {@code update...}, {@code delete...}) :
 *       elles retournent un {@code int}. Une valeur positive ou nulle est le nombre de lignes
 *       affectees (0 = aucune ligne ne correspondait) ; une valeur negative est l'un des codes
 *       d'erreur ci-dessous.</li>
 * </ul>
 *
 * <table border="1">
 *   <caption>Recapitulatif des codes</caption>
 *   <tr><th>Code</th><th>Constante</th><th>Signification</th></tr>
 *   <tr><td>1</td><td>{@link #SUCCES}</td><td>objet(s) retrouve(s)</td></tr>
 *   <tr><td>0</td><td>{@link #AUCUN_RESULTAT}</td><td>aucun resultat en base</td></tr>
 *   <tr><td>-1</td><td>{@link #ERREUR_SQL}</td><td>erreur SQL generique</td></tr>
 *   <tr><td>-2</td><td>{@link #ERREUR_CONNEXION}</td><td>serveur MySQL injoignable</td></tr>
 *   <tr><td>-3</td><td>{@link #DOUBLON}</td><td>cle primaire deja existante (MySQL 1062)</td></tr>
 *   <tr><td>-4</td><td>{@link #CONTRAINTE_FK}</td><td>violation de cle etrangere (MySQL 1451 / 1452)</td></tr>
 *   <tr><td>-5</td><td>{@link #ERREUR_TECHNIQUE}</td><td>erreur Java inattendue</td></tr>
 *   <tr><td>-6</td><td>{@link #COMPLET}</td><td>plus de place (chambre ou UV)</td></tr>
 *   <tr><td>-7</td><td>{@link #CONFLIT}</td><td>livre deja emprunte ou eleve deja loge</td></tr>
 * </table>
 *
 * @author Ecole
 */
public final class CodeResponse {

	/** Lecture : objet(s) retrouve(s) avec succes. */
	public static final int SUCCES = 1;

	/** Lecture : aucun resultat en base (objet {@code null} ou liste vide). */
	public static final int AUCUN_RESULTAT = 0;

	/** Erreur SQL generique (requete invalide, valeur hors limites, ...). */
	public static final int ERREUR_SQL = -1;

	/** Connexion impossible au serveur MySQL (serveur arrete, pilote JDBC absent, ...). */
	public static final int ERREUR_CONNEXION = -2;

	/** Insertion ou mise a jour refusee : la cle primaire existe deja (code MySQL 1062). */
	public static final int DOUBLON = -3;

	/**
	 * Violation d'une contrainte de cle etrangere : suppression d'une ligne encore referencee
	 * (code MySQL 1451) ou insertion / mise a jour vers une ligne inexistante (code MySQL 1452).
	 */
	public static final int CONTRAINTE_FK = -4;

	/** Erreur technique Java inattendue (autre exception que {@link java.sql.SQLException}). */
	public static final int ERREUR_TECHNIQUE = -5;

	/** Regle de gestion : la capacite de la chambre ou de l'UV est atteinte. */
	public static final int COMPLET = -6;

	/** Regle de gestion : le livre est deja emprunte, ou l'eleve loge deja dans une autre chambre. */
	public static final int CONFLIT = -7;

	/** Classe de constantes : non instanciable. */
	private CodeResponse() {
	}
}
