package model;

/**
 * Entité Modèle représentant la table PostgreSQL 'places_reservees'.
 */
public class PlaceReservee {

    private int idPlaceReservee;
    private int idReservation;
    private int idSeance;
    private String numeroPlace;

    public PlaceReservee() {
    }

    public PlaceReservee(int idPlaceReservee, int idReservation, int idSeance, String numeroPlace) {
        this.idPlaceReservee = idPlaceReservee;
        this.idReservation = idReservation;
        this.idSeance = idSeance;
        this.numeroPlace = numeroPlace;
    }

    public PlaceReservee(int idReservation, int idSeance, String numeroPlace) {
        this(0, idReservation, idSeance, numeroPlace);
    }

    public int getIdPlaceReservee() {
        return idPlaceReservee;
    }

    public void setIdPlaceReservee(int idPlaceReservee) {
        this.idPlaceReservee = idPlaceReservee;
    }

    public int getIdReservation() {
        return idReservation;
    }

    public void setIdReservation(int idReservation) {
        this.idReservation = idReservation;
    }

    public int getIdSeance() {
        return idSeance;
    }

    public void setIdSeance(int idSeance) {
        this.idSeance = idSeance;
    }

    public String getNumeroPlace() {
        return numeroPlace;
    }

    public void setNumeroPlace(String numeroPlace) {
        this.numeroPlace = numeroPlace;
    }
}
