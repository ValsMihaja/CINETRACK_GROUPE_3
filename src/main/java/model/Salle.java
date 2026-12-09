package model;

/**
 * Entité Modèle représentant la table PostgreSQL 'salles'.
 */
public class Salle {

    // Ajout : états possibles d'une salle (alignés sur la contrainte SQL salles.etat)
    public static final String ETAT_DISPONIBLE = "DISPONIBLE";
    public static final String ETAT_EN_MAINTENANCE = "EN_MAINTENANCE";

    private int idSalle;
    private String nom;
    private int capacite;
    private String equipement;
    // Ajout : état de la salle (DISPONIBLE par défaut)
    private String etat = ETAT_DISPONIBLE;

    public Salle() {
    }

    public Salle(int idSalle, String nom, int capacite, String equipement) {
        this(idSalle, nom, capacite, equipement, ETAT_DISPONIBLE);
    }

    public Salle(String nom, int capacite, String equipement) {
        this(0, nom, capacite, equipement, ETAT_DISPONIBLE);
    }

    // Ajout : constructeurs incluant l'état de la salle
    public Salle(int idSalle, String nom, int capacite, String equipement, String etat) {
        this.idSalle = idSalle;
        this.nom = nom;
        this.capacite = capacite;
        this.equipement = equipement;
        this.etat = (etat != null && !etat.isBlank()) ? etat : ETAT_DISPONIBLE;
    }

    public Salle(String nom, int capacite, String equipement, String etat) {
        this(0, nom, capacite, equipement, etat);
    }

    public int getIdSalle() {
        return idSalle;
    }

    public void setIdSalle(int idSalle) {
        this.idSalle = idSalle;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public int getCapacite() {
        return capacite;
    }

    public void setCapacite(int capacite) {
        this.capacite = capacite;
    }

    public String getEquipement() {
        return equipement;
    }

    public void setEquipement(String equipement) {
        this.equipement = equipement;
    }

    // Ajout : accesseurs et helpers métier autour de l'état de la salle
    public String getEtat() {
        return etat;
    }

    public void setEtat(String etat) {
        this.etat = (etat != null && !etat.isBlank()) ? etat : ETAT_DISPONIBLE;
    }

    public boolean estEnMaintenance() {
        return ETAT_EN_MAINTENANCE.equalsIgnoreCase(etat);
    }

    public boolean estDisponible() {
        return !estEnMaintenance();
    }

    public String getEtatTexte() {
        return estEnMaintenance() ? "En maintenance" : "Disponible";
    }

    @Override
    public String toString() {
        // Ajout : signale visiblement les salles en maintenance dans les listes déroulantes (ex : Séances)
        if (estEnMaintenance()) {
            return nom + " (" + capacite + " places - En maintenance)";
        }
        return nom + " (" + capacite + " places)";
    }
}
