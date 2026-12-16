package model;

public class Wall {
    Position m_pos;
    Orientation m_orientation;
    
    public Wall(Position pos , Orientation orientation){
        m_pos = pos;
        m_orientation = orientation;
    }
    
    public Position getPosition(){
        return m_pos;
    }
    
    public Orientation getOrientation() {
        return m_orientation;
    }
}
