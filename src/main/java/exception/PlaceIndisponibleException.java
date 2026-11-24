package exception;

/**
 * Exception levée lorsqu'une ou plusieurs places demandées ne sont plus disponibles.
 */
public class PlaceIndisponibleException extends CineTrackException {

    public PlaceIndisponibleException(String message) {
        super(message);
    }
}
