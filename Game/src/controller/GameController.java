package controller;

import model.Game;
import model.GameConfig;

public class GameController {
    Game m_game;
    
    public GameController(Game game){
        m_game = game;
    };
    
    public void startNewGame(GameConfig config){
        m_game.setupNewGame(config);
        
    }
}
