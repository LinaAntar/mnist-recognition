package exception;

/**
 * Exception levée lorsqu'une image PNG ne mesure pas exactement 28×28 pixels.
 */
public class DimensionMismatchException extends Exception {

    /**
     * Construit une DimensionMismatchException avec le message fourni.
     *
     * @param message description de l'erreur (ex: "Expected 28x28, got 32x32")
     */
    public DimensionMismatchException(String message) {
        super(message);
    }

    /**
     * Construit une DimensionMismatchException avec un message et une cause.
     *
     * @param message description de l'erreur
     * @param cause   exception d'origine
     */
    public DimensionMismatchException(String message, Throwable cause) {
        super(message, cause);
    }
}