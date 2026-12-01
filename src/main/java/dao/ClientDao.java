package dao;

import model.Client;

import java.sql.SQLException;
import java.util.List;

public interface ClientDao {

    List<Client> findAll() throws SQLException;

    Client findById(int idClient) throws SQLException;

    Client findByEmail(String email) throws SQLException;

    List<Client> rechercher(String motCle) throws SQLException;

    Client insert(Client client) throws SQLException;

    void update(Client client) throws SQLException;

    boolean delete(int idClient) throws SQLException;
}
