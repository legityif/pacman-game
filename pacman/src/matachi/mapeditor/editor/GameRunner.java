package src.matachi.mapeditor.editor;
import java.util.Properties;
import src.pacgame.Game;
import src.utility.GameCallback;

public class GameRunner implements Runnable {
    private GameCallback gameCallback;
    private Properties properties;
    private Properties level;
    private volatile boolean gameRunning;
    private Game game;

    public GameRunner(GameCallback gameCallback, Properties properties, Properties level) {
        this.gameCallback = gameCallback;
        this.level = level;
        this.properties = properties;
        this.gameRunning = false;
        this.game = null;
    }

    @Override
    public void run() {
        this.gameRunning = true;
        this.game = new Game(gameCallback, properties, level);
        gameRunning = false;
        gameCallback.endOfGame(game.getTitle());

    }
    public boolean isGameRunning() {
        return gameRunning;
    }
    public Game getGame() {
        return game;
    }
}
