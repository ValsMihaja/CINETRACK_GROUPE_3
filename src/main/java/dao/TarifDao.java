package dao;

import model.Tarif;

import java.sql.SQLException;
import java.util.List;

public interface TarifDao {

    List<Tarif> findAll() throws SQLException;

    List<Tarif> findActifs() throws SQLException;

    Tarif findById(int idTarif) throws SQLException;

    void update(Tarif tarif) throws SQLException;
}
