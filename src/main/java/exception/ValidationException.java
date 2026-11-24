package exception;

/**
 * Exception levée lorsqu'une saisie utilisateur est invalide ou incomplète.
 */
public class ValidationException extends CineTrackException {

    public ValidationException(String message) {
        super(message);
    }
}
