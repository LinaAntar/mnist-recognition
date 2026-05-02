package util;

import exception.DimensionMismatchException;
import exception.MnistIOException;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;

/**
 * Classe utilitaire (non statique, injectable) pour la conversion entre images PNG
 * et fichiers texte CSV au format MNIST.
 * <p>
 * Cette classe est intentionnellement non statique pour permettre l'injection
 * de dépendances et respecter les principes POO du sujet.
 * </p>
 */
public class ImageConverter {

    /**
     * Lit une image PNG 28×28 pixels et sauvegarde les intensités en niveaux de gris
     * dans un fichier CSV (une ligne par image).
     * <p>
     * La formule de luminance ITU-R BT.601 est utilisée pour la conversion couleur → gris :
     * {@code gray = 0.299*R + 0.587*G + 0.114*B}
     * </p>
     *
     * @param imagePath chemin vers l'image PNG source
     * @param textPath  chemin vers le fichier CSV de sortie (mode ajout/append)
     * @throws DimensionMismatchException si l'image n'est pas exactement 28×28 pixels
     * @throws MnistIOException           si une erreur d'E/S survient
     */
    public void imageToText(String imagePath, String textPath)
            throws DimensionMismatchException, MnistIOException {
        try {
            BufferedImage img = ImageIO.read(new File(imagePath));
            if (img == null) {
                throw new MnistIOException("Impossible de lire l'image : " + imagePath);
            }

            int w = img.getWidth();
            int h = img.getHeight();
            if (w != 28 || h != 28) {
                throw new DimensionMismatchException(
                    "Expected 28x28, got " + w + "x" + h);
            }

            StringBuilder sb = new StringBuilder();
            for (int y = 0; y < 28; y++) {
                for (int x = 0; x < 28; x++) {
                    int rgb = img.getRGB(x, y);
                    int r = (rgb >> 16) & 0xFF;
                    int g = (rgb >> 8) & 0xFF;
                    int b = rgb & 0xFF;
                    // Formule de luminance standard ITU-R BT.601
                    int gray = (int) (0.299 * r + 0.587 * g + 0.114 * b);
                    sb.append(gray).append(',');
                }
            }
            // Label par défaut (requis pour les 785 colonnes)
            sb.append("inconnu");

            try (PrintWriter out = new PrintWriter(new BufferedWriter(
                    new FileWriter(textPath, true)))) {
                out.println(sb.toString());
            }

        } catch (DimensionMismatchException e) {
            throw e; // re-lancer sans envelopper
        } catch (IOException e) {
            throw new MnistIOException("Erreur lors de la conversion Image→Texte : "
                + e.getMessage(), e);
        }
    }

    /**
     * Lit une ligne CSV de 784 valeurs de pixels et génère une image PNG 28×28 en niveaux de gris.
     *
     * @param textLine   ligne CSV contenant au moins 784 valeurs séparées par des virgules
     * @param outputPath chemin vers le fichier PNG de sortie
     * @throws MnistIOException si une erreur d'E/S ou de format survient
     */
    public void textToImage(String textLine, String outputPath) throws MnistIOException {
        try {
            String[] parts = textLine.split(",");
            if (parts.length < 784) {
                throw new MnistIOException(
                    "Ligne CSV insuffisante : " + parts.length + " valeurs trouvées, 784 attendues");
            }

            // Créer une image en niveaux de gris 28×28
            BufferedImage img = new BufferedImage(28, 28, BufferedImage.TYPE_BYTE_GRAY);
            Graphics2D g2d = img.createGraphics();
            g2d.dispose();

            for (int i = 0; i < 784; i++) {
                int val = Integer.parseInt(parts[i].trim());
                val = Math.max(0, Math.min(255, val)); // clamp [0,255]
                int x = i % 28;
                int y = i / 28;
                // Pour TYPE_BYTE_GRAY : on encode via le canal rouge uniquement
                int rgb = (val << 16) | (val << 8) | val;
                img.setRGB(x, y, rgb);
            }

            ImageIO.write(img, "png", new File(outputPath));

        } catch (MnistIOException e) {
            throw e;
        } catch (Exception e) {
            throw new MnistIOException("Erreur lors de la conversion Texte→Image : "
                + e.getMessage(), e);
        }
    }
}