package model;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Modèle de statistique : taux d'occupation par salle et par séance.
 */
public class StatOccupation {

    private int idSeance;
    private LocalDate dateSeance;
    private LocalTime heure;
    private String nomSalle;
    private String titreFilm;
    private int capacite;
    private int placesOccupees;
    private int placesDispo;
    private double tauxOccupation;

    public StatOccupation(int idSeance, LocalDate dateSeance, LocalTime heure,
                          String nomSalle, String titreFilm, int capacite,
                          int placesOccupees, int placesDispo, double tauxOccupation) {
        this.idSeance = idSeance;
        this.dateSeance = dateSeance;
        this.heure = heure;
        this.nomSalle = nomSalle;
        this.titreFilm = titreFilm;
        this.capacite = capacite;
        this.placesOccupees = placesOccupees;
        this.placesDispo = placesDispo;
        this.tauxOccupation = tauxOccupation;
    }

    public int getIdSeance() {
        return idSeance;
    }

    public LocalDate getDateSeance() {
        return dateSeance;
    }

    public String getDateTexte() {
        return dateSeance != null ? dateSeance.toString() : "";
    }

    public LocalTime getHeure() {
        return heure;
    }

    public String getHeureTexte() {
        return heure != null ? heure.toString() : "";
    }

    public String getNomSalle() {
        return nomSalle;
    }

    public String getTitreFilm() {
        return titreFilm;
    }

    public int getCapacite() {
        return capacite;
    }

    public int getPlacesOccupees() {
        return placesOccupees;
    }

    public int getPlacesDispo() {
        return placesDispo;
    }

    public double getTauxOccupation() {
        return tauxOccupation;
    }

    public String getTauxTexte() {
        return String.format("%.1f %%", tauxOccupation);
    }
}
