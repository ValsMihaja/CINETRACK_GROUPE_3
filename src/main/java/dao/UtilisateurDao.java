package dao;

import model.Utilisateur;

import java.sql.SQLException;

public interface UtilisateurDao {

    Utilisateur findByLogin(String login) throws SQLException;

    void enregistrerTentativeConnexion(String login, boolean succes) throws SQLException;
}
