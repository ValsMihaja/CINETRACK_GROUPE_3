package impl;

import dao.UtilisateurDao;
import database.DatabaseConnection;
import model.Utilisateur;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class UtilisateurDaoImpl implements UtilisateurDao {

    @Override
    public Utilisateur findByLogin(String login) throws SQLException {
        String sql = "SELECT id_utilisateur, login, mot_de_passe, nom, prenom, role, "
                + "tentatives_echouees, actif, date_derniere_connexion "
                + "FROM utilisateurs WHERE login = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Timestamp ts = rs.getTimestamp("date_derniere_connexion");
                    return new Utilisateur(
                            rs.getInt("id_utilisateur"),
                            rs.getString("login"),
                            rs.getString("mot_de_passe"),
                            rs.getString("nom"),
                            rs.getString("prenom"),
                            rs.getString("role"),
                            rs.getInt("tentatives_echouees"),
                            rs.getBoolean("actif"),
                            ts != null ? ts.toLocalDateTime() : null
                    );
                }
            }
        }
        return null;
    }

    @Override
    public void enregistrerTentativeConnexion(String login, boolean succes) throws SQLException {
        String sql = "CALL sp_enregistrer_tentative_connexion(?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, login);
            cs.setBoolean(2, succes);
            cs.execute();
        }
    }
}
