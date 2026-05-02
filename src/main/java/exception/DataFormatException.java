package exception;

/**
 * Exception levée lorsqu'une ligne CSV ne respecte pas le format MNIST attendu.
 * <p>
 * Typiquement : moins de 785 colonnes (784 pixels + 1 label).
 * </p>
 */
public class DataFormatException extends Exception {

    /**
     * Construit une DataFormatException avec le message fourni.
     *
     * @param message description de l'erreur (ex: "Malformed CSV at line 42")
     */
    public DataFormatException(String message) {
        super(message);
    }

    /**
     * Construit une DataFormatException avec un message et une cause.
     *
     * @param message description de l'erreur
     * @param cause   exception d'origine
     */
    public DataFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}