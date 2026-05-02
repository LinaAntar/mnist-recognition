package data;

import exception.DataFormatException;
import exception.MnistIOException;
import model.MnistImage;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class TextDataSource extends DataSource {

    // The constructor name now correctly matches the class name!
    public TextDataSource(String filePath) {
        super(filePath);
    }

    @Override
    public List<MnistImage> readData() throws MnistIOException {
        List<MnistImage> images = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 785) {
                    throw new DataFormatException("Ligne invalide (moins de 785 colonnes)");
                }
                int[] pixels = new int[784];
                for (int i = 0; i < 784; i++) {
                    pixels[i] = Integer.parseInt(parts[i]);
                }
                int label = parts[784].equalsIgnoreCase("trois") ? 3 : 5;
                images.add(new MnistImage(pixels, label));
            }
        } catch (DataFormatException | IOException e) {
            throw new MnistIOException("Erreur de lecture CSV", e);
        }
        return images;
    }

    @Override
    public void writeData(List<MnistImage> data) throws MnistIOException {
        try (PrintWriter pw = new PrintWriter(new BufferedWriter(new FileWriter(filePath)))) {
            for (MnistImage img : data) {
                StringBuilder sb = new StringBuilder();
                int[] pixels = img.getPixels();
                for (int p : pixels) {
                    sb.append(p).append(',');
                }
                sb.append(img.getLabel() == 3 ? "trois" : "cinq");
                pw.println(sb.toString());
            }
        } catch (IOException e) {
            throw new MnistIOException("Erreur d'écriture CSV", e);
        }
    }
}