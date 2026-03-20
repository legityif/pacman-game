package src.utility;

import src.Driver;
import src.matachi.mapeditor.editor.Controller;
import src.pacgame.Game;
import src.pacgame.ValidityChecker;

import java.io.File;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Properties;

public class ArgumentHandler {
    private final ValidityChecker validityChecker = ValidityChecker.getInstance();

    public void handleArguments(String[] args) {
        if (args.length == 1) {
            String argument = args[0];
            if (argument.toLowerCase().endsWith(".xml")) {
                handleXmlArgument(argument);
            } else {
                handleFolderArgument(argument);
            }
        } else {
            handleNoArguments();
        }
    }

    private void handleXmlArgument(String argument) {
        File file = new File(argument);
        if (file.getName().endsWith("xml")) {
            Properties level = Driver.convertFileToProperties(file, "xml");
            boolean isValidLevel = validityChecker.checkLevel(file.getName(), level);
            new Controller(file.getPath(), level, isValidLevel);
        }
    }

    private void handleFolderArgument(String argument) {
        File folder = new File(argument);
        if (folder.isDirectory()) {
            if (!validityChecker.checkFolder(folder)) {
                new Controller();
            } else {
                File[] files = folder.listFiles();
                assert files != null;
                Game game = null;

                // Sort filenames by the number in ascending order
                Arrays.sort(files, (file1, file2) -> {
                    String name1 = file1.getName();
                    String name2 = file2.getName();
                    // Extract the numbers from the filenames
                    int number1 = Integer.parseInt(name1.replaceAll("\\D+", ""));
                    int number2 = Integer.parseInt(name2.replaceAll("\\D+", ""));
                    // Compare the extracted numbers
                    return Integer.compare(number1, number2);
                });
                for (File file : files) {
                    Properties level = Driver.convertFileToProperties(file, "xml");
                    if (!validityChecker.checkLevel(file.getName(), level)) {
                        new Controller(file.getPath(), level, false);
                    } else if (Character.isDigit(file.getName().charAt(0))) {
                        game = new Game(Driver.gameCallback, Driver.properties, level);
                        if (game.getTitle().equals("GAME OVER")) {
                            Driver.gameCallback.endOfGame("GAME OVER");
                            break;
                        }
                    }
                }
                if (game != null && game.getTitle().equals("YOU WIN")) {
                    Driver.gameCallback.endOfGame("YOU WIN");
                }
                new Controller();
            }
        }
    }

    private void handleNoArguments() {
        new Controller();
    }
}
