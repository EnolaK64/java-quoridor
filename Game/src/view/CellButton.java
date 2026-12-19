package view;

import javax.swing.*;
import java.awt.*;

/**
 * Grosse case du plateau : un bouton qui dessine un rond plein
 * quand un pion se trouve dessus, et une pastille quand elle contient une pac-gomme.
 */
public class CellButton extends JButton {
    private static final Color GUM_COLOR = new Color(255, 170, 130); // peche, comme dans pac-man

    private Color m_pawnColor; // null = pas de pion
    private boolean m_hasGum;  // true = une pac-gomme est sur la case

    void setPawnColor(Color color) {
        m_pawnColor = color;
        repaint();
    }

    void setGum(boolean hasGum) {
        m_hasGum = hasGum;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (m_pawnColor != null) {
            // un pion masque la pac-gomme eventuelle
            paintDisc(g, m_pawnColor, 0.7);
        } else if (m_hasGum) {
            paintDisc(g, GUM_COLOR, 0.35);
        }
    }

    // rond plein centre dans la case, de diametre sizeRatio * cote de la case
    private void paintDisc(Graphics g, Color color, double sizeRatio) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int diameter = (int) (Math.min(getWidth(), getHeight()) * sizeRatio);
        int px = (getWidth() - diameter) / 2;
        int py = (getHeight() - diameter) / 2;
        g2.setColor(color);
        g2.fillOval(px, py, diameter, diameter);
        g2.setColor(color.darker());
        g2.setStroke(new BasicStroke(Math.max(1f, diameter / 20f)));
        g2.drawOval(px, py, diameter, diameter);
        g2.dispose();
    }
}
