package ml;

import exception.MnistIOException;
import exception.ModelNotTrainedException;
import model.ModelConfig;
import model.PixelVector;
import weka.classifiers.trees.RandomForest;
import weka.classifiers.Evaluation;
import weka.core.Instances;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.Random;

/**
 * Implémentation du classifieur Random Forest pour la reconnaissance de chiffres MNIST.
 * <p>
 * Encapsule {@link weka.classifiers.trees.RandomForest}, effectue une validation croisée
 * 10-fold, stocke la matrice de confusion et expose un score de confiance par prédiction.
 * </p>
 *
 * @throws ModelNotTrainedException si {@code predict()} est appelé avant {@code train()}
 * @throws MnistIOException         si le fichier ARFF est illisible
 */
public class RandomForestModel implements Classifier {

    private RandomForest model;
    private Instances trainedDataset;
    private boolean isTrained = false;
    private double accuracy = 0.0;
    private double[][] confusionMatrix = new double[2][2];
    private final ModelConfig config;

    /** Construit un RandomForestModel avec la configuration par défaut. */
    public RandomForestModel() {
        this.config = new ModelConfig("Random Forest", null, 10, 42, 100);
    }

    /**
     * Construit un RandomForestModel avec une configuration personnalisée.
     *
     * @param config configuration du modèle
     */
    public RandomForestModel(ModelConfig config) {
        this.config = config;
    }

    /**
     * Entraîne le modèle et calcule la matrice de confusion en validation croisée.
     *
     * @param arffPath chemin vers le fichier ARFF
     * @throws MnistIOException         si le fichier est illisible
     * @throws ModelNotTrainedException si Weka échoue
     */
    @Override
    public void train(String arffPath) throws ModelNotTrainedException, MnistIOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(arffPath))) {
            Instances data = new Instances(reader);
            data.setClassIndex(data.numAttributes() - 1);
            this.trainedDataset = new Instances(data, 0);

            model = new RandomForest();
            model.setNumIterations(config.getNumTrees());

            Evaluation eval = new Evaluation(data);
            eval.crossValidateModel(model, data,
                config.getCrossValidationFolds(),
                new Random(config.getRandomSeed()));
            this.accuracy = eval.pctCorrect() / 100.0;
            this.confusionMatrix = eval.confusionMatrix();

            System.out.printf("[RandomForest] Validation croisée %d-fold (%d arbres) : %.2f%%%n",
                config.getCrossValidationFolds(), config.getNumTrees(), eval.pctCorrect());

            model.buildClassifier(data);
            this.isTrained = true;

        } catch (Exception e) {
            throw new MnistIOException(
                "Erreur lors de l'entraînement RandomForest : " + e.getMessage(), e);
        }
    }

    /**
     * Prédit le chiffre manuscrit.
     *
     * @param v vecteur de pixels
     * @return 3 ou 5
     * @throws ModelNotTrainedException si non entraîné
     */
    @Override
    public int predict(PixelVector v) throws ModelNotTrainedException {
        if (!isTrained) throw new ModelNotTrainedException("Model must be trained before prediction");
        try {
            double classIndex = model.classifyInstance(v.toWekaInstance(trainedDataset));
            String classValue = trainedDataset.classAttribute().value((int) classIndex);
            return classValue.equalsIgnoreCase("trois") ? 3 : 5;
        } catch (Exception e) {
            throw new ModelNotTrainedException("Erreur prédiction RandomForest : " + e.getMessage(), e);
        }
    }

    /**
     * Retourne la distribution de probabilité [p(trois), p(cinq)].
     *
     * @param v vecteur de pixels
     * @return probabilités entre 0.0 et 1.0
     * @throws ModelNotTrainedException si non entraîné
     */
    @Override
    public double[] predictWithConfidence(PixelVector v) throws ModelNotTrainedException {
        if (!isTrained) throw new ModelNotTrainedException("Model must be trained before prediction");
        try {
            return model.distributionForInstance(v.toWekaInstance(trainedDataset));
        } catch (Exception e) {
            throw new ModelNotTrainedException("Erreur confidence RandomForest : " + e.getMessage(), e);
        }
    }

    @Override public double getAccuracy() { return accuracy; }
    @Override public String getModelName() { return "Random Forest"; }
    @Override public double[][] getConfusionMatrix() { return confusionMatrix; }
    public boolean isTrained() { return isTrained; }
}