package model;

import javax.swing.*;
import java.util.ArrayList;


public class Board {
    
    private int m_gum;
    private int m_boardSize;
    private ArrayList<PlayerModel> m_pawns = new ArrayList<>();
    private ArrayList<Wall> m_walls = new ArrayList<>();
    private ArrayList<Boolean> m_gumsOnBoard = new ArrayList<>();
    
    public Board(int size) {
        m_boardSize = size;
        for (int i = 0; i < m_boardSize; i++) {
            m_pawns.add(null);
            m_gumsOnBoard.add(false);
            m_gum = 0;
        }
    }
    
    public void movePawn(Position startingPosition, Position endPosition) {
    }
    
    public void placeWall(Position position, Orientation orientation) {
    
    }
    
    public int getBoardWidth() {
        return m_boardSize;
    }
    
    public int getBoardHeight() {
        return m_boardSize;
    }
    
    public boolean canMove(Position position, Side side) {
        Position pos1ToGet = null;
        Position pos2ToGet = null;
        Position destPosition = null;
        Orientation orientationToCheck = null;
// TODO : faire les check en fonction de si c'est pacman ou pas
        switch (side) {
            case NORTH:
                destPosition = new Position(position.getX(), position.getY() - 1);
                pos1ToGet = new Position(position.getX(), position.getY() - 1);
                pos2ToGet = new Position(position.getX() - 1, position.getY() - 1);
                orientationToCheck = Orientation.HORIZONTAL;
                break;
            case SOUTH:
                destPosition = new Position(position.getX(), position.getY() + 1);
                pos1ToGet = new Position(position.getX(), position.getY());
                pos2ToGet = new Position(position.getX() - 1, position.getY());
                orientationToCheck = Orientation.HORIZONTAL;
                break;
            case EAST:
                destPosition = new Position(position.getX() + 1, position.getY());
                pos1ToGet = new Position(position.getX(), position.getY());
                pos2ToGet = new Position(position.getX(), position.getY() - 1);
                orientationToCheck = Orientation.VERTICAL;
                break;
            
            case WEST:
                destPosition = new Position(position.getX() - 1, position.getY());
                pos1ToGet = new Position(position.getX() - 1, position.getY() - 1);
                pos2ToGet = new Position(position.getX() - 1, position.getY() - 1);
                orientationToCheck = Orientation.VERTICAL;
                break;
        }
        
        if (!posInsideBoard(destPosition) || !posInsideBoard(pos1ToGet) || !posInsideBoard(pos2ToGet)) {
            return false;
        }
        
        if (!hasPawn(destPosition)) {
            return false;
        }
        
        return !hasWall(pos1ToGet, orientationToCheck) &&
                !hasWall(pos2ToGet, orientationToCheck);
    }
    
    
    public boolean canPlaceWall(Position pos, Orientation orientation) {
        if (!posInsideBoard(pos)) {
            return false;
        }
        Position posToCheck = new Position(pos.getX(), pos.getY());
        if (hasWall(pos, orientation)) {
        
        }
    }
    
    
    public boolean hasWall(Position position, Orientation orientation) {
        if (!posInsideBoard(position)) {
            return false;
        }
        
        for (int i = 0; i < m_walls.size(); i++) {
            Wall wall = m_walls.get(i);
            if (wall.getPosition().equals(position) && wall.getOrientation() == orientation) {
                return true;
            }
        }
        return false;
    }
    
    public boolean isSpaceForNewWall(Position position, Orientation orientation) {
        int x = position.getX();
        int y = position.getY();
        
        // Position de fin du mur (la 2e case qu'il longe)
        Position end = (orientation == Orientation.HORIZONTAL)
                ? new Position(x + 1, y)
                : new Position(x, y + 1);
        
        // 1. Le début et la fin du mur doivent être dans le plateau
        if (!posInsideBoard(position) || !posInsideBoard(end)) {
            return false;
        }
        
        // 2. Pas de mur identique, ni de mur croisé au même endroit
        if (hasWall(position, Orientation.HORIZONTAL)
                || hasWall(position, Orientation.VERTICAL)) {
            return false;
        }
        
        // 3. Pas de chevauchement avec un mur de même orientation décalé d'une case
        if (orientation == Orientation.HORIZONTAL) {
            return !hasWall(new Position(x - 1, y), Orientation.HORIZONTAL)
                    && !hasWall(new Position(x + 1, y), Orientation.HORIZONTAL);
        } else {
            return !hasWall(new Position(x, y - 1), Orientation.VERTICAL)
                    && !hasWall(new Position(x, y + 1), Orientation.VERTICAL);
        }
    }
    
    public int getRemainingGums() {
        return m_gum;
    }
    
    public Side getOppositeDirection(Side side) {
        return switch (side) {
            case Side.NORTH -> Side.SOUTH;
            case Side.EAST -> Side.WEST;
            case Side.WEST -> Side.EAST;
            case Side.SOUTH -> Side.NORTH;
        };
    }
    
    public boolean isOnSide(PlayerModel pawn, Side side) {
        return switch (side) {
            case Side.NORTH -> pawn.getY() == 0;
            case Side.SOUTH -> pawn.getY() == getBoardHeight() - 1;
            case Side.WEST -> pawn.getX() == 0;
            case Side.EAST -> pawn.getX() == getBoardWidth() - 1;
        };
    }
    
    public int posToIndex(Position pos) {
        return pos.getY() * getBoardWidth() + pos.getX();
    }
    
    public boolean posInsideBoard(Position pos) {
        return (pos.getX() >= 0 && pos.getY() >= 0) && (pos.getX() < getBoardWidth() && pos.getY() < getBoardHeight());
    }
    
    public boolean hasPawn(Position position) {
        if (!posInsideBoard(position)) {
            return false;
        }
        return m_pawns.get(posToIndex(position)) == null;
    }
    
    public void addPawn(PlayerModel pawn, Position pos) {
    
    }
    
}
