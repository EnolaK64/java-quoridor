package view;

import controller.GameController;
import model.*;

import javax.swing.*;
import java.awt.*;

public class GameConfigurationPanel extends JPanel {

    private int m_numberPlayers = 2;

    // champs actives ou desactives selon le mode de jeu et le nombre de joueurs
    private final JComboBox<GameMode> m_gamemodeList = new JComboBox<>(GameMode.values());
    private final JRadioButton m_twoPlayers = new JRadioButton("2", true);
    private final JRadioButton m_fourPlayers = new JRadioButton("4");
    private static final Integer[] WALLS_CHOICES = {8, 10, 12};
    private final JComboBox<Integer> m_wallsList = new JComboBox<>(WALLS_CHOICES);
    private int m_chosenWalls = 10; // dernier choix du joueur, retrouve quand le selecteur se reactive
    // placement des 6 murs du mode Pac-Man (le placement manuel n'est pas propose : pas fait)
    private final JComboBox<WallPlacingStrategyEnum> m_wallPlacingList = new JComboBox<>(
            new WallPlacingStrategyEnum[]{WallPlacingStrategyEnum.FIXED_PLACING, WallPlacingStrategyEnum.RANDOM_PLACING});

    public GameConfigurationPanel(GameController controller) {

        JButton sendConfig = new JButton("Lancer la partie");
        JComboBox<SizeBoard> sizeBoardList = new JComboBox<>(SizeBoard.values());
        m_wallsList.setSelectedItem(m_chosenWalls); // 10 : regle officielle a 2 joueurs

        ButtonGroup playerNumber = new ButtonGroup();
        playerNumber.add(m_twoPlayers);
        playerNumber.add(m_fourPlayers);

        m_twoPlayers.addActionListener(actionEvent -> {
            m_numberPlayers = 2;
            System.out.println("2");
            updateEnabledFields();
        });

        m_fourPlayers.addActionListener(actionEvent -> {
            m_numberPlayers = 4;
            System.out.println("4");
            updateEnabledFields();
        });

        m_gamemodeList.addActionListener(actionEvent -> updateEnabledFields());
        updateEnabledFields();

        // ----- Mise en page -----

        // Les deux boutons radio côte à côte
        JPanel playersPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        playersPanel.setOpaque(false);
        playersPanel.add(m_twoPlayers);
        playersPanel.add(m_fourPlayers);

        // Formulaire : un libellé à gauche, son champ à droite
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Configuration de la partie"),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.anchor = GridBagConstraints.WEST;

        addRow(form, c, 0, "Mode de jeu :", m_gamemodeList);
        addRow(form, c, 1, "Taille du plateau :", sizeBoardList);
        addRow(form, c, 2, "Nombre de joueurs :", playersPanel);
        addRow(form, c, 3, "Murs par joueur :", m_wallsList);
        addRow(form, c, 4, "Placement des murs :", m_wallPlacingList);

        // Bouton de validation centré sous le formulaire
        c.gridx = 0;
        c.gridy = 5;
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

            GameMode actualGamemode = (GameMode) m_gamemodeList.getSelectedItem();
            SizeBoard actualBoardSize = (SizeBoard)  sizeBoardList.getSelectedItem();
            int actualNumberWalls = (Integer) m_wallsList.getSelectedItem();

            WallPlacingStrategy placingStrategy;
            if (m_wallPlacingList.getSelectedItem() == WallPlacingStrategyEnum.RANDOM_PLACING) {
                placingStrategy = new RandomWallPlacing(actualBoardSize.getSize());
            } else {
                placingStrategy = new FixedWallPlacing();
            }

            GameConfig config = new GameConfig(actualGamemode, actualBoardSize, m_numberPlayers, actualNumberWalls, placingStrategy);
            controller.startNewGame(config);
        });
    }

    /**
     * Desactive les champs qui ne servent a rien dans la configuration choisie :
     * - mode Pac-Man : ni nombre de joueurs, ni nombre de murs par joueur ;
     * - mode classique : pas de placement des murs (ils sont poses par les joueurs) ;
     * - mode classique a 4 joueurs : pas de choix des murs (5 chacun, regle officielle).
     */
    private void updateEnabledFields() {
        boolean normalMode = m_gamemodeList.getSelectedItem() == GameMode.NORMAL;
        m_twoPlayers.setEnabled(normalMode);
        m_fourPlayers.setEnabled(normalMode);
        m_wallPlacingList.setEnabled(!normalMode);
        m_wallPlacingList.setToolTipText(normalMode ? "Les murs sont posés par les joueurs en mode classique" : null);

        // selecteur des murs : grise avec la valeur imposee, ou actif avec les choix 8 / 10 / 12
        if (!normalMode) {
            showFixedWalls(0, "Pas de murs à placer en mode Pac-Man");
        } else if (m_numberPlayers == 4) {
            showFixedWalls(Game.FOUR_PLAYERS_WALLS, "À 4 joueurs, chaque joueur a 5 murs (règle officielle)");
        } else {
            showWallsChoices();
        }
    }

    // grise le selecteur et n'y laisse que la valeur imposee
    private void showFixedWalls(int walls, String reason) {
        if (m_wallsList.isEnabled()) {
            m_chosenWalls = (Integer) m_wallsList.getSelectedItem(); // on garde le choix pour plus tard
        }
        m_wallsList.setModel(new DefaultComboBoxModel<>(new Integer[]{walls}));
        m_wallsList.setEnabled(false);
        m_wallsList.setToolTipText(reason);
    }

    // reactive le selecteur avec les choix 8 / 10 / 12 et le dernier choix du joueur
    private void showWallsChoices() {
        if (!m_wallsList.isEnabled()) {
            m_wallsList.setModel(new DefaultComboBoxModel<>(WALLS_CHOICES));
            m_wallsList.setSelectedItem(m_chosenWalls);
        }
        m_wallsList.setEnabled(true);
        m_wallsList.setToolTipText(null);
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
