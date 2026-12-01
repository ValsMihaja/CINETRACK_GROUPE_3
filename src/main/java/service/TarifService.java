package service;

import dao.TarifDao;
import exception.AuthentificationException;
import exception.EntiteIntrouvableException;
import exception.ValidationException;
import impl.TarifDaoImpl;
import model.Tarif;
import model.Utilisateur;

import java.sql.SQLException;
import java.util.List;

public class TarifService {

    private final TarifDao tarifDao;

    public TarifService(TarifDao tarifDao) {
        this.tarifDao = tarifDao;
    }

    public TarifService() {
        this(new TarifDaoImpl());
    }

    public List<Tarif> listerTarifs() throws SQLException {
        return tarifDao.findAll();
    }

    public List<Tarif> listerTarifsActifs() throws SQLException {
        return tarifDao.findActifs();
    }

    public void modifierTarif(Tarif tarif, Utilisateur utilisateur)
            throws AuthentificationException, ValidationException, EntiteIntrouvableException, SQLException {
        if (utilisateur == null || !utilisateur.estManagerOuPlus()) {
            throw new AuthentificationException("Action réservée au manager ou à l'administrateur.");
        }
        if (tarif == null || tarif.getIdTarif() <= 0) {
            throw new ValidationException("Veuillez sélectionner un tarif à modifier.");
        }
        if (tarif.getLibelle() == null || tarif.getLibelle().trim().length() < 2) {
            throw new ValidationException("Le libellé du tarif doit contenir au moins 2 caractères.");
        }
        if (tarif.getLibelle().trim().length() > 60) {
            throw new ValidationException("Le libellé du tarif ne doit pas dépasser 60 caractères.");
        }
        if (tarif.getPrixUnitaire() < 0) {
            throw new ValidationException("Le prix unitaire ne peut pas être négatif.");
        }
        if (tarif.getDescription() != null && tarif.getDescription().trim().length() > 200) {
            throw new ValidationException("La description ne doit pas dépasser 200 caractères.");
        }
        if (tarifDao.findById(tarif.getIdTarif()) == null) {
            throw new EntiteIntrouvableException("Tarif introuvable (ID=" + tarif.getIdTarif() + ").");
        }

        tarif.setLibelle(tarif.getLibelle().trim());
        tarif.setDescription(tarif.getDescription() != null ? tarif.getDescription().trim() : "");
        tarifDao.update(tarif);
    }
}
