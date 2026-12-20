package model;

import java.awt.*;
import java.util.ArrayList;

import static model.Side.*;

public abstract class PlayerModel {
    private int m_remainingWalls;
    private Side m_startingSide;
    private int m_lives;
    private int m_moveCount;
    private int m_placedWalls;
    private ArrayList<TurnObserver> m_turnObservers = new ArrayList<>();
    private Position m_position;

    public PlayerModel(Side m_startingSide, int numberWalls, int lives) {
        this.m_startingSide = m_startingSide;
        this.m_remainingWalls = numberWalls;
        m_lives = lives;
    }

    public int getRemainingWalls() {
        return m_remainingWalls;
    }

    public void decreaseRemainingWalls() {
        m_remainingWalls--;
        m_placedWalls++;
    }

    public int getPlacedWalls() {
        return m_placedWalls;
    }

    public Side getStartingSide() {
        return m_startingSide;
    }

    public void addTurnObserver(TurnObserver observer) {
        m_turnObservers.add(observer);
    }

    protected void notifyHumanTurn() {
        for (TurnObserver observer : m_turnObservers) {
            observer.updateHumanTurn(this);
        }
    }


    public Side getGoalSide() {
        switch (m_startingSide) {
            case NORTH:
                return Side.SOUTH;
            case SOUTH:
                return Side.NORTH;
            case EAST:
                return Side.WEST;
            default:
                return EAST;
        }
    }


    public boolean isAlive() {
        if (m_lives > 0) {
            return true;
        }
        return false;
    }

    public int getLives() {
        return m_lives;
    }

    public int decreaseLives() {
        m_lives = m_lives - 1;
        return m_lives;
    }

    // appele au debut d'une nouvelle manche (rien par defaut :
    // pac-man, par exemple, ne recupere pas les vies qu'il a perdues)
    public void revive() {
    }

    // pour les sous-classes qui remettent leurs vies a zero (ex : revive)
    protected void setLives(int lives) {
        m_lives = lives;
    }

    public Position getPosition() {
        return m_position;
    }

    public void setPosition(Position newPosition) {
        m_position = newPosition;
    }

    public int getMoveCount() {
        return m_moveCount;
    }

    public void incrementMove() {
        m_moveCount++;
    }

    abstract public int getMaxSteps();

    /**
     * Nombre de cases que ce pion pourra faire pendant le tour qui commence.
     * Par defaut getMaxSteps() ; un fantome peut en faire plus s'il voit pac-man.
     */
    public int getStepsForTurn(Game game) {
        return getMaxSteps();
    }

    /**
     * Indique si ce pion peut aller sur la case occupee par other.
     * Double dispatch : chaque sous-classe demande a other s'il peut etre atteint par elle.
     */
    public abstract boolean canMoveOnto(PlayerModel other);

    // par defaut, personne ne peut venir sur la case d'un pion
    public boolean canBeReachedByPacman() {
        return false;
    }

    public boolean canBeReachedByGhost() {
        return false;
    }

    /**
     * Action qui va avec canMoveOnto : ce pion arrive sur la case occupee par other.
     * Double dispatch : chaque sous-classe dit a other par qui il est atteint.
     *
     * @return true si la rencontre termine le deplacement (manche ou partie finie),
     *         false si le pion continue et prend la case
     */
    public boolean moveOnto(PlayerModel other, Game game) {
        return false;
    }

    // ce pion est atteint par pac-man (rien par defaut)
    public boolean reachedByPacman(PlayerModel pacman, Game game) {
        return false;
    }

    // ce pion est atteint par un fantome (rien par defaut)
    public boolean reachedByGhost(PlayerModel ghost, Game game) {
        return false;
    }

    // ce pion arrive sur une pac-gomme (rien par defaut : seul pac-man peut y aller)
    public void eatGum() {
    }

    // appele par Game quand le tour de ce joueur se termine (rien a faire par defaut)
    public void endTurn() {
    }

    // par defaut, un pion peut aller sur une case contenant une pac-gomme
    public boolean canWalkOnGum() {
        return true;
    }

    public int getX() {
        return m_position.getX();

    }

    public int getY() {
        return m_position.getY();
    }
}