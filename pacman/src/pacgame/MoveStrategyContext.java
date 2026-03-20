package src.pacgame;

import ch.aplu.jgamegrid.Actor;
import ch.aplu.jgamegrid.Location;

import java.util.ArrayList;

public class MoveStrategyContext {
    private MoveStrategy moveStrategy;

    public void setMoveStrategy(MoveStrategy moveStrategy) {
        this.moveStrategy = moveStrategy;
    }

    public ArrayList<Location> executeMoveStrategy(Actor actor, ArrayList<Location> targets, Game game) {
        return moveStrategy.getMovePath(actor, targets, game);
    }
}
