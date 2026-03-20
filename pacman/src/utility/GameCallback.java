package src.utility;

import ch.aplu.jgamegrid.Location;
import src.pacgame.Monster;
import src.matachi.mapeditor.editor.Controller;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Array;
import java.util.ArrayList;

/**
 * Please do not change this class. This class is used for testing and your code needs to print the correct output to pass the test
 */
public class GameCallback {
    private String logFilePath = "Log.txt";
    private FileWriter fileWriter = null;
    private Controller controller;

    public GameCallback() {
        try {
            fileWriter = new FileWriter(new File(logFilePath));
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
    public void setController(Controller controller) {
        this.controller = controller;
    }
    // Method to be called when the game finishes
    public void gameFinished() {
        // Reopen the Map Editor view
        if (controller != null) {
            controller.reopenMapEditorView();
        }
    }

    public void writeString(String str) {
        try {
            fileWriter.write(str);
            fileWriter.write("\n");
            fileWriter.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void endOfGame(String gameResult) {
        writeString(gameResult);
    }

    public void pacManLocationChanged(Location pacmanLocation, int score, int nbPills) {
        String pacmanLocationString = String.format("[PacMan] Location: %d-%d. Score: %d. Pills: %d", pacmanLocation.getX(),
                pacmanLocation.getY(), score, nbPills);
        writeString(pacmanLocationString);
    }

    public void monsterLocationChanged(Monster monster) {
        String monsterLocationString = String.format("[%s] Location: %d-%d", monster.getType(),
                monster.getLocation().getX(), monster.getLocation().getY());
        writeString(monsterLocationString);
    }

    public void pacManEatPillsAndItems(Location pacmanLocation, String type) {
        String pillOrItemLocationString = String.format("[PacMan] Location: %d-%d. Eat Pill/Item: %s", pacmanLocation.getY(),
                pacmanLocation.getY(), type);
        writeString(pillOrItemLocationString);
    }

    public void invalidName(String folderName){
        String invalidNameString = String.format("[%s – no maps found]", folderName);
        writeString(invalidNameString);
    }

    public void invalidSequence(String folderName, ArrayList<String> fileNames){
        String invalidSequenceString = "[" + folderName + " – multiple maps at same level: " + String.join("; ", fileNames) + "]";
        writeString(invalidSequenceString);
    }

    public void noPacMan(String levelName){
        String noPacManString = "[" + levelName + " – no start for PacMan]";
        writeString(noPacManString);
    }

    public void tooManyPacMans(String levelName, String strPacManLocs){
        String tooManyPacMansString = "[" + levelName + " – more than one start for PacMan: " + strPacManLocs + "]";
        writeString(tooManyPacMansString);
    }

    public void invalidPortals(String levelName, String portalName, String portalLocsStr){
        String invalidPortalsString = "[" + levelName + " – portal " + portalName + " count is not 2: " + portalLocsStr + "]";
        writeString(invalidPortalsString);
    }

    public void invalidPills(String levelName){
        String invalidPillsString = "[" + levelName + " – less than 2 Gold and Pill]";
        writeString(invalidPillsString);
    }

    public void invalidGoldAccessibility(String levelName, ArrayList<Location> gold) {
        ArrayList<String> goldLocStrings = new ArrayList<>();
        for (Location goldLoc: gold) {
            goldLocStrings.add(goldLoc.toString());
        }
        String invalidGoldAccessibilityString = "[" + levelName + " – Gold not accessible: " + String.join("; ", goldLocStrings) + "]";
        writeString(invalidGoldAccessibilityString);
    }

    public void invalidPillAccessibility(String levelName, ArrayList<Location> pill) {
        ArrayList<String> pillLocStrings = new ArrayList<>();
        for (Location pillLoc: pill) {
            pillLocStrings.add(pillLoc.toString());
        }
        String invalidPillAccessibilityString = "[" + levelName + " – Pill not accessible: " + String.join("; ", pillLocStrings) + "]";
        writeString(invalidPillAccessibilityString);
    }
}
