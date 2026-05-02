package test;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import model.MnistImage;
import model.PixelVector;

/**
 * Tests unitaires JUnit 5 pour {@link MnistImage} et {@link PixelVector}.
 * <p>
 * Vérifie les contrats d'encapsulation, de validation d'entrée, de normalisation
 * et de tri définis par le sujet.
 * </p>
 */
class MnistModelTest {

    private static int[] pixels(int value) {
        int[] px = new int[784];
        Arrays.fill(px, value);
        return px;
    }

    @Test
    void testMnistImageRejectsWrongSize() {
        assertThrows(IllegalArgumentException.class,
            () -> new MnistImage(new int[100], 3),
            "MnistImage doit rejeter un tableau qui ne contient pas 784 pixels");
    }

    @Test
    void testMnistImageRejectsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> new MnistImage(null, 5),
            "MnistImage doit rejeter un tableau null");
    }

    @Test
    void testMnistImageDefensiveCopy() {
        int[] original = pixels(128);
        MnistImage img = new MnistImage(original, 3);
        original[0] = 0;
        assertEquals(128, img.getPixels()[0],
            "getPixels() doit retourner la valeur au moment de la construction, pas après mutation");
    }

    @Test
    void testPixelVectorCompareToOrdersByLabel() {
        PixelVector v3 = new PixelVector(pixels(0), 3);
        PixelVector v5 = new PixelVector(pixels(0), 5);
        assertTrue(v3.compareTo(v5) < 0);
        assertTrue(v5.compareTo(v3) > 0);
        assertEquals(0, v3.compareTo(new PixelVector(pixels(255), 3)));
    }

    @Test
    void testPixelVectorNormalize() {
        PixelVector v = new PixelVector(pixels(255), 3);
        double[] normalized = v.normalize();
        assertEquals(784, normalized.length,
            "normalize() doit retourner 784 valeurs");
        assertEquals(1.0, normalized[0], 0.001,
            "255 normalisé doit valoir 1.0");

        PixelVector v0 = new PixelVector(pixels(0), 3);
        double[] norm0 = v0.normalize();
        assertEquals(0.0, norm0[0], 0.001,
            "0 normalisé doit valoir 0.0");
    }
}