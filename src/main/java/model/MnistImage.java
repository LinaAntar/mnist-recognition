package model;

/**
 * Représente une image MNIST composée de 784 pixels (28x28) et d'un label (0-9).
 * Les pixels sont des valeurs entières comprises entre 0 et 255.
 * Un tableau défensif est utilisé pour garantir l'encapsulation.
 */
public class MnistImage {

    /** Tableau de 784 valeurs de pixels (0–255). */
    private final int[] pixels;

    /** Label associé à l'image (chiffre entre 0 et 9). */
    private final int label;

    /**
     * Construit un objet MnistImage avec le tableau de pixels et le label fournis.
     *
     * @param pixels tableau de longueur exactement 784
     * @param label  chiffre entre 0 et 9
     * @throws IllegalArgumentException si le tableau de pixels ne contient pas exactement 784 valeurs
     */
    public MnistImage(int[] pixels, int label) {
        if (pixels == null || pixels.length != 784) {
            throw new IllegalArgumentException(
                "Le tableau de pixels doit contenir exactement 784 valeurs, reçu : "
                + (pixels == null ? "null" : pixels.length));
        }
        this.pixels = pixels.clone(); // copie défensive
        this.label = label;
    }

    /**
     * Retourne une copie défensive du tableau de pixels.
     *
     * @return copie du tableau de pixels
     */
    public int[] getPixels() {
        return pixels.clone();
    }

    /**
     * Retourne le label (chiffre manuscrit) associé à cette image.
     *
     * @return label entre 0 et 9
     */
    public int getLabel() {
        return label;
    }

    /**
     * Convertit cette image en un objet {@link PixelVector} pour utilisation
     * dans les classifieurs.
     *
     * @return PixelVector correspondant à cette image
     */
    public PixelVector toPixelVector() {
        return new PixelVector(pixels, label);
    }

    /**
     * Retourne une représentation lisible de l'image (label + premier pixel).
     *
     * @return chaîne de caractères décrivant l'image
     */
    @Override
    public String toString() {
        return "MnistImage[label=" + label + ", pixels[0]=" + pixels[0]
               + ", pixels[783]=" + pixels[783] + "]";
    }

    /**
     * Compare deux MnistImage par leur label.
     *
     * @param obj objet à comparer
     * @return true si même label et mêmes pixels
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof MnistImage)) return false;
        MnistImage other = (MnistImage) obj;
        if (this.label != other.label) return false;
        for (int i = 0; i < 784; i++) {
            if (this.pixels[i] != other.pixels[i]) return false;
        }
        return true;
    }

    @Override
    public int hashCode() {
        int result = label;
        for (int p : pixels) result = 31 * result + p;
        return result;
    }
}