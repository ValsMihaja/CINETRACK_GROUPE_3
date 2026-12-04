package impl;

import dao.StatistiqueDao;
import database.DatabaseConnection;
import model.StatChiffreAffaires;
import model.StatFilm;
import model.StatOccupation;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class StatistiqueDaoImpl implements StatistiqueDao {

    @Override
    public List<StatFilm> findFilmsLesPlusReserves(LocalDate dateDebut, LocalDate dateFin) throws SQLException {
        List<StatFilm> resultats = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT f.id_film, f.titre, f.genre, f.note AS note_moyenne, "
                        + "COUNT(r.id_reservation) AS nb_reservations, "
                        + "COALESCE(SUM(r.nb_places), 0) AS total_places_vendues, "
                        + "COALESCE(SUM(r.montant_total), 0.00) AS chiffre_affaires_film "
                        + "FROM films f "
                        + "LEFT JOIN seances s ON s.id_film = f.id_film");
        List<Date> params = new ArrayList<>();

        if (dateDebut != null) {
            sql.append(" AND s.date_seance >= ?");
            params.add(Date.valueOf(dateDebut));
        }
        if (dateFin != null) {
            sql.append(" AND s.date_seance <= ?");
            params.add(Date.valueOf(dateFin));
        }

        sql.append(" LEFT JOIN reservations r ON r.id_seance = s.id_seance AND r.statut = 'CONFIRMEE' "
                + "GROUP BY f.id_film, f.titre, f.genre, f.note "
                + "ORDER BY total_places_vendues DESC, chiffre_affaires_film DESC, f.titre ASC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setDate(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultats.add(new StatFilm(
                            rs.getInt("id_film"),
                            rs.getString("titre"),
                            rs.getString("genre"),
                            rs.getDouble("note_moyenne"),
                            rs.getInt("nb_reservations"),
                            rs.getInt("total_places_vendues"),
                            rs.getDouble("chiffre_affaires_film")
                    ));
                }
            }
        }
        return resultats;
    }

    @Override
    public List<StatOccupation> findTauxOccupation(LocalDate dateDebut, LocalDate dateFin) throws SQLException {
        List<StatOccupation> resultats = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT s.id_seance, s.date_seance, s.heure, sa.nom AS salle, f.titre AS film, "
                        + "sa.capacite, (sa.capacite - s.places_dispo) AS places_occupees, s.places_dispo, "
                        + "ROUND(((sa.capacite - s.places_dispo)::DECIMAL / sa.capacite) * 100, 2) AS taux_occupation_pct "
                        + "FROM seances s "
                        + "JOIN salles sa ON sa.id_salle = s.id_salle "
                        + "JOIN films f ON f.id_film = s.id_film WHERE 1=1");
        List<Date> params = new ArrayList<>();

        if (dateDebut != null) {
            sql.append(" AND s.date_seance >= ?");
            params.add(Date.valueOf(dateDebut));
        }
        if (dateFin != null) {
            sql.append(" AND s.date_seance <= ?");
            params.add(Date.valueOf(dateFin));
        }
        sql.append(" ORDER BY s.date_seance ASC, s.heure ASC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setDate(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultats.add(new StatOccupation(
                            rs.getInt("id_seance"),
                            rs.getDate("date_seance").toLocalDate(),
                            rs.getTime("heure").toLocalTime(),
                            rs.getString("salle"),
                            rs.getString("film"),
                            rs.getInt("capacite"),
                            rs.getInt("places_occupees"),
                            rs.getInt("places_dispo"),
                            rs.getDouble("taux_occupation_pct")
                    ));
                }
            }
        }
        return resultats;
    }

    @Override
    public List<StatChiffreAffaires> findChiffreAffairesParJour(LocalDate dateDebut, LocalDate dateFin) throws SQLException {
        List<StatChiffreAffaires> resultats = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT TO_CHAR(DATE(r.date_reservation), 'YYYY-MM-DD') AS periode, "
                        + "COUNT(r.id_reservation) AS nb_reservations, "
                        + "COALESCE(SUM(r.nb_places), 0) AS places_vendues, "
                        + "COALESCE(SUM(r.montant_total), 0.00) AS montant_total "
                        + "FROM reservations r WHERE r.statut = 'CONFIRMEE'");
        List<Date> params = new ArrayList<>();

        if (dateDebut != null) {
            sql.append(" AND DATE(r.date_reservation) >= ?");
            params.add(Date.valueOf(dateDebut));
        }
        if (dateFin != null) {
            sql.append(" AND DATE(r.date_reservation) <= ?");
            params.add(Date.valueOf(dateFin));
        }
        sql.append(" GROUP BY DATE(r.date_reservation) ORDER BY DATE(r.date_reservation) DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setDate(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultats.add(new StatChiffreAffaires(
                            rs.getString("periode"),
                            rs.getInt("nb_reservations"),
                            rs.getInt("places_vendues"),
                            rs.getDouble("montant_total")
                    ));
                }
            }
        }
        return resultats;
    }

    @Override
    public List<StatChiffreAffaires> findChiffreAffairesParMois() throws SQLException {
        List<StatChiffreAffaires> resultats = new ArrayList<>();
        String sql = "SELECT TO_CHAR(r.date_reservation, 'YYYY-MM') AS periode, "
                + "COUNT(r.id_reservation) AS nb_reservations, "
                + "COALESCE(SUM(r.nb_places), 0) AS places_vendues, "
                + "COALESCE(SUM(r.montant_total), 0.00) AS montant_total "
                + "FROM reservations r WHERE r.statut = 'CONFIRMEE' "
                + "GROUP BY TO_CHAR(r.date_reservation, 'YYYY-MM') "
                + "ORDER BY periode DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultats.add(new StatChiffreAffaires(
                        rs.getString("periode"),
                        rs.getInt("nb_reservations"),
                        rs.getInt("places_vendues"),
                        rs.getDouble("montant_total")
                ));
            }
        }
        return resultats;
    }
}
