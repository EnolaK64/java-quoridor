package view;


import controller.GameController;
import model.Game;
import model.GameConfig;
import model.GameObserver;
import model.PlayerModel;

import javax.swing.*;
import java.awt.*;

public class GameWindow extends JFrame implements GameObserver {
    CardLayout m_cardLayout = new CardLayout();
    JPanel m_rootContainer = new JPanel();
    GameBoardPanel m_boardPanel;
    GameEndPanel m_endPanel;
    Game m_gameModel;
    GameController m_controller;


    public GameWindow(GameController controller, Game gameModel) {
        super("My app");
        m_controller = controller;
        m_gameModel = gameModel;
        m_rootContainer.setLayout(m_cardLayout);

        GameConfigurationPanel configPanel = new GameConfigurationPanel(controller); //creation d'une interface de configuration

        m_rootContainer.add(configPanel, "VIEW_CONFIG"); // on l'ajoute au panel racine
        m_cardLayout.show(m_rootContainer, "VIEW_CONFIG"); // on l'affiche


        int width = 400;
        int heigth = 400;

        setSize(width, heigth);

        setLocationRelativeTo(null); //Centrage de la fenetre

        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setContentPane(m_rootContainer); //On ajoute notre panel racine à la fênetre
        setVisible(true);
    }

    @Override
    public void updateGameEnded(PlayerModel winner) {
        if (m_endPanel != null) {
            m_rootContainer.remove(m_endPanel);   // on retire l'ancien ecran de fin
        }
        m_endPanel = new GameEndPanel(m_controller, m_gameModel, winner);
        m_rootContainer.add(m_endPanel, "VIEW_END");
        m_cardLayout.show(m_rootContainer, "VIEW_END");

        // on dimensionne donc la fenetre sur l'écran de fin seul, bordures de la fenêtre comprises
        Dimension endSize = m_endPanel.getPreferredSize();
        Insets frameInsets = getInsets();
        setSize(endSize.width + frameInsets.left + frameInsets.right,
                endSize.height + frameInsets.top + frameInsets.bottom);
        setLocationRelativeTo(null); //Centrage de la fenetre
    }

    @Override
    public void updateNewGame() {
        if (m_boardPanel != null) {
            m_rootContainer.remove(m_boardPanel);   // on retire l'ancien plateau
        }
        m_boardPanel = new GameBoardPanel(m_controller, m_gameModel);
        m_rootContainer.add(m_boardPanel, "VIEW_BOARD");
        m_cardLayout.show(m_rootContainer, "VIEW_BOARD");
        setSize(1000,1000);
        setLocationRelativeTo(null); //Centrage de la fenetre


    }

    @Override
    public void updateBackToMenu() {
        m_cardLayout.show(m_rootContainer, "VIEW_CONFIG");
        setSize(400, 400);
        setLocationRelativeTo(null); //Centrage de la fenetre
    }
}