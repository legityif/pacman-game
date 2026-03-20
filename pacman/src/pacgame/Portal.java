package src.pacgame;

import ch.aplu.jgamegrid.Actor;
import ch.aplu.jgamegrid.Location;

import java.util.ArrayList;

public class Portal extends Actor {
    private Game game;
    private PortalType type;

    public Portal(Game game, PortalType type)
    {
        super("testPortals/" + type.getImageName());
        this.game = game;
        this.type = type;
    }
    
    public Portal getOtherPortal() {
        // Return Null if no portal of corresponding color found
        return game.getPortals().stream()
                .filter(portal -> portal.getType() == this.getType() && !portal.equals(this))
                .findFirst()
                .orElse(null);
    }

    public static Portal getOtherPortal(Portal portal, ArrayList<Portal> portals) {
        // Return Null if no portal of corresponding color found
        return portals.stream()
                .filter(portal2 -> portal2.getType() == portal.getType() && !portal.equals(portal2))
                .findFirst()
                .orElse(null);
    }

    public static Portal findPortal(Location location, ArrayList<Portal> portals) {
        return portals.stream()
                .filter(portal -> portal.getLocation().equals(location))
                .findFirst()
                .orElse(null);
    }

    @Override
    public void act() {
        super.act();
    }

    public PortalType getType() {
        return type;
    }

}