package model;

import model.PlayerModel;
import model.Side;

public class GhostPlayer extends PlayerModel {
    public GhostPlayer(Side startingSide){
        super(startingSide, 0, 1);
    }
    @Override
    public int getMaxSteps() {
        return 1;
    }

    @Override
    public boolean canMoveOnto(PlayerModel other) {
        return other.canBeReachedByGhost();
    }

    // Pacman peut manger un fantome
    @Override
    public boolean canBeReachedByPacman() {
        return true;
    }

    // les fantomes ne peuvent pas stationner sur une case contenant une pac-gomme
    @Override
    public boolean canWalkOnGum() {
        return false;
    }
}
