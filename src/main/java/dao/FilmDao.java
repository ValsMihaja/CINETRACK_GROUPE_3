package dao;

import model.Film;

import java.sql.SQLException;
import java.util.List;

public interface FilmDao {

    List<Film> findAll() throws SQLException;

    Film findById(int idFilm) throws SQLException;

    List<Film> rechercher(String motCle, String genre, Integer dureeMax, Double noteMin) throws SQLException;

    List<String> findAllGenres() throws SQLException;

    Film insert(Film film) throws SQLException;

    boolean update(Film film) throws SQLException;

    boolean delete(int idFilm) throws SQLException;
}
