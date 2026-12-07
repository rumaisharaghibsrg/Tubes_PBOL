import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Entry point utama dan koordinator navigasi/sesi untuk aplikasi pelanggan BukaBuku.
 */
public class BukaBukuApp {
    // Tema Warna (Didefinisikan persis tanpa perubahan warna)
    static final Color COLOR_PINK_SOFT = new Color(246, 226, 233);
    static final Color COLOR_PINK_SOLID = new Color(244, 114, 182);
    static final Color COLOR_CREAM = new Color(253, 251, 247);
    static final Color COLOR_SAGE = new Color(184, 206, 181);
    static final Color COLOR_DARK_GREEN = new Color(124, 156, 123);

    static final Color BG_MAIN = COLOR_PINK_SOFT;
    static final Color CARD_BG = COLOR_CREAM;
    static final Color TEXT_DARK = new Color(31, 41, 55);
    static final Color TEXT_MUTED = new Color(107, 114, 128);

    // State & Komponen Global
    static JFrame mainFrame;
    static CardLayout cardLayout = new CardLayout();
    static JPanel cardPanel = new JPanel(cardLayout);
    static String activeMenu = "Login";

    static List<Book> wishlistData = new ArrayList<>();
    static List<CartItem> cartData = new ArrayList<>();
    static List<Order> orderHistory = new ArrayList<>();
    static Book[] allBooks = new Book[0];
    static Database.UserAccount currentUser;

    static JLabel navKatalog, navWishlist, navKeranjang, navRiwayat, navLogin, navDaftar, navSeparator;
    static RoundedButton btnKembaliAdmin;
    static CatalogPanel catalogPanel;
    static WishlistPanel wishlistPanel;
    static CartPanel cartPanel;
    static OrderHistoryPanel orderHistoryPanel;
    private static final Map<String, ImageIcon> ICON_CACHE = new HashMap<>();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                Database.initialize();
                initData();
                createAndShowGUI("Login");
            } catch (SQLException ex) {
                showDatabaseError(null, ex);
            }
        });
    }

    static void openUserCatalog() {
        openUserCatalog(null);
    }

    static void openUserCatalog(JFrame previousFrame) {
        new SwingWorker<Void, Void>() {
            protected Void doInBackground() throws Exception {
                initData();
                return null;
            }

            protected void done() {
                try {
                    get();
                    createAndShowGUI("Katalog", previousFrame);
                } catch (Exception ex) {
                    showDatabaseError(previousFrame, ex);
                }
            }
        }.execute();
    }

    static void showLoginFromAdmin(JFrame previousFrame) {
        createAndShowGUI("Login", previousFrame);
    }

    static void initData() throws SQLException {
        allBooks = Database.getBooks().toArray(new Book[0]);
        if (currentUser != null) {
            orderHistory = Database.getOrders(currentUser.id, currentUser.fullName);
            wishlistData = Database.getWishlist(currentUser.id);
            cartData = Database.getCart(currentUser.id);
        } else {
            orderHistory = new ArrayList<>();
            wishlistData = new ArrayList<>();
            cartData = new ArrayList<>();
        }
    }

    static void createAndShowGUI() {
        createAndShowGUI(currentUser == null ? "Login" : "Katalog", null);
    }

    static void createAndShowGUI(String initialPage) {
        createAndShowGUI(initialPage, null);
    }

    static void createAndShowGUI(String initialPage, JFrame previousFrame) {
        Runnable buildAndShow = () -> {
            JFrame oldMainFrame = mainFrame;
            cardLayout = new CardLayout();
            cardPanel = new JPanel(cardLayout);
            cardPanel.setOpaque(true);
            cardPanel.setBackground(BG_MAIN);
            cardPanel.setDoubleBuffered(true);

            JFrame frame = new JFrame("BukaBuku - Toko Buku Online");
            mainFrame = frame;
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1240, 820);
            frame.setBackground(COLOR_CREAM);

            JPanel contentPane = new JPanel(new BorderLayout());
            contentPane.setOpaque(true);
            contentPane.setBackground(COLOR_CREAM);
            frame.setContentPane(contentPane);

            // 1. NAVBAR
            JPanel navbar = new JPanel(new BorderLayout());
            navbar.setOpaque(true);
            navbar.setBackground(COLOR_SAGE);
            navbar.setBorder(new EmptyBorder(12, 35, 12, 35));

            JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            logoPanel.setOpaque(false);
            logoPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));

            JLabel logoLabel = loadIcon("assets/bukabuku.png", 40, 40);
            if (logoLabel.getIcon() == null) {
                logoLabel.setText("📖");
                logoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 28));
            }
            JLabel titleLabel = new JLabel("BukaBuku");
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
            titleLabel.setForeground(TEXT_DARK);

            logoPanel.add(logoLabel);
            logoPanel.add(titleLabel);
            navbar.add(logoPanel, BorderLayout.WEST);

            logoPanel.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    navigateTo(currentUser == null ? "Login" : "Katalog", frame);
                }
            });

            JPanel menuPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 5));
            menuPanel.setOpaque(false);

            navKatalog = createMenuLabel("Katalog", frame);
            navWishlist = createMenuLabel("Wishlist", frame);
            navKeranjang = createMenuLabel("Keranjang", frame);
            navRiwayat = createMenuLabel("Riwayat", frame);
            navLogin = createMenuLabel("Login", frame);
            navDaftar = createMenuLabel("Daftar", frame);
            btnKembaliAdmin = new RoundedButton("Kembali ke Admin", COLOR_DARK_GREEN, Color.WHITE);
            btnKembaliAdmin.setFont(new Font("Segoe UI", Font.BOLD, 12));
            btnKembaliAdmin.setBorder(new EmptyBorder(7, 14, 7, 14));
            btnKembaliAdmin.setPreferredSize(null);
            btnKembaliAdmin.addActionListener(e -> {
                if (currentUser != null && "Admin".equalsIgnoreCase(currentUser.role)) {
                    mainFrame = null;
                    AdminDashboardApp.openFromFrame(frame);
                }
            });

            menuPanel.add(navKatalog);
            menuPanel.add(navWishlist);
            menuPanel.add(navKeranjang);
            menuPanel.add(navRiwayat);

            navSeparator = new JLabel(" | ");
            navSeparator.setForeground(COLOR_DARK_GREEN);
            menuPanel.add(navSeparator);

            menuPanel.add(navLogin);
            menuPanel.add(navDaftar);
            menuPanel.add(btnKembaliAdmin);
            navbar.add(menuPanel, BorderLayout.EAST);

            // 2. SETUP PANEL PER FITUR
            catalogPanel = new CatalogPanel(frame);
            wishlistPanel = new WishlistPanel(frame);
            cartPanel = new CartPanel(frame);
            orderHistoryPanel = new OrderHistoryPanel(frame);

            cardPanel.add(catalogPanel, "Katalog");
            cardPanel.add(wishlistPanel, "Wishlist");
            cardPanel.add(cartPanel, "Keranjang");
            cardPanel.add(orderHistoryPanel, "Riwayat");
            cardPanel.add(AuthPanels.createLoginPanel(frame), "Login");
            cardPanel.add(AuthPanels.createRegisterPanel(frame), "Daftar");

            contentPane.add(navbar, BorderLayout.NORTH);
            contentPane.add(cardPanel, BorderLayout.CENTER);

            frame.setLocationRelativeTo(null);
            navigateTo(initialPage, frame);
            frame.setVisible(true);

            if (oldMainFrame != null && oldMainFrame != previousFrame) {
                oldMainFrame.dispose();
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

    // ================== HELPER FOOTER MINIMALIS ==================
    static JPanel createFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setBackground(COLOR_CREAM);
        footer.setBorder(new EmptyBorder(10, 0, 10, 0));

        JLabel footerLabel = new JLabel("© 2026 BukaBuku Kelompok");
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footerLabel.setForeground(TEXT_MUTED);
        footer.add(footerLabel);
        return footer;
    }

    // ================== LOGIKA NAVIGASI & SINKRONISASI ==================
    static void navigateTo(String page, JFrame frame) {
        if (currentUser == null && !"Login".equals(page) && !"Daftar".equals(page)) {
            page = "Login";
        }
        activeMenu = page;
        if ("Katalog".equals(page)) {
            new SwingWorker<List<Book>, Void>() {
                protected List<Book> doInBackground() throws Exception {
                    return Database.getBooks();
                }

                protected void done() {
                    try {
                        allBooks = get().toArray(new Book[0]);
                        refreshGrids(frame);
                    } catch (Exception ex) {
                        showDatabaseError(frame, ex);
                    }
                }
            }.execute();
        } else if ("Riwayat".equals(page)) {
            if (currentUser != null) {
                new SwingWorker<List<Order>, Void>() {
                    protected List<Order> doInBackground() throws Exception {
                        return Database.getOrders(currentUser.id, currentUser.fullName);
                    }

                    protected void done() {
                        try {
                            orderHistory = get();
                            refreshGrids(frame);
                        } catch (Exception ex) {
                            showDatabaseError(frame, ex);
                        }
                    }
                }.execute();
            } else {
                refreshGrids(frame);
            }
        } else if ("Wishlist".equals(page)) {
            if (currentUser != null) {
                new SwingWorker<List<Book>, Void>() {
                    protected List<Book> doInBackground() throws Exception {
                        return Database.getWishlist(currentUser.id);
                    }

                    protected void done() {
                        try {
                            wishlistData = get();
                            refreshGrids(frame);
                            updateNavbar();
                        } catch (Exception ex) {
                            showDatabaseError(frame, ex);
                        }
                    }
                }.execute();
            } else {
                refreshGrids(frame);
            }
        } else if ("Keranjang".equals(page)) {
            if (currentUser != null) {
                new SwingWorker<List<CartItem>, Void>() {
                    protected List<CartItem> doInBackground() throws Exception {
                        return Database.getCart(currentUser.id);
                    }

                    protected void done() {
                        try {
                            cartData = get();
                            refreshGrids(frame);
                            updateNavbar();
                        } catch (Exception ex) {
                            showDatabaseError(frame, ex);
                        }
                    }
                }.execute();
            } else {
                refreshGrids(frame);
            }
        }
        cardLayout.show(cardPanel, page);
        updateNavbar();
    }

    static void updateNavbar() {
        navKatalog.setForeground(TEXT_DARK);
        navWishlist.setForeground(TEXT_DARK);
        navKeranjang.setForeground(TEXT_DARK);
        navRiwayat.setForeground(TEXT_DARK);
        navLogin.setForeground(TEXT_DARK);
        navDaftar.setForeground(TEXT_DARK);

        navWishlist.setText(wishlistData.isEmpty() ? "Wishlist" : "Wishlist (" + wishlistData.size() + ")");
        navKeranjang.setText(cartData.isEmpty() ? "Keranjang" : "Keranjang (" + cartData.size() + ")");

        if (currentUser != null) {
            navLogin.setText("Halo, " + currentUser.fullName);
            navDaftar.setText("Logout");
        } else {
            navLogin.setText("Login");
            navDaftar.setText("Daftar");
        }

        boolean loggedIn = currentUser != null;
        boolean isAdmin = loggedIn && "Admin".equalsIgnoreCase(currentUser.role);
        navKatalog.setVisible(loggedIn);
        navWishlist.setVisible(loggedIn);
        navKeranjang.setVisible(loggedIn);
        navRiwayat.setVisible(loggedIn);
        if (navSeparator != null) navSeparator.setVisible(loggedIn);
        if (btnKembaliAdmin != null) {
            btnKembaliAdmin.setVisible(isAdmin);
            if (btnKembaliAdmin.getParent() != null) {
                btnKembaliAdmin.getParent().revalidate();
                btnKembaliAdmin.getParent().repaint();
            }
        }

        if (activeMenu.equals("Katalog")) navKatalog.setForeground(COLOR_PINK_SOLID);
        else if (activeMenu.equals("Wishlist")) navWishlist.setForeground(COLOR_PINK_SOLID);
        else if (activeMenu.equals("Keranjang")) navKeranjang.setForeground(COLOR_PINK_SOLID);
        else if (activeMenu.equals("Riwayat")) navRiwayat.setForeground(COLOR_PINK_SOLID);
        else if (activeMenu.equals("Login")) navLogin.setForeground(COLOR_PINK_SOLID);
        else if (activeMenu.equals("Daftar")) navDaftar.setForeground(COLOR_PINK_SOLID);
    }

    static void refreshGrids(JFrame frame) {
        if (catalogPanel != null) catalogPanel.refresh();
        if (wishlistPanel != null) wishlistPanel.refresh();
        if (cartPanel != null) cartPanel.refresh();
        if (orderHistoryPanel != null) orderHistoryPanel.refresh();
    }

    static void syncBookStockLocally(int bookId, int qtyPurchased) {
        for (Book b : allBooks) {
            if (b.id == bookId) b.stock = Math.max(0, b.stock - qtyPurchased);
        }
        for (Book wb : wishlistData) {
            if (wb.id == bookId) wb.stock = Math.max(0, wb.stock - qtyPurchased);
        }
        for (CartItem ci : cartData) {
            if (ci.book.id == bookId) ci.book.stock = Math.max(0, ci.book.stock - qtyPurchased);
        }
    }

    static void addToCart(Book book, JFrame frame) {
        CartItem existing = null;
        for (CartItem item : cartData) {
            if (item.book.id == book.id) {
                existing = item;
                break;
            }
        }
        if (book.stock <= 0 || (existing != null && existing.qty >= book.stock)) {
            showNotificationToast(frame, "Stok buku tidak mencukupi.");
            return;
        }
        final int targetQty;
        if (existing == null) {
            existing = new CartItem(book, 1);
            cartData.add(existing);
            targetQty = 1;
        } else {
            existing.qty++;
            targetQty = existing.qty;
        }
        if (currentUser != null) {
            new SwingWorker<Void, Void>() {
                protected Void doInBackground() throws Exception {
                    Database.saveOrUpdateCartItem(currentUser.id, book.id, targetQty);
                    return null;
                }
            }.execute();
        }
        showNotificationToast(frame, "\"" + book.title + "\" masuk keranjang!");
        refreshGrids(frame);
        updateNavbar();
    }

    // ================== HELPER BERSAMA ==================
    static String formatRupiah(long amount) {
        return "Rp " + String.format("%,d", amount).replace(',', '.');
    }

    static String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    static void showDatabaseError(Component parent, Exception ex) {
        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
        JOptionPane.showMessageDialog(parent,
                "Operasi database tidak berhasil:\n" + cause.getMessage(),
                "Operasi Database Gagal", JOptionPane.ERROR_MESSAGE);
    }

    static void showNotificationToast(JFrame frame, String message) {
        JWindow toast = new JWindow(frame);

        RoundedPanel panel = new RoundedPanel(18, COLOR_DARK_GREEN, Color.WHITE);
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 15));

        JLabel lblMsg = new JLabel(message);
        lblMsg.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblMsg.setForeground(Color.WHITE);
        panel.add(lblMsg);

        toast.setContentPane(panel);
        toast.pack();

        Point loc = frame.getLocationOnScreen();
        toast.setLocation(loc.x + frame.getWidth() - toast.getWidth() - 40, loc.y + 70);

        toast.setVisible(true);

        Timer timer = new Timer(2500, e -> toast.dispose());
        timer.setRepeats(false);
        timer.start();
    }

    static JPanel createInputWrapper(String labelText, JTextField inputField) {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setOpaque(false);
        wrapper.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(TEXT_DARK);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        inputField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        inputField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        inputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_SAGE, 1, true),
                new EmptyBorder(4, 8, 4, 8)));
        inputField.setAlignmentX(Component.LEFT_ALIGNMENT);

        wrapper.add(label);
        wrapper.add(Box.createRigidArea(new Dimension(0, 4)));
        wrapper.add(inputField);
        return wrapper;
    }

    static JLabel createMenuLabel(String text, JFrame frame) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(TEXT_DARK);
        lbl.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lbl.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if ("Login".equals(text)) {
                    if (currentUser != null) {
                        new ProfileDialog(frame).setVisible(true);
                    } else {
                        navigateTo("Login", frame);
                    }
                } else if ("Daftar".equals(text)) {
                    if (currentUser != null) {
                        int choice = JOptionPane.showConfirmDialog(frame,
                                "Apakah Anda yakin ingin logout?", "Konfirmasi Logout",
                                JOptionPane.YES_NO_OPTION);
                        if (choice == JOptionPane.YES_OPTION) {
                            currentUser = null;
                            orderHistory.clear();
                            wishlistData.clear();
                            cartData.clear();
                            showNotificationToast(frame, "Anda telah berhasil logout.");
                            navigateTo("Login", frame);
                            updateNavbar();
                        }
                    } else {
                        navigateTo("Daftar", frame);
                    }
                } else {
                    navigateTo(text, frame);
                }
            }
        });
        return lbl;
    }

    static JLabel loadIcon(String path, int width, int height) {
        JLabel label = new JLabel();
        if (path != null && !path.trim().isEmpty()) {
            String key = path + ":" + width + "x" + height;
            ImageIcon cached = ICON_CACHE.get(key);
            if (cached != null) {
                label.setIcon(cached);
                return label;
            }
            if (new File(path).exists()) {
                ImageIcon icon = new ImageIcon(path);
                Image img = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
                ImageIcon scaled = new ImageIcon(img);
                ICON_CACHE.put(key, scaled);
                label.setIcon(scaled);
            }
        }
        return label;
    }
}
