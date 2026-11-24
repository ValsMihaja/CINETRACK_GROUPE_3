package exception;

/**
 * Exception levée lors d'un échec de connexion, d'un compte bloqué ou d'un droit insuffisant.
 */
public class AuthentificationException extends CineTrackException {

    public AuthentificationException(String message) {
        super(message);
    }
}
