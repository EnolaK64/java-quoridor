package view;

import model.Game;
import model.PlayerModel;
import model.Side;

import javax.swing.*;
import java.awt.*;

/**
 * Panneau affiche a droite du plateau : nombre de murs restants pour chaque pion.
 * La vue ne fait que consulter le modele.
 */
public class RemainingWallsPanel extends JPanel {

    private static final int PANEL_WIDTH = 220;
    private static final int DOT_SIZE = 16;

    private final Game m_gameModel;
    private final JPanel m_playersList;

    public RemainingWallsPanel(Game gameModel) {
        m_gameModel = gameModel;

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(PANEL_WIDTH, 0));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(40, 0, 40, 20),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createTitledBorder("Murs restants"),
                        BorderFactory.createEmptyBorder(10, 10, 10, 10)
                )
        ));

        m_playersList = new JPanel();
        m_playersList.setLayout(new BoxLayout(m_playersList, BoxLayout.Y_AXIS));
        // en haut du panneau, sans etirer les lignes sur toute la hauteur
        add(m_playersList, BorderLayout.NORTH);

        refresh();
    }

    /**
     * Relit le nombre de murs restants de chaque joueur dans le modele.
     */
    public void refresh() {
        m_playersList.removeAll();
        for (PlayerModel player : m_gameModel.getPlayers()) {
            Side side = player.getStartingSide();
            JLabel label = new JLabel(sideName(side) + " : " + player.getRemainingWalls(),
                    new PawnIcon(GameBoardPanel.pawnColor(side)), SwingConstants.LEFT);
            label.setIconTextGap(10);
            label.setFont(label.getFont().deriveFont(15f));
            label.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
            m_playersList.add(label);
        }
        m_playersList.revalidate();
        m_playersList.repaint();
    }

    // visible dans le package : GameEndPanel réutilise les memes noms
    static String sideName(Side side) {
        return switch (side) {
            case NORTH -> "Nord";
            case SOUTH -> "Sud";
            case EAST -> "Est";
            case WEST -> "Ouest";
            case MIDDLE -> "Centre";
        };
    }

    /**
     * Petit rond de la couleur du pion, affiche devant chaque ligne.
     */
    private static class PawnIcon implements Icon {
        private final Color m_color;

        PawnIcon(Color color) {
            m_color = color;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(m_color);
            g2.fillOval(x, y, DOT_SIZE, DOT_SIZE);
            g2.setColor(m_color.darker());
            g2.drawOval(x, y, DOT_SIZE, DOT_SIZE);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return DOT_SIZE;
        }

        @Override
        public int getIconHeight() {
            return DOT_SIZE;
        }
    }
}
