// PacMan.java
// Simple PacMan implementation
package src.pacgame;

import ch.aplu.jgamegrid.GameGrid;
import ch.aplu.jgamegrid.*;
import src.utility.GameCallback;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Properties;
import java.util.Set;

public class Game extends GameGrid
{
  private final static int nbHorzCells = 20;
  private final static int nbVertCells = 11;
  protected PacManGameGrid grid = new PacManGameGrid(nbHorzCells, nbVertCells);

  protected PacActor pacActor = new PacActor(this);
  private ArrayList<Monster> monsters = new ArrayList<>();
  private ArrayList<Portal> portals = new ArrayList<>(); //TODO: put portals into Game
  private ArrayList<Location> pillAndItemLocations = new ArrayList<>();
  private ArrayList<Actor> iceCubes = new ArrayList<>();
  private ArrayList<Actor> goldPieces = new ArrayList<>();
  private GameCallback gameCallback;
  private Properties properties;
  private Properties level;
  private int seed = 30006;
  private ArrayList<Location> propertyPillLocations = new ArrayList<>();
  private ArrayList<Location> propertyGoldLocations = new ArrayList<>();
  private String title;

  public Game(GameCallback gameCallback, Properties properties, Properties level)
  {
    //Setup game
    super(nbHorzCells, nbVertCells, 20, false);
    this.gameCallback = gameCallback;
    this.properties = properties;
    this.level = level;
    setUpGameGrid();
    setSimulationPeriod(100);
    setTitle("[PacMan in the Multiverse]");


    //Setup for auto test
    pacActor.setPropertyMoves(properties.getProperty("PacMan.move"));
    pacActor.setAuto(Boolean.parseBoolean(properties.getProperty("PacMan.isAuto")));
    loadPillAndItemsLocations();
    GGBackground bg = getBg();
    drawGrid(bg);

    //Setup Random seeds
    seed = Integer.parseInt(properties.getProperty("seed"));
    pacActor.setSeed(seed);

    addKeyRepeatListener(pacActor);
    setKeyRepeatPeriod(150);
    pacActor.setSlowDown(4);
    setupActorLocations();

    for (Monster monster : monsters){
      monster.setSeed(seed);
      monster.setSlowDown(3);
      if (monster.getType() == MonsterType.TX5){
        monster.stopMoving(5);
      }
    }

    //Run the game
    doRun();
    show();
    // Loop to look for collision in the application thread
    // This makes it improbable that we miss a hit
    boolean hasPacmanBeenHit = false;
    boolean hasPacmanEatAllPills;
    setupPillAndItemsLocations();
    int maxPillsAndItems = countPillsAndItems();
    pacActor.setPath(new ArrayList<>());
    do {
      for (Monster monster : monsters){
        hasPacmanBeenHit = monster.getLocation().equals(pacActor.getLocation());
      }
      hasPacmanEatAllPills = pacActor.getNbPills() >= maxPillsAndItems;
      delay(10);
    } while(!hasPacmanBeenHit && !hasPacmanEatAllPills);
    delay(120);

    Location loc = pacActor.getLocation();
    for (Monster monster : monsters){
      monster.setStopMoving(true);
    }

    pacActor.removeSelf();

    if (hasPacmanBeenHit) {
      gameCallback.gameFinished();
      bg.setPaintColor(Color.red);
      title = "GAME OVER";
      addActor(new Actor("sprites/explosion3.gif"), loc);
    } else if (hasPacmanEatAllPills) {
      gameCallback.gameFinished();
      bg.setPaintColor(Color.yellow);
      title = "YOU WIN";
    }
    setTitle(title);
    doPause();
    this.getFrame().dispose();
  }

  public String getTitle(){ return this.title ;}

  public GameCallback getGameCallback() {
    return gameCallback;
  }

  private void setUpGameGrid(){
    Set<String> keys = level.stringPropertyNames();
    grid.clearGrid();

    for (String key : keys){
      char ch = switch (key){
        case "Walls.location" -> 'x';
        case "Pills.location" -> '.';
        case "Gold.location" -> 'g';
        case "Ice.location" -> 'i';
        case "PortalWhite.location" -> 'w';
        case "PortalYellow.location" -> 'y';
        case "PortalDarkgray.location" -> 'd';
        case "PortalDarkgold.location" -> 'a';
        case "TX5.location" -> '5';
        case "Troll.location" -> 't';
        case "PacMan.location" -> 'p';
        default -> ' ';
      };
      String value = level.getProperty(key);
      if (value.contains(";")){
        String[] locations = value.split(";");
        for (String loc : locations){
          String[] pos = loc.split(",");
          Location newLoc = new Location(Integer.parseInt(pos[0]) - 1, Integer.parseInt(pos[1]) - 1);
          grid.setCell(newLoc, ch);
        }
      } else {
        String[] pos = value.split(",");
        Location newLoc = new Location(Integer.parseInt(pos[0]) - 1, Integer.parseInt(pos[1]) - 1);
        grid.setCell(newLoc, ch);
      }
    }

  }

  private void setupActorLocations() {
    String trollLocation = this.level.getProperty("Troll.location");
    if (trollLocation != null){
      String[] trollLocations = trollLocation.split(";");
      for (String loc : trollLocations){
        String[] pos = loc.split(",");
        int trollX = Integer.parseInt(pos[0]) - 1;
        int trollY = Integer.parseInt(pos[1]) - 1;
        Monster troll = new Monster(this, MonsterType.Troll);
        this.monsters.add(troll);
        addActor(troll, new Location(trollX, trollY), Location.NORTH);
      }
    }
    String tx5Location = this.level.getProperty("TX5.location");
    if (tx5Location != null){
      String[] tx5Locations = tx5Location.split(";");
      for (String loc : tx5Locations){
        String[] pos = loc.split(",");
        int tx5X = Integer.parseInt(pos[0]) - 1;
        int tx5Y = Integer.parseInt(pos[1]) - 1;
        Monster tx5 = new Monster(this, MonsterType.TX5);
        this.monsters.add(tx5);
        addActor(tx5, new Location(tx5X, tx5Y), Location.NORTH);
      }
    }
    String pacLocation = this.level.getProperty("PacMan.location");
    if (pacLocation != null){
      String[] pos = pacLocation.split(",");
      int pacX = Integer.parseInt(pos[0]) - 1;
      int pacY = Integer.parseInt(pos[1]) - 1;
      addActor(pacActor, new Location(pacX, pacY), Location.NORTH);
    }

    // set up portal locations, the properties folder should have "PortalYellow, PortalDarkgray, PortalDarkgold etc.
    for (PortalType type : PortalType.values()) {
      String propertyLocation = "Portal" + type.toString().toLowerCase().substring(0, 1).toUpperCase()
              + type.toString().toLowerCase().substring(1) + ".location";
      String portalLocationString = level.getProperty(propertyLocation);
      if (portalLocationString != null) {
        Arrays.stream(portalLocationString.split(";"))
                .map(x -> x.split(","))
                .forEach(loc -> {
                  Portal portal = new Portal(this, type);
                  this.portals.add(portal);
                  addActor(portal, new Location(Integer.parseInt(loc[0]) - 1, Integer.parseInt(loc[1]) - 1));
                });
      }
    }

  }

  public int countPillsAndItems() {
    int pillsAndItemsCount = 0;
    for (int y = 0; y < nbVertCells; y++)
    {
      for (int x = 0; x < nbHorzCells; x++)
      {
        Location location = new Location(x, y);
        int a = grid.getCell(location);
        if (a == 1 && propertyPillLocations.size() == 0) { // Pill
          pillsAndItemsCount++;
        } else if (a == 3 && propertyGoldLocations.size() == 0) { // Gold
          pillsAndItemsCount++;
        }
      }
    }
    if (propertyPillLocations.size() != 0) {
      pillsAndItemsCount += propertyPillLocations.size();
    }

    if (propertyGoldLocations.size() != 0) {
      pillsAndItemsCount += propertyGoldLocations.size();
    }

    return pillsAndItemsCount;
  }

  public ArrayList<Location> getPillAndItemLocations() {
    return pillAndItemLocations;
  }

