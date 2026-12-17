package src.model;

import model.PlayerModel;
import model.Side;
import model.WallPlacingStrategy;

public class PacmanPlayer extends PlayerModel {
    int m_gumEaten;
    public PacmanPlayer(Side startingSide){
        super(startingSide, 0, 3);
    }
    public void eatGum(){
        m_gumEaten++;
    }
    public int getGumsEaten() {
        return m_gumEaten;
    }

    @Override
    public int getMaxSteps(){
        return 2;
    }
}
