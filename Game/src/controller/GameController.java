package controller;

import model.ActionWall;
import model.Game;
import model.GameConfig;
import model.Position;
public class GameController {
    private Game m_game;

    public GameController(Game game) {
        m_game = game;
    }

    public void startGame(GameConfig config) {
        m_game.setupNewGame(config);
    }
    public void restartGame() {
        m_game.restartGame();
    }
    public boolean movePawn(Position destination) {
        return m_game.moveTo(destination);
    }

    public boolean placeWall(ActionWall action) {
        return m_game.placeWall(action);
    };

    public void startNewGame(GameConfig config){
        m_game.setupNewGame(config);

    }
}
