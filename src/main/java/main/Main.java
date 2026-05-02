package main;

import data.BinaryDataSource;
import data.DataSource;
import data.ExcelDataSource;
import data.TextDataSource;
import exception.MnistIOException;
import gui.DashboardFrame;
import ml.ArffBuilder;
import ml.Classifier;
import ml.NaiveBayesModel;
import ml.RandomForestModel;
import model.MnistImage;
import model.ModelConfig;
import model.PixelVector;
import util.ImageConverter;
import util.MnistDatasetBuilder;

import javax.swing.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Point d'entrée principal du projet de reconnaissance de chiffres MNIST.
 * <p>
 * Démontre l'ensemble des concepts POO requis :
 * <ul>
 *   <li>Polymorphisme via {@link DataSource} (même variable, 3 instanciations différentes)</li>
 *   <li>Gestion des exceptions personnalisées</li>
 *   <li>Traitement de fichiers (CSV, binaire, Excel)</li>
 *   <li>Collections et Génériques : {@code List<MnistImage>}, {@code Map<Integer, List<PixelVector>>}</li>
 *   <li>Machine Learning avec Weka (NaiveBayes + RandomForest)</li>
 *   <li>Interface graphique Swing</li>
 * </ul>
 * </p>
 */
public class Main {

    private static final String TRAIN_IMAGES = "C:/Users/linaa/Downloads/archive/train-images.idx3-ubyte";
    private static final String TRAIN_LABELS = "C:/Users/linaa/Downloads/archive/train-labels.idx1-ubyte";
    private static final String CSV_PATH     = "data.csv";
    private static final String EXCEL_PATH   = "data.xlsx";
    private static final String ARFF_PATH    = "data.arff";

    public static void main(String[] args) {
        try {

            // ═══════════════════════════════════════════════════════════════════
            // PARTIE 1 — DÉMONSTRATION DU POLYMORPHISME
            // Même variable DataSource, 3 instanciations différentes
            // ═══════════════════════════════════════════════════════════════════

            System.out.println("=== PARTIE 1 : Polymorphisme DataSource ===");

            // Instanciation 1 : BinaryDataSource — lecture unique des 60 000 images
            DataSource ds = new BinaryDataSource(TRAIN_IMAGES, TRAIN_LABELS);
            List<MnistImage> allData = ds.readData();
            System.out.println("[BinaryDataSource] Images lues : " + allData.size());

            // ═══════════════════════════════════════════════════════════════════
            // PARTIE 2 — TRAITEMENT DE FICHIERS
            // ═══════════════════════════════════════════════════════════════════

            System.out.println("\n=== PARTIE 2 : Traitement de fichiers ===");

            // MnistDatasetBuilder reçoit la liste déjà chargée — zéro lecture disque supplémentaire
            MnistDatasetBuilder builder = new MnistDatasetBuilder(allData);
            List<MnistImage> dataset = builder.createDataset(1000);
            System.out.println("Dataset filtré : " + dataset.size() + " images");

            // Collections & Génériques
            System.out.println("\n=== Collections & Génériques ===");
            Map<Integer, List<PixelVector>> grouped = builder.groupByLabel(dataset);
            Map<Integer, Integer> stats = builder.computeStats(dataset);
            System.out.println("Statistiques par label : " + stats);

            // Instanciation 2 : TextDataSource → écriture CSV
            ds = new TextDataSource(CSV_PATH);
            ds.writeData(dataset);
            System.out.println("[TextDataSource] CSV écrit : " + CSV_PATH);

            // Instanciation 3 : ExcelDataSource → Excel avec couleurs conditionnelles
            ds = new ExcelDataSource(EXCEL_PATH);
            ds.writeData(dataset);
            System.out.println("[ExcelDataSource] Excel écrit : " + EXCEL_PATH);

            // Relecture CSV — même variable, même appel : polymorphisme démontré
            ds = new TextDataSource(CSV_PATH);
            List<MnistImage> fromCsv = ds.readData();
            System.out.println("[TextDataSource] CSV relu : " + fromCsv.size() + " images");

            // ImageConverter (non statique, injectable)
            System.out.println("\n=== PARTIE 3.3 : ImageConverter ===");
            ImageConverter converter = new ImageConverter();
            int[] px = fromCsv.get(0).getPixels();
            StringBuilder csvLine = new StringBuilder();
            for (int i = 0; i < 784; i++) {
                csvLine.append(px[i]);
                if (i < 783) csvLine.append(",");
            }
            converter.textToImage(csvLine.toString(), "output_image.png");
            System.out.println("[ImageConverter] PNG généré : output_image.png");
            converter.imageToText("output_image.png", "output_from_image.txt");
            System.out.println("[ImageConverter] Texte généré : output_from_image.txt");

            // ═══════════════════════════════════════════════════════════════════
            // PARTIE 4 — MACHINE LEARNING AVEC WEKA
            // ModelConfig encapsule les paramètres — utilisé dans les constructeurs
            // ═══════════════════════════════════════════════════════════════════

            System.out.println("\n=== PARTIE 4 : Machine Learning ===");

            // ModelConfig : paramètres passés aux constructeurs des modèles
            ModelConfig rfConfig = new ModelConfig("Random Forest", ARFF_PATH, 10, 42, 100);
            ModelConfig nbConfig = new ModelConfig("Naive Bayes",   ARFF_PATH, 10, 42, 0);
            System.out.println("Config RF : " + rfConfig);
            System.out.println("Config NB : " + nbConfig);

            // Génération du fichier ARFF
            new ArffBuilder().buildArff(CSV_PATH, ARFF_PATH);
            System.out.println("[ArffBuilder] ARFF généré : " + ARFF_PATH);

            // Entraînement — variable de type Classifier (interface) : polymorphisme
            // ModelConfig est utilisé en interne par chaque modèle
            Classifier rf = new RandomForestModel(rfConfig);
            rf.train(ARFF_PATH);

            Classifier nb = new NaiveBayesModel(nbConfig);
            nb.train(ARFF_PATH);

            System.out.printf("Random Forest  → Précision : %.2f%%%n", rf.getAccuracy() * 100);
            System.out.printf("Naive Bayes    → Précision : %.2f%%%n", nb.getAccuracy() * 100);

            // ═══════════════════════════════════════════════════════════════════
            // PARTIE 5 — INTERFACE GRAPHIQUE SWING
            // ═══════════════════════════════════════════════════════════════════

            System.out.println("\n=== PARTIE 5 : Lancement de la GUI ===");

            Map<String, Classifier> models = new LinkedHashMap<>();
            models.put(String.format("Random Forest (Acc: %.2f%%)", rf.getAccuracy() * 100), rf);
            models.put(String.format("Naive Bayes (Acc: %.2f%%)",   nb.getAccuracy() * 100), nb);

            SwingUtilities.invokeLater(() -> new DashboardFrame(models));

        } catch (MnistIOException e) {
            System.err.println("[ERREUR MnistIO] " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("[ERREUR] " + e.getMessage());
            e.printStackTrace();
        }
    }
}