package model;

import java.util.ArrayList;


public class Board {
    
    private int m_gum;
    private int m_boardSize;
    private ArrayList<PlayerModel> m_pawns = new ArrayList<>();
    private ArrayList<Orientation> m_walls = new ArrayList<>();
    private ArrayList<Boolean> m_gumsOnBoard = new ArrayList<>();
    
    public Board(int size) {
        m_boardSize = size;
        for (int i = 0; i < m_boardSize; i++) {
            m_walls.add(Orientation.NONE);
            m_pawns.add(null);
            m_gumsOnBoard.add(false);
            m_gum = 0;
        }
    }
    
    public void movePawn(Position startingPosition, Position endPosition) {
        m_pawns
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
        Position pos1ToCheck = null;
        Position pos2ToCheck = null;
        Position destPosition = null;
        Orientation orientationToCheck = null;
// TODO : faire les check en fonction de si c'est pacman ou pas
        switch (side) {
            case NORTH:
                destPosition = new Position(position.getX(), position.getY() - 1);
                pos1ToCheck = new Position(position.getX(), position.getY() - 1);
                pos2ToCheck = new Position(position.getX() - 1, position.getY() - 1);
                orientationToCheck = Orientation.HORIZONTAL;
                break;
            case SOUTH:
                destPosition = new Position(position.getX(), position.getY() + 1);
                pos1ToCheck = new Position(position.getX(), position.getY());
                pos2ToCheck = new Position(position.getX() - 1, position.getY());
                orientationToCheck = Orientation.HORIZONTAL;
                break;
            case EAST:
                destPosition = new Position(position.getX() + 1, position.getY());
                pos1ToCheck = new Position(position.getX(), position.getY());
                pos2ToCheck = new Position(position.getX(), position.getY() - 1);
                orientationToCheck = Orientation.VERTICAL;
                break;
            
            case WEST:
                destPosition = new Position(position.getX() - 1, position.getY());
                pos1ToCheck = new Position(position.getX() - 1, position.getY() - 1);
                pos2ToCheck = new Position(position.getX() - 1, position.getY() - 1);
                orientationToCheck = Orientation.VERTICAL;
                break;
        }
        
        if (!posInsideBoard(destPosition) || !posInsideBoard(pos1ToCheck) || !posInsideBoard(pos2ToCheck)) {
            return false;
        }
        
        if (!hasPawn(destPosition)) {
            return false;
        }
        
        return !hasWall(pos1ToCheck, orientationToCheck) &&
                !hasWall(pos2ToCheck, orientationToCheck);
    }
    
    
    public boolean canReach(Position startingPos, Position destPos) {
        return false;
    }
    
    public boolean hasWall(Position position, Orientation orientation) {
        if (posInsideBoard(position)) {
            return (m_walls.get(posToIndex(position)) == orientation);
        }
        return false;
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
    
    public void addPawn(PlayerModel pawn, Position pos){
    
    }
    
}
