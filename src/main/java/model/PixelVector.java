package model;

import weka.core.DenseInstance;
import weka.core.Instance;
import weka.core.Instances;

/**
 * Encapsule le tableau d'intensités d'une image MNIST et expose les opérations
 * utiles au classifieur.
 * <p>
 * Implémente {@link Comparable} pour permettre le tri par label dans les Collections.
 * </p>
 */
public class PixelVector implements Comparable<PixelVector> {

    /** Tableau brut de 784 valeurs de pixels (0–255). Copie défensive appliquée. */
    private final int[] rawPixels;

    /** Label associé au vecteur (3 ou 5, ou -1 pour un vecteur de prédiction). */
    private final int label;

    /**
     * Construit un PixelVector à partir d'un tableau de pixels et d'un label.
     *
     * @param pixels tableau de 784 valeurs (0–255)
     * @param label  chiffre associé (3, 5, ou -1 pour la prédiction)
     */
    public PixelVector(int[] pixels, int label) {
        this.rawPixels = pixels.clone(); // copie défensive
        this.label = label;
    }

    /**
     * Normalise les valeurs brutes de pixels dans l'intervalle [0.0, 1.0].
     * <p>
     * Chaque valeur est divisée par 255.0 :
     * {@code normalized[i] = rawPixels[i] / 255.0}
     * </p>
     *
     * @return tableau de 784 doubles dans [0.0, 1.0]
     */
    public double[] normalize() {
        double[] normalized = new double[rawPixels.length];
        for (int i = 0; i < rawPixels.length; i++) {
            normalized[i] = rawPixels[i] / 255.0;
        }
        return normalized;
    }

    /**
     * Convertit ce vecteur en instance Weka pour la classification.
     * <p>
     * Utilise les valeurs brutes (0–255) sans normalisation, car Weka
     * gère la mise à l'échelle en interne.
     * La classe est définie comme manquante car on est en mode prédiction.
     * </p>
     *
     * @param dataset structure du dataset Weka (attributs et classe)
     * @return instance Weka prête pour la classification
     */
    public Instance toWekaInstance(Instances dataset) {
        Instance inst = new DenseInstance(rawPixels.length + 1);
        inst.setDataset(dataset);
        for (int i = 0; i < rawPixels.length; i++) {
            inst.setValue(i, rawPixels[i]);
        }
        inst.setClassMissing();
        return inst;
    }

    /**
     * Compare deux PixelVector par leur label (ordre croissant).
     * Permet l'utilisation de {@link java.util.Collections#sort}.
     *
     * @param o PixelVector à comparer
     * @return valeur négative, zéro, ou positive selon l'ordre des labels
     */
    @Override
    public int compareTo(PixelVector o) {
        return Integer.compare(this.label, o.label);
    }

    /**
     * Retourne le tableau brut de pixels.
     *
     * @return copie du tableau de pixels (0–255)
     */
    public int[] getRawPixels() {
        return rawPixels.clone();
    }

    /**
     * Retourne le label associé à ce vecteur.
     *
     * @return label (3, 5, ou -1)
     */
    public int getLabel() {
        return label;
    }
}