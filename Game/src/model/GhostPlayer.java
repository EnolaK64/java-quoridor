package src.model;

import model.PlayerModel;
import model.Side;

public class GhostPlayer extends PlayerModel {
    public GhostPlayer(Side startingSide, int walls, int life){
        super(startingSide, 0, 1);
    }
    @Override
    public int getMaxSteps() {
        return 1;
    }
}
