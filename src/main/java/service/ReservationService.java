package service;

import dao.ReservationDao;
import exception.PlaceIndisponibleException;
import exception.ValidationException;
import impl.ReservationDaoImpl;
import model.Client;
import model.Reservation;
import model.Seance;
import model.Tarif;
import model.Utilisateur;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class ReservationService {

    private final ReservationDao reservationDao;

    public ReservationService(ReservationDao reservationDao) {
        this.reservationDao = reservationDao;
    }

    public ReservationService() {
        this(new ReservationDaoImpl());
    }

    public List<Reservation> listerReservations() throws SQLException {
        return reservationDao.findAll();
    }

    public List<String> listerPlacesOccupees(int idSeance) throws SQLException {
        return reservationDao.findPlacesOccupeesBySeance(idSeance);
    }

    public double calculerMontantTotal(Tarif tarif, int nbPlaces) throws ValidationException {
        if (tarif == null) {
            throw new ValidationException("Veuillez sélectionner un tarif.");
        }
        if (!tarif.isActif()) {
            throw new ValidationException("Ce tarif est désactivé.");
        }
        if (nbPlaces <= 0) {
            throw new ValidationException("Veuillez sélectionner au moins une place.");
        }
        return tarif.calculerMontant(nbPlaces);
    }

    public List<String> genererPlanSalle(int capacite) {
        List<String> sieges = new ArrayList<>();
        if (capacite <= 0) {
            return sieges;
        }
        int parRangee = capacite > 150 ? 15 : 10;
        for (int i = 0; i < capacite; i++) {
            int indexRangee = i / parRangee;
            int numero = (i % parRangee) + 1;
            String lettreRangee = indexRangee < 26
                    ? String.valueOf((char) ('A' + indexRangee))
                    : "R" + (indexRangee + 1);
            sieges.add(lettreRangee + numero);
        }
        return sieges;
    }

    public Reservation reserverPlaces(Seance seance, Client client, Tarif tarif,
                                      Utilisateur utilisateur, List<String> placesSelectionnees)
            throws ValidationException, PlaceIndisponibleException, SQLException {
        if (seance == null) {
            throw new ValidationException("Veuillez sélectionner une séance.");
        }
        // Ajout : empêche la réservation de places sur une séance déjà passée
        if (seance.estPassee()) {
            throw new ValidationException("Impossible de réserver pour une séance déjà passée.");
        }
        if (client == null) {
            throw new ValidationException("Veuillez sélectionner un client.");
        }
        if (tarif == null) {
            throw new ValidationException("Veuillez sélectionner un tarif.");
        }
        if (!tarif.isActif()) {
            throw new ValidationException("Ce tarif est désactivé.");
        }
        if (placesSelectionnees == null || placesSelectionnees.isEmpty()) {
            throw new ValidationException("Veuillez sélectionner au moins une place sur le plan de salle.");
        }

        Set<String> placesUniques = new LinkedHashSet<>();
        for (String place : placesSelectionnees) {
            if (place != null && !place.isBlank()) {
                placesUniques.add(place.trim().toUpperCase());
            }
        }
        if (placesUniques.isEmpty()) {
            throw new ValidationException("Veuillez sélectionner au moins une place valide.");
        }
        if (placesUniques.size() > seance.getPlacesDispo()) {
            throw new PlaceIndisponibleException(
                    "Capacité insuffisante : seulement " + seance.getPlacesDispo() + " place(s) disponible(s).");
        }

        List<String> occupees = reservationDao.findPlacesOccupeesBySeance(seance.getIdSeance());
        for (String place : placesUniques) {
            if (occupees.contains(place)) {
                throw new PlaceIndisponibleException(
                        "La place " + place + " est déjà occupée pour cette séance.");
            }
        }

        Integer idUtilisateur = utilisateur != null ? utilisateur.getIdUtilisateur() : null;
        try {
            return reservationDao.creerReservation(
                    seance.getIdSeance(),
                    client.getIdClient(),
                    tarif.getIdTarif(),
                    idUtilisateur,
                    new ArrayList<>(placesUniques)
            );
        } catch (SQLException e) {
            String msg = e.getMessage() != null ? e.getMessage() : "";
            if (msg.contains("déjà réservée") || msg.contains("Capacité insuffisante")) {
                throw new PlaceIndisponibleException(msg);
            }
            throw e;
        }
    }

    public void annulerReservation(int idReservation, Utilisateur utilisateur)
            throws ValidationException, SQLException {
        if (idReservation <= 0) {
            throw new ValidationException("Veuillez sélectionner une réservation à annuler.");
        }
        Integer idUtilisateur = utilisateur != null ? utilisateur.getIdUtilisateur() : null;
        reservationDao.annulerReservation(idReservation, idUtilisateur);
    }

    public boolean supprimerReservationTest(int idReservation) throws SQLException {
        return reservationDao.delete(idReservation);
    }
}
