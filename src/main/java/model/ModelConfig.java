package model;

/**
 * Classe de configuration d'un modèle de classification MNIST.
 * <p>
 * Encapsule les paramètres d'entraînement et de validation d'un classifieur,
 * permettant de les passer comme un objet unique plutôt que comme des arguments séparés.
 * </p>
 */
public class ModelConfig {

    /** Nombre de folds pour la validation croisée (par défaut : 10). */
    private int crossValidationFolds;

    /** Graine aléatoire pour la reproductibilité des résultats. */
    private int randomSeed;

    /** Nombre maximum d'arbres pour Random Forest (ignoré pour Naive Bayes). */
    private int numTrees;

    /** Chemin vers le fichier ARFF d'entraînement. */
    private String arffPath;

    /** Nom lisible du modèle. */
    private String modelName;

    /**
     * Construit une configuration avec les valeurs par défaut recommandées.
     *
     * @param modelName nom du modèle (ex: "Naive Bayes", "Random Forest")
     * @param arffPath  chemin vers le fichier ARFF
     */
    public ModelConfig(String modelName, String arffPath) {
        this.modelName           = modelName;
        this.arffPath            = arffPath;
        this.crossValidationFolds = 10;
        this.randomSeed          = 42;
        this.numTrees            = 100;
    }

    /**
     * Construit une configuration complète avec tous les paramètres.
     *
     * @param modelName            nom du modèle
     * @param arffPath             chemin vers le fichier ARFF
     * @param crossValidationFolds nombre de folds (ex: 10)
     * @param randomSeed           graine aléatoire (ex: 42)
     * @param numTrees             nombre d'arbres pour Random Forest
     */
    public ModelConfig(String modelName, String arffPath,
                       int crossValidationFolds, int randomSeed, int numTrees) {
        this.modelName            = modelName;
        this.arffPath             = arffPath;
        this.crossValidationFolds = crossValidationFolds;
        this.randomSeed           = randomSeed;
        this.numTrees             = numTrees;
    }

    /** @return nombre de folds pour la validation croisée */
    public int getCrossValidationFolds() { return crossValidationFolds; }

    /** @param crossValidationFolds nombre de folds (doit être ≥ 2) */
    public void setCrossValidationFolds(int crossValidationFolds) {
        if (crossValidationFolds < 2)
            throw new IllegalArgumentException("Le nombre de folds doit être ≥ 2");
        this.crossValidationFolds = crossValidationFolds;
    }

    /** @return graine aléatoire */
    public int getRandomSeed() { return randomSeed; }

    /** @param randomSeed graine aléatoire pour reproductibilité */
    public void setRandomSeed(int randomSeed) { this.randomSeed = randomSeed; }

    /** @return nombre d'arbres (Random Forest) */
    public int getNumTrees() { return numTrees; }

    /** @param numTrees nombre d'arbres (doit être > 0) */
    public void setNumTrees(int numTrees) {
        if (numTrees <= 0)
            throw new IllegalArgumentException("Le nombre d'arbres doit être > 0");
        this.numTrees = numTrees;
    }

    /** @return chemin du fichier ARFF */
    public String getArffPath() { return arffPath; }

    /** @param arffPath chemin vers le fichier ARFF */
    public void setArffPath(String arffPath) { this.arffPath = arffPath; }

    /** @return nom du modèle */
    public String getModelName() { return modelName; }

    /** @param modelName nom lisible du modèle */
    public void setModelName(String modelName) { this.modelName = modelName; }

    /**
     * Retourne une représentation lisible de la configuration.
     *
     * @return chaîne décrivant tous les paramètres
     */
    @Override
    public String toString() {
        return "ModelConfig[model=" + modelName
             + ", arff=" + arffPath
             + ", folds=" + crossValidationFolds
             + ", seed=" + randomSeed
             + ", numTrees=" + numTrees + "]";
    }
}