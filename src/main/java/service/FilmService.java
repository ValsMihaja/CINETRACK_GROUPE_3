package service;

import dao.FilmDao;
import exception.AuthentificationException;
import exception.EntiteIntrouvableException;
import exception.ValidationException;
import impl.FilmDaoImpl;
import model.Film;
import model.Utilisateur;

import java.sql.SQLException;
import java.util.List;

public class FilmService {

    private final FilmDao filmDao;

    public FilmService(FilmDao filmDao) {
        this.filmDao = filmDao;
    }

    public FilmService() {
        this(new FilmDaoImpl());
    }

    public List<Film> listerFilms() throws SQLException {
        return filmDao.findAll();
    }

    public List<Film> rechercherFilms(String motCle, String genre, Integer dureeMax, Double noteMin)
            throws ValidationException, SQLException {
        if (dureeMax != null && dureeMax <= 0) {
            throw new ValidationException("La durée maximale de recherche doit être supérieure à 0.");
        }
        if (noteMin != null && (noteMin < 0 || noteMin > 10)) {
            throw new ValidationException("La note minimale de recherche doit être comprise entre 0 et 10.");
        }
        return filmDao.rechercher(motCle, genre, dureeMax, noteMin);
    }

    public List<String> listerGenres() throws SQLException {
        return filmDao.findAllGenres();
    }

    public Film ajouterFilm(Film film, Utilisateur utilisateur)
            throws AuthentificationException, ValidationException, SQLException {
        if (utilisateur == null || !utilisateur.estManagerOuPlus()) {
            throw new AuthentificationException("Action réservée au manager ou à l'administrateur.");
        }
        validerFilm(film);
        nettoyerFilm(film);
        return filmDao.insert(film);
    }

    public void modifierFilm(Film film, Utilisateur utilisateur)
            throws AuthentificationException, ValidationException, EntiteIntrouvableException, SQLException {
        if (utilisateur == null || !utilisateur.estManagerOuPlus()) {
            throw new AuthentificationException("Action réservée au manager ou à l'administrateur.");
        }
        if (film == null || film.getIdFilm() <= 0) {
            throw new ValidationException("Veuillez sélectionner un film à modifier.");
        }
        validerFilm(film);
        nettoyerFilm(film);

        if (filmDao.findById(film.getIdFilm()) == null) {
            throw new EntiteIntrouvableException("Film introuvable (ID=" + film.getIdFilm() + ").");
        }
        filmDao.update(film);
    }

    public void supprimerFilm(int idFilm, Utilisateur utilisateur)
            throws AuthentificationException, ValidationException, EntiteIntrouvableException, SQLException {
        if (utilisateur == null || !utilisateur.estAdmin()) {
            throw new AuthentificationException("Action réservée à l'administrateur : suppression refusée.");
        }
        if (idFilm <= 0) {
            throw new ValidationException("Veuillez sélectionner un film à supprimer.");
        }
        if (!filmDao.delete(idFilm)) {
            throw new EntiteIntrouvableException("Film introuvable (ID=" + idFilm + ").");
        }
    }

    private void validerFilm(Film film) throws ValidationException {
        if (film == null) {
            throw new ValidationException("Les informations du film sont manquantes.");
        }
        if (film.getTitre() == null || film.getTitre().trim().length() < 2) {
            throw new ValidationException("Le titre du film doit contenir au moins 2 caractères.");
        }
        if (film.getTitre().trim().length() > 100) {
            throw new ValidationException("Le titre du film ne doit pas dépasser 100 caractères.");
        }
        if (film.getGenre() == null || film.getGenre().trim().isEmpty()) {
            throw new ValidationException("Le genre du film est obligatoire.");
        }
        if (film.getGenre().trim().length() > 50) {
            throw new ValidationException("Le genre du film ne doit pas dépasser 50 caractères.");
        }
        if (film.getDuree() <= 0 || film.getDuree() > 600) {
            throw new ValidationException("La durée du film doit être comprise entre 1 et 600 minutes.");
        }
        if (film.getNote() < 0 || film.getNote() > 10) {
            throw new ValidationException("La note du film doit être comprise entre 0 et 10.");
        }
        if (film.getSynopsis() != null && film.getSynopsis().trim().length() > 1000) {
            throw new ValidationException("Le synopsis ne doit pas dépasser 1000 caractères.");
        }
    }

    private void nettoyerFilm(Film film) {
        film.setTitre(film.getTitre().trim());
        film.setGenre(film.getGenre().trim());
        film.setSynopsis(film.getSynopsis() != null ? film.getSynopsis().trim() : "");
    }
}
