package exception;

public class ModelNotTrainedException extends Exception {
    public ModelNotTrainedException(String message) {
        super(message);
    }
    
    // Add this missing constructor!
    public ModelNotTrainedException(String message, Throwable cause) {
        super(message, cause);
    }
}