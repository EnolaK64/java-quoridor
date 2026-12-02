package model;

public class GameConfig {
    
    private final GameMode m_gameMode;
    private int m_boardSize;
    private int m_numberPlayer;
    private WallPlacingStrategy m_wallPlacingStrategy;
    
    public GameConfig(GameMode gameMode,  SizeBoard size, int numberPlayer, WallPlacingStrategy placingStrategy){
        m_gameMode = gameMode;
        switch (size){
            case SMALL -> m_boardSize = 9;
            case BIG -> m_boardSize = 11;
        }
        
        m_numberPlayer = numberPlayer;
        m_wallPlacingStrategy = placingStrategy;
        
    }
    
    public int getBoardSize() {
        return m_boardSize;
    }
    
    public int getNumberPlayer(){
        return m_numberPlayer;
    }
    
    public GameMode getGameMode(){
        return m_gameMode;
    }
    
    public WallPlacingStrategy getPlacingStrategy() {
        return m_wallPlacingStrategy;
    }
}
