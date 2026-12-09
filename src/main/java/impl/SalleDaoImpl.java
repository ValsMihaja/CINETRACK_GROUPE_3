package impl;

import dao.SalleDao;
import database.DatabaseConnection;
import model.Salle;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SalleDaoImpl implements SalleDao {

    @Override
    public List<Salle> findAll() throws SQLException {
        List<Salle> salles = new ArrayList<>();
        // Ajout : récupération de la colonne etat
        String sql = "SELECT id_salle, nom, capacite, equipement, etat FROM salles ORDER BY id_salle ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                salles.add(mapRow(rs));
            }
        }
        return salles;
    }

    @Override
    public Salle findById(int idSalle) throws SQLException {
        String sql = "SELECT id_salle, nom, capacite, equipement, etat FROM salles WHERE id_salle = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSalle);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public Salle findByNom(String nom) throws SQLException {
        String sql = "SELECT id_salle, nom, capacite, equipement, etat FROM salles WHERE LOWER(nom) = LOWER(?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nom);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Salle> rechercher(String nom, Integer capaciteMin, String equipement) throws SQLException {
        List<Salle> salles = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT id_salle, nom, capacite, equipement, etat FROM salles WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();

        if (nom != null && !nom.isBlank()) {
            sql.append(" AND LOWER(nom) LIKE ?");
            params.add("%" + nom.trim().toLowerCase() + "%");
        }
        if (capaciteMin != null) {
            sql.append(" AND capacite >= ?");
            params.add(capaciteMin);
        }
        if (equipement != null && !equipement.isBlank()) {
            sql.append(" AND LOWER(COALESCE(equipement, '')) LIKE ?");
            params.add("%" + equipement.trim().toLowerCase() + "%");
        }
        sql.append(" ORDER BY id_salle ASC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    salles.add(mapRow(rs));
                }
            }
        }
        return salles;
    }

    @Override
    public Salle insert(Salle salle) throws SQLException {
        // Ajout : insertion de la colonne etat
        String sql = "INSERT INTO salles (nom, capacite, equipement, etat) VALUES (?, ?, ?, ?) RETURNING id_salle";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, salle.getNom());
            ps.setInt(2, salle.getCapacite());
            ps.setString(3, salle.getEquipement());
            ps.setString(4, salle.getEtat());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    salle.setIdSalle(rs.getInt("id_salle"));
                }
            }
        }
        return salle;
    }

    @Override
    public boolean update(Salle salle) throws SQLException {
        // Ajout : mise à jour incluant la colonne etat
        String sql = "UPDATE salles SET nom = ?, capacite = ?, equipement = ?, etat = ? WHERE id_salle = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, salle.getNom());
            ps.setInt(2, salle.getCapacite());
            ps.setString(3, salle.getEquipement());
            ps.setString(4, salle.getEtat());
            ps.setInt(5, salle.getIdSalle());
            return ps.executeUpdate() > 0;
        }
    }

    // Ajout : mise à jour ciblée de l'état d'une salle en base PostgreSQL
    @Override
    public boolean updateEtat(int idSalle, String etat) throws SQLException {
        String sql = "UPDATE salles SET etat = ? WHERE id_salle = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, etat);
            ps.setInt(2, idSalle);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int idSalle) throws SQLException {
        String sql = "DELETE FROM salles WHERE id_salle = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSalle);
            return ps.executeUpdate() > 0;
        }
    }

    private Salle mapRow(ResultSet rs) throws SQLException {
        return new Salle(
                rs.getInt("id_salle"),
                rs.getString("nom"),
                rs.getInt("capacite"),
                rs.getString("equipement"),
                rs.getString("etat")
        );
    }
}
