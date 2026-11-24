package service;

import dao.UtilisateurDao;
import exception.AuthentificationException;
import exception.ValidationException;
import impl.UtilisateurDaoImpl;
import model.Utilisateur;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;

public class AuthentificationService {

    private final UtilisateurDao utilisateurDao;

    public AuthentificationService(UtilisateurDao utilisateurDao) {
        this.utilisateurDao = utilisateurDao;
    }

    public AuthentificationService() {
        this(new UtilisateurDaoImpl());
    }

    public Utilisateur connecter(String login, String motDePasse)
            throws ValidationException, AuthentificationException, SQLException {
        if (login == null || login.isBlank() || motDePasse == null || motDePasse.isBlank()) {
            throw new ValidationException("Veuillez saisir votre identifiant et votre mot de passe.");
        }

        String loginPropre = login.trim();
        Utilisateur utilisateur = utilisateurDao.findByLogin(loginPropre);

        if (utilisateur == null) {
            utilisateurDao.enregistrerTentativeConnexion(loginPropre, false);
            throw new AuthentificationException("Identifiant ou mot de passe incorrect.");
        }

        if (utilisateur.estCompteVerrouille()) {
            throw new AuthentificationException("Ce compte est bloqué. Contactez un administrateur.");
        }

        boolean motDePasseValide = false;
        try {
            if (utilisateur.getMotDePasse() != null && utilisateur.getMotDePasse().startsWith("$2")) {
                motDePasseValide = BCrypt.checkpw(motDePasse, utilisateur.getMotDePasse());
            }
        } catch (IllegalArgumentException ignored) {
            motDePasseValide = false;
        }

        if (!motDePasseValide) {
            utilisateurDao.enregistrerTentativeConnexion(loginPropre, false);
            int nouvellesTentatives = utilisateur.getTentativesEchouees() + 1;
            if (nouvellesTentatives >= 3) {
                throw new AuthentificationException(
                        "Mot de passe incorrect. Compte bloqué après 3 tentatives échouées.");
            }
            throw new AuthentificationException(
                    "Identifiant ou mot de passe incorrect (" + nouvellesTentatives + "/3).");
        }

        utilisateurDao.enregistrerTentativeConnexion(loginPropre, true);
        utilisateur.setTentativesEchouees(0);
        SessionUtilisateur.setUtilisateurConnecte(utilisateur);
        return utilisateur;
    }

    public void deconnecter() {
        SessionUtilisateur.deconnecter();
    }
}
