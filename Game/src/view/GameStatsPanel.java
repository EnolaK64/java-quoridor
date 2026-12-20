package view;

import model.Game;
import model.Side;

import javax.swing.*;
import java.awt.*;

/**
 * Panneau affiche a droite du plateau avec les statistiques de la partie.
 * Chaque mode de jeu a sa sous-classe, qui choisit les lignes a afficher (fillContent).
 * La vue ne fait que consulter le modele.
 */
public abstract class GameStatsPanel extends JPanel {

    private static final int PANEL_WIDTH = 220;
    private static final float LINE_FONT_SIZE = 15f;

    protected final Game m_gameModel;
    private final JPanel m_content;

    protected GameStatsPanel(Game gameModel, String title) {
        m_gameModel = gameModel;

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(PANEL_WIDTH, 0));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(40, 0, 40, 20),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createTitledBorder(title),
                        BorderFactory.createEmptyBorder(10, 10, 10, 10)
                )
        ));

        m_content = new JPanel();
        m_content.setLayout(new BoxLayout(m_content, BoxLayout.Y_AXIS));
        // en haut du panneau, sans etirer les lignes sur toute la hauteur
        add(m_content, BorderLayout.NORTH);
    }

    /**
     * Relit le modele et reconstruit toutes les lignes du panneau.
     */
    public void refresh() {
        m_content.removeAll();
        fillContent();
        m_content.revalidate();
        m_content.repaint();
    }

    /**
     * Ajoute les lignes propres au mode de jeu (avec addHeader / addLine).
     */
    protected abstract void fillContent();

    // titre de section, en gras
    protected void addHeader(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, LINE_FONT_SIZE));
        label.setBorder(BorderFactory.createEmptyBorder(10, 0, 2, 0));
        m_content.add(label);
    }

    // ligne precedee d'un rond de la couleur du pion
    protected void addLine(String text, Color pawnColor) {
        JLabel label = new JLabel(text, new PawnIcon(pawnColor), SwingConstants.LEFT);
        label.setIconTextGap(10);
        addLabel(label);
    }

    // ligne sans rond, alignee avec le texte des lignes qui en ont un
    protected void addLine(String text) {
        JLabel label = new JLabel(text);
        label.setBorder(BorderFactory.createEmptyBorder(0, PawnIcon.SIZE + 10, 0, 0));
        addLabel(label);
    }

    private void addLabel(JLabel label) {
        label.setFont(label.getFont().deriveFont(LINE_FONT_SIZE));
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(6, 0, 6, 0), label.getBorder()));
        m_content.add(label);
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
}
