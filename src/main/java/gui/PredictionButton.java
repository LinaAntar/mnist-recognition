package gui;

import exception.ModelNotTrainedException;
import ml.Classifier;
import model.PixelVector;

import javax.swing.*;
import java.awt.*;

/**
 * Bouton de prédiction Swing dédié à la classification d'un dessin MNIST.
 */
public class PredictionButton extends JButton {

    /**
     * Construit un PredictionButton avec le libellé spécifié.
     *
     * @param text libellé du bouton
     */
    public PredictionButton(String text) {
        super(text);
        setFocusPainted(false);
        setFont(new Font("SansSerif", Font.BOLD, 14));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    /**
     * Attache la logique de prédiction à ce bouton.
     *
     * @param panel dessin dont les pixels seront extraits
     * @param model classifieur à utiliser pour la prédiction
     * @param frame fenêtre principale pour afficher le résultat
     */
    public void addPredictionLogic(DrawingPanel panel, Classifier model, DashboardFrame frame) {
        this.addActionListener(e -> {
            try {
                PixelVector v = panel.getPixelVector();
                int prediction = model.predict(v);
                // Utilise setResult(String) — rétrocompatible avec DashboardFrame
                frame.setResult("PREDICTION: " + prediction);

            } catch (ModelNotTrainedException ex) {
                frame.setResult("ERROR: Model not trained!");
                JOptionPane.showMessageDialog(
                    frame,
                    ex.getMessage(),
                    "Erreur ML",
                    JOptionPane.ERROR_MESSAGE
                );
            } catch (Exception ex) {
                frame.setResult("ERROR: Prediction failed");
                ex.printStackTrace();
            }
        });
    }
}