package data;

import exception.InvalidMNISTFormatException;
import exception.MnistIOException;
import model.MnistImage;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class BinaryDataSource extends DataSource {
    
    private final String labelPath;
    private static final int MAGIC_IMAGES = 0x803;
    private static final int MAGIC_LABELS = 0x801;

    // THIS is the constructor that Main.java is looking for!
    public BinaryDataSource(String imagePath, String labelPath) {
        super(imagePath); // imagePath goes to the parent class
        this.labelPath = labelPath;
    }

    @Override
    public List<MnistImage> readData() throws MnistIOException {
        try (DataInputStream imgStream = new DataInputStream(new FileInputStream(filePath));
             DataInputStream lblStream = new DataInputStream(new FileInputStream(labelPath))) {

            if (imgStream.readInt() != MAGIC_IMAGES) {
                throw new InvalidMNISTFormatException("Magic number incorrect pour les images.");
            }
            if (lblStream.readInt() != MAGIC_LABELS) {
                throw new InvalidMNISTFormatException("Magic number incorrect pour les labels.");
            }

            int numImages = imgStream.readInt();
            lblStream.readInt(); // ignore numLabels
            imgStream.readInt(); // ignore rows
            imgStream.readInt(); // ignore cols

            List<MnistImage> list = new ArrayList<>(numImages);
            for (int i = 0; i < numImages; i++) {
                int[] pixels = new int[784];
                for (int j = 0; j < 784; j++) {
                    pixels[j] = imgStream.readUnsignedByte();
                }
                int label = lblStream.readUnsignedByte();
                list.add(new MnistImage(pixels, label));
            }
            return list;

        } catch (InvalidMNISTFormatException e) {
            throw new MnistIOException("Format MNIST invalide", e);
        } catch (IOException e) {
            throw new MnistIOException("Erreur de lecture binaire", e);
        }
    }

    @Override
    public void writeData(List<MnistImage> data) throws MnistIOException {
        throw new MnistIOException("L'écriture binaire n'est pas supportée.");
    }
}