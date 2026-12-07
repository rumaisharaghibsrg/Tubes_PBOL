import javax.swing.*;
import java.awt.*;

/**
 * Tombol custom bersudut membulat untuk dashboard admin BukaBuku.
 */
class AdminRoundedButton extends JButton {
    private final Color bg;

    AdminRoundedButton(String text, Color bg, Color fg) {
        super(text);
        this.bg = bg;
        setForeground(fg);
        setFont(new Font("Segoe UI", Font.BOLD, 13));
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setMargin(new Insets(0, 12, 0, 12));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color drawBg = !isEnabled() ? new Color(195, 195, 198)
                : (getModel().isRollover() ? bg.darker() : bg);
        g2.setColor(drawBg);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        g2.dispose();
        super.paintComponent(g);
    }
}
