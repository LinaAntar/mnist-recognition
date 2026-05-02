package data;

import java.util.List;
import model.MnistImage;
import exception.MnistIOException;

public abstract class DataSource {
    protected String filePath;

    public DataSource(String filePath) {
        this.filePath = filePath;
    }

    // These MUST be abstract so the subclasses are forced to implement them
    public abstract List<MnistImage> readData() throws MnistIOException;
    public abstract void writeData(List<MnistImage> data) throws MnistIOException;

    public String getFilePath() { 
        return filePath; 
    }
}