package exception;

/**
 * Exception levée lorsque le magic number d'un fichier binaire MNIST
 * ne correspond pas au format attendu.
 */
public class InvalidMNISTFormatException extends Exception {

    /**
     * Construit une InvalidMNISTFormatException avec le message fourni.
     *
     * @param message description de l'erreur (ex: "Expected magic 0x803, got 0x800")
     */
    public InvalidMNISTFormatException(String message) {
        super(message);
    }

    /**
     * Construit une InvalidMNISTFormatException avec un message et une cause.
     *
     * @param message description de l'erreur
     * @param cause   exception d'origine
     */
    public InvalidMNISTFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}