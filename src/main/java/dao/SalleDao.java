package dao;

import model.Salle;

import java.sql.SQLException;
import java.util.List;

public interface SalleDao {

    List<Salle> findAll() throws SQLException;

    Salle findById(int idSalle) throws SQLException;

    Salle findByNom(String nom) throws SQLException;

    List<Salle> rechercher(String nom, Integer capaciteMin, String equipement) throws SQLException;

    Salle insert(Salle salle) throws SQLException;

    boolean update(Salle salle) throws SQLException;

    // Ajout : mise à jour ciblée de l'état d'une salle (DISPONIBLE / EN_MAINTENANCE)
    boolean updateEtat(int idSalle, String etat) throws SQLException;

    boolean delete(int idSalle) throws SQLException;
}
