package service;

import model.Utilisateur;

/**
 * Conserve en mémoire l'utilisateur actuellement connecté dans l'application.
 */
public final class SessionUtilisateur {

    private static Utilisateur utilisateurConnecte;

    private SessionUtilisateur() {
    }

    public static Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
    }

    public static void setUtilisateurConnecte(Utilisateur utilisateur) {
        utilisateurConnecte = utilisateur;
    }

    public static boolean estConnecte() {
        return utilisateurConnecte != null;
    }

    public static boolean estAdmin() {
        return utilisateurConnecte != null && utilisateurConnecte.estAdmin();
    }

    public static boolean estManagerOuPlus() {
        return utilisateurConnecte != null && utilisateurConnecte.estManagerOuPlus();
    }

    public static void deconnecter() {
        utilisateurConnecte = null;
    }
}
