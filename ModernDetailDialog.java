import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Dialog modal detail deskripsi lengkap sebuah buku.
 */
class ModernDetailDialog extends JDialog {
    public ModernDetailDialog(JFrame parent, Book book) {
        super(parent, true);
        setUndecorated(true);
        setSize(420, 280);
        setLocationRelativeTo(parent);
        setBackground(new Color(0, 0, 0, 0));

        RoundedPanel panel = new RoundedPanel(22, Color.WHITE, new Color(200, 200, 200));
        panel.setLayout(new BorderLayout(12, 12));
        panel.setBorder(new EmptyBorder(18, 22, 22, 22));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel(book.title);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(31, 41, 55));

        JLabel closeBtn = new JLabel("×");
        closeBtn.setFont(new Font("Arial", Font.BOLD, 20));
        closeBtn.setForeground(new Color(156, 163, 175));
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { dispose(); }
        });

        header.add(title, BorderLayout.CENTER);
        header.add(closeBtn, BorderLayout.EAST);

        JLabel author = new JLabel("Oleh " + book.author);
        author.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        author.setForeground(BukaBukuApp.TEXT_MUTED);

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 2));
        titlePanel.setOpaque(false);
        titlePanel.add(header);
        titlePanel.add(author);

        JTextArea desc = new JTextArea(book.description);
        desc.setWrapStyleWord(true);
        desc.setLineWrap(true);
        desc.setEditable(false);
        desc.setOpaque(false);
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        desc.setForeground(BukaBukuApp.TEXT_DARK);

        panel.add(titlePanel, BorderLayout.NORTH);
        panel.add(desc, BorderLayout.CENTER);
        setContentPane(panel);
    }
}
