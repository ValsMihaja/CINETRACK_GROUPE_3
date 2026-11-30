package dao;

import model.Seance;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface SeanceDao {

    List<Seance> findAll() throws SQLException;

    Seance findById(int idSeance) throws SQLException;

    List<Seance> rechercher(LocalDate date, Integer idSalle, Integer idFilm) throws SQLException;

    boolean existeConflit(int idSalle, LocalDate dateSeance, LocalTime heureDebut, int dureeMinutes,
                          int idSeanceExclue) throws SQLException;

    Seance insert(Seance seance) throws SQLException;

    void update(Seance seance) throws SQLException;

    boolean delete(int idSeance) throws SQLException;
}
