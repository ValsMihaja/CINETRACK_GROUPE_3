package exception;

/**
 * Exception levée lorsqu'une entité recherchée n'existe pas en base de données.
 */
public class EntiteIntrouvableException extends CineTrackException {

    public EntiteIntrouvableException(String message) {
        super(message);
    }
}
