package com.s4m.jee.ecole.beans;

import java.sql.Date;

/**
 * Bean representant un livre de la bibliotheque (table {@code livre}).
 *
 * <p>Cle primaire : {@code cote}. Cle etrangere : {@code num} vers {@code eleve.num}
 * (emprunteur, {@code null} si le livre est disponible).</p>
 */
public class Livre {
    /** Cote identifiant le livre (cle primaire). */
    private String cote;
    /** Numero de l'eleve emprunteur, {@code null} si le livre est disponible. */
    private String num;
    /** Titre du livre. */
    private String titre;
    /** Date du pret, {@code null} si le livre est disponible. */
    private Date datepret;

    /** Construit un livre vide. */
    public Livre() {
    }

    /**
     * Construit un livre complet.
     *
     * @param cote     cote du livre
     * @param num      numero de l'eleve emprunteur ({@code null} si disponible)
     * @param titre    titre du livre
     * @param datepret date du pret ({@code null} si disponible)
     */
    public Livre(String cote, String num, String titre, Date datepret) {
        this.cote = cote;
        this.num = num;
        this.titre = titre;
        this.datepret = datepret;
    }

    /**
     * Retourne la cote du livre.
     *
     * @return la cote
     */
    public String getCote() {
        return cote;
    }

    /**
     * Modifie la cote du livre.
     *
     * @param cote la nouvelle cote
     */
    public void setCote(String cote) {
        this.cote = cote;
    }

    /**
     * Retourne le numero de l'eleve emprunteur.
     *
     * @return le numero de l'emprunteur, {@code null} si le livre est disponible
     */
    public String getNum() {
        return num;
    }

    /**
     * Modifie l'eleve emprunteur.
     *
     * @param num le numero du nouvel emprunteur ({@code null} si disponible)
     */
    public void setNum(String num) {
        this.num = num;
    }

    /**
     * Retourne le titre du livre.
     *
     * @return le titre
     */
    public String getTitre() {
        return titre;
    }

    /**
     * Modifie le titre du livre.
     *
     * @param titre le nouveau titre
     */
    public void setTitre(String titre) {
        this.titre = titre;
    }

    /**
     * Retourne la date du pret.
     *
     * @return la date du pret, {@code null} si le livre est disponible
     */
    public Date getDatepret() {
        return datepret;
    }

    /**
     * Modifie la date du pret.
     *
     * @param datepret la nouvelle date du pret ({@code null} si disponible)
     */
    public void setDatepret(Date datepret) {
        this.datepret = datepret;
    }

    /**
     * Representation textuelle du livre.
     *
     * @return tous les attributs du livre
     */
    @Override
    public String toString() {
        return "Livre [cote=" + cote + ", num=" + num + ", titre=" + titre + ", datepret=" + datepret + "]";
    }
}
