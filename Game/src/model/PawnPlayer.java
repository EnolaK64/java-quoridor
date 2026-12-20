package model;

import model.PlayerModel;
import model.Side;

public class PawnPlayer extends PlayerModel {
    public PawnPlayer(Side startingSide, int walls){
        super(startingSide, walls, 1);
    }
    @Override
    public int getMaxSteps() {
        return 1;
    }

    // un pion classique ne va jamais sur la case d'un autre pion
    @Override
    public boolean canMoveOnto(PlayerModel other) {
        return false;
    }
}
