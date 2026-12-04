package dao;

import model.LogSecurite;

import java.sql.SQLException;
import java.util.List;

public interface LogSecuriteDao {

    List<LogSecurite> findAll() throws SQLException;

    List<LogSecurite> rechercher(String action, String motCle) throws SQLException;

    List<String> findAllActions() throws SQLException;

    void insert(LogSecurite log) throws SQLException;
}
