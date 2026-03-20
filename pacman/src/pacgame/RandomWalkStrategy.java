package src.pacgame;

import ch.aplu.jgamegrid.Actor;
import ch.aplu.jgamegrid.Location;

import java.util.*;
import java.util.stream.Stream;

public class RandomWalkStrategy implements MoveStrategy {

    @Override
    public ArrayList<Location> getMovePath(Actor actor, ArrayList<Location> targets, Game game) {
        Location startLocation = actor.getLocation();

        List<Location> neighbors = Stream.of(Location.NORTH, Location.EAST, Location.SOUTH, Location.WEST)
                .map(startLocation::getNeighbourLocation)
                .filter(nextLoc -> canMove(nextLoc, actor, game))
                .toList();
        Random random = new Random();
        int randomIndex = random.nextInt(neighbors.size());
        ArrayList<Location> finalPath = new ArrayList<>();
        finalPath.add(neighbors.get(randomIndex));
        return finalPath;
    }
}
