package view;

import javax.swing.*;
import java.awt.*;

/**
 * Petit rond de la couleur d'un pion, affiche devant une ligne des panneaux de statistiques.
 */
class PawnIcon implements Icon {

    static final int SIZE = 16; // diametre du rond, en pixels

    private final Color m_color;

    PawnIcon(Color color) {
        m_color = color;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(m_color);
        g2.fillOval(x, y, SIZE, SIZE);
        g2.setColor(m_color.darker());
        g2.drawOval(x, y, SIZE, SIZE);
        g2.dispose();
    }

    @Override
    public int getIconWidth() {
        return SIZE;
    }

    @Override
    public int getIconHeight() {
        return SIZE;
    }
}