  private void loadPillAndItemsLocations() {
    String pillsLocationString = level.getProperty("Pills.location");
    if (pillsLocationString != null) {
      String[] singlePillLocationStrings = pillsLocationString.split(";");
      for (String singlePillLocationString: singlePillLocationStrings) {
        String[] locationStrings = singlePillLocationString.split(",");
        propertyPillLocations.add(new Location(Integer.parseInt(locationStrings[0]) - 1, Integer.parseInt(locationStrings[1]) - 1));
      }
    }

    String goldLocationString = level.getProperty("Gold.location");
    if (goldLocationString != null) {
      String[] singleGoldLocationStrings = goldLocationString.split(";");
      for (String singleGoldLocationString: singleGoldLocationStrings) {
        String[] locationStrings = singleGoldLocationString.split(",");
        propertyGoldLocations.add(new Location(Integer.parseInt(locationStrings[0]) - 1, Integer.parseInt(locationStrings[1]) - 1));
      }
    }
  }
  private void setupPillAndItemsLocations() {
    for (int y = 0; y < nbVertCells; y++)
    {
      for (int x = 0; x < nbHorzCells; x++)
      {
        Location location = new Location(x, y);
        int a = grid.getCell(location);
        if (a == 1 && propertyPillLocations.size() == 0) {
          pillAndItemLocations.add(location);
        }
        if (a == 3 &&  propertyGoldLocations.size() == 0) {
          pillAndItemLocations.add(location);
        }
        if (a == 4) {
          pillAndItemLocations.add(location);
        }
      }
    }


    if (propertyPillLocations.size() > 0) {
      for (Location location : propertyPillLocations) {
        pillAndItemLocations.add(location);
      }
    }
    if (propertyGoldLocations.size() > 0) {
      for (Location location : propertyGoldLocations) {
        pillAndItemLocations.add(location);
      }
    }
  }

  private void drawGrid(GGBackground bg)
  {
    bg.clear(Color.gray);
    bg.setPaintColor(Color.white);
    for (int y = 0; y < nbVertCells; y++)
    {
      for (int x = 0; x < nbHorzCells; x++)
      {
        bg.setPaintColor(Color.white);
        Location location = new Location(x, y);
        int a = grid.getCell(location);
        if (a > 0)
          bg.fillCell(location, Color.lightGray);
        if (a == 1 && propertyPillLocations.size() == 0) { // Pill
          putPill(bg, location);
        } else if (a == 3 && propertyGoldLocations.size() == 0) { // Gold
          putGold(bg, location);
        } else if (a == 4) {
          putIce(bg, location);
        }
      }
    }

    for (Location location : propertyPillLocations) {
      putPill(bg, location);
    }

    for (Location location : propertyGoldLocations) {
      putGold(bg, location);
    }
  }

  private void putPill(GGBackground bg, Location location){
    bg.fillCircle(toPoint(location), 5);
  }

  private void putGold(GGBackground bg, Location location){
    bg.setPaintColor(Color.yellow);
    bg.fillCircle(toPoint(location), 5);
    Actor gold = new Actor("sprites/gold.png");
    this.goldPieces.add(gold);
    addActor(gold, location);
  }

  private void putIce(GGBackground bg, Location location){
    bg.setPaintColor(Color.blue);
    bg.fillCircle(toPoint(location), 5);
    Actor ice = new Actor("sprites/ice.png");
    this.iceCubes.add(ice);
    addActor(ice, location);
  }

  public void removeItem(String type,Location location){
    if(type.equals("gold")){
      for (Actor item : this.goldPieces){
        if (location.getX() == item.getLocation().getX() && location.getY() == item.getLocation().getY()) {
          item.hide();
        }
      }
    }else if(type.equals("ice")){
      for (Actor item : this.iceCubes){
        if (location.getX() == item.getLocation().getX() && location.getY() == item.getLocation().getY()) {
          item.hide();
        }
      }
    }
    pillAndItemLocations.remove(location);
  }

  public ArrayList<Portal> getPortals() {
    return portals;
  }

  public int getNumHorzCells(){
    return this.nbHorzCells;
  }
  public int getNumVertCells(){
    return this.nbVertCells;
  }
  public int getItemCount(){
    return this.propertyGoldLocations.size() + this.propertyPillLocations.size();
  }
  public ArrayList<Location> getPropertyPillLocations() {
    return this.propertyPillLocations;
  }
  public ArrayList<Location> getPropertyGoldLocations() {
    return this.propertyGoldLocations;
  }

  public PacManGameGrid getGrid() {
    return grid;
  }
}
