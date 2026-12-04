package dao;

import model.Utilisateur;

import java.sql.SQLException;
import java.util.List;

public interface UtilisateurDao {

    List<Utilisateur> findAll() throws SQLException;

    Utilisateur findById(int idUtilisateur) throws SQLException;

    Utilisateur findByLogin(String login) throws SQLException;

    Utilisateur insert(Utilisateur utilisateur) throws SQLException;

    void debloquer(int idUtilisateur) throws SQLException;

    void bloquer(int idUtilisateur) throws SQLException;

    boolean delete(int idUtilisateur) throws SQLException;

    void enregistrerTentativeConnexion(String login, boolean succes) throws SQLException;
}
