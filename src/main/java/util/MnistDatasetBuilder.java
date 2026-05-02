package util;

import data.BinaryDataSource;
import exception.MnistIOException;
import model.MnistImage;
import model.PixelVector;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Classe utilitaire (non statique, injectable) pour construire des sous-ensembles
 * de données MNIST et démontrer l'utilisation des Collections et Génériques Java.
 * <p>
 * Démontre : {@code List<MnistImage>}, {@code Map<Integer, List<PixelVector>>},
 * {@code Collections.sort()}, {@code TreeMap} (tri par clé).
 * </p>
 */
public class MnistDatasetBuilder {

    /** Chemin vers le fichier d'images binaires MNIST (null si données préchargées). */
    private final String imagePath;

    /** Chemin vers le fichier de labels binaires MNIST (null si données préchargées). */
    private final String labelPath;

    /** Liste préchargée d'images (null si on utilise les chemins fichiers). */
    private final List<MnistImage> preloaded;

    /**
     * Construit un MnistDatasetBuilder pointant vers les fichiers MNIST binaires.
     * Utilisé quand aucune liste n'a encore été chargée en mémoire.
     *
     * @param imagePath chemin vers le fichier train-images.idx3-ubyte
     * @param labelPath chemin vers le fichier train-labels.idx1-ubyte
     */
    public MnistDatasetBuilder(String imagePath, String labelPath) {
        this.imagePath  = imagePath;
        this.labelPath  = labelPath;
        this.preloaded  = null;
    }

    /**
     * Construit un MnistDatasetBuilder à partir d'une liste déjà chargée en mémoire.
     * <p>
     * Évite une seconde lecture des fichiers binaires quand {@code Main} a déjà
     * appelé {@code BinaryDataSource.readData()} : aucun accès disque supplémentaire.
     * </p>
     *
     * @param preloaded liste d'images MNIST déjà lues
     * @throws IllegalArgumentException si la liste est null
     */
    public MnistDatasetBuilder(List<MnistImage> preloaded) {
        if (preloaded == null) {
            throw new IllegalArgumentException("La liste préchargée ne peut pas être null.");
        }
        this.preloaded  = preloaded;
        this.imagePath  = null;
        this.labelPath  = null;
    }

    /**
     * Résout la source de données : retourne la liste préchargée si disponible,
     * sinon lit les fichiers binaires.
     *
     * @return liste complète d'images MNIST
     * @throws MnistIOException si la lecture échoue
     */
    private List<MnistImage> resolveSource() throws MnistIOException {
        if (preloaded != null) {
            return preloaded;
        }
        BinaryDataSource source = new BinaryDataSource(imagePath, labelPath);
        return source.readData();
    }

    /**
     * Produit un dataset équilibré contenant les n premiers "trois" et les n premiers "cinq"
     * issus des fichiers MNIST, soit 2n images au total.
     *
     * @param n nombre d'images de chaque classe à inclure
     * @return liste de 2n {@link MnistImage}
     * @throws MnistIOException         si une erreur de lecture survient
     * @throws IllegalArgumentException si n est négatif ou nul
     */
    public List<MnistImage> createDataset(int n) throws MnistIOException {
        if (n <= 0) {
            throw new IllegalArgumentException(
                "n doit être strictement positif, reçu : " + n);
        }

        List<MnistImage> all = resolveSource();

        List<MnistImage> threes = new ArrayList<>();
        List<MnistImage> fives  = new ArrayList<>();

        for (MnistImage img : all) {
            if (img.getLabel() == 3 && threes.size() < n) {
                threes.add(img);
            } else if (img.getLabel() == 5 && fives.size() < n) {
                fives.add(img);
            }
            if (threes.size() == n && fives.size() == n) break;
        }

        List<MnistImage> dataset = new ArrayList<>(threes);
        dataset.addAll(fives);

        System.out.printf("[MnistDatasetBuilder] Dataset créé : %d \"trois\" + %d \"cinq\" = %d images%n",
            threes.size(), fives.size(), dataset.size());

        return dataset;
    }

    /**
     * Filtre une liste existante et ne conserve que les labels 3 et 5.
     *
     * @param all liste complète d'images MNIST
     * @return sous-liste contenant uniquement les images dont le label est 3 ou 5
     */
    public List<MnistImage> filterThreeAndFive(List<MnistImage> all) {
        List<MnistImage> result = new ArrayList<>();
        for (MnistImage img : all) {
            if (img.getLabel() == 3 || img.getLabel() == 5) {
                result.add(img);
            }
        }
        return result;
    }

    /**
     * Groupe les images par label dans une {@code Map<Integer, List<PixelVector>>}.
     * <p>
     * Démontre l'utilisation des Collections et Génériques exigée par le sujet.
     * Le {@link TreeMap} garantit un ordre croissant des clés (labels).
     * Les {@link PixelVector} de chaque groupe sont triés via
     * {@link Collections#sort} (exploite {@link Comparable} implémenté par PixelVector).
     * </p>
     *
     * @param images liste d'images à grouper
     * @return map triée : label → liste de PixelVector triés
     */
    public Map<Integer, List<PixelVector>> groupByLabel(List<MnistImage> images) {
        Map<Integer, List<PixelVector>> grouped = new TreeMap<>();

        for (MnistImage img : images) {
            int label = img.getLabel();
            grouped.computeIfAbsent(label, k -> new ArrayList<>())
                   .add(img.toPixelVector());
        }

        for (List<PixelVector> vectors : grouped.values()) {
            Collections.sort(vectors);
        }

        for (Map.Entry<Integer, List<PixelVector>> entry : grouped.entrySet()) {
            System.out.printf("[MnistDatasetBuilder] Label %d : %d vecteurs%n",
                entry.getKey(), entry.getValue().size());
        }

        return grouped;
    }

    /**
     * Retourne des statistiques sous forme de Map sur le dataset fourni.
     * <p>
     * Clé : label (Integer), Valeur : nombre d'occurrences (Integer).
     * </p>
     *
     * @param images liste d'images à analyser
     * @return {@code Map<Integer, Integer>} label → nombre d'images
     */
    public Map<Integer, Integer> computeStats(List<MnistImage> images) {
        Map<Integer, Integer> stats = new HashMap<>();
        for (MnistImage img : images) {
            stats.merge(img.getLabel(), 1, Integer::sum);
        }
        return stats;
    }
}