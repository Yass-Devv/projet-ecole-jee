package com.s4m.jee.ecole.inter.metier;

/** Adresses des vues. Elles sont sous WEB-INF : seul le controleur peut les afficher. */
public final class Vues {

	private static final String DOSSIER = "/WEB-INF/vues/";

	/** Page d'erreur. */
	public static final String ERREUR = "/WEB-INF/error.jsp";
	/** Formulaire de connexion. */
	public static final String CONNEXION = DOSSIER + "connexion.jsp";
	/** Accueil. */
	public static final String ACCUEIL = DOSSIER + "accueil.jsp";
	/** Demande de confirmation avant une suppression. */
	public static final String CONFIRMATION = DOSSIER + "confirmation.jsp";
	/** Liste des eleves. */
	public static final String ELEVES = DOSSIER + "eleves.jsp";
	/** Fiche d'un eleve. */
	public static final String ELEVE = DOSSIER + "eleve.jsp";
	/** Formulaire d'un eleve. */
	public static final String ELEVE_FORM = DOSSIER + "eleve-form.jsp";
	/** Liste des chambres. */
	public static final String CHAMBRES = DOSSIER + "chambres.jsp";
	/** Fiche d'une chambre. */
	public static final String CHAMBRE = DOSSIER + "chambre.jsp";
	/** Formulaire d'une chambre. */
	public static final String CHAMBRE_FORM = DOSSIER + "chambre-form.jsp";
	/** Liste des livres. */
	public static final String LIVRES = DOSSIER + "livres.jsp";
	/** Fiche d'un livre. */
	public static final String LIVRE = DOSSIER + "livre.jsp";
	/** Formulaire d'un livre. */
	public static final String LIVRE_FORM = DOSSIER + "livre-form.jsp";
	/** Liste des UV. */
	public static final String UVS = DOSSIER + "uvs.jsp";
	/** Fiche d'une UV. */
	public static final String UV = DOSSIER + "uv.jsp";
	/** Formulaire d'une UV. */
	public static final String UV_FORM = DOSSIER + "uv-form.jsp";
	/** Liste des inscriptions. */
	public static final String INSCRITS = DOSSIER + "inscrits.jsp";
	/** Fiche d'une inscription. */
	public static final String INSCRIT = DOSSIER + "inscrit.jsp";
	/** Formulaire d'inscription. */
	public static final String INSCRIT_FORM = DOSSIER + "inscrit-form.jsp";
	/** Tableau de bord de l'administrateur. */
	public static final String TABLEAU_BORD = DOSSIER + "admin/tableau-bord.jsp";
	/** Gestion des comptes. */
	public static final String COMPTES = DOSSIER + "admin/comptes.jsp";

	private Vues() {
	}
}
