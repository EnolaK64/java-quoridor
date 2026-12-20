package model;

import model.PlayerModel;
import model.Side;

public class GhostPlayer extends PlayerModel {
    private static final int GHOST_LIVES = 1;
    private static final int FRENZY_STEPS = 2; // mode frenetique

    public GhostPlayer(Side startingSide){
        super(startingSide, 0, GHOST_LIVES);
    }

    // nouvelle manche : les fantomes manges reviennent en jeu (regle officielle)
    @Override
    public void revive() {
        setLives(GHOST_LIVES);
    }
    @Override
    public int getMaxSteps() {
        return 1;
    }

    // mode frenetique : s'il voit pac-man en ligne droite au debut de son tour, il fait 2 cases
    @Override
    public int getStepsForTurn(Game game) {
        return game.seesPacman(this) ? FRENZY_STEPS : getMaxSteps();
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

    @Override
    public boolean moveOnto(PlayerModel other, Game game) {
        return other.reachedByGhost(this, game);
    }

    // le fantome est mange : il est retire du plateau, pac-man prend sa case
    @Override
    public boolean reachedByPacman(PlayerModel pacman, Game game) {
        game.ghostEaten(this);
        return false;
    }
}
