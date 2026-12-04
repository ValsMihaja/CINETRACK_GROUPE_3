package dao;

import model.StatChiffreAffaires;
import model.StatFilm;
import model.StatOccupation;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface StatistiqueDao {

    List<StatFilm> findFilmsLesPlusReserves(LocalDate dateDebut, LocalDate dateFin) throws SQLException;

    List<StatOccupation> findTauxOccupation(LocalDate dateDebut, LocalDate dateFin) throws SQLException;

    List<StatChiffreAffaires> findChiffreAffairesParJour(LocalDate dateDebut, LocalDate dateFin) throws SQLException;

    List<StatChiffreAffaires> findChiffreAffairesParMois() throws SQLException;
}
