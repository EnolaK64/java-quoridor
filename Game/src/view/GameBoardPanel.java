package view;

import controller.GameController;
import model.Game;
import model.Orientation;
import model.Position;
import model.Wall;

import javax.swing.*;
import java.awt.*;

public class GameBoardPanel extends JPanel {
    
    private JButton[] m_horizontalWalls;
    private JButton[] m_verticalWalls;
    private int m_size = 9;
    private final int slotThickness = 16;
    private Game m_gameModel;
    
    
    public GameBoardPanel(GameController controller, Game gameModel) {
        m_gameModel = gameModel;
        m_horizontalWalls = new JButton[m_size * m_size * 3];
        m_verticalWalls = new JButton[m_size * m_size * 3];
        
        
        BoxLayout layoutWindow = new BoxLayout(this, BoxLayout.Y_AXIS);
        
        setLayout(layoutWindow);
        
        
        JPanel panelBoard = new JPanel();
        panelBoard.setBackground(new Color(0, 0, 0));
        
        GridBagLayout layout = new GridBagLayout();
        panelBoard.setLayout(layout);
        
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
                panelBoard.add(button, gbc);
            }
        }
        add(panelBoard);
        setVisible(true);
    }
    
    
    public void placeWall(int x, int y, Orientation orientation, Color color) {
        int index = 0;
        int index1 = 0;
        int index2 = 0;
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
        Wall wallToPlace = new Wall(new Position(x, y), orientation);
        if (!m_gameModel.canPlaceWall(wallToPlace)){
            return;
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
}
