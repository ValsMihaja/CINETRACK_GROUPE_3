package impl;

import dao.FilmDao;
import database.DatabaseConnection;
import model.Film;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FilmDaoImpl implements FilmDao {

    @Override
    public List<Film> findAll() throws SQLException {
        List<Film> films = new ArrayList<>();
        String sql = "SELECT id_film, titre, genre, duree, note, synopsis FROM films ORDER BY id_film ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                films.add(mapRow(rs));
            }
        }
        return films;
    }

    @Override
    public Film findById(int idFilm) throws SQLException {
        String sql = "SELECT id_film, titre, genre, duree, note, synopsis FROM films WHERE id_film = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idFilm);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Film> rechercher(String motCle, String genre, Integer dureeMax, Double noteMin) throws SQLException {
        List<Film> films = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT id_film, titre, genre, duree, note, synopsis FROM films WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();

        if (motCle != null && !motCle.isBlank()) {
            sql.append(" AND (LOWER(titre) LIKE ? OR LOWER(COALESCE(synopsis, '')) LIKE ?)");
            String motif = "%" + motCle.trim().toLowerCase() + "%";
            params.add(motif);
            params.add(motif);
        }
        if (genre != null && !genre.isBlank() && !"Tous".equalsIgnoreCase(genre.trim())) {
            sql.append(" AND LOWER(genre) = ?");
            params.add(genre.trim().toLowerCase());
        }
        if (dureeMax != null) {
            sql.append(" AND duree <= ?");
            params.add(dureeMax);
        }
        if (noteMin != null) {
            sql.append(" AND note >= ?");
            params.add(noteMin);
        }
        sql.append(" ORDER BY id_film ASC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    films.add(mapRow(rs));
                }
            }
        }
        return films;
    }

    @Override
    public List<String> findAllGenres() throws SQLException {
        List<String> genres = new ArrayList<>();
        String sql = "SELECT DISTINCT genre FROM films ORDER BY genre ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                genres.add(rs.getString("genre"));
            }
        }
        return genres;
    }

    @Override
    public Film insert(Film film) throws SQLException {
        String sql = "INSERT INTO films (titre, genre, duree, note, synopsis) "
                + "VALUES (?, ?, ?, ?, ?) RETURNING id_film";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, film.getTitre());
            ps.setString(2, film.getGenre());
            ps.setInt(3, film.getDuree());
            ps.setDouble(4, film.getNote());
            ps.setString(5, film.getSynopsis());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    film.setIdFilm(rs.getInt("id_film"));
                }
            }
        }
        return film;
    }

    @Override
    public boolean update(Film film) throws SQLException {
        String sql = "UPDATE films SET titre = ?, genre = ?, duree = ?, note = ?, synopsis = ? WHERE id_film = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, film.getTitre());
            ps.setString(2, film.getGenre());
            ps.setInt(3, film.getDuree());
            ps.setDouble(4, film.getNote());
            ps.setString(5, film.getSynopsis());
            ps.setInt(6, film.getIdFilm());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int idFilm) throws SQLException {
        String sql = "DELETE FROM films WHERE id_film = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idFilm);
            return ps.executeUpdate() > 0;
        }
    }

    private Film mapRow(ResultSet rs) throws SQLException {
        return new Film(
                rs.getInt("id_film"),
                rs.getString("titre"),
                rs.getString("genre"),
                rs.getInt("duree"),
                rs.getDouble("note"),
                rs.getString("synopsis")
        );
    }
}
