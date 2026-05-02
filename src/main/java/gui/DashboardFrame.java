package gui;

import ml.Classifier;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Map;

/**
 * Fenêtre principale du tableau de bord de reconnaissance de chiffres manuscrits.
 * <p>
 * Fonctionnalités :
 * <ul>
 *   <li>Zone de dessin interactive 28x28 avec pinceau lissé</li>
 *   <li>Prédiction en temps réel via {@link javax.swing.Timer} (300ms)</li>
 *   <li>Score de confiance via {@code distributionForInstance()}</li>
 *   <li>Matrice de confusion correctement disposée (résultats validation croisée)</li>
 *   <li>Sauvegarde du dessin en PNG</li>
 *   <li>Sélecteur de modèle (polymorphisme via interface {@link Classifier})</li>
 * </ul>
 * </p>
 */
public class DashboardFrame extends JFrame {

    // ── Couleurs du thème ──────────────────────────────────────────────────────
    private static final Color BG_DARK    = new Color(28, 32, 38);
    private static final Color BG_PANEL   = new Color(40, 44, 52);
    private static final Color BG_CARD    = new Color(52, 58, 68);
    private static final Color COL_GREEN  = new Color(0, 210, 120);
    private static final Color COL_ORANGE = new Color(255, 160, 50);
    private static final Color COL_BLUE   = new Color(70, 140, 255);
    private static final Color COL_RED    = new Color(255, 80, 80);
    private static final Color COL_TEXT   = new Color(220, 225, 235);
    private static final Color COL_SUBTEXT= new Color(140, 155, 180);
    private static final Color CM_GREEN   = new Color(0, 120, 70);
    private static final Color CM_RED     = new Color(140, 40, 40);
    private static final Color CM_HEADER  = new Color(55, 62, 75);

    // ── Composants ────────────────────────────────────────────────────────────
    private DrawingPanel drawingPanel;
    private JComboBox<String> modelSelector;
    private JLabel resultLabel;
    private JLabel confidenceLabel;
    private JProgressBar confidenceBar3;
    private JProgressBar confidenceBar5;
    private JLabel pct3Label;
    private JLabel pct5Label;
    private final Map<String, Classifier> models;

    // ── Cellules matrice de confusion ─────────────────────────────────────────
    private JLabel cm00, cm01, cm10, cm11;

    // ── Timer prédiction live ──────────────────────────────────────────────────
    private Timer liveTimer;

    /**
     * Construit et affiche le tableau de bord.
     *
     * @param trainedModels map {nom_affichage -> classifieur}
     */
    public DashboardFrame(Map<String, Classifier> trainedModels) {
        this.models = trainedModels;

        setTitle("MNIST Digit Recognizer — AI Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(12, 12));
        getContentPane().setBackground(BG_DARK);
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(12, 12, 12, 12));

        add(buildHeader(), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(12, 0));
        center.setOpaque(false);
        center.add(buildDrawCard(), BorderLayout.CENTER);
        center.add(buildRightPanel(), BorderLayout.EAST);
        add(center, BorderLayout.CENTER);

        add(buildFooter(), BorderLayout.SOUTH);

        liveTimer = new Timer(300, e -> runLivePrediction());
        liveTimer.start();

        updateConfusionMatrix();

        pack();
        setMinimumSize(new Dimension(860, 600));
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // CONSTRUCTION DE L'INTERFACE
    // ═══════════════════════════════════════════════════════════════════════════

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(10, 4));
        header.setBackground(BG_PANEL);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("AI MNIST Recognizer", SwingConstants.LEFT);
        title.setFont(new Font("Monospaced", Font.BOLD, 15));
        title.setForeground(COL_BLUE);

        resultLabel = new JLabel("DRAW A DIGIT", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Monospaced", Font.BOLD, 28));
        resultLabel.setForeground(COL_TEXT);

        confidenceLabel = new JLabel("", SwingConstants.RIGHT);
        confidenceLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        confidenceLabel.setForeground(COL_SUBTEXT);

        header.add(title, BorderLayout.WEST);
        header.add(resultLabel, BorderLayout.CENTER);
        header.add(confidenceLabel, BorderLayout.EAST);
        return header;
    }

