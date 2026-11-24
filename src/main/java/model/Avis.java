package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Entité Modèle représentant la table PostgreSQL 'avis'.
 */
public class Avis {

    private int idAvis;
    private int idFilm;
    private String titreFilm;
    private int idClient;
    private String nomCompletClient;
    private double note;
    private String commentaire;
    private LocalDateTime dateAvis;

    public Avis() {
    }

    public Avis(int idAvis, int idFilm, String titreFilm, int idClient, String nomCompletClient,
                double note, String commentaire, LocalDateTime dateAvis) {
        this.idAvis = idAvis;
        this.idFilm = idFilm;
        this.titreFilm = titreFilm;
        this.idClient = idClient;
        this.nomCompletClient = nomCompletClient;
        this.note = note;
        this.commentaire = commentaire;
        this.dateAvis = dateAvis;
    }

    public Avis(int idFilm, int idClient, double note, String commentaire) {
        this(0, idFilm, "", idClient, "", note, commentaire, LocalDateTime.now());
    }

    public int getIdAvis() {
        return idAvis;
    }

    public void setIdAvis(int idAvis) {
        this.idAvis = idAvis;
    }

    public int getIdFilm() {
        return idFilm;
    }

    public void setIdFilm(int idFilm) {
        this.idFilm = idFilm;
    }

    public String getTitreFilm() {
        return titreFilm;
    }

    public void setTitreFilm(String titreFilm) {
        this.titreFilm = titreFilm;
    }

    public int getIdClient() {
        return idClient;
    }

    public void setIdClient(int idClient) {
        this.idClient = idClient;
    }

    public String getNomCompletClient() {
        return nomCompletClient;
    }

    public void setNomCompletClient(String nomCompletClient) {
        this.nomCompletClient = nomCompletClient;
    }

    public double getNote() {
        return note;
    }

    public void setNote(double note) {
        this.note = note;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public LocalDateTime getDateAvis() {
        return dateAvis;
    }

    public void setDateAvis(LocalDateTime dateAvis) {
        this.dateAvis = dateAvis;
    }

    public String getDateTexte() {
        if (dateAvis == null) {
            return "";
        }
        return dateAvis.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }
}
