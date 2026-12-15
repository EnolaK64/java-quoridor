package view;


import controller.GameController;
import model.Game;

import javax.swing.*;
import java.awt.*;

public class GameWindow extends JFrame {
    public GameWindow(GameController controller, Game gameModel) {
        super("My app");
        CardLayout cardLayout = new CardLayout();
        JPanel rootContainer = new JPanel();
        rootContainer.setLayout(cardLayout);
        
        GameBoardPanel boardPanel = new GameBoardPanel(controller, gameModel);
        GameConfigurationPanel configPanel = new GameConfigurationPanel(controller);
        
        rootContainer.add(configPanel, "VIEW_CONFIG");
        rootContainer.add(boardPanel , "VIEW_BOARD");
        
        cardLayout.show(rootContainer, "VIEW_CONFIG");
        
        
        setSize(1000, 1000);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        
        
        
        
        setContentPane(rootContainer);
        setVisible(true);
    }
    
    
}