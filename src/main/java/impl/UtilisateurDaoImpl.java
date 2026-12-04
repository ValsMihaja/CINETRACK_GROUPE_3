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
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDaoImpl implements UtilisateurDao {

    @Override
    public List<Utilisateur> findAll() throws SQLException {
        List<Utilisateur> utilisateurs = new ArrayList<>();
        String sql = "SELECT id_utilisateur, login, mot_de_passe, nom, prenom, role, "
                + "tentatives_echouees, actif, date_derniere_connexion "
                + "FROM utilisateurs ORDER BY id_utilisateur ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                utilisateurs.add(mapRow(rs));
            }
        }
        return utilisateurs;
    }

    @Override
    public Utilisateur findById(int idUtilisateur) throws SQLException {
        String sql = "SELECT id_utilisateur, login, mot_de_passe, nom, prenom, role, "
                + "tentatives_echouees, actif, date_derniere_connexion "
                + "FROM utilisateurs WHERE id_utilisateur = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUtilisateur);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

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
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public Utilisateur insert(Utilisateur utilisateur) throws SQLException {
        String sql = "INSERT INTO utilisateurs (login, mot_de_passe, nom, prenom, role, actif) "
                + "VALUES (?, ?, ?, ?, ?, TRUE) RETURNING id_utilisateur";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, utilisateur.getLogin());
            ps.setString(2, utilisateur.getMotDePasse());
            ps.setString(3, utilisateur.getNom());
            ps.setString(4, utilisateur.getPrenom());
            ps.setString(5, utilisateur.getRole());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    utilisateur.setIdUtilisateur(rs.getInt("id_utilisateur"));
                }
            }
        }
        return utilisateur;
    }

    @Override
    public void debloquer(int idUtilisateur) throws SQLException {
        String sql = "UPDATE utilisateurs SET actif = TRUE, tentatives_echouees = 0 WHERE id_utilisateur = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUtilisateur);
            ps.executeUpdate();
        }
    }

    @Override
    public void bloquer(int idUtilisateur) throws SQLException {
        String sql = "UPDATE utilisateurs SET actif = FALSE WHERE id_utilisateur = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUtilisateur);
            ps.executeUpdate();
        }
    }

    @Override
    public boolean delete(int idUtilisateur) throws SQLException {
        String sql = "DELETE FROM utilisateurs WHERE id_utilisateur = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUtilisateur);
            return ps.executeUpdate() > 0;
        }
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

    private Utilisateur mapRow(ResultSet rs) throws SQLException {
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
