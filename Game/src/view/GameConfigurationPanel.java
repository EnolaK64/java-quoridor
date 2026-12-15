package view;

import controller.GameController;
import model.*;

import javax.swing.*;
import java.awt.*;

public class GameConfigurationPanel extends JPanel {
    
    private int m_numberPlayers = 2;
    
    public GameConfigurationPanel(GameController controller) {
        
        JButton sendConfig = new JButton();
        JComboBox gamemodeList = new JComboBox(GameMode.values());
        JComboBox sizeBoardList = new JComboBox(SizeBoard.values());
        JComboBox wallPlacingStrategy = new JComboBox(WallPlacingStrategyEnum.values());
        
        ButtonGroup playerNumber = new ButtonGroup();
        JRadioButton twoPlayers = new JRadioButton("2", true);
        JRadioButton fourPlayers = new JRadioButton("4");
        playerNumber.add(twoPlayers);
        playerNumber.add(fourPlayers);
        
        twoPlayers.addActionListener(actionEvent -> {
            m_numberPlayers = 2;
            System.out.println("2");
        });
        
        twoPlayers.addActionListener(actionEvent -> {
            m_numberPlayers = 4;
            System.out.println("4");
        });
        
        add(gamemodeList);
        add(sizeBoardList);
        add(wallPlacingStrategy);
        add(twoPlayers);
        add(fourPlayers);
        
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(true);
        setVisible(true);
        
        sendConfig.addActionListener(actionEvent -> {
            
            GameMode actualGamemode = GameMode.values()[gamemodeList.getSelectedIndex()];
            
            WallPlacingStrategy wallStrategy;
            WallPlacingStrategyEnum selectedWallStrategy = WallPlacingStrategyEnum.values()[wallPlacingStrategy.getSelectedIndex()];
            
            wallStrategy = switch (selectedWallStrategy) {
                case MANUAL_PLACING -> new ManualWallPlacing();
                case FIXED_PLACING -> new FixedWallPlacing();
                case RANDOM_PLACING -> new RandomWallPlacing();
            };
            SizeBoard actualBoardSize = SizeBoard.values()[sizeBoardList.getSelectedIndex()];
            
            GameConfig config = new GameConfig(actualGamemode, actualBoardSize, m_numberPlayers, wallStrategy);
            controller.startNewGame(config);
        });
    }
    
    
}
