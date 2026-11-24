package impl;

import dao.ReservationDao;
import database.DatabaseConnection;
import model.Reservation;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ReservationDaoImpl implements ReservationDao {

    private static final String SELECT_BASE =
            "SELECT r.id_reservation, r.numero_billet, r.id_seance, "
                    + "f.titre || ' - ' || TO_CHAR(sc.date_seance, 'DD/MM/YYYY') || ' ' || TO_CHAR(sc.heure, 'HH24:MI') || ' (' || sa.nom || ')' AS info_seance, "
                    + "r.id_client, c.prenom || ' ' || c.nom AS nom_client, "
                    + "r.id_tarif, t.libelle AS libelle_tarif, "
                    + "r.id_utilisateur, r.nb_places, r.montant_total, COALESCE(r.places_choisies, '') AS places_choisies, "
                    + "r.date_reservation, r.statut "
                    + "FROM reservations r "
                    + "JOIN seances sc ON sc.id_seance = r.id_seance "
                    + "JOIN films f ON f.id_film = sc.id_film "
                    + "JOIN salles sa ON sa.id_salle = sc.id_salle "
                    + "JOIN clients c ON c.id_client = r.id_client "
                    + "JOIN tarifs t ON t.id_tarif = r.id_tarif ";

    @Override
    public List<Reservation> findAll() throws SQLException {
        List<Reservation> reservations = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY r.id_reservation DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                reservations.add(mapRow(rs));
            }
        }
        return reservations;
    }

    @Override
    public Reservation findById(int idReservation) throws SQLException {
        String sql = SELECT_BASE + "WHERE r.id_reservation = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idReservation);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<String> findPlacesOccupeesBySeance(int idSeance) throws SQLException {
        List<String> places = new ArrayList<>();
        String sql = "SELECT numero_place FROM places_reservees WHERE id_seance = ? ORDER BY numero_place ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSeance);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    places.add(rs.getString("numero_place"));
                }
            }
        }
        return places;
    }

    @Override
    public Reservation creerReservation(int idSeance, int idClient, int idTarif, Integer idUtilisateur,
                                        List<String> placesChoisies) throws SQLException {
        String sql = "CALL sp_creer_reservation(?, ?, ?, ?, ?, ?, ?, ?, ?)";
        int idReservation;

        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, idSeance);
            cs.setInt(2, idClient);
            cs.setInt(3, idTarif);
            if (idUtilisateur != null) {
                cs.setInt(4, idUtilisateur);
            } else {
                cs.setNull(4, Types.INTEGER);
            }
            cs.setInt(5, placesChoisies.size());
            cs.setString(6, String.join(", ", placesChoisies));
            cs.setNull(7, Types.INTEGER);
            cs.setNull(8, Types.VARCHAR);
            cs.setNull(9, Types.NUMERIC);
            cs.registerOutParameter(7, Types.INTEGER);
            cs.registerOutParameter(8, Types.VARCHAR);
            cs.registerOutParameter(9, Types.NUMERIC);
            cs.execute();
            idReservation = cs.getInt(7);
        }

        return findById(idReservation);
    }

    @Override
    public void annulerReservation(int idReservation, Integer idUtilisateur) throws SQLException {
        String sql = "CALL sp_annuler_reservation(?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, idReservation);
            if (idUtilisateur != null) {
                cs.setInt(2, idUtilisateur);
            } else {
                cs.setNull(2, Types.INTEGER);
            }
            cs.execute();
        }
    }

    @Override
    public boolean delete(int idReservation) throws SQLException {
        String sql = "DELETE FROM reservations WHERE id_reservation = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idReservation);
            return ps.executeUpdate() > 0;
        }
    }

    private Reservation mapRow(ResultSet rs) throws SQLException {
        int idUserRaw = rs.getInt("id_utilisateur");
        Integer idUser = rs.wasNull() ? null : idUserRaw;
        Timestamp ts = rs.getTimestamp("date_reservation");

        return new Reservation(
                rs.getInt("id_reservation"),
                rs.getString("numero_billet"),
                rs.getInt("id_seance"),
                rs.getString("info_seance"),
                rs.getInt("id_client"),
                rs.getString("nom_client"),
                rs.getInt("id_tarif"),
                rs.getString("libelle_tarif"),
                idUser,
                rs.getInt("nb_places"),
                rs.getDouble("montant_total"),
                rs.getString("places_choisies"),
                ts != null ? ts.toLocalDateTime() : null,
                rs.getString("statut")
        );
    }
}
