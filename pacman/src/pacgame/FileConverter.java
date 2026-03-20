package src.pacgame;

import java.io.File;
import java.util.Properties;

//  pattern to convert file types to properties
public interface FileConverter {
    Properties convert(File file);
}