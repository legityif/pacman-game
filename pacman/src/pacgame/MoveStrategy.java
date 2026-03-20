package src.pacgame;

import ch.aplu.jgamegrid.Actor;
import ch.aplu.jgamegrid.Location;

import java.awt.*;
import java.util.ArrayList;

public interface MoveStrategy {
    ArrayList<Location> getMovePath(Actor actor, ArrayList<Location> targets, Game game);

    default boolean canMove(Location location, Actor actor, Game game)
    {
        Color c = actor.getBackground().getColor(location);
        return !c.equals(Color.gray) && location.getX() < game.getNumHorzCells()
                && location.getX() >= 0 && location.getY() < game.getNumVertCells() && location.getY() >= 0;
    }
}
