import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.BooleanSupplier;

/**
 * Kerangka utama dan navigasi sidebar untuk Dashboard Admin BukaBuku.
 */
public class AdminDashboardApp {

    // Palet warna elegan Kelompok 6
    static final Color DUSTY_ROSE  = new Color(200, 135, 137);
    static final Color HEADER_ROSE = new Color(214, 153, 155);
    static final Color SOFT_PINK   = new Color(254, 226, 228);
    static final Color LIGHT_CREAM = new Color(254, 249, 219);
    static final Color SAGE_GREEN  = new Color(138, 159, 107);
    static final Color WHITE       = Color.WHITE;
    static final Color DARK        = new Color(31, 41, 55);
    static final Color MUTED       = new Color(107, 114, 128);
    static final Color RED         = new Color(210, 65, 65);

    static JFrame frame;
    static CardLayout cardLayout = new CardLayout();
    static JPanel content = new JPanel(cardLayout);
    static JLabel navBooks, navUsers, navOrders;
    static String currentPage = "";
    private static final Map<String, ImageIcon> ICON_CACHE = new HashMap<>();

    static String rupiah(long value) {
        return "Rp " + NumberFormat.getInstance(Locale.forLanguageTag("id-ID")).format(value);
    }

    static boolean isOrderLocked(String status) {
        return "Selesai".equalsIgnoreCase(status) || "Dibatalkan".equalsIgnoreCase(status);
    }

    static void refreshBookPanelIfPresent() {
        for (Component component : content.getComponents()) {
            if (component instanceof BookPanel) {
                ((BookPanel) component).loadData();
            }
        }
    }

    static ImageIcon getScaledIcon(String path, int width, int height) {
        if (path == null || path.trim().isEmpty()) return null;
        String key = path + ":" + width + "x" + height;
        if (ICON_CACHE.containsKey(key)) return ICON_CACHE.get(key);
        if (new File(path).exists()) {
            ImageIcon icon = new ImageIcon(path);
            Image img = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            ImageIcon scaled = new ImageIcon(img);
            ICON_CACHE.put(key, scaled);
            return scaled;
        }
        return null;
    }

    static JLabel loadIcon(String path, int width, int height) {
        JLabel label = new JLabel();
        ImageIcon icon = getScaledIcon(path, width, height);
        if (icon != null) label.setIcon(icon);
        return label;
    }

