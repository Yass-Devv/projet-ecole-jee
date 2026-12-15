package com.s4m.jee.ecole.beans;

/**
 * Bean representant un eleve (table {@code eleve}).
 *
 * <p>Cle primaire : {@code num}. Cle etrangere : {@code no} vers {@code chambre.no}
 * (0 en Java correspond a {@code NULL} en base : eleve sans chambre).</p>
 */
public class Eleve {
	//attributs
	/** Numero identifiant de l'eleve (cle primaire). */
	private String num;
	/** Numero de la chambre occupee (0 = aucune chambre / NULL en base). */
	private int no;
	/** Nom de l'eleve. */
	private String nom;
	/** Age de l'eleve. */
	private int age;
	/** Adresse postale de l'eleve. */
	private String adresse;

	/**
	 * Construit un eleve complet.
	 *
	 * @param num     numero identifiant de l'eleve
	 * @param no      numero de chambre (0 si aucune)
	 * @param nom     nom de l'eleve
	 * @param age     age de l'eleve
	 * @param adresse adresse de l'eleve
	 */
	public Eleve(String num, int no, String nom, int age, String adresse) {
		super();
		this.num = num;
		this.no = no;
		this.nom = nom;
		this.age = age;
		this.adresse = adresse;
	}

	/** Construit un eleve vide (chaines vides, valeurs numeriques a 0). */
	public Eleve() {
		this ("",0,"",0, "");
	}

	/**
	 * Retourne le numero de l'eleve.
	 *
	 * @return le numero identifiant
	 */
	public String getNum() {
		return num;
	}

	/**
	 * Modifie le numero de l'eleve.
	 *
	 * @param num le nouveau numero identifiant
	 */
	public void setNum(String num) {
		this.num = num;
	}

	/**
	 * Retourne le numero de chambre de l'eleve.
	 *
	 * @return le numero de chambre, 0 si l'eleve n'a pas de chambre
	 */
	public int getNo() {
		return no;
	}

	/**
	 * Modifie le numero de chambre de l'eleve.
	 *
	 * @param no le nouveau numero de chambre (0 pour aucune chambre)
	 */
	public void setNo(int no) {
		this.no = no;
	}

	/**
	 * Retourne le nom de l'eleve.
	 *
	 * @return le nom
	 */
	public String getNom() {
		return nom;
	}

	/**
	 * Modifie le nom de l'eleve.
	 *
	 * @param nom le nouveau nom
	 */
	public void setNom(String nom) {
		this.nom = nom;
	}

	/**
	 * Retourne l'age de l'eleve.
	 *
	 * @return l'age
	 */
	public int getAge() {
		return age;
	}

	/**
	 * Modifie l'age de l'eleve.
	 *
	 * @param age le nouvel age
	 */
	public void setAge(int age) {
		this.age = age;
	}

	/**
	 * Retourne l'adresse de l'eleve.
	 *
	 * @return l'adresse
	 */
	public String getAdresse() {
		return adresse;
	}

	/**
	 * Modifie l'adresse de l'eleve.
	 *
	 * @param adresse la nouvelle adresse
	 */
	public void setAdresse(String adresse) {
		this.adresse = adresse;
	}

	/**
	 * Representation textuelle de l'eleve.
	 *
	 * @return tous les attributs de l'eleve
	 */
	@Override
	public String toString() {
		return "Eleve [num=" + num + ", no=" + no + ", nom=" + nom + ", age=" + age + ", adresse=" + adresse + "]";
	}

	/** Affiche l'eleve sur la sortie standard. */
	public void affiche() {
		System.out.println(this.toString());
	}

}
