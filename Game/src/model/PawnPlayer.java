package src.model;

import model.PlayerModel;
import model.Side;

public class PawnPlayer extends PlayerModel {
    public PawnPlayer(Side startingSide, int walls, int life){
        super(startingSide, walls, 1);
    }
    @Override
    public int getMaxSteps() {
        return 1;
    }
}
