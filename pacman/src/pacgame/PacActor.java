// PacActor.java
// Used for PacMan
package src.pacgame;

import ch.aplu.jgamegrid.*;

import java.awt.event.KeyEvent;
import java.awt.Color;
import java.util.*;

public class PacActor extends Actor implements GGKeyRepeatListener, Teleportable
{
  private static final int nbSprites = 4;
  private int idSprite = 0;
  private int nbPills = 0;
  private int score = 0;
  private Game game;
  private ArrayList<Location> visitedList = new ArrayList<Location>();
  private List<String> propertyMoves = new ArrayList<>();
  private int seed;
  private Random randomiser = new Random();
  private boolean teleportable = true;
  private Portal previousPortal = null;
  private ArrayList<Location> path;
  private MoveStrategyContext moveContext = new MoveStrategyContext();

  public PacActor(Game game)
  {
    super(true, "sprites/pacpix.gif", nbSprites);  // Rotatable
    this.game = game;
    this.path = null;
  }
  private boolean isAuto = false;

  public void setAuto(boolean auto) {
    isAuto = auto;
  }


  public void setSeed(int seed) {
    this.seed = seed;
    randomiser.setSeed(seed);
  }

  public void setPropertyMoves(String propertyMoveString) {
    if (propertyMoveString != null) {
      this.propertyMoves = Arrays.asList(propertyMoveString.split(","));
    }
  }

  public void keyRepeated(int keyCode)
  {
    if (isAuto) {
      return;
    }
    if (isRemoved())  // Already removed
      return;
    Location next = null;
    switch (keyCode)
    {
      case KeyEvent.VK_LEFT:
        next = getLocation().getNeighbourLocation(Location.WEST);
        setDirection(Location.WEST);
        break;
      case KeyEvent.VK_UP:
        next = getLocation().getNeighbourLocation(Location.NORTH);
        setDirection(Location.NORTH);
        break;
      case KeyEvent.VK_RIGHT:
        next = getLocation().getNeighbourLocation(Location.EAST);
        setDirection(Location.EAST);
        break;
      case KeyEvent.VK_DOWN:
        next = getLocation().getNeighbourLocation(Location.SOUTH);
        setDirection(Location.SOUTH);
        break;
    }
    if (next != null && canMove(next))
    {
      setLocation(next);
      eatPill(next);
    }
  }

  public void act()
  {
    show(idSprite);
    idSprite++;
    if (idSprite == nbSprites)
      idSprite = 0;
    if (isAuto) {
      moveContext.setMoveStrategy(new ShortestPathMoveStrategy());
      moveInAutoMode();
    }
    teleport(this, game.getPortals());
    this.game.getGameCallback().pacManLocationChanged(getLocation(), score, nbPills);
  }

  // get move
  private void moveInAutoMode() {
    if (this.path != null && this.path.size()>0) {
      Location next = this.path.remove(0);
      eatPill(next);
      setDirection(getLocation().getCompassDirectionTo(next));
      setLocation(next);
    } else {
      this.path = moveContext.executeMoveStrategy(this, game.getPillAndItemLocations(), game);
    }
  }

  private boolean canMove(Location location)
  {
    Color c = getBackground().getColor(location);
    if ( c.equals(Color.gray) || location.getX() >= game.getNumHorzCells()
            || location.getX() < 0 || location.getY() >= game.getNumVertCells() || location.getY() < 0)
      return false;
    else
      return true;
  }

  public int getNbPills() {
    return nbPills;
  }

  private void eatPill(Location location)
  {
    Color c = getBackground().getColor(location);
    if (c.equals(Color.white))
    {
      nbPills++;
      score++;
      getBackground().fillCell(location, Color.lightGray);
      game.getGameCallback().pacManEatPillsAndItems(location, "pills");
      game.removeItem("pill", location);
    } else if (c.equals(Color.yellow)) {
      nbPills++;
      score+= 5;
      getBackground().fillCell(location, Color.lightGray);
      game.getGameCallback().pacManEatPillsAndItems(location, "gold");
      game.removeItem("gold",location);
    } else if (c.equals(Color.blue)) {
      getBackground().fillCell(location, Color.lightGray);
      game.getGameCallback().pacManEatPillsAndItems(location, "ice");
      game.removeItem("ice",location);
    }
    String title = "[PacMan in the Multiverse] Current score: " + score;
    gameGrid.setTitle(title);
  }

  @Override
  public boolean isTeleportable() {
    return this.teleportable;
  }

  @Override
  public void setTeleportable(boolean teleportable) {
    this.teleportable = teleportable;
  }

  @Override
  public Portal getPreviousPortal() {
    return previousPortal;
  }

  @Override
  public void setPreviousPortal(Portal portal) {
    this.previousPortal = portal;
  }

  public void setPath(ArrayList<Location> path) {
    this.path = path;
  }
}