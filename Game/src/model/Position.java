package model;

public class Position {

    private int m_posX;
    private int m_posY;

    public Position(int x, int y) {
        m_posX = x;
        m_posY = y;
    }

    public int getX() {
        return m_posX;
    }

    public int getY() {
        return m_posY;
    }

    @Override
    public String toString() {
        return "(x: " + getX() + ": y " + getY() + ")";
    }
}
