package gui;

import model.PixelVector;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;

/**
 * Panneau de dessin interactif permettant à l'utilisateur de dessiner un chiffre
 * manuscrit sur une grille virtuelle 28x28 pixels.
 * <p>
 * Le dessin se fait à la souris (clic maintenu = peindre en noir).
 * Le pinceau utilise un dégradé gaussien pour un rendu lissé proche des vrais
 * chiffres MNIST. Le vecteur de pixels est extrait via {@link #getPixelVector()}.
 * </p>
 */
public class DrawingPanel extends JPanel {

    private static final int SIZE  = 28;
    private static final int SCALE = 16;

    private final BufferedImage image;
    private final Graphics2D g2d;

    /** Construit un DrawingPanel avec une zone de dessin blanche 28x28. */
    public DrawingPanel() {
        setPreferredSize(new Dimension(SIZE * SCALE, SIZE * SCALE));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createLineBorder(new Color(80, 88, 105), 2));

        image = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_BYTE_GRAY);
        g2d = image.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING,
            RenderingHints.VALUE_RENDER_QUALITY);
        clear();

        MouseAdapter ma = new MouseAdapter() {
            private int lastX = -1, lastY = -1;

            @Override
            public void mousePressed(MouseEvent e) {
                lastX = e.getX() / SCALE;
                lastY = e.getY() / SCALE;
                paintSmooth(lastX, lastY);
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                int cx = e.getX() / SCALE;
                int cy = e.getY() / SCALE;
                // Interpolation entre le dernier point et le point courant
                // pour éviter les trous quand la souris va vite
                if (lastX >= 0) {
                    int steps = Math.max(Math.abs(cx - lastX), Math.abs(cy - lastY));
                    for (int s = 0; s <= steps; s++) {
                        int ix = steps == 0 ? cx : lastX + (cx - lastX) * s / steps;
                        int iy = steps == 0 ? cy : lastY + (cy - lastY) * s / steps;
                        paintSmooth(ix, iy);
                    }
                }
                lastX = cx;
                lastY = cy;
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                lastX = -1;
                lastY = -1;
            }
        };
        addMouseListener(ma);
        addMouseMotionListener(ma);
    }

    /**
     * Peint un point lissé centré sur (px, py) avec un pinceau gaussien 5x5.
     * Simule l'épaisseur des traits MNIST (fond blanc, encre noire épaisse).
     *
     * @param px colonne dans l'image 28x28
     * @param py ligne dans l'image 28x28
     */
    private void paintSmooth(int px, int py) {
        // Noyau gaussien 5x5 pour un pinceau doux
        float[][] kernel = {
            {0.05f, 0.10f, 0.15f, 0.10f, 0.05f},
            {0.10f, 0.40f, 0.70f, 0.40f, 0.10f},
            {0.15f, 0.70f, 1.00f, 0.70f, 0.15f},
            {0.10f, 0.40f, 0.70f, 0.40f, 0.10f},
            {0.05f, 0.10f, 0.15f, 0.10f, 0.05f}
        };

        for (int dy = -2; dy <= 2; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                int nx = px + dx;
                int ny = py + dy;
                if (nx < 0 || nx >= SIZE || ny < 0 || ny >= SIZE) continue;

                float weight = kernel[dy + 2][dx + 2];
                int current = image.getRGB(nx, ny) & 0xFF;
                // Fondu vers 0 (noir) selon le poids du noyau
                int newVal = (int) Math.max(0, current - weight * 255);
                int rgb = (newVal << 16) | (newVal << 8) | newVal;
                image.setRGB(nx, ny, rgb);
            }
        }
        repaint();
    }

    /** Efface le panneau et remet tous les pixels à blanc. */
    public void clear() {
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, SIZE, SIZE);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        // Rendu nearest-neighbor pour garder les pixels nets à l'agrandissement
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2.drawImage(image, 0, 0, getWidth(), getHeight(), null);
    }

    /**
     * Extrait le dessin et le convertit en {@link PixelVector} au format MNIST.
     * Applique l'inversion fond/encre (blanc=0, noir=255 en convention MNIST).
     *
     * @return PixelVector de 784 valeurs (0-255)
     */
    public PixelVector getPixelVector() {
        BufferedImage resized = new BufferedImage(28, 28, BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D g = resized.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, 28, 28);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(image, 4, 4, 20, 20, null);
        g.dispose();

        int[] pixels = new int[784];
        for (int y = 0; y < 28; y++) {
            for (int x = 0; x < 28; x++) {
                int gray = resized.getRGB(x, y) & 0xFF;
                pixels[y * 28 + x] = 255 - gray;
            }
        }
        return new PixelVector(pixels, -1);
    }
}