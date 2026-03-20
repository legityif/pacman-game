package src.pacgame;

import ch.aplu.jgamegrid.Actor;
import ch.aplu.jgamegrid.Location;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.stream.Stream;

public class ShortestPathMoveStrategy implements MoveStrategy {

    @Override
    public ArrayList<Location> getMovePath(Actor actor, ArrayList<Location> targets, Game game) {
        Location startLocation = actor.getLocation();
        if (targets.isEmpty()) {
            return new ArrayList<>();
        }

        Queue<ArrayList<Location>> queue = new LinkedList<>();
        ArrayList<Location> visited = new ArrayList<>();

        // Add the start location to the queue
        ArrayList<Location> initialPath = new ArrayList<>();
        initialPath.add(startLocation);
        queue.add(initialPath);
        List<Location> portalLocations = game.getPortals().stream()
                .map(Actor::getLocation)
                .toList();

        // Perform BFS
        while (!queue.isEmpty()) {
            // Get the current path from the queue
            ArrayList<Location> currentPath = queue.poll();
            Location currentLocation = currentPath.get(currentPath.size() - 1);

            // if the curr location is a portal, and previous location is the corresponding portal,
            // then we do not teleport as we just teleported through the portal
            // if curr location is a portal and previous location isn't, then we are going to teleport
            if (portalLocations.contains(currentLocation)) {
                Portal portal = Portal.findPortal(currentLocation, game.getPortals());
                Portal portal2 = Portal.getOtherPortal(portal, game.getPortals());
                if (currentPath.size() - 2 < 0 || !currentPath.get(currentPath.size() - 2).equals(portal2.getLocation())) {
                    currentLocation = portal2.getLocation();
                }
            }

            // Check if the current location is a target location
            if (targets.contains(currentLocation)) {
                currentPath.remove(0);
                return currentPath;
            }

            // Check if the current location has been visited
            if (!visited.contains(currentLocation)) {
                visited.add(currentLocation);

                //get neighbour locations that are movable
                List<Location> neighbors = Stream.of(Location.NORTH, Location.EAST, Location.SOUTH, Location.WEST)
                        .map(currentLocation::getNeighbourLocation)
                        .filter(nextLoc -> !visited.contains(nextLoc) && canMove(nextLoc, actor, game))
                        .toList();

                for (Location neighbor : neighbors) {
                    ArrayList<Location> newPath = new ArrayList<>(currentPath);
                    newPath.add(neighbor);
                    queue.add(newPath);
                }
            }
        }

        // No path to target found
        return new ArrayList<>();
    }
}
