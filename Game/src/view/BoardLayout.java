package view;

import javax.swing.*;
import java.awt.*;

/**
 * Layout qui place les cases et les murs sur une grille carree :
 * toutes les cases ont la meme taille (carrees) et tous les murs,
 * horizontaux comme verticaux, ont la meme epaisseur.
 * Les colonnes/lignes paires sont des cases, les impaires des murs.
 * Chaque composant doit porter sa position dans la grille avec
 * putClientProperty(GRID_X, x) et putClientProperty(GRID_Y, y).
 */
public class BoardLayout implements LayoutManager {
    public static final String GRID_X = "gridX";
    public static final String GRID_Y = "gridY";
    private static final int GAP = 1;

    private final int m_gridSize;      // nombre de lignes/colonnes (cases + murs)
    private final int m_slotThickness; // une case = m_slotThickness fois l'epaisseur d'un mur

    public BoardLayout(int gridSize, int slotThickness) {
        m_gridSize = gridSize;
        m_slotThickness = slotThickness;
    }

    @Override
    public void addLayoutComponent(String name, Component comp) {
    }

    @Override
    public void removeLayoutComponent(Component comp) {
    }

    @Override
    public Dimension preferredLayoutSize(Container parent) {
        int side = sizeFor(40, 40 / m_slotThickness);
        return new Dimension(side, side);
    }

    @Override
    public Dimension minimumLayoutSize(Container parent) {
        int side = sizeFor(m_slotThickness, 1);
        return new Dimension(side, side);
    }

    private int nbCells() {
        return (m_gridSize + 1) / 2;
    }

    private int nbWalls() {
        return m_gridSize / 2;
    }

    private int sizeFor(int cell, int wall) {
        return nbCells() * cell + nbWalls() * wall + (m_gridSize + 1) * GAP;
    }

    // position (en pixels) du debut de la ligne/colonne i
    private int offset(int i, int cell, int wall) {
        int nbCellsBefore = (i + 1) / 2;
        int nbWallsBefore = i / 2;
        return nbCellsBefore * cell + nbWallsBefore * wall + (i + 1) * GAP;
    }

    @Override
    public void layoutContainer(Container parent) {
        Insets in = parent.getInsets();
        int available = Math.min(parent.getWidth() - in.left - in.right,
                parent.getHeight() - in.top - in.bottom);
        available -= (m_gridSize + 1) * GAP;

        // une unite = epaisseur d'un mur ; une case = m_slotThickness unites
        int unit = Math.max(1, available / (nbCells() * m_slotThickness + nbWalls()));
        int cell = unit * m_slotThickness;
        int wall = unit;

        int side = sizeFor(cell, wall);
        int originX = in.left + (parent.getWidth() - in.left - in.right - side) / 2;
        int originY = in.top + (parent.getHeight() - in.top - in.bottom - side) / 2;

        for (Component c : parent.getComponents()) {
            if (!(c instanceof JComponent jc)) continue;
            Object gx = jc.getClientProperty(GRID_X);
            Object gy = jc.getClientProperty(GRID_Y);
            if (!(gx instanceof Integer x) || !(gy instanceof Integer y)) continue;

            int w = (x % 2 == 0) ? cell : wall;
            int h = (y % 2 == 0) ? cell : wall;
            c.setBounds(originX + offset(x, cell, wall), originY + offset(y, cell, wall), w, h);
        }
    }
}
