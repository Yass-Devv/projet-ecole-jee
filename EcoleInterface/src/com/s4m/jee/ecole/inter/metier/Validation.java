package com.s4m.jee.ecole.inter.metier;

/**
 * Regles de validation des saisies des formulaires (aucun acces a la base de donnees).
 *
 * <p>Toutes les methodes sont tolerantes : elles ne levent jamais d'exception
 * (valeur {@code null}, chaine vide ou non numerique acceptees en entree).</p>
 */
public final class Validation {

	/** Age minimal accepte pour un eleve. */
	public static final int AGE_MIN = 1;
	/** Age maximal accepte pour un eleve (colonne TINYINT). */
	public static final int AGE_MAX = 127;
	/** Nombre d'heures minimal d'une UV. */
	public static final int NBH_MIN = 1;
	/** Nombre d'heures maximal d'une UV (colonne TINYINT). */
	public static final int NBH_MAX = 127;
	/** Note minimale. */
	public static final double NOTE_MIN = 0.0;
	/** Note maximale. */
	public static final double NOTE_MAX = 20.0;
	/** Prix maximal raisonnable d'une chambre. */
	public static final double PRIX_MAX = 100_000.0;
	/** Longueur maximale des identifiants (num, cote, code : VARCHAR(100)). */
	public static final int LONGUEUR_ID_MAX = 100;

	/** Nombre maximal de places dans une chambre. */
	public static final int CAPACITE_CHAMBRE_MAX = 20;
	/** Nombre maximal de places dans une UV. */
	public static final int CAPACITE_UV_MAX = 500;
	/** Nombre maximal de credits d'une UV. */
	public static final int CREDITS_MAX = 60;
	/** Regle des mots de passe, affichee a l'utilisateur. */
	public static final String REGLE_MOT_DE_PASSE = "Le mot de passe doit contenir au moins 8 caractères,"
			+ " dont une lettre et un chiffre.";

	private Validation() {
	}

	/**
	 * Indique si une saisie est absente ou ne contient que des espaces.
	 *
	 * @param s saisie (peut etre {@code null})
	 * @return {@code true} si {@code s} est {@code null} ou vide apres suppression des espaces
	 */
	public static boolean estVide(String s) {
		return s == null || s.trim().isEmpty();
	}

	/**
	 * Nettoie une saisie texte.
	 *
	 * @param s saisie (peut etre {@code null})
	 * @return la saisie sans espaces de debut/fin, ou {@code null} si elle est vide
	 */
	public static String nettoyer(String s) {
		return estVide(s) ? null : s.trim();
	}

	/**
	 * Convertit une saisie en entier.
	 *
	 * @param s saisie (peut etre {@code null})
	 * @return l'entier, ou {@code null} si la saisie est vide ou non entiere
	 */
	public static Integer parseEntier(String s) {
		if (estVide(s)) {
			return null;
		}
		try {
			return Integer.valueOf(s.trim());
		} catch (NumberFormatException e) {
			return null;
		}
	}

	/**
	 * Convertit une saisie en nombre decimal (la virgule francaise est acceptee).
	 *
	 * @param s saisie (peut etre {@code null})
	 * @return le nombre, ou {@code null} si la saisie est vide, non numerique, infinie ou NaN
	 */
	public static Double parseDecimal(String s) {
		if (estVide(s)) {
			return null;
		}
		try {
			double d = Double.parseDouble(s.trim().replace(',', '.'));
			return Double.isFinite(d) ? d : null;
		} catch (NumberFormatException e) {
			return null;
		}
	}

	/**
	 * Verifie qu'un identifiant (num, cote, code) est renseigne et pas trop long.
	 *
	 * @param s identifiant saisi
	 * @return {@code true} si non vide et d'au plus {@link #LONGUEUR_ID_MAX} caracteres
	 */
	public static boolean identifiantValide(String s) {
		return !estVide(s) && s.trim().length() <= LONGUEUR_ID_MAX;
	}

	/**
	 * Verifie qu'un texte facultatif ne depasse pas une longueur donnee.
	 *
	 * @param s   texte (peut etre {@code null})
	 * @param max longueur maximale
	 * @return {@code true} si {@code s} est vide ou d'au plus {@code max} caracteres
	 */
	public static boolean longueurValide(String s, int max) {
		return estVide(s) || s.trim().length() <= max;
	}

	/**
	 * Verifie un age d'eleve.
	 *
	 * @param age age saisi
	 * @return {@code true} si compris entre {@link #AGE_MIN} et {@link #AGE_MAX}
	 */
	public static boolean ageValide(int age) {
		return age >= AGE_MIN && age <= AGE_MAX;
	}

	/**
	 * Verifie un nombre d'heures d'UV.
	 *
	 * @param nbh nombre d'heures saisi
	 * @return {@code true} si compris entre {@link #NBH_MIN} et {@link #NBH_MAX}
	 */
	public static boolean nbhValide(int nbh) {
		return nbh >= NBH_MIN && nbh <= NBH_MAX;
	}

	/**
	 * Verifie une note.
	 *
	 * @param note note saisie
	 * @return {@code true} si comprise entre {@link #NOTE_MIN} et {@link #NOTE_MAX} inclus
	 */
	public static boolean noteValide(double note) {
		return note >= NOTE_MIN && note <= NOTE_MAX;
	}

	/**
	 * Verifie un prix de chambre.
	 *
	 * @param prix prix saisi
	 * @return {@code true} si strictement positif et au plus {@link #PRIX_MAX}
	 */
	public static boolean prixValide(double prix) {
		return prix > 0 && prix <= PRIX_MAX;
	}

	/**
	 * Verifie un numero de chambre.
	 *
	 * @param no numero saisi
	 * @return {@code true} si strictement positif
	 */
	public static boolean numeroChambreValide(int no) {
		return no > 0;
	}

	/**
	 * Verifie qu'un entier est dans un intervalle.
	 *
	 * @param valeur valeur saisie
	 * @param min    borne incluse
	 * @param max    borne incluse
	 * @return {@code true} si {@code min <= valeur <= max}
	 */
	public static boolean entre(int valeur, int min, int max) {
		return valeur >= min && valeur <= max;
	}

	/**
	 * Verifie un identifiant de connexion.
	 *
	 * @param login identifiant saisi (peut etre {@code null})
	 * @return {@code true} s'il contient 3 a 50 lettres, chiffres, points, tirets ou soulignes
	 */
	public static boolean loginValide(String login) {
		return login != null && login.matches("[A-Za-z0-9._-]{3,50}");
	}

	/**
	 * Verifie la solidite minimale d'un mot de passe.
	 *
	 * @param motDePasse mot de passe saisi (peut etre {@code null})
	 * @return {@code true} s'il a 8 a 200 caracteres, dont une lettre et un chiffre
	 */
	public static boolean motDePasseValide(String motDePasse) {
		return motDePasse != null && motDePasse.length() >= 8 && motDePasse.length() <= 200
				&& motDePasse.chars().anyMatch(Character::isLetter) && motDePasse.chars().anyMatch(Character::isDigit);
	}
}
