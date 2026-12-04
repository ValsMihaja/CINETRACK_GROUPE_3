package service;

import dao.LogSecuriteDao;
import dao.UtilisateurDao;
import exception.AuthentificationException;
import exception.EntiteIntrouvableException;
import exception.ValidationException;
import impl.LogSecuriteDaoImpl;
import impl.UtilisateurDaoImpl;
import model.LogSecurite;
import model.Utilisateur;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;
import java.util.List;

public class AdministrationService {

    private final UtilisateurDao utilisateurDao;
    private final LogSecuriteDao logSecuriteDao;

    public AdministrationService(UtilisateurDao utilisateurDao, LogSecuriteDao logSecuriteDao) {
        this.utilisateurDao = utilisateurDao;
        this.logSecuriteDao = logSecuriteDao;
    }

    public AdministrationService() {
        this(new UtilisateurDaoImpl(), new LogSecuriteDaoImpl());
    }

    public List<Utilisateur> listerUtilisateurs(Utilisateur admin)
            throws AuthentificationException, SQLException {
        verifierAdmin(admin);
        return utilisateurDao.findAll();
    }

    public Utilisateur creerUtilisateur(String login, String motDePasseClair, String nom,
                                        String prenom, String role, Utilisateur admin)
            throws AuthentificationException, ValidationException, SQLException {
        verifierAdmin(admin);

        if (login == null || login.trim().length() < 3) {
            throw new ValidationException("L'identifiant (login) doit contenir au moins 3 caractères.");
        }
        if (login.trim().length() > 50) {
            throw new ValidationException("L'identifiant ne doit pas dépasser 50 caractères.");
        }
        if (motDePasseClair == null || motDePasseClair.length() < 6) {
            throw new ValidationException("Le mot de passe doit contenir au moins 6 caractères.");
        }
        if (nom == null || nom.trim().isEmpty()) {
            throw new ValidationException("Le nom est obligatoire.");
        }

        String rolePropre = role != null ? role.trim().toUpperCase() : "";
        if (!"ADMIN".equals(rolePropre) && !"MANAGER".equals(rolePropre) && !"CAISSIER".equals(rolePropre)) {
            throw new ValidationException("Le rôle doit être ADMIN, MANAGER ou CAISSIER.");
        }

        String loginPropre = login.trim();
        if (utilisateurDao.findByLogin(loginPropre) != null) {
            throw new ValidationException("Cet identifiant est déjà utilisé : " + loginPropre);
        }

        String hash = BCrypt.hashpw(motDePasseClair, BCrypt.gensalt(10));
        Utilisateur nouveau = new Utilisateur(
                loginPropre,
                hash,
                nom.trim(),
                prenom != null ? prenom.trim() : "",
                rolePropre
        );

        Utilisateur cree = utilisateurDao.insert(nouveau);
        journaliser(admin, "CREATION_UTILISATEUR", "utilisateurs",
                "Création du compte " + cree.getLogin() + " (rôle " + cree.getRole() + ")");
        return cree;
    }

    public void debloquerCompte(int idUtilisateur, Utilisateur admin)
            throws AuthentificationException, ValidationException, EntiteIntrouvableException, SQLException {
        verifierAdmin(admin);
        if (idUtilisateur <= 0) {
            throw new ValidationException("Veuillez sélectionner un utilisateur.");
        }
        Utilisateur cible = utilisateurDao.findById(idUtilisateur);
        if (cible == null) {
            throw new EntiteIntrouvableException("Utilisateur introuvable (ID=" + idUtilisateur + ").");
        }

        utilisateurDao.debloquer(idUtilisateur);
        journaliser(admin, "DEBLOCAGE_COMPTE", "utilisateurs",
                "Compte débloqué : " + cible.getLogin() + " (ID=" + idUtilisateur + ")");
    }

    public void bloquerCompte(int idUtilisateur, Utilisateur admin)
            throws AuthentificationException, ValidationException, EntiteIntrouvableException, SQLException {
        verifierAdmin(admin);
        if (idUtilisateur <= 0) {
            throw new ValidationException("Veuillez sélectionner un utilisateur.");
        }
        if (admin.getIdUtilisateur() == idUtilisateur) {
            throw new ValidationException("Impossible de bloquer votre propre compte administrateur.");
        }
        Utilisateur cible = utilisateurDao.findById(idUtilisateur);
        if (cible == null) {
            throw new EntiteIntrouvableException("Utilisateur introuvable (ID=" + idUtilisateur + ").");
        }

        utilisateurDao.bloquer(idUtilisateur);
        journaliser(admin, "BLOCAGE_COMPTE", "utilisateurs",
                "Compte bloqué : " + cible.getLogin() + " (ID=" + idUtilisateur + ")");
    }

    public void supprimerUtilisateur(int idUtilisateur, Utilisateur admin)
            throws AuthentificationException, ValidationException, EntiteIntrouvableException, SQLException {
        verifierAdmin(admin);
        if (idUtilisateur <= 0) {
            throw new ValidationException("Veuillez sélectionner un utilisateur.");
        }
        if (admin.getIdUtilisateur() == idUtilisateur) {
            throw new ValidationException("Impossible de supprimer votre propre compte.");
        }
        Utilisateur cible = utilisateurDao.findById(idUtilisateur);
        if (cible == null) {
            throw new EntiteIntrouvableException("Utilisateur introuvable (ID=" + idUtilisateur + ").");
        }

        if (!utilisateurDao.delete(idUtilisateur)) {
            throw new EntiteIntrouvableException("Utilisateur introuvable (ID=" + idUtilisateur + ").");
        }
        journaliser(admin, "SUPPRESSION_UTILISATEUR", "utilisateurs",
                "Compte supprimé : " + cible.getLogin() + " (ID=" + idUtilisateur + ")");
    }

    public List<LogSecurite> listerLogs(Utilisateur admin)
            throws AuthentificationException, SQLException {
        verifierAdmin(admin);
        return logSecuriteDao.findAll();
    }

    public List<LogSecurite> rechercherLogs(String action, String motCle, Utilisateur admin)
            throws AuthentificationException, SQLException {
        verifierAdmin(admin);
        return logSecuriteDao.rechercher(action, motCle);
    }

    public List<String> listerActionsLogs(Utilisateur admin)
            throws AuthentificationException, SQLException {
        verifierAdmin(admin);
        return logSecuriteDao.findAllActions();
    }

    private void verifierAdmin(Utilisateur utilisateur) throws AuthentificationException {
        if (utilisateur == null || !utilisateur.estAdmin()) {
            throw new AuthentificationException("Accès réservé à l'administrateur.");
        }
    }

    private void journaliser(Utilisateur admin, String action, String table, String details) throws SQLException {
        LogSecurite log = new LogSecurite(
                0,
                admin.getIdUtilisateur() > 0 ? admin.getIdUtilisateur() : null,
                admin.getLogin(),
                action,
                table,
                details,
                null
        );
        logSecuriteDao.insert(log);
    }
}
