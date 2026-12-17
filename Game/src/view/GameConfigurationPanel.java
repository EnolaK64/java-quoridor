package view;

import controller.GameController;
import model.*;

import javax.swing.*;
import java.awt.*;

public class GameConfigurationPanel extends JPanel {

    private int m_numberPlayers = 2;

    public GameConfigurationPanel(GameController controller) {

        JButton sendConfig = new JButton("Lancer la partie");
        JComboBox<GameMode> gamemodeList = new JComboBox<>(GameMode.values());
        JComboBox<SizeBoard> sizeBoardList = new JComboBox<>(SizeBoard.values());

        ButtonGroup playerNumber = new ButtonGroup();
        JRadioButton twoPlayers = new JRadioButton("2", true);
        JRadioButton fourPlayers = new JRadioButton("4");
        playerNumber.add(twoPlayers);
        playerNumber.add(fourPlayers);

        twoPlayers.addActionListener(actionEvent -> {
            m_numberPlayers = 2;
            System.out.println("2");
        });

        fourPlayers.addActionListener(actionEvent -> {
            m_numberPlayers = 4;
            System.out.println("4");
        });

        // ----- Mise en page -----

        // Les deux boutons radio côte à côte
        JPanel playersPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        playersPanel.setOpaque(false);
        playersPanel.add(twoPlayers);
        playersPanel.add(fourPlayers);

        // Formulaire : un libellé à gauche, son champ à droite
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Configuration de la partie"),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.anchor = GridBagConstraints.WEST;

        addRow(form, c, 0, "Mode de jeu :", gamemodeList);
        addRow(form, c, 1, "Taille du plateau :", sizeBoardList);
        addRow(form, c, 2, "Nombre de joueurs :", playersPanel);

        // Bouton de validation centré sous le formulaire
        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.NONE;
        c.anchor = GridBagConstraints.CENTER;
        c.insets = new Insets(20, 8, 0, 8);
        form.add(sendConfig, c);

        // Le formulaire est centré dans le panneau
        setLayout(new GridBagLayout());
        add(form);

        setOpaque(true);
        setVisible(true);

        sendConfig.addActionListener(actionEvent -> {

            GameMode actualGamemode = (GameMode) gamemodeList.getSelectedItem();
            SizeBoard actualBoardSize = (SizeBoard)  sizeBoardList.getSelectedItem();

            // TODO : la stratégie de placement des murs sera décidée directement dans le code
            GameConfig config = new GameConfig(actualGamemode, actualBoardSize, m_numberPlayers, new FixedWallPlacing());
            controller.startNewGame(config);
        });
    }

    /**
     * Ajoute une ligne "libellé : champ" au formulaire.
     */
    private void addRow(JPanel form, GridBagConstraints c, int row, String label, JComponent field) {
        c.gridy = row;
        c.gridwidth = 1;

        c.gridx = 0;
        c.fill = GridBagConstraints.NONE;
        c.weightx = 0;
        form.add(new JLabel(label), c);

        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        form.add(field, c);
    }


}
