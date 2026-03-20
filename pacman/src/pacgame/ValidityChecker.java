package src.pacgame;

import src.Driver;

import ch.aplu.jgamegrid.*;

import javax.sound.sampled.Port;
import java.awt.*;
import java.io.File;
import java.lang.reflect.Array;
import java.util.*;
import java.util.List;
import java.util.stream.Stream;

public class ValidityChecker {
    private static ValidityChecker instance;
//    private ArrayList<String> logMessages = new ArrayList<>();

    public static ValidityChecker getInstance() {
        if (instance == null) {
            synchronized (ValidityChecker.class) {
                if (instance == null) {
                    instance = new ValidityChecker();
                }
            }
        }
        return instance;
    }

    public boolean checkFolder(File folder)  {
        HashMap<Integer, ArrayList<String>> fileNums = new HashMap<>();
        boolean hasValidName = false;
        if (folder.exists() && folder.isDirectory()) {
            File[] files = folder.listFiles();
            assert files != null;
            // check if at least 1 xml file
            for (File file: files) {
                // check if valid fileName (starts with num, ends with xml)
                String[] n = file.getName().split("");
                StringBuilder buf = new StringBuilder();
                for (String s : n) {
                    if (s.matches("[0-9]+")) {
                        buf.append(s);
                    } else {
                        break;
                    }
                }
                if (file.getName().endsWith(".xml") && !buf.isEmpty()){
                    hasValidName = true;
                    break;
                }
            }
            if (!hasValidName) {
                Driver.gameCallback.invalidName(folder.getName());
                return false;
            }

            for (File file:files){
                String[] n = file.getName().split("");
                StringBuilder buf = new StringBuilder();
                for (String s : n) {
                    if (s.matches("[0-9]+")) {
                        buf.append(s);
                    } else {
                        break;
                    }
                }
                if (buf.isEmpty()){
                    continue;
                }
                int level = -1;
                if (file.getName().endsWith(".xml")){
                    level = Integer.parseInt(buf.toString());
                }

                if (!fileNums.containsKey(level)){
                    fileNums.put(level, new ArrayList<>());
                }
                fileNums.get(level).add(file.getName());
            }
            for (Map.Entry<Integer, ArrayList<String>> entry : fileNums.entrySet()){
                ArrayList<String> fileNames = entry.getValue();
                if (fileNames.size() > 1){
                    Driver.gameCallback.invalidSequence(folder.getName(), fileNames);
                    return false;
                }
            }
        }
        return true;
    }

    public boolean checkLevel(String levelName, Properties properties) {
        if (!checkPacMan(levelName, properties) || !checkPortals(levelName, properties) || !checkNumGoldAndPills(levelName, properties) || !checkAccessibility(levelName, properties)) {
            return false;
        }
        return true;
    }

    private boolean checkPacMan(String levelName, Properties properties) {
        if (properties.getProperty("PacMan.location") == null){
            Driver.gameCallback.noPacMan(levelName);
            return false;
        }
        String[] pacManLocs = properties.getProperty("PacMan.location").split(";");

        if (pacManLocs.length > 1) {
            StringBuilder res = new StringBuilder();
            for (String coordinate : pacManLocs) {
                String[] parts = coordinate.split(",");
                if (parts.length == 2) {
                    String formattedCoordinate = String.format("(%s,%s)", parts[0], parts[1]);
                    res.append(formattedCoordinate).append("; ");
                }
            }
            if (res.length() > 0) {
                res.setLength(res.length() - 2);
            }
            String strPacManLocs = res.toString();
            Driver.gameCallback.tooManyPacMans(levelName, strPacManLocs);
            return false;
        } else if (pacManLocs.length == 0) {
            Driver.gameCallback.noPacMan(levelName);
            return false;
        }
        return true;
    }

    private boolean checkPortals(String levelName, Properties properties) {
        ArrayList<String> portals = new ArrayList<>();
        portals.add("Yellow");
        portals.add("White");
        portals.add("Darkgray");
        portals.add("Darkgold");

        for (String portalName : portals){
            String portal = "Portal" + portalName + ".location";
            if (properties.getProperty(portal) != null){
                String[] portalLocs = properties.getProperty(portal).split(";");
                if (portalLocs.length != 2){
                    StringBuilder res = new StringBuilder();
                    for (String coordinate : portalLocs) {
                        String[] parts = coordinate.split(",");
                        if (parts.length == 2) {
                            String formattedCoordinate = String.format("(%s,%s)", parts[0], parts[1]);
                            res.append(formattedCoordinate).append("; ");
                        }
                    }
                    if (res.length() > 0) {
                        res.setLength(res.length() - 2);
                    }
                    String portalLocsStr = res.toString();
                    Driver.gameCallback.invalidPortals(levelName, portalName, portalLocsStr);
                    return false;
                }
            }
        }

        return true;
    }

    private boolean checkNumGoldAndPills(String levelName, Properties properties) {
        int numGoldandPills = 0;
        if (properties.getProperty("Pills.location") != null){
            String[] pillLocs = properties.getProperty("Pills.location").split(";");
            numGoldandPills += pillLocs.length;
            if (numGoldandPills >= 2){
                return true;
            }
        }
        if (properties.getProperty("Gold.location") != null){
            String[] goldLocs = properties.getProperty("Gold.location").split(";");
            numGoldandPills += goldLocs.length;
            if (numGoldandPills >= 2){
                return true;
            }
        }
        Driver.gameCallback.invalidPills(levelName);
        return false;
    }

    private boolean checkAccessibility(String levelName, Properties properties) {
        Location pacLocation = null;
        if (properties.getProperty("PacMan.location") != null){
            String[] pacPos = properties.getProperty("PacMan.location").split(",");
            pacLocation = new Location(Integer.parseInt(pacPos[0])-1, Integer.parseInt(pacPos[1])-1);
        }
        ArrayList<Location> items = new ArrayList<>();
        ArrayList<Location> goldItems = new ArrayList<>();
        ArrayList<Location> pillItems = new ArrayList<>();
        ArrayList<String> portalNames = new ArrayList<>(Arrays.asList("PortalYellow.location", "PortalWhite.location", "PortalDarkgold.location", "PortalDarkgray.location"));
        HashMap<PortalType, ArrayList<Location>> portals = new HashMap<>();
        ArrayList<Location> wallLocs = new ArrayList<>();

        if (properties.getProperty("Pills.location") != null){
            String[] pillPositions = properties.getProperty("Pills.location").split(";");
            for (String pos : pillPositions) {
                String[] locationStrings = pos.split(",");
                items.add(new Location(Integer.parseInt(locationStrings[0]) - 1, Integer.parseInt(locationStrings[1]) - 1));
                pillItems.add(new Location(Integer.parseInt(locationStrings[0]) - 1, Integer.parseInt(locationStrings[1]) - 1));
            }
        }

        if (properties.getProperty("Gold.location") != null){
            String[] goldPositions = properties.getProperty("Gold.location").split(";");
            for (String pos : goldPositions) {
                String[] locationStrings = pos.split(",");
                items.add(new Location(Integer.parseInt(locationStrings[0]) - 1, Integer.parseInt(locationStrings[1]) - 1));
                goldItems.add(new Location(Integer.parseInt(locationStrings[0]) - 1, Integer.parseInt(locationStrings[1]) - 1));
            }
        }

        if (items.isEmpty()){
            return false;
        }

        /* Wall locations */
        if (properties.getProperty("Walls.location") != null){
            String[] wallPositions = properties.getProperty("Walls.location").split(";");
            for (String pos : wallPositions){
                String[] loc = pos.split(",");
                wallLocs.add(new Location(Integer.parseInt(loc[0])-1, Integer.parseInt(loc[1])-1));
            }
        }

        /* Get all portal locations */
        for (String name : portalNames){
            if (properties.getProperty(name) != null){
                PortalType type = switch (name) {
                    case "PortalYellow.location" -> PortalType.YELLOW;
                    case "PortalWhite.location" -> PortalType.WHITE;
                    case "PortalDarkgray.location" -> PortalType.DARKGRAY;
                    case "PortalDarkgold.location" -> PortalType.DARKGOLD;
                    default -> null;
                };
                if (type != null){
                    String[] portalPositions = properties.getProperty(name).split(";");
                    for (String pos : portalPositions){
                        String[] loc = pos.split(",");
                        Location portalLocation = new Location(Integer.parseInt(loc[0])-1, Integer.parseInt(loc[1])-1);
                        portals.computeIfAbsent(type, k -> new ArrayList<>()).add(portalLocation);
                    }
                }
            }
        }
        Location startLoc = pacLocation;
        ArrayList<Location> goldNotFound = new ArrayList<>();
        ArrayList<Location> pillsNotFound = new ArrayList<>();
        while (items.size()>0) {
            Location pillLocation = BFS(startLoc, portals, items, wallLocs);
            if (pillLocation == null) {
                for (Location itemLocation : items) {
                    if (goldItems.contains(itemLocation)) {
                        goldNotFound.add(itemLocation);
                    }
                    if (pillItems.contains(itemLocation)) {
                        pillsNotFound.add(itemLocation);
                    }
                }
                if (!goldNotFound.isEmpty()) {
                    Driver.gameCallback.invalidGoldAccessibility(levelName, goldNotFound);
                }
                if (!pillsNotFound.isEmpty()) {
                    Driver.gameCallback.invalidPillAccessibility(levelName, pillsNotFound);
                }
                return false;
            }
            startLoc = pillLocation;
            items.remove(pillLocation);
        }

        return true;
    }