    private JPanel buildDrawCard() {
        JPanel card = new JPanel(new BorderLayout(6, 6));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 78, 95), 1),
            new EmptyBorder(10, 10, 10, 10)
        ));

        JLabel title = new JLabel("Zone de Dessin");
        title.setFont(new Font("SansSerif", Font.BOLD, 11));
        title.setForeground(COL_SUBTEXT);
        title.setBorder(new EmptyBorder(0, 0, 6, 0));
        card.add(title, BorderLayout.NORTH);

        drawingPanel = new DrawingPanel();
        card.add(drawingPanel, BorderLayout.CENTER);

        JButton saveBtn = new JButton("  Sauvegarder PNG");
        saveBtn.setBackground(COL_BLUE);
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);
        saveBtn.setBorderPainted(false);
        saveBtn.setOpaque(true);
        saveBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        saveBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        saveBtn.addActionListener(e -> savePng());

        JPanel btnWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 8));
        btnWrapper.setOpaque(false);
        btnWrapper.add(saveBtn);
        card.add(btnWrapper, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildRightPanel() {
        JPanel right = new JPanel();
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setOpaque(false);
        right.setPreferredSize(new Dimension(260, 0));

        right.add(buildConfidenceCard());
        right.add(Box.createVerticalStrut(12));
        right.add(buildConfusionMatrixCard());

        return right;
    }

    /** FIX 2 — Confidence card : labels INSIDE the card, properly aligned. */
    private JPanel buildConfidenceCard() {
        JPanel card = new JPanel(new BorderLayout(6, 6));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 78, 95), 1),
            new EmptyBorder(10, 10, 10, 10)
        ));

        JLabel title = new JLabel("Score de Confiance");
        title.setFont(new Font("SansSerif", Font.BOLD, 11));
        title.setForeground(COL_SUBTEXT);
        card.add(title, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridLayout(4, 1, 0, 6));
        content.setOpaque(false);

        // Row 1 : label Trois
        JLabel lbl3 = new JLabel("Trois (3)");
        lbl3.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl3.setForeground(COL_GREEN);

        // Row 2 : progress bar + % label together
        confidenceBar3 = makeBar(COL_GREEN);
        JPanel row3 = barRow(confidenceBar3);

        // Row 3 : label Cinq
        JLabel lbl5 = new JLabel("Cinq  (5)");
        lbl5.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl5.setForeground(COL_ORANGE);

        // Row 4 : progress bar + % label together
        confidenceBar5 = makeBar(COL_ORANGE);
        JPanel row5 = barRow(confidenceBar5);

        content.add(lbl3);
        content.add(row3);
        content.add(lbl5);
        content.add(row5);

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    /** Helper : returns a panel with a progress bar that shows percentage text. */
    private JPanel barRow(JProgressBar bar) {
        JPanel row = new JPanel(new BorderLayout(4, 0));
        row.setOpaque(false);
        row.add(bar, BorderLayout.CENTER);
        return row;
    }

    private JProgressBar makeBar(Color color) {
        JProgressBar pb = new JProgressBar(0, 100);
        pb.setForeground(color);
        pb.setBackground(new Color(38, 42, 52));
        pb.setStringPainted(true);
        pb.setBorderPainted(false);
        pb.setFont(new Font("Monospaced", Font.BOLD, 11));
        pb.setPreferredSize(new Dimension(200, 24));
        return pb;
    }

    /** FIX 1 — Confusion matrix : correct 3x3 grid with row labels in first column. */
    private JPanel buildConfusionMatrixCard() {
        JPanel card = new JPanel(new BorderLayout(6, 6));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 78, 95), 1),
            new EmptyBorder(10, 10, 10, 10)
        ));

        JLabel title = new JLabel("Matrice de Confusion (CV 10-fold)");
        title.setFont(new Font("SansSerif", Font.BOLD, 11));
        title.setForeground(COL_SUBTEXT);
        card.add(title, BorderLayout.NORTH);

        // 3 rows x 3 cols :
        //  [empty]   [Pred 3]  [Pred 5]
        //  [Reel 3]  [cm00]    [cm01]
        //  [Reel 5]  [cm10]    [cm11]
        JPanel grid = new JPanel(new GridLayout(3, 3, 3, 3));
        grid.setBackground(BG_DARK);
        grid.setBorder(new EmptyBorder(6, 0, 0, 0));

        cm00 = cmCell(CM_GREEN);
        cm01 = cmCell(CM_RED);
        cm10 = cmCell(CM_RED);
        cm11 = cmCell(CM_GREEN);

        // Row 0 : headers
        grid.add(hCell(""));
        grid.add(hCell("Pred 3"));
        grid.add(hCell("Pred 5"));
        // Row 1 : Reel 3
        grid.add(hCell("Reel 3"));
        grid.add(cm00);
        grid.add(cm01);
        // Row 2 : Reel 5
        grid.add(hCell("Reel 5"));
        grid.add(cm10);
        grid.add(cm11);

        card.add(grid, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new GridLayout(1, 3, 10, 0));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(8, 0, 0, 0));

        modelSelector = new JComboBox<>(models.keySet().toArray(new String[0]));
        modelSelector.setFont(new Font("SansSerif", Font.PLAIN, 12));
        modelSelector.setBackground(BG_CARD);
        modelSelector.setForeground(COL_TEXT);
        modelSelector.addActionListener(e -> updateConfusionMatrix());

        JButton clearBtn   = footerButton("  Effacer",  COL_RED);
        JButton predictBtn = footerButton("  Predire",  COL_GREEN);

        clearBtn.addActionListener(e -> {
            drawingPanel.clear();
            resultLabel.setText("DRAW A DIGIT");
            resultLabel.setForeground(COL_TEXT);
            confidenceBar3.setValue(0);
            confidenceBar3.setString("0%");
            confidenceBar5.setValue(0);
            confidenceBar5.setString("0%");
            confidenceLabel.setText("");
        });

        predictBtn.addActionListener(e -> runPrediction());

        footer.add(modelSelector);
        footer.add(clearBtn);
        footer.add(predictBtn);
        return footer;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // LOGIQUE DE PREDICTION
    // ═══════════════════════════════════════════════════════════════════════════

    private void runLivePrediction() {
        Classifier current = getCurrentModel();
        if (current == null) return;
        try {
            model.PixelVector pv = drawingPanel.getPixelVector();
            if (isEmpty(pv)) return;
            double[] dist = current.predictWithConfidence(pv);
            int prediction = current.predict(pv);
            updatePredictionUI(prediction, dist);
        } catch (exception.ModelNotTrainedException ex) {
            // Silencieux en mode live
        }
    }

    private void runPrediction() {
        Classifier current = getCurrentModel();
        if (current == null) return;
        try {
            model.PixelVector pv = drawingPanel.getPixelVector();
            double[] dist = current.predictWithConfidence(pv);
            int prediction = current.predict(pv);
            updatePredictionUI(prediction, dist);
        } catch (exception.ModelNotTrainedException ex) {
            resultLabel.setText("MODELE NON ENTRAINE");
            resultLabel.setForeground(COL_RED);
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                "Erreur ML", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Met à jour tous les composants visuels après une prédiction.
     *
     * @param prediction chiffre predit (3 ou 5)
     * @param dist       distribution [p(trois), p(cinq)]
     */
    private void updatePredictionUI(int prediction, double[] dist) {
        double conf3 = dist.length > 0 ? dist[0] * 100 : 0;
        double conf5 = dist.length > 1 ? dist[1] * 100 : 0;
        double confidence = Math.max(conf3, conf5);

        resultLabel.setText("PREDICTION : " + prediction);
        resultLabel.setForeground(prediction == 3 ? COL_GREEN : COL_ORANGE);
        confidenceLabel.setText(String.format("Confiance : %.1f%%", confidence));

        confidenceBar3.setValue((int) conf3);
        confidenceBar3.setString(String.format("%.1f%%", conf3));
        confidenceBar5.setValue((int) conf5);
        confidenceBar5.setString(String.format("%.1f%%", conf5));
    }

    private void updateConfusionMatrix() {
        Classifier current = getCurrentModel();
        if (current == null) return;
        double[][] cm = current.getConfusionMatrix();
        if (cm == null || cm.length < 2) return;
        cm00.setText(String.valueOf((int) cm[0][0]));
        cm01.setText(String.valueOf((int) cm[0][1]));
        cm10.setText(String.valueOf((int) cm[1][0]));
        cm11.setText(String.valueOf((int) cm[1][1]));
    }

    /**
     * Sauvegarde le dessin courant en PNG horodaté.
     */
    private void savePng() {
        try {
            model.PixelVector pv = drawingPanel.getPixelVector();
            util.ImageConverter conv = new util.ImageConverter();
            int[] px = pv.getRawPixels();
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 784; i++) {
                sb.append(255 - px[i]);
                if (i < 783) sb.append(",");
            }
            String filename = "digit_" + System.currentTimeMillis() + ".png";
            conv.textToImage(sb.toString(), filename);
            JOptionPane.showMessageDialog(this,
                "Image sauvegardee : " + filename,
                "Sauvegarde OK", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Erreur : " + ex.getMessage(),
                "Erreur sauvegarde", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // UTILITAIRES
    // ═══════════════════════════════════════════════════════════════════════════

    private Classifier getCurrentModel() {
        Object sel = modelSelector.getSelectedItem();
        return sel != null ? models.get(sel.toString()) : null;
    }

    private boolean isEmpty(model.PixelVector pv) {
        for (int p : pv.getRawPixels()) if (p > 10) return false;
        return true;
    }

    /** Retrocompatibilite avec PredictionButton. */
    public void setResult(String text) {
        setResult(text, text.contains("ERROR") ? COL_RED
                      : text.contains("PREDICTION") ? COL_GREEN
                      : COL_TEXT);
    }

    /**
     * Met a jour le label principal.
     *
     * @param text  texte a afficher
     * @param color couleur
     */
    public void setResult(String text, Color color) {
        resultLabel.setText(text);
        resultLabel.setForeground(color);
    }

    private JLabel cmCell(Color bg) {
        JLabel l = new JLabel("—", SwingConstants.CENTER);
        l.setFont(new Font("Monospaced", Font.BOLD, 14));
        l.setForeground(Color.WHITE);
        l.setOpaque(true);
        l.setBackground(bg);
        l.setBorder(new EmptyBorder(6, 4, 6, 4));
        return l;
    }

    private JLabel hCell(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(new Font("SansSerif", Font.BOLD, 11));
        l.setForeground(COL_TEXT);
        l.setOpaque(true);
        l.setBackground(CM_HEADER);
        l.setBorder(new EmptyBorder(5, 4, 5, 4));
        return l;
    }

    private JButton footerButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        return btn;
    }
}