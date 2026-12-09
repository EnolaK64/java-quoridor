package src.model;

import model.PlayerModel;
import model.Side;

public class PacmanPlayer extends PlayerModel {
    int m_gumEaten;
    //boolean m_gumEaten ;
    public PacmanPlayerModel(Side startingSide, int walls, int life){
        super(startingSide, walls, 3);
    }
    public int getGumsEaten() { return m_gumsEaten; }

    public void eatGum(){
         gumEaten++;
    }
    @Override
    public int getMaxSteps() {
        return 2;
    }
}