    static void styleTable(JTable table, int rowHeight) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(rowHeight);
        table.setForeground(DARK);
        table.setBackground(WHITE);
        table.setSelectionBackground(SOFT_PINK);
        table.setSelectionForeground(DARK);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(245, 235, 235));
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(0, 44));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSel, boolean hasFoc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, isSel, hasFoc, r, c);
                lbl.setBackground(HEADER_ROSE);
                lbl.setForeground(WHITE);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
                lbl.setBorder(new EmptyBorder(0, 6, 0, 6));
                if (c == 0 || c == 1 || c == 5 || c == 7 || "Status".equals(val) || "Aksi".equals(val)) {
                    lbl.setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    lbl.setHorizontalAlignment(SwingConstants.LEFT);
                }
                lbl.setOpaque(true);
                return lbl;
            }
        });
    }

    static JPanel statCard(String title, JLabel value, Color accent) {
        AdminRoundedPanel panel = new AdminRoundedPanel(18, WHITE);
        panel.setLayout(new BorderLayout(5, 8));
        panel.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 13));
        heading.setForeground(MUTED);
        value.setFont(new Font("Segoe UI", Font.BOLD, 28));
        value.setForeground(accent);

        panel.add(heading, BorderLayout.NORTH);
        panel.add(value, BorderLayout.CENTER);
        return panel;
    }

    static JPanel pageHeader(String title, JPanel stats) {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setOpaque(false);

        AdminRoundedPanel banner = new AdminRoundedPanel(18, LIGHT_CREAM);
        banner.setLayout(new BorderLayout());
        banner.setBorder(new EmptyBorder(16, 22, 16, 22));
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 25));
        heading.setForeground(DARK);
        banner.add(heading, BorderLayout.CENTER);

        panel.add(banner, BorderLayout.NORTH);
        panel.add(stats, BorderLayout.SOUTH);
        return panel;
    }

    static JPanel statsPanel(JPanel... cards) {
        JPanel panel = new JPanel(new GridLayout(1, cards.length, 18, 0));
        panel.setOpaque(false);
        for (JPanel card : cards) panel.add(card);
        return panel;
    }

    static AdminRoundedPanel whiteCard() {
        AdminRoundedPanel panel = new AdminRoundedPanel(20, WHITE);
        panel.setLayout(new BorderLayout(0, 14));
        panel.setBorder(new EmptyBorder(20, 22, 20, 22));
        return panel;
    }

    static JButton button(String text, Color background) {
        AdminRoundedButton btn = new AdminRoundedButton(text, background, WHITE);
        btn.setPreferredSize(new Dimension(Math.max(135, text.length() * 9 + 36), 38));
        return btn;
    }

    static JButton smallActionButton(String text, Color background) {
        AdminRoundedButton btn = new AdminRoundedButton(text, background, WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setPreferredSize(new Dimension(Math.max(68, text.length() * 7 + 22), 30));
        return btn;
    }

    static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(DARK);
        return label;
    }

    static JTextField field() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setPreferredSize(new Dimension(0, 38));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(HEADER_ROSE, 1, true),
                new EmptyBorder(6, 12, 6, 12)));
        return field;
    }

    static JComboBox<String> combo(String... values) {
        JComboBox<String> combo = new JComboBox<>(values);
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        combo.setBackground(WHITE);
        combo.setPreferredSize(new Dimension(0, 38));
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        return combo;
    }

    static JPanel formField(String title, JComponent component) {
        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, component.getPreferredSize().height + 24));
        JLabel titleLabel = label(title);
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);
        return panel;
    }

    static void showDialog(String title, JPanel form, BooleanSupplier onSave) {
        JDialog dialog = new JDialog(frame, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setBackground(new Color(0, 0, 0, 0));

        AdminRoundedPanel root = new AdminRoundedPanel(24, WHITE, HEADER_ROSE);
        root.setLayout(new BorderLayout(0, 16));
        root.setBorder(new EmptyBorder(22, 28, 24, 28));

        JPanel header = new JPanel(new BorderLayout(0, 12));
        header.setOpaque(false);

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(DARK);

        AdminRoundedPanel closeBtn = new AdminRoundedPanel(14, SOFT_PINK);
        closeBtn.setPreferredSize(new Dimension(36, 36));
        closeBtn.setLayout(new GridBagLayout());
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel closeIcon = new JLabel("×");
        closeIcon.setFont(new Font("Arial", Font.BOLD, 22));
        closeIcon.setForeground(RED);
        closeBtn.add(closeIcon);

        closeBtn.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { dialog.dispose(); }
            public void mouseEntered(MouseEvent e) {
                closeBtn.setPanelBackground(RED);
                closeIcon.setForeground(WHITE);
            }
            public void mouseExited(MouseEvent e) {
                closeBtn.setPanelBackground(SOFT_PINK);
                closeIcon.setForeground(RED);
            }
        });

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.add(heading, BorderLayout.WEST);
        topBar.add(closeBtn, BorderLayout.EAST);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(240, 225, 225));

        header.add(topBar, BorderLayout.CENTER);
        header.add(sep, BorderLayout.SOUTH);
        root.add(header, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(1, 2, 12, 0));
        actions.setOpaque(false);
        actions.setBorder(new EmptyBorder(6, 0, 0, 0));

        JButton cancel = button("Batal", new Color(160, 155, 155));
        cancel.setPreferredSize(new Dimension(0, 42));
        JButton save = button("Simpan Data", SAGE_GREEN);
        save.setPreferredSize(new Dimension(0, 42));

        cancel.addActionListener(e -> dialog.dispose());
        save.addActionListener(e -> {
            if (onSave.getAsBoolean()) dialog.dispose();
        });
        actions.add(cancel);
        actions.add(save);
        root.add(actions, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.pack();
        dialog.setSize(new Dimension(460, Math.max(dialog.getPreferredSize().height, 360)));
        dialog.setLocationRelativeTo(frame);
        dialog.setVisible(true);
    }

    static JPanel formPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }

    static void addGap(JPanel panel) {
        panel.add(Box.createVerticalStrut(12));
    }

    static void showMessage(String message) {
        JDialog dialog = new JDialog(frame, "Informasi", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setSize(380, 200);
        dialog.setLocationRelativeTo(frame);
        dialog.setBackground(new Color(0, 0, 0, 0));

        AdminRoundedPanel root = new AdminRoundedPanel(22, WHITE, HEADER_ROSE);
        root.setLayout(new BorderLayout(0, 14));
        root.setBorder(new EmptyBorder(24, 26, 22, 26));

        JLabel title = new JLabel("Informasi", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(DARK);

        JLabel msg = new JLabel("<html><div style='text-align:center;'>" + message + "</div></html>", SwingConstants.CENTER);
        msg.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        msg.setForeground(MUTED);

        JButton ok = button("Mengerti", SAGE_GREEN);
        ok.setPreferredSize(new Dimension(130, 38));
        ok.addActionListener(e -> dialog.dispose());

        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        btnWrap.setOpaque(false);
        btnWrap.add(ok);

        root.add(title, BorderLayout.NORTH);
        root.add(msg, BorderLayout.CENTER);
        root.add(btnWrap, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.pack();
        dialog.setSize(new Dimension(420, Math.max(dialog.getPreferredSize().height, 210)));
        dialog.setLocationRelativeTo(frame);
        dialog.setVisible(true);
    }

    static boolean showConfirm(String message) {
        final boolean[] confirmed = {false};
        JDialog dialog = new JDialog(frame, "Konfirmasi", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setSize(400, 220);
        dialog.setLocationRelativeTo(frame);
        dialog.setBackground(new Color(0, 0, 0, 0));

        AdminRoundedPanel root = new AdminRoundedPanel(22, WHITE, HEADER_ROSE);
        root.setLayout(new BorderLayout(0, 14));
        root.setBorder(new EmptyBorder(24, 28, 22, 28));

        JLabel title = new JLabel("Konfirmasi Hapus", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(RED);

        JLabel msg = new JLabel("<html><div style='text-align:center;'>" + message + "</div></html>", SwingConstants.CENTER);
        msg.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        msg.setForeground(DARK);

        JPanel actions = new JPanel(new GridLayout(1, 2, 12, 0));
        actions.setOpaque(false);

        JButton cancel = button("Batal", new Color(160, 155, 155));
        cancel.setPreferredSize(new Dimension(0, 40));
        JButton yes = button("Ya, Hapus", RED);
        yes.setPreferredSize(new Dimension(0, 40));

        cancel.addActionListener(e -> dialog.dispose());
        yes.addActionListener(e -> {
            confirmed[0] = true;
            dialog.dispose();
        });

        actions.add(cancel);
        actions.add(yes);

        root.add(title, BorderLayout.NORTH);
        root.add(msg, BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setVisible(true);
        return confirmed[0];
    }

    static int idFromLabel(String value, String prefix) {
        return Integer.parseInt(value.substring(prefix.length()));
    }

    public static void main(String[] args) {
        if (BukaBukuApp.currentUser == null || !"Admin".equalsIgnoreCase(BukaBukuApp.currentUser.role)) {
            BukaBukuApp.main(args);
            return;
        }
        SwingUtilities.invokeLater(() -> {
            try {
                Database.initialize();
                createAndShowGUI();
            } catch (SQLException ex) {
                BukaBukuApp.showDatabaseError(null, ex);
            }
        });
    }

    static void createAndShowGUI() {
        openFromFrame(null);
    }

    static void openFromFrame(JFrame previousFrame) {
        Runnable buildAndShow = () -> {
            JFrame oldFrame = frame;
            cardLayout = new CardLayout();
            content = new JPanel(cardLayout);
            content.setOpaque(true);
            content.setBackground(SOFT_PINK);
            content.setDoubleBuffered(true);

            JFrame newFrame = new JFrame("BukaBuku - Admin Dashboard");
            frame = newFrame;
            newFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            newFrame.setSize(1360, 820);
            newFrame.setMinimumSize(new Dimension(1100, 680));
            newFrame.setBackground(SOFT_PINK);

            JPanel contentPane = new JPanel(new BorderLayout());
            contentPane.setOpaque(true);
            contentPane.setBackground(SOFT_PINK);
            newFrame.setContentPane(contentPane);

            // --- SIDEBAR DENGAN LOGO & TULISAN BUKABUKU ---
            JPanel sidebar = new JPanel();
            sidebar.setOpaque(true);
            sidebar.setBackground(DUSTY_ROSE);
            sidebar.setPreferredSize(new Dimension(260, 0));
            sidebar.setBorder(new EmptyBorder(30, 0, 20, 0));
            sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

            JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
            brandPanel.setOpaque(false);
            brandPanel.setMaximumSize(new Dimension(260, 55));
            brandPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel logoIcon = loadIcon("assets/bukabuku.png", 42, 42);
            if (logoIcon.getIcon() == null) {
                logoIcon.setText("📖");
                logoIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
                logoIcon.setForeground(WHITE);
            }

            JLabel brandText = new JLabel("BukaBuku");
            brandText.setFont(new Font("Segoe UI", Font.BOLD, 24));
            brandText.setForeground(WHITE);

            brandPanel.add(logoIcon);
            brandPanel.add(brandText);

            sidebar.add(brandPanel);
            sidebar.add(Box.createVerticalStrut(35));

            navUsers = menuItem("Manajemen Pengguna", "Users");
            navBooks = menuItem("Katalog & Stok Buku", "Books");
            navOrders = menuItem("Pesanan Masuk", "Orders");

            JLabel navPreviewUser = sidebarItem("Lihat Beranda User", () -> {
                JFrame currentAdminFrame = frame;
                frame = null;
                BukaBukuApp.openUserCatalog(currentAdminFrame);
            });
            JLabel navLogout = sidebarItem("Logout", () -> {
                int choice = JOptionPane.showConfirmDialog(frame,
                        "Apakah Anda yakin ingin logout?", "Konfirmasi Logout",
                        JOptionPane.YES_NO_OPTION);
                if (choice == JOptionPane.YES_OPTION) {
                    BukaBukuApp.currentUser = null;
                    BukaBukuApp.orderHistory.clear();
                    BukaBukuApp.wishlistData.clear();
                    BukaBukuApp.cartData.clear();
                    JFrame currentAdminFrame = frame;
                    frame = null;
                    BukaBukuApp.showLoginFromAdmin(currentAdminFrame);
                }
            });

            sidebar.add(navUsers);
            sidebar.add(Box.createVerticalStrut(4));
            sidebar.add(navBooks);
            sidebar.add(Box.createVerticalStrut(4));
            sidebar.add(navOrders);
            sidebar.add(Box.createVerticalGlue());
            sidebar.add(navPreviewUser);
            sidebar.add(Box.createVerticalStrut(4));
            sidebar.add(navLogout);

            content.add(new UserPanel(), "Users");
            content.add(new BookPanel(), "Books");
            content.add(new OrderPanel(), "Orders");

            contentPane.add(sidebar, BorderLayout.WEST);
            contentPane.add(content, BorderLayout.CENTER);
            newFrame.setLocationRelativeTo(null);
            currentPage = "";
            switchMenu("Books");
            newFrame.setVisible(true);

            if (oldFrame != null && oldFrame != previousFrame) {
                oldFrame.dispose();
            }
            if (previousFrame != null) {
                previousFrame.dispose();
            }
        };

        if (SwingUtilities.isEventDispatchThread()) {
            buildAndShow.run();
        } else {
            SwingUtilities.invokeLater(buildAndShow);
        }
    }

    static JLabel menuItem(String text, String page) {
        return sidebarItem(text, () -> switchMenu(page));
    }

    static JLabel sidebarItem(String text, Runnable onClick) {
        JLabel item = new JLabel(text, SwingConstants.CENTER);
        item.setFont(new Font("Segoe UI", Font.BOLD, 15));
        item.setForeground(SOFT_PINK);
        item.setOpaque(true);
        item.setBackground(DUSTY_ROSE);
        item.setCursor(new Cursor(Cursor.HAND_CURSOR));
        item.setAlignmentX(Component.CENTER_ALIGNMENT);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        item.setPreferredSize(new Dimension(260, 50));
        item.setBorder(new EmptyBorder(14, 16, 14, 16));
        item.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { onClick.run(); }
            public void mouseEntered(MouseEvent e) {
                if (!item.getBackground().equals(LIGHT_CREAM)) {
                    item.setBackground(new Color(185, 120, 122));
                    item.setForeground(WHITE);
                }
            }
            public void mouseExited(MouseEvent e) {
                if (!item.getBackground().equals(LIGHT_CREAM)) {
                    item.setBackground(DUSTY_ROSE);
                    item.setForeground(SOFT_PINK);
                }
            }
        });
        return item;
    }

    static void switchMenu(String page) {
        if (page.equals(currentPage)) return;
        currentPage = page;
        cardLayout.show(content, page);
        resetMenu(navUsers);
        resetMenu(navBooks);
        resetMenu(navOrders);
        if (page.equals("Users")) activateMenu(navUsers);
        if (page.equals("Books")) activateMenu(navBooks);
        if (page.equals("Orders")) activateMenu(navOrders);
    }

    static void resetMenu(JLabel item) {
        item.setBackground(DUSTY_ROSE);
        item.setForeground(SOFT_PINK);
    }

    static void activateMenu(JLabel item) {
        item.setBackground(LIGHT_CREAM);
        item.setForeground(DARK);
    }
}
