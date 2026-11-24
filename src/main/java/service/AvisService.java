package service;

import dao.AvisDao;
import exception.AuthentificationException;
import exception.EntiteIntrouvableException;
import exception.ValidationException;
import impl.AvisDaoImpl;
import model.Avis;
import model.Utilisateur;

import java.sql.SQLException;
import java.util.List;

public class AvisService {

    private final AvisDao avisDao;

    public AvisService(AvisDao avisDao) {
        this.avisDao = avisDao;
    }

    public AvisService() {
        this(new AvisDaoImpl());
    }

    public List<Avis> listerAvis() throws SQLException {
        return avisDao.findAll();
    }

    public List<Avis> listerAvisParFilm(int idFilm) throws SQLException {
        if (idFilm <= 0) {
            return avisDao.findAll();
        }
        return avisDao.findByFilm(idFilm);
    }

    public Avis ajouterAvis(Avis avis) throws ValidationException, SQLException {
        if (avis == null) {
            throw new ValidationException("Les informations de l'avis sont manquantes.");
        }
        if (avis.getIdFilm() <= 0) {
            throw new ValidationException("Veuillez sélectionner un film.");
        }
        if (avis.getIdClient() <= 0) {
            throw new ValidationException("Veuillez sélectionner un client.");
        }
        if (avis.getNote() < 0 || avis.getNote() > 10) {
            throw new ValidationException("La note doit être comprise entre 0 et 10.");
        }
        if (avis.getCommentaire() == null || avis.getCommentaire().trim().isEmpty()) {
            throw new ValidationException("Veuillez saisir un commentaire.");
        }
        if (avis.getCommentaire().trim().length() > 500) {
            throw new ValidationException("Le commentaire ne doit pas dépasser 500 caractères.");
        }

        avis.setCommentaire(avis.getCommentaire().trim());
        return avisDao.insert(avis);
    }

    public void supprimerAvis(int idAvis, Utilisateur utilisateur)
            throws AuthentificationException, ValidationException, EntiteIntrouvableException, SQLException {
        if (utilisateur == null || !utilisateur.estAdmin()) {
            throw new AuthentificationException("Action réservée à l'administrateur : suppression refusée.");
        }
        if (idAvis <= 0) {
            throw new ValidationException("Veuillez sélectionner un avis à supprimer.");
        }
        if (!avisDao.delete(idAvis)) {
            throw new EntiteIntrouvableException("Avis introuvable (ID=" + idAvis + ").");
        }
    }
}
