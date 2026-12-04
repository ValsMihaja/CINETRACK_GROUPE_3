package model;

/**
 * Modèle de statistique : chiffre d'affaires par jour ou par mois.
 */
public class StatChiffreAffaires {

    private String periode;
    private int nbReservations;
    private int placesVendues;
    private double montantTotal;

    public StatChiffreAffaires(String periode, int nbReservations, int placesVendues, double montantTotal) {
        this.periode = periode;
        this.nbReservations = nbReservations;
        this.placesVendues = placesVendues;
        this.montantTotal = montantTotal;
    }

    public String getPeriode() {
        return periode;
    }

    public int getNbReservations() {
        return nbReservations;
    }

    public int getPlacesVendues() {
        return placesVendues;
    }

    public double getMontantTotal() {
        return montantTotal;
    }

    public String getMontantTexte() {
        return String.format("%.2f Rs", montantTotal);
    }
}
