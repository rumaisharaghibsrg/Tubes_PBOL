import javax.swing.*;
import java.awt.*;

/**
 * Tombol custom bersudut membulat untuk antarmuka pengguna BukaBuku.
 */
class RoundedButton extends JButton {
    private Color bg;

    public RoundedButton(String text, Color bg, Color fg) {
        super(text);
        this.bg = bg;
        setForeground(fg);
        setFont(new Font("Segoe UI", Font.BOLD, 14));
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setMargin(new Insets(0, 0, 0, 0));
        setPreferredSize(new Dimension(0, 50));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getModel().isRollover() ? new Color(246, 226, 233) : bg);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
        if (getModel().isRollover()) setForeground(new Color(124, 156, 123));
        else setForeground(Color.WHITE);
        g2.dispose();
        super.paintComponent(g);
    }
}
