package model;

public class ActionWall {
    
    private final Position m_position;
    private final Orientation m_orientation;
    
    public ActionWall(Position position, Orientation orientation){
        m_position = position;
        m_orientation = orientation;
    }
    
    public Position getPosition(){
        return m_position;
    }
    
    public Orientation getOrientation(){
        return m_orientation;
    }
}
