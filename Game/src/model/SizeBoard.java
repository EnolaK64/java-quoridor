package model;

public enum SizeBoard {
    SMALL(9),
    BIG(11);

    // nombre de cases sur un cote du plateau
    private final int m_size;

    SizeBoard(int size) {
        m_size = size;
    }

    public int getSize() {
        return m_size;
    }
}
