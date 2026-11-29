package model;

import java.util.ArrayList;


public class Board {
    
    private int m_gum;
    private int boardSize;
    private ArrayList<Slot> m_slots = new ArrayList<Slot>();
    private ArrayList<PawnModel> m_pawns = new ArrayList<PawnModel>();
    
    public Board(int size) {
        boardSize = size;
        for (int i = 0; i < boardSize; i++) {
            m_slots.add(new Slot());
        }
    }
    
    public void addObserver(TurnObserver observer) {
    
    }
    
    public Slot getSlot(Position pos) {
        return m_slots.get(posToIndex(pos));
    }
    
    
    public void movePawn(Position startingPosition, Direction direction) {
    
    }
    
    public void placeWall(Position position, Wall wall) {
    
    }
    
    public int getBoardWidth() {
    
    }
    
    public int getBoardHeight() {
    
    }
    
    public boolean canMove(Position position, Direction direction) {
    
    }
    
    
    public boolean canReach(Position startingPos, Position destPos ) {
    
    }
    
    public boolean hasWall(Position position, Orientation orientation) {
        Slot slot = getSlot()
    }
    
    public int getRemainingGums() {
        return m_gum;
    }
    
    public Direction getOppositeDirection(Direction direction) {
        
        
        return switch (direction) {
            case Direction.NORTH -> Direction.SOUTH;
            case Direction.EAST -> Direction.WEST;
            case Direction.WEST -> Direction.EAST;
            case Direction.SOUTH -> Direction.NORTH;
        };
    }
    
    public boolean isOnSide(PawnModel pawn, Direction direction) {
        return switch (direction) {
            case Direction.NORTH -> pawn.getY() == 0;
            case Direction.SOUTH -> pawn.getY() == getBoardHeight() - 1;
            case Direction.WEST -> pawn.getX() == 0;
            case Direction.EAST -> pawn.getX() == getBoardWidth() - 1;
        };
    }
    
    public int posToIndex(Position pos) {
        return pos.getX() * getBoardWidth() + pos.getX();
    }
    
    
}
