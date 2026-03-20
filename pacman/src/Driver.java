package src;

import src.pacgame.FileConverter;
import src.pacgame.FileConverterFactory;
import src.utility.ArgumentHandler;
import src.utility.GameCallback;
import src.utility.PropertiesLoader;

import java.io.File;
import java.util.Properties;

public class Driver {
    /**
     * Starting point
     * @param args the command line arguments
     */
    public static final String DEFAULT_PROPERTIES_PATH = "properties/test2.properties";
    public static Properties properties = PropertiesLoader.loadPropertiesFile(DEFAULT_PROPERTIES_PATH);
    public static GameCallback gameCallback = new GameCallback();

    public static void main(String[] args) {
        ArgumentHandler argumentHandler = new ArgumentHandler();
        argumentHandler.handleArguments(args);
    }

    public static Properties convertFileToProperties(File file, String fileType) {
        FileConverter converter = FileConverterFactory.createConverter(fileType);
        return converter.convert(file);
    }
}
