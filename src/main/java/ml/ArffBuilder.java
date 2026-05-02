package ml;

import java.io.*;

/**
 * Construit un fichier ARFF (Attribute-Relation File Format) compatible Weka
 * à partir d'un fichier CSV contenant des données MNIST (chiffres 3 et 5).
 * <p>
 * Le fichier ARFF généré contient :
 * <ul>
 *   <li>784 attributs numériques : pixel_1 à pixel_784</li>
 *   <li>Un attribut nominal {@code class} avec les valeurs {trois, cinq}</li>
 * </ul>
 * </p>
 */
public class ArffBuilder {

    /**
     * Génère un fichier ARFF à partir d'un fichier CSV.
     * <p>
     * Le fichier CSV doit respecter le format :
     * {@code pixel_1,...,pixel_784,label} où label vaut "trois" ou "cinq".
     * </p>
     *
     * @param csvPath  chemin vers le fichier CSV source
     * @param arffPath chemin vers le fichier ARFF à générer
     * @throws IOException si une erreur de lecture ou d'écriture survient
     */
    public void buildArff(String csvPath, String arffPath) throws IOException {
        try (
            BufferedReader br = new BufferedReader(new FileReader(csvPath));
            PrintWriter pw = new PrintWriter(new BufferedWriter(new FileWriter(arffPath)))
        ) {
            // En-tête ARFF
            pw.println("@RELATION mnist_3_5");
            pw.println();

            // 784 attributs numériques
            for (int i = 1; i <= 784; i++) {
                pw.println("@ATTRIBUTE pixel_" + i + " NUMERIC");
            }

            // Attribut nominal de classe
            pw.println("@ATTRIBUTE class {trois,cinq}");
            pw.println();
            pw.println("@DATA");

            // Copie directe des lignes CSV (format déjà compatible)
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    pw.println(line);
                }
            }
        }
        // try-with-resources ferme automatiquement br et pw : pas de catch vide
    }
}