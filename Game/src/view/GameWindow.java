package view;

import controller.GameController;
import model.Orientation;
import model.Position;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class GameWindow extends JFrame {
    
    private JLabel[] m_horizontalWalls;
    private JLabel[] m_verticalWalls;
    private int m_size = 8;
    
    
    public GameWindow(/*GameController controller*/) {
        super("My app");
        m_horizontalWalls = new JLabel[m_size * m_size * 3];
        m_verticalWalls = new JLabel[m_size * m_size * 3];
        
        
        JPanel panelTest = new JPanel();
        panelTest.setBackground(new Color(0, 0, 0));
        
        setSize(1000, 1000);
        GridBagLayout layout = new GridBagLayout();
        
        panelTest.setLayout(layout);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        
        for (int x = 0; x < m_size; x++) {
            for (int y = 0; y < m_size; y++) {
                JLabel label = new JLabel("x " + x + "y " + y);
                label.setBackground(new Color(255, 255, 255));
                GridBagConstraints gbc = new GridBagConstraints();
                gbc.insets = new Insets(1, 1, 1, 1);
                gbc.fill = GridBagConstraints.BOTH;
                gbc.gridx = x;
                gbc.gridy = y;
                if (y % 2 == 0) {
                    gbc.weighty = 4;
                } else {
                    gbc.weighty = 1;
                    int arrayX = x;
                    int arrayY = Math.max((y - 1) >> 1, 0);
                    int index = arrayY * m_size + arrayX;
                    m_horizontalWalls[index * 3] = label;
//                    label.setBackground(Color.RED);
//                    label.setOpaque(true);
                }
                if (x % 2 == 0) {
                    gbc.weightx = 4;
                } else {
                    gbc.weightx = 1;
                    int arrayX = Math.max((x - 1) >> 1, 0);
                    int arrayY = y;
                    int index = arrayY * m_size + arrayX;
                    m_verticalWalls[index * 3] = label;
                }
                
                
                label.setOpaque(true);
                panelTest.add(label, gbc);
            }
        }
        
        paintWall(1, 0, Orientation.HORIZONTAL, Color.RED);
        paintWall(0, 1, Orientation.VERTICAL, Color.BLUE);
        setContentPane(panelTest);
        
        
        setVisible(true);
    }
    
    
    public void paintWall(int x, int y, Orientation orientation, Color color) {
        int index = 0;
        int index1 = 0;
        int index2 = 0;
        JLabel[] array = null;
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
        JLabel wall = array[index];
        JLabel wall1 = array[index1];
        JLabel wall2 = array[index2];
        
        if (wall != null) {
            wall.setBackground(color);
            wall1.setBackground(color);
            wall2.setBackground(color);
        }
    }
}
