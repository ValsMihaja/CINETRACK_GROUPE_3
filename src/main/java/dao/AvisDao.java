package dao;

import model.Avis;

import java.sql.SQLException;
import java.util.List;

public interface AvisDao {

    List<Avis> findAll() throws SQLException;

    List<Avis> findByFilm(int idFilm) throws SQLException;

    Avis insert(Avis avis) throws SQLException;

    boolean delete(int idAvis) throws SQLException;
}
