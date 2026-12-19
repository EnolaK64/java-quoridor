package model;

import model.PlayerModel;
import model.Side;
import model.WallPlacingStrategy;

public class PacmanPlayer extends PlayerModel {
    int m_gumEaten;
    // true apres avoir mange une pac-gomme : pendant les cases bonus de ce tour,
    // pac-man peut manger les fantomes
    private boolean m_powered;
    public PacmanPlayer(Side startingSide){
        super(startingSide, 0, 3);
    }
    @Override
    public void eatGum(){
        m_gumEaten++;
        m_powered = true;
    }
    public int getGumsEaten() {
        return m_gumEaten;
    }

    @Override
    public int getMaxSteps(){
        return 2;
    }

    @Override
    public boolean canMoveOnto(PlayerModel other) {
        // pac-man ne peut aller sur un fantome (et le manger) que pendant son bonus
        return m_powered && other.canBeReachedByPacman();
    }

    // le bonus ne vaut que pour ce tour
    @Override
    public void endTurn() {
        m_powered = false;
    }

    // un fantome peut attraper Pacman
    @Override
    public boolean canBeReachedByGhost() {
        return true;
    }

    @Override
    public boolean moveOnto(PlayerModel other, Game game) {
        return other.reachedByPacman(this, game);
    }

    // pac-man est attrape : il perd une vie, la manche (ou la partie) se termine
    @Override
    public boolean reachedByGhost(PlayerModel ghost, Game game) {
        game.pacmanCaught(this, ghost);
        return true;
    }
}
