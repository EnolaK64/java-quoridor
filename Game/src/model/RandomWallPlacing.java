package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
public class RandomWallPlacing implements WallPlacingStrategy{
    private static final int NUMBER_OF_WALLS = 6;
    private int m_boardSize;
    private Random m_random = new Random();
    public RandomWallPlacing(int boardSize){
        m_boardSize = boardSize;
    }
    @Override
    public List<Wall> getWallsToPlace(){
        // plateau temporaire : c'est Board qui decide si un mur est valide,
        // les regles de placement ne sont ecrites qu'a un seul endroit
        Board board = new Board(m_boardSize);
        ArrayList<Wall> walls = new ArrayList<>();
        while(walls.size() < NUMBER_OF_WALLS){
            int x = m_random.nextInt(m_boardSize - 1);
            int y = m_random.nextInt(m_boardSize - 1);
            Orientation orientation = m_random.nextBoolean() ? Orientation.HORIZONTAL : Orientation.VERTICAL;
            Wall wall = new Wall(new Position(x,y), orientation);
            if(board.placeWall(wall)){ // mur refuse : on en tire un autre
                walls.add(wall);
            }
        }
        return walls;
    }

}
