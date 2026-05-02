package ml;

import exception.MnistIOException;
import exception.ModelNotTrainedException;
import model.PixelVector;

/**
 * Interface définissant le contrat d'un classifieur de chiffres manuscrits MNIST.
 */
public interface Classifier {

    /**
     * Entraîne le modèle à partir du fichier ARFF fourni.
     *
     * @param arffPath chemin vers le fichier ARFF d'entraînement
     * @throws ModelNotTrainedException si une erreur d'initialisation survient
     * @throws MnistIOException         si le fichier ARFF est illisible
     */
    void train(String arffPath) throws ModelNotTrainedException, MnistIOException;

    /**
     * Prédit le chiffre manuscrit (3 ou 5).
     *
     * @param v le vecteur de pixels à classifier
     * @return chiffre prédit (3 ou 5)
     * @throws ModelNotTrainedException si predict() est appelé avant train()
     */
    int predict(PixelVector v) throws ModelNotTrainedException;

    /**
     * Prédit le chiffre et retourne la distribution de probabilité [p(trois), p(cinq)].
     *
     * @param v le vecteur de pixels à classifier
     * @return tableau [p(trois), p(cinq)] entre 0.0 et 1.0
     * @throws ModelNotTrainedException si appelé avant train()
     */
    double[] predictWithConfidence(PixelVector v) throws ModelNotTrainedException;

    /**
     * Retourne le taux de précision en validation croisée (0.0 à 1.0).
     *
     * @return précision globale
     */
    double getAccuracy();

    /**
     * Retourne le nom du modèle.
     *
     * @return "Naive Bayes" ou "Random Forest"
     */
    String getModelName();

    /**
     * Retourne la matrice de confusion 2x2 issue de la validation croisée.
     * Format : matrix[actual][predicted], 0=trois, 1=cinq.
     *
     * @return matrice de confusion
     */
    double[][] getConfusionMatrix();
}