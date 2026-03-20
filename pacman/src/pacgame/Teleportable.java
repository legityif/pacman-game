package src.pacgame;

import ch.aplu.jgamegrid.Actor;

import java.util.ArrayList;

public interface Teleportable {
    boolean isTeleportable();
    void setTeleportable(boolean teleportable);
    Portal getPreviousPortal();
    void setPreviousPortal(Portal portal);

    default boolean collideWithPortal(Actor self, Actor portal) {
        return self.getLocation().getX() == portal.getLocation().getX()
                && self.getLocation().getY() == portal.getLocation().getY();
    }
    default void teleport(Actor self, ArrayList<Portal> portals) {
        // check if isTeleportable needs to be reset
        if (getPreviousPortal() != null  && !isTeleportable() && !collideWithPortal(self, getPreviousPortal())) {
            setTeleportable(true);
            setPreviousPortal(null);
        }

        portals.stream()
                .filter(portal -> collideWithPortal(self, portal) && isTeleportable())
                .findFirst()
                .ifPresent(portal -> {
                    self.setLocation(portal.getOtherPortal().getLocation());
                    setTeleportable(false);
                    setPreviousPortal(portal.getOtherPortal());
                });
    }
}
