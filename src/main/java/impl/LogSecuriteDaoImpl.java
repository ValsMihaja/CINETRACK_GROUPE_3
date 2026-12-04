package impl;

import dao.LogSecuriteDao;
import database.DatabaseConnection;
import model.LogSecurite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class LogSecuriteDaoImpl implements LogSecuriteDao {

    @Override
    public List<LogSecurite> findAll() throws SQLException {
        return rechercher(null, null);
    }

    @Override
    public List<LogSecurite> rechercher(String action, String motCle) throws SQLException {
        List<LogSecurite> logs = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT id_log, id_utilisateur, utilisateur_login, action, table_concernee, "
                        + "donnees_concernees, date_heure "
                        + "FROM logs_securite WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (action != null && !action.isBlank() && !"Toutes".equalsIgnoreCase(action.trim())) {
            sql.append(" AND action = ?");
            params.add(action.trim());
        }
        if (motCle != null && !motCle.isBlank()) {
            sql.append(" AND (LOWER(utilisateur_login) LIKE ? OR LOWER(action) LIKE ? "
                    + "OR LOWER(COALESCE(table_concernee, '')) LIKE ? OR LOWER(donnees_concernees) LIKE ?)");
            String motif = "%" + motCle.trim().toLowerCase() + "%";
            params.add(motif);
            params.add(motif);
            params.add(motif);
            params.add(motif);
        }
        sql.append(" ORDER BY date_heure DESC, id_log DESC LIMIT 200");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    logs.add(mapRow(rs));
                }
            }
        }
        return logs;
    }

    @Override
    public List<String> findAllActions() throws SQLException {
        List<String> actions = new ArrayList<>();
        String sql = "SELECT DISTINCT action FROM logs_securite ORDER BY action ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                actions.add(rs.getString("action"));
            }
        }
        return actions;
    }

    @Override
    public void insert(LogSecurite log) throws SQLException {
        String sql = "INSERT INTO logs_securite (id_utilisateur, utilisateur_login, action, "
                + "table_concernee, donnees_concernees) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (log.getIdUtilisateur() != null && log.getIdUtilisateur() > 0) {
                ps.setInt(1, log.getIdUtilisateur());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, log.getUtilisateurLogin());
            ps.setString(3, log.getAction());
            ps.setString(4, log.getTableConcernee());
            ps.setString(5, log.getDonneesConcernees());
            ps.executeUpdate();
        }
    }

    private LogSecurite mapRow(ResultSet rs) throws SQLException {
        int idUser = rs.getInt("id_utilisateur");
        Integer idUtilisateur = rs.wasNull() ? null : idUser;
        Timestamp ts = rs.getTimestamp("date_heure");
        return new LogSecurite(
                rs.getInt("id_log"),
                idUtilisateur,
                rs.getString("utilisateur_login"),
                rs.getString("action"),
                rs.getString("table_concernee"),
                rs.getString("donnees_concernees"),
                ts != null ? ts.toLocalDateTime() : null
        );
    }
}
