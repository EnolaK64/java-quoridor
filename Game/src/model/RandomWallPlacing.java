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
    public List<ActionWall> getWallsToPlace(){
        ArrayList<ActionWall> walls = new ArrayList<>();
        while(walls.size() < NUMBER_OF_WALLS){
            int x = m_random.nextInt(m_boardSize -1);
            int y = m_random.nextInt(m_boardSize - 1);
            Orientation orientation = m_random.nextBoolean() ? Orientation.HORIZONTAL : Orientation.VERTICAL;
            ActionWall wall = new ActionWall(new Position(x,y), orientation);
            if(!conflicts(wall, walls)){
                walls.add(wall);
            }
        }
        return walls;
    }
    public boolean conflicts(ActionWall wall, List<ActionWall> walls){
        int x = wall.getPosition().getX();
        int y = wall.getPosition().getY();

        for(ActionWall other : walls){
            int ox = other.getPosition().getX();
            int oy = other.getPosition().getY();
            if(x == ox && y == oy){
                return true;
            }
            if(wall.getOrientation() == other.getOrientation()){
                if(wall.getOrientation() == Orientation.HORIZONTAL&& y == oy && (x == ox - 1 || x == ox + 1)){
                    return true;
                }
                if(wall.getOrientation() == Orientation.VERTICAL && x == ox && (y == oy - 1 || y == oy + 1)){
                    return true;
                }
            }

        }
        return false;
    }

}
