package model;

import java.util.Objects;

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

    // deux positions sont egales si elles ont les memes coordonnees
    // (sans ca, equals compare les references et deux new Position(4, 1) seraient differentes)
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Position other = (Position) o;
        return m_posX == other.m_posX && m_posY == other.m_posY;
    }

    // doit rester coherent avec equals (utilise par HashMap, HashSet...)
    @Override
    public int hashCode() {
        return Objects.hash(m_posX, m_posY);
    }

    @Override
    public String toString() {
        return "(x: " + getX() + ": y " + getY() + ")";
    }
}
