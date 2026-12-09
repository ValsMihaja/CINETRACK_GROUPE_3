package service;

import dao.FilmDao;
import dao.SalleDao;
import dao.SeanceDao;
import exception.AuthentificationException;
import exception.EntiteIntrouvableException;
import exception.ValidationException;
import impl.FilmDaoImpl;
import impl.SalleDaoImpl;
import impl.SeanceDaoImpl;
import model.Film;
import model.Salle;
import model.Seance;
import model.Utilisateur;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SeanceService {

    private final SeanceDao seanceDao;
    private final FilmDao filmDao;
    private final SalleDao salleDao;

    public SeanceService(SeanceDao seanceDao, FilmDao filmDao, SalleDao salleDao) {
        this.seanceDao = seanceDao;
        this.filmDao = filmDao;
        this.salleDao = salleDao;
    }

    public SeanceService(SeanceDao seanceDao) {
        this(seanceDao, new FilmDaoImpl(), new SalleDaoImpl());
    }

    public SeanceService() {
        this(new SeanceDaoImpl(), new FilmDaoImpl(), new SalleDaoImpl());
    }

    public List<Seance> listerSeances() throws SQLException {
        return seanceDao.findAll();
    }

    // Ajout : retourne uniquement les séances à venir (utilisé par la billetterie)
    public List<Seance> listerSeancesAVenir() throws SQLException {
        List<Seance> aVenir = new ArrayList<>();
        for (Seance seance : seanceDao.findAll()) {
            if (!seance.estPassee()) {
                aVenir.add(seance);
            }
        }
        return aVenir;
    }

    public List<Seance> rechercherSeances(LocalDate date, Integer idSalle, Integer idFilm) throws SQLException {
        return seanceDao.rechercher(date, idSalle, idFilm);
    }

    public Seance ajouterSeance(Seance seance, Utilisateur utilisateur)
            throws AuthentificationException, ValidationException, SQLException {
        if (utilisateur == null || !utilisateur.estManagerOuPlus()) {
            throw new AuthentificationException("Action réservée au manager ou à l'administrateur.");
        }
        validerEtPreparerSeance(seance, 0);

        try {
            return seanceDao.insert(seance);
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("Conflit de planification")) {
                throw new ValidationException("Conflit d'horaire détecté dans cette salle sur ce créneau.");
            }
            // Ajout : traduction défensive du message trigger PostgreSQL si la salle est en maintenance
            if (e.getMessage() != null && e.getMessage().contains("Salle en maintenance")) {
                throw new ValidationException("Impossible de programmer une séance : cette salle est en maintenance.");
            }
            throw e;
        }
    }

    public void modifierSeance(Seance seance, Utilisateur utilisateur)
            throws AuthentificationException, ValidationException, EntiteIntrouvableException, SQLException {
        if (utilisateur == null || !utilisateur.estManagerOuPlus()) {
            throw new AuthentificationException("Action réservée au manager ou à l'administrateur.");
        }
        if (seance == null || seance.getIdSeance() <= 0) {
            throw new ValidationException("Veuillez sélectionner une séance à modifier.");
        }
        if (seanceDao.findById(seance.getIdSeance()) == null) {
            throw new EntiteIntrouvableException("Séance introuvable (ID=" + seance.getIdSeance() + ").");
        }
        validerEtPreparerSeance(seance, seance.getIdSeance());

        try {
            seanceDao.update(seance);
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("Conflit de planification")) {
                throw new ValidationException("Conflit d'horaire détecté dans cette salle sur ce créneau.");
            }
            // Ajout : traduction défensive du message trigger PostgreSQL si la salle est en maintenance
            if (e.getMessage() != null && e.getMessage().contains("Salle en maintenance")) {
                throw new ValidationException("Impossible de programmer une séance : cette salle est en maintenance.");
            }
            throw e;
        }
    }

    public void supprimerSeance(int idSeance, Utilisateur utilisateur)
            throws AuthentificationException, ValidationException, EntiteIntrouvableException, SQLException {
        if (utilisateur == null || !utilisateur.estAdmin()) {
            throw new AuthentificationException("Action réservée à l'administrateur : suppression refusée.");
        }
        if (idSeance <= 0) {
            throw new ValidationException("Veuillez sélectionner une séance à supprimer.");
        }
        if (!seanceDao.delete(idSeance)) {
            throw new EntiteIntrouvableException("Séance introuvable (ID=" + idSeance + ").");
        }
    }

    private void validerEtPreparerSeance(Seance seance, int idSeanceExclue)
            throws ValidationException, SQLException {
        if (seance == null) {
            throw new ValidationException("Les informations de la séance sont manquantes.");
        }
        if (seance.getIdFilm() <= 0) {
            throw new ValidationException("Veuillez choisir un film.");
        }
        if (seance.getIdSalle() <= 0) {
            throw new ValidationException("Veuillez choisir une salle.");
        }
        if (seance.getDateSeance() == null) {
            throw new ValidationException("La date de la séance est obligatoire.");
        }
        if (seance.getHeure() == null) {
            throw new ValidationException("L'heure de la séance est obligatoire.");
        }
        // Ajout : empêche de programmer ou modifier une séance à une date/heure passée
        if (seance.estPassee()) {
            throw new ValidationException("Impossible de programmer une séance à une date ou heure déjà passée.");
        }

        Film film = filmDao.findById(seance.getIdFilm());
        if (film == null) {
            throw new ValidationException("Le film sélectionné n'existe pas.");
        }

        Salle salle = salleDao.findById(seance.getIdSalle());
        if (salle == null) {
            throw new ValidationException("La salle sélectionnée n'existe pas.");
        }
        // Ajout : interdit la programmation d'une séance dans une salle en maintenance
        if (salle.estEnMaintenance()) {
            throw new ValidationException(
                    "Impossible de programmer une séance : la salle '" + salle.getNom() + "' est en maintenance."
            );
        }

        if (idSeanceExclue == 0 && seance.getPlacesDispo() <= 0) {
            seance.setPlacesDispo(salle.getCapacite());
        }
        if (seance.getPlacesDispo() < 0 || seance.getPlacesDispo() > salle.getCapacite()) {
            throw new ValidationException(
                    "Le nombre de places doit être compris entre 0 et " + salle.getCapacite() + "."
            );
        }

        boolean conflit = seanceDao.existeConflit(
                seance.getIdSalle(),
                seance.getDateSeance(),
                seance.getHeure(),
                film.getDuree(),
                idSeanceExclue
        );
        if (conflit) {
            throw new ValidationException(
                    "Conflit d'horaire : une autre séance chevauche ce créneau dans " + salle.getNom() + "."
            );
        }
    }
}
