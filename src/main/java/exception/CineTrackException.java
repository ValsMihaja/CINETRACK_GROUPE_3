package exception;

/**
 * Exception mère de l'application CineTrack V2.
 */
public class CineTrackException extends Exception {

    public CineTrackException(String message) {
        super(message);
    }

    public CineTrackException(String message, Throwable cause) {
        super(message, cause);
    }
}
