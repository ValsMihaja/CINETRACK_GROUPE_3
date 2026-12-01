package impl;

import dao.TarifDao;
import database.DatabaseConnection;
import model.Tarif;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TarifDaoImpl implements TarifDao {

    @Override
    public List<Tarif> findAll() throws SQLException {
        List<Tarif> tarifs = new ArrayList<>();
        String sql = "SELECT id_tarif, categorie, libelle, prix_unitaire, description, actif "
                + "FROM tarifs ORDER BY id_tarif ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tarifs.add(mapRow(rs));
            }
        }
        return tarifs;
    }

    @Override
    public List<Tarif> findActifs() throws SQLException {
        List<Tarif> tarifs = new ArrayList<>();
        String sql = "SELECT id_tarif, categorie, libelle, prix_unitaire, description, actif "
                + "FROM tarifs WHERE actif = TRUE ORDER BY id_tarif ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tarifs.add(mapRow(rs));
            }
        }
        return tarifs;
    }

    @Override
    public Tarif findById(int idTarif) throws SQLException {
        String sql = "SELECT id_tarif, categorie, libelle, prix_unitaire, description, actif "
                + "FROM tarifs WHERE id_tarif = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTarif);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public void update(Tarif tarif) throws SQLException {
        String sql = "UPDATE tarifs SET libelle = ?, prix_unitaire = ?, description = ?, actif = ? "
                + "WHERE id_tarif = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tarif.getLibelle());
            ps.setDouble(2, tarif.getPrixUnitaire());
            ps.setString(3, tarif.getDescription());
            ps.setBoolean(4, tarif.isActif());
            ps.setInt(5, tarif.getIdTarif());
            ps.executeUpdate();
        }
    }

    private Tarif mapRow(ResultSet rs) throws SQLException {
        return new Tarif(
                rs.getInt("id_tarif"),
                rs.getString("categorie"),
                rs.getString("libelle"),
                rs.getDouble("prix_unitaire"),
                rs.getString("description"),
                rs.getBoolean("actif")
        );
    }
}
