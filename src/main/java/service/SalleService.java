package service;

import dao.SalleDao;
import exception.AuthentificationException;
import exception.EntiteIntrouvableException;
import exception.ValidationException;
import impl.SalleDaoImpl;
import model.Salle;
import model.Utilisateur;

import java.sql.SQLException;
import java.util.List;

public class SalleService {

    private final SalleDao salleDao;

    public SalleService(SalleDao salleDao) {
        this.salleDao = salleDao;
    }

    public SalleService() {
        this(new SalleDaoImpl());
    }

    public List<Salle> listerSalles() throws SQLException {
        return salleDao.findAll();
    }

    public List<Salle> rechercherSalles(String nom, Integer capaciteMin, String equipement)
            throws ValidationException, SQLException {
        if (capaciteMin != null && capaciteMin <= 0) {
            throw new ValidationException("La capacité minimale doit être supérieure à 0.");
        }
        return salleDao.rechercher(nom, capaciteMin, equipement);
    }

    public Salle ajouterSalle(Salle salle, Utilisateur utilisateur)
            throws AuthentificationException, ValidationException, SQLException {
        if (utilisateur == null || !utilisateur.estManagerOuPlus()) {
            throw new AuthentificationException("Action réservée au manager ou à l'administrateur.");
        }
        validerSalle(salle);
        nettoyerSalle(salle);

        if (salleDao.findByNom(salle.getNom()) != null) {
            throw new ValidationException("Une salle portant le nom '" + salle.getNom() + "' existe déjà.");
        }
        return salleDao.insert(salle);
    }

    public void modifierSalle(Salle salle, Utilisateur utilisateur)
            throws AuthentificationException, ValidationException, EntiteIntrouvableException, SQLException {
        if (utilisateur == null || !utilisateur.estManagerOuPlus()) {
            throw new AuthentificationException("Action réservée au manager ou à l'administrateur.");
        }
        if (salle == null || salle.getIdSalle() <= 0) {
            throw new ValidationException("Veuillez sélectionner une salle à modifier.");
        }
        validerSalle(salle);
        nettoyerSalle(salle);

        if (salleDao.findById(salle.getIdSalle()) == null) {
            throw new EntiteIntrouvableException("Salle introuvable (ID=" + salle.getIdSalle() + ").");
        }
        Salle existante = salleDao.findByNom(salle.getNom());
        if (existante != null && existante.getIdSalle() != salle.getIdSalle()) {
            throw new ValidationException("Une autre salle porte déjà le nom '" + salle.getNom() + "'.");
        }
        salleDao.update(salle);
    }

    public void supprimerSalle(int idSalle, Utilisateur utilisateur)
            throws AuthentificationException, ValidationException, EntiteIntrouvableException, SQLException {
        if (utilisateur == null || !utilisateur.estAdmin()) {
            throw new AuthentificationException("Action réservée à l'administrateur : suppression refusée.");
        }
        if (idSalle <= 0) {
            throw new ValidationException("Veuillez sélectionner une salle à supprimer.");
        }
        if (!salleDao.delete(idSalle)) {
            throw new EntiteIntrouvableException("Salle introuvable (ID=" + idSalle + ").");
        }
    }

    // Ajout : modification ciblée de l'état d'une salle (DISPONIBLE ou EN_MAINTENANCE), réservée Manager/Admin
    public void modifierEtatSalle(int idSalle, String nouvelEtat, Utilisateur utilisateur)
            throws AuthentificationException, ValidationException, EntiteIntrouvableException, SQLException {
        if (utilisateur == null || !utilisateur.estManagerOuPlus()) {
            throw new AuthentificationException("Action réservée au manager ou à l'administrateur.");
        }
        if (idSalle <= 0) {
            throw new ValidationException("Veuillez sélectionner une salle.");
        }
        String etatPropre = normaliserEtat(nouvelEtat);
        if (salleDao.findById(idSalle) == null) {
            throw new EntiteIntrouvableException("Salle introuvable (ID=" + idSalle + ").");
        }
        salleDao.updateEtat(idSalle, etatPropre);
    }

    private void validerSalle(Salle salle) throws ValidationException {
        if (salle == null) {
            throw new ValidationException("Les informations de la salle sont manquantes.");
        }
        if (salle.getNom() == null || salle.getNom().trim().length() < 2) {
            throw new ValidationException("Le nom de la salle doit contenir au moins 2 caractères.");
        }
        if (salle.getNom().trim().length() > 50) {
            throw new ValidationException("Le nom de la salle ne doit pas dépasser 50 caractères.");
        }
        if (salle.getCapacite() <= 0 || salle.getCapacite() > 1000) {
            throw new ValidationException("La capacité doit être comprise entre 1 et 1000 places.");
        }
        if (salle.getEquipement() != null && salle.getEquipement().trim().length() > 100) {
            throw new ValidationException("L'équipement ne doit pas dépasser 100 caractères.");
        }
        // Ajout : valide l'état de la salle s'il est renseigné
        if (salle.getEtat() != null && !salle.getEtat().isBlank()) {
            normaliserEtat(salle.getEtat());
        }
    }

    private void nettoyerSalle(Salle salle) {
        salle.setNom(salle.getNom().trim());
        salle.setEquipement(salle.getEquipement() != null ? salle.getEquipement().trim() : "");
        // Ajout : normalise l'état de la salle (DISPONIBLE par défaut)
        String etat = salle.getEtat();
        salle.setEtat(etat != null && !etat.isBlank() ? etat.trim().toUpperCase() : Salle.ETAT_DISPONIBLE);
    }

    // Ajout : contrôle et normalise les deux états autorisés d'une salle
    private String normaliserEtat(String etat) throws ValidationException {
        if (etat == null || etat.isBlank()) {
            throw new ValidationException("L'état de la salle est obligatoire ('DISPONIBLE' ou 'EN_MAINTENANCE').");
        }
        String etatPropre = etat.trim().toUpperCase();
        if (!Salle.ETAT_DISPONIBLE.equals(etatPropre) && !Salle.ETAT_EN_MAINTENANCE.equals(etatPropre)) {
            throw new ValidationException("L'état de la salle doit être 'DISPONIBLE' ou 'EN_MAINTENANCE'.");
        }
        return etatPropre;
    }
}
