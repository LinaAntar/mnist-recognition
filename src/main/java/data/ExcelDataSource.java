package data;

import exception.MnistIOException;
import model.MnistImage;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFWorkbook; // <-- Utilisation de la version Streaming !

import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

public class ExcelDataSource extends DataSource {

    public ExcelDataSource(String filePath) {
        super(filePath);
    }

    @Override
    public List<MnistImage> readData() throws MnistIOException {
        return new ArrayList<>();
    }

    @Override
    public void writeData(List<MnistImage> data) throws MnistIOException {
        // SXSSFWorkbook(100) garde seulement 100 lignes en mémoire à la fois !
        try (SXSSFWorkbook wb = new SXSSFWorkbook(100)) {
            Sheet sheet = wb.createSheet("MNIST");
            Row headerRow = sheet.createRow(0);
            
            // Ligne d'en-tête
            for (int i = 1; i <= 784; i++) {
                headerRow.createCell(i - 1).setCellValue("Pixel_" + i);
            }
            headerRow.createCell(784).setCellValue("Label");

            // Création des styles pour les couleurs
            CellStyle greenStyle = wb.createCellStyle();
            greenStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
            greenStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            CellStyle orangeStyle = wb.createCellStyle();
            orangeStyle.setFillForegroundColor(IndexedColors.LIGHT_ORANGE.getIndex());
            orangeStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            int rowIndex = 1;
            for (MnistImage img : data) {
                Row row = sheet.createRow(rowIndex++);
                int[] pixels = img.getPixels();
                
                // Remplir les 784 pixels
                for (int i = 0; i < 784; i++) {
                    row.createCell(i).setCellValue(pixels[i]);
                }
                
                // Remplir le Label avec la bonne couleur
                Cell lblCell = row.createCell(784);
                if (img.getLabel() == 3) {
                    lblCell.setCellValue("trois");
                    lblCell.setCellStyle(greenStyle);
                } else {
                    lblCell.setCellValue("cinq");
                    lblCell.setCellStyle(orangeStyle);
                }
            }

            // Sauvegarder le fichier
            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                wb.write(fos);
            }
            
            // Très important: supprimer les fichiers temporaires du disque dur !
            wb.dispose();

        } catch (Exception e) {
            throw new MnistIOException("Erreur d'écriture Excel", e);
        }
    }
}