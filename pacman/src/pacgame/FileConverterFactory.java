package src.pacgame;

public class FileConverterFactory {
    public static FileConverter createConverter(String fileType) {
        if (fileType.equalsIgnoreCase("xml")) {
            return new XMLConverter();
        }
        // here, we can add other file converters in the future
        // else if (fileType.equalsIgnoreCase("txt")) {
        //     return new TXTConverter();
        // }
        throw new IllegalArgumentException("Unsupported file type: " + fileType);
    }
}
