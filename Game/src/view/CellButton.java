package view;

import javax.swing.*;
import java.awt.*;

/**
 * Grosse case du plateau : un bouton qui dessine un rond plein
 * quand un pion se trouve dessus.
 */
public class CellButton extends JButton {
    private Color m_pawnColor; // null = pas de pion
    
    void setPawnColor(Color color) {
        m_pawnColor = color;
        repaint();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (m_pawnColor == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int diameter = (int) (Math.min(getWidth(), getHeight()) * 0.7);
        int px = (getWidth() - diameter) / 2;
        int py = (getHeight() - diameter) / 2;
        g2.setColor(m_pawnColor);
        g2.fillOval(px, py, diameter, diameter);
        g2.setColor(m_pawnColor.darker());
        g2.setStroke(new BasicStroke(Math.max(1f, diameter / 20f)));
        g2.drawOval(px, py, diameter, diameter);
        g2.dispose();
    }
}


