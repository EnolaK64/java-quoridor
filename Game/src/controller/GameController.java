package controller;

import model.*;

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
    public void backToMenu() {
        m_game.backToMenu();
    }
    public void movePawn(Position destination) {
        m_game.moveTo(destination);
    }

    public void placeWall(Wall wallToPlace) {
        m_game.placeWall(wallToPlace);
    };

    public void startNewGame(GameConfig config){
        m_game.setupNewGame(config);

    }
}
