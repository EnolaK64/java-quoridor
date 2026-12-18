package view;

import java.awt.*;

/**
 * Layout qui garde son unique composant carre et centre,
 * le plus grand possible dans l'espace disponible.
 */
public class SquareLayout implements LayoutManager {

    @Override
    public void layoutContainer(Container parent) {
        Insets in = parent.getInsets();
        int width = parent.getWidth() - in.left - in.right;
        int height = parent.getHeight() - in.top - in.bottom;
        int side = Math.min(width, height);

        for (Component c : parent.getComponents()) {
            c.setBounds(in.left + (width - side) / 2, in.top + (height - side) / 2, side, side);
        }
    }

    @Override
    public void addLayoutComponent(String name, Component comp) {
    }

    @Override
    public void removeLayoutComponent(Component comp) {
    }

    @Override
    public Dimension preferredLayoutSize(Container parent) {
        return new Dimension(0, 0);
    }

    @Override
    public Dimension minimumLayoutSize(Container parent) {
        return new Dimension(0, 0);
    }
}
