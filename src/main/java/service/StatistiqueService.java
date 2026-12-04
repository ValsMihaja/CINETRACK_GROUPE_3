package service;

import dao.StatistiqueDao;
import exception.ValidationException;
import impl.StatistiqueDaoImpl;
import model.StatChiffreAffaires;
import model.StatFilm;
import model.StatOccupation;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class StatistiqueService {

    private final StatistiqueDao statistiqueDao;

    public StatistiqueService(StatistiqueDao statistiqueDao) {
        this.statistiqueDao = statistiqueDao;
    }

    public StatistiqueService() {
        this(new StatistiqueDaoImpl());
    }

    public List<StatFilm> listerFilmsLesPlusReserves(LocalDate dateDebut, LocalDate dateFin)
            throws ValidationException, SQLException {
        verifierPeriode(dateDebut, dateFin);
        return statistiqueDao.findFilmsLesPlusReserves(dateDebut, dateFin);
    }

    public List<StatOccupation> listerTauxOccupation(LocalDate dateDebut, LocalDate dateFin)
            throws ValidationException, SQLException {
        verifierPeriode(dateDebut, dateFin);
        return statistiqueDao.findTauxOccupation(dateDebut, dateFin);
    }

    public List<StatChiffreAffaires> listerChiffreAffairesParJour(LocalDate dateDebut, LocalDate dateFin)
            throws ValidationException, SQLException {
        verifierPeriode(dateDebut, dateFin);
        return statistiqueDao.findChiffreAffairesParJour(dateDebut, dateFin);
    }

    public List<StatChiffreAffaires> listerChiffreAffairesParMois() throws SQLException {
        return statistiqueDao.findChiffreAffairesParMois();
    }

    public double calculerChiffreAffairesTotal(List<StatFilm> statsFilms) {
        double total = 0.0;
        if (statsFilms != null) {
            for (StatFilm stat : statsFilms) {
                total += stat.getChiffreAffaires();
            }
        }
        return Math.round(total * 100.0) / 100.0;
    }

    public int calculerTotalPlacesVendues(List<StatFilm> statsFilms) {
        int total = 0;
        if (statsFilms != null) {
            for (StatFilm stat : statsFilms) {
                total += stat.getPlacesVendues();
            }
        }
        return total;
    }

    public double calculerTauxOccupationMoyen(List<StatOccupation> occupations) {
        if (occupations == null || occupations.isEmpty()) {
            return 0.0;
        }
        double somme = 0.0;
        for (StatOccupation occ : occupations) {
            somme += occ.getTauxOccupation();
        }
        return Math.round((somme / occupations.size()) * 10.0) / 10.0;
    }

    private void verifierPeriode(LocalDate dateDebut, LocalDate dateFin) throws ValidationException {
        if (dateDebut != null && dateFin != null && dateDebut.isAfter(dateFin)) {
            throw new ValidationException("La date de début ne peut pas être postérieure à la date de fin.");
        }
    }
}
