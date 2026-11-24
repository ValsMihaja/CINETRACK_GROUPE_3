package impl;

import dao.AvisDao;
import database.DatabaseConnection;
import model.Avis;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class AvisDaoImpl implements AvisDao {

    private static final String SELECT_BASE =
            "SELECT a.id_avis, a.id_film, f.titre AS titre_film, "
                    + "a.id_client, c.prenom || ' ' || c.nom AS nom_client, "
                    + "a.note, a.commentaire, a.date_avis "
                    + "FROM avis a "
                    + "JOIN films f ON f.id_film = a.id_film "
                    + "JOIN clients c ON c.id_client = a.id_client ";

    @Override
    public List<Avis> findAll() throws SQLException {
        List<Avis> liste = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY a.date_avis DESC, a.id_avis DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(mapRow(rs));
            }
        }
        return liste;
    }

    @Override
    public List<Avis> findByFilm(int idFilm) throws SQLException {
        List<Avis> liste = new ArrayList<>();
        String sql = SELECT_BASE + "WHERE a.id_film = ? ORDER BY a.date_avis DESC, a.id_avis DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idFilm);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(mapRow(rs));
                }
            }
        }
        return liste;
    }

    @Override
    public Avis insert(Avis avis) throws SQLException {
        String sql = "INSERT INTO avis (id_film, id_client, note, commentaire) "
                + "VALUES (?, ?, ?, ?) RETURNING id_avis, date_avis";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, avis.getIdFilm());
            ps.setInt(2, avis.getIdClient());
            ps.setDouble(3, avis.getNote());
            ps.setString(4, avis.getCommentaire());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    avis.setIdAvis(rs.getInt("id_avis"));
                    Timestamp ts = rs.getTimestamp("date_avis");
                    avis.setDateAvis(ts != null ? ts.toLocalDateTime() : null);
                }
            }
        }
        return avis;
    }

    @Override
    public boolean delete(int idAvis) throws SQLException {
        String sql = "DELETE FROM avis WHERE id_avis = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAvis);
            return ps.executeUpdate() > 0;
        }
    }

    private Avis mapRow(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("date_avis");
        return new Avis(
                rs.getInt("id_avis"),
                rs.getInt("id_film"),
                rs.getString("titre_film"),
                rs.getInt("id_client"),
                rs.getString("nom_client"),
                rs.getDouble("note"),
                rs.getString("commentaire"),
                ts != null ? ts.toLocalDateTime() : null
        );
    }
}
