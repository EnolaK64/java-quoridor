package view;

import controller.GameController;
import model.Game;
import model.Orientation;
import model.Position;
import model.ActionWall;

import javax.swing.*;
import java.awt.*;

public class GameBoardPanel extends JPanel {
    
    private JButton[] m_horizontalWalls;
    private JButton[] m_verticalWalls;
    private int m_size = 9;
    private final int slotThickness = 16;
    private Game m_gameModel;
    private GameController m_controller;
    
    
    public GameBoardPanel(GameController controller, Game gameModel) {
        m_gameModel = gameModel;
        m_controller = controller;
        // la grille de la vue contient les cases ET les murs entre elles :
        // n cases -> 2n - 1 lignes/colonnes
        m_size = 2 * gameModel.getBoard().getBoardWidth() - 1;
        m_horizontalWalls = new JButton[m_size * m_size * 3];
        m_verticalWalls = new JButton[m_size * m_size * 3];
        
        
        BoxLayout layoutWindow = new BoxLayout(this, BoxLayout.Y_AXIS);
        
        setLayout(layoutWindow);
        
        
        JPanel panelBoard = new JPanel();
        panelBoard.setBackground(new Color(0, 0, 0));
        
        panelBoard.setLayout(new BoardLayout());
        
        for (int x = 0; x < m_size; x++) {
            for (int y = 0; y < m_size; y++) {
                JButton button = new JButton("x " + x + "y " + y);
                button.setBackground(new Color(255, 255, 255));
                GridBagConstraints gbc = new GridBagConstraints();
                gbc.insets = new Insets(1, 1, 1, 1);
                gbc.fill = GridBagConstraints.BOTH;
                gbc.gridx = x;
                gbc.gridy = y;
                if (y % 2 == 0) {
                    gbc.weighty = slotThickness;
                } else {
                    gbc.weighty = 1;
                    int arrayX = x;
                    int arrayY = Math.max((y - 1) >> 1, 0);
                    
                    int index = arrayY * m_size + arrayX;
                    m_horizontalWalls[index * 3] = button;
                }
                if (x % 2 == 0) {
                    gbc.weightx = slotThickness;
                } else {
                    gbc.weightx = 1;
                    int arrayX = Math.max((x - 1) >> 1, 0);
                    int arrayY = y;
                    int index = arrayY * m_size + arrayX;
                    m_verticalWalls[index * 3] = button;
                    
                    if (gbc.weighty != gbc.weightx) {
                        
                        // si c'est un mur horizontal
                        int wallX = (x - 1) / 2;
                        int wallY = y / 2;
                        button.addActionListener(actionEvent -> {
                            placeWall(wallX, wallY, Orientation.VERTICAL, Color.RED);
                        });
                    }
                }
                
                if (gbc.weighty != gbc.weightx && y % 2 != 0) { // on le fait ici au lieux de le faire au dessus pour avoir le weighty et weightx de definit
                    // si c'est un mur horizontal
                    int wallX = x / 2;
                    int wallY = (y - 1) / 2;
                    button.addActionListener(actionEvent -> {
                        placeWall(wallX, wallY, Orientation.HORIZONTAL, Color.RED);
                    });
                }
                button.setOpaque(true);
                if (x % 2 != 0 || y % 2 != 0) {
                    button.setText(""); // les murs sont trop fins pour afficher du texte
                }
                button.putClientProperty(BoardLayout.GRID_X, x);
                button.putClientProperty(BoardLayout.GRID_Y, y);
                panelBoard.add(button);
            }
        }
        add(panelBoard);
        setVisible(true);
    }
    
    
    public void placeWall(int x, int y, Orientation orientation, Color color) {
        int index = 0;
        int index1 = 0;
        int index2 = 0;
        
        // on enregistre le mur dans le modele ; s'il est refuse on ne dessine rien
        if (!m_gameModel.placeWall(new ActionWall(new Position(x, y), orientation))) {
            return;
        }
        
        JButton[] array = null;
        switch (orientation) {
            case HORIZONTAL:
                x *= 2;
                index = (x + m_size * y) * 3;
                index1 = (x + 1 + m_size * y) * 3;
                index2 = (x + 2 + m_size * y) * 3;
                array = m_horizontalWalls;
                break;
            case VERTICAL:
                y *= 2;
                index = (x + m_size * y) * 3;
                index1 = (x + m_size * (y + 1)) * 3;
                index2 = (x + m_size * (y + 2)) * 3;
                array = m_verticalWalls;
                break;
        }

//        for (int i = 0; i < m_size * m_size; i++) {
        JButton wall = array[index];
        JButton wall1 = array[index1];
        JButton wall2 = array[index2];
        
        if (wall != null) {
            wall.setBackground(color);
            wall1.setBackground(color);
            wall2.setBackground(color);
        }
    }
    
    /**
     * Layout qui place les cases et les murs sur une grille carree :
     * toutes les cases ont la meme taille (carrees) et tous les murs,
     * horizontaux comme verticaux, ont la meme epaisseur.
     * Les colonnes/lignes paires sont des cases, les impaires des murs.
     */
    private class BoardLayout implements LayoutManager {
        static final String GRID_X = "gridX";
        static final String GRID_Y = "gridY";
        private static final int GAP = 1;
        
        @Override
        public void addLayoutComponent(String name, Component comp) {
        }
        
        @Override
        public void removeLayoutComponent(Component comp) {
        }
        
        @Override
        public Dimension preferredLayoutSize(Container parent) {
            int side = sizeFor(40, 40 / slotThickness);
            return new Dimension(side, side);
        }
        
        @Override
        public Dimension minimumLayoutSize(Container parent) {
            int side = sizeFor(slotThickness, 1);
            return new Dimension(side, side);
        }
        
        private int nbCells() {
            return (m_size + 1) / 2;
        }
        
        private int nbWalls() {
            return m_size / 2;
        }
        
        private int sizeFor(int cell, int wall) {
            return nbCells() * cell + nbWalls() * wall + (m_size + 1) * GAP;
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
            available -= (m_size + 1) * GAP;
            
            // une unite = epaisseur d'un mur ; une case = slotThickness unites
            int unit = Math.max(1, available / (nbCells() * slotThickness + nbWalls()));
            int cell = unit * slotThickness;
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
}
