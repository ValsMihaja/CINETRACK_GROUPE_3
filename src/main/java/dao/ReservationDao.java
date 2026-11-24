package dao;

import model.Reservation;

import java.sql.SQLException;
import java.util.List;

public interface ReservationDao {

    List<Reservation> findAll() throws SQLException;

    Reservation findById(int idReservation) throws SQLException;

    List<String> findPlacesOccupeesBySeance(int idSeance) throws SQLException;

    Reservation creerReservation(int idSeance, int idClient, int idTarif, Integer idUtilisateur, List<String> placesChoisies) throws SQLException;

    void annulerReservation(int idReservation, Integer idUtilisateur) throws SQLException;

    boolean delete(int idReservation) throws SQLException;
}