    private Location BFS(Location pacLocation, HashMap<PortalType, ArrayList<Location>> portals,
                        ArrayList<Location> items, ArrayList<Location> wallLocs){
        Queue<ArrayList<Location>> queue = new LinkedList<>();
        ArrayList<Location> visited = new ArrayList<>();
        // Add the start location to the queue
        ArrayList<Location> initialPath = new ArrayList<>();
        initialPath.add(pacLocation);
        queue.add(initialPath);
        /* Perform BFS */
        while (!queue.isEmpty()){
            ArrayList<Location> currentPath = queue.poll();
            assert currentPath != null;
            Location currLocation= currentPath.get(currentPath.size() - 1);
            for (ArrayList<Location> val : portals.values()){
                for (Location loc : val){
                    if (loc.equals(currLocation)){
                        Location portal1;
                        Location portal2 = null;
                        PortalType key = null;
                        portal1 = currLocation;
                        for (Map.Entry<PortalType, ArrayList<Location>> entry : portals.entrySet()){
                            if (entry.getValue().contains(portal1)){
                                key = entry.getKey();
                            }
                        }
                        if (key != null) {
                            ArrayList<Location> locs = portals.get(key);
                            for (Location loc2 : locs){
                                if (!loc2.equals(portal1)){
                                    portal2 = loc2;
                                }
                            }
                        }
                        if (currentPath.size() - 2 < 0 || !currentPath.get(currentPath.size() - 2).equals(portal2)) {
                            currLocation = portal2;
                        }
                    }
                }
            }
            if (items.contains(currLocation)){
                currentPath.remove(0);
                return currLocation;
            }
            if (!visited.contains(currLocation)){
                visited.add(currLocation);
                List<Location> neighbors = Stream.of(Location.NORTH, Location.EAST, Location.SOUTH, Location.WEST)
                        .map(currLocation::getNeighbourLocation)
                        .filter(nextLoc -> !visited.contains(nextLoc) && canMove(nextLoc, wallLocs))
                        .toList();
                for (Location neighbor : neighbors) {
                    ArrayList<Location> newPath = new ArrayList<>(currentPath);
                    newPath.add(neighbor);
                    queue.add(newPath);
                }
            }
        }
        return null;
    }
    private boolean canMove(Location location, ArrayList<Location> walls)
    {
        return !walls.contains(location) && location.getX() < 20
                && location.getX() >= 0 && location.getY() < 11 && location.getY() >= 0;
    }
}
