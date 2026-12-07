import javax.swing.*;
import java.awt.*;

/**
 * Panel custom bersudut membulat untuk dashboard admin BukaBuku.
 */
class AdminRoundedPanel extends JPanel {
    private final int radius;
    private Color background;
    private Color borderColor;

    AdminRoundedPanel(int radius, Color background) {
        this(radius, background, null);
    }

    AdminRoundedPanel(int radius, Color background, Color borderColor) {
        this.radius = radius;
        this.background = background;
        this.borderColor = borderColor;
        setOpaque(false);
    }

    void setPanelBackground(Color bg) {
        this.background = bg;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(background);
        g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        if (borderColor != null) {
            g.setColor(borderColor);
            g.setStroke(new BasicStroke(1.5f));
            g.drawRoundRect(0, 0, getWidth() - 2, getHeight() - 2, radius, radius);
        }
        g.dispose();
        super.paintComponent(graphics);
    }
}
