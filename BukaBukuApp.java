import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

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
    static JPanel katalogGridPanel, katalogEmptyPanel, wishlistGridPanel, cartListPanel, riwayatListPanel;
    static JLabel katalogEmptyLabel;
    static JTextField katalogSearchField;
    static JComboBox<String> katalogCategoryCombo;
    static final String SEARCH_PLACEHOLDER = "Cari judul buku atau penulis...";
    static JLabel labelTotalHarga, labelTotalPesanan, labelMenungguDiproses, labelTotalPengeluaran;
    private static final java.util.Map<String, ImageIcon> ICON_CACHE = new java.util.HashMap<>();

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

            // 2. SETUP CARD LAYOUT
            cardPanel.add(createKatalogPanel(frame), "Katalog");
            cardPanel.add(createWishlistPanel(frame), "Wishlist");
            cardPanel.add(createKeranjangPanel(frame), "Keranjang");
            cardPanel.add(createRiwayatPanel(frame), "Riwayat");
            cardPanel.add(createLoginPanel(frame), "Login");
            cardPanel.add(createRegisterPanel(frame), "Daftar");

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

    // ================== LOGIKA NAVIGASI & UPDATE ==================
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
        refreshCategoryOptions();
        if (katalogGridPanel != null) {
            filterKatalog(currentSearchQuery(), frame);
        }
        if (wishlistGridPanel != null) {
            wishlistGridPanel.removeAll();
            for (Book b : wishlistData) wishlistGridPanel.add(createBookCard(b, frame));
            wishlistGridPanel.revalidate(); wishlistGridPanel.repaint();
        }
        if (cartListPanel != null) {
            cartListPanel.removeAll();
            if (cartData.isEmpty()) {
                JLabel empty = new JLabel("Keranjang belanja masih kosong.");
                empty.setFont(new Font("Segoe UI", Font.ITALIC, 15));
                empty.setForeground(TEXT_MUTED);
                empty.setBorder(new EmptyBorder(10, 0, 0, 0));
                cartListPanel.add(empty);
            } else {
                for (CartItem item : cartData) cartListPanel.add(createCartItemCard(item, frame));
            }
            cartListPanel.add(Box.createVerticalGlue()); 
            cartListPanel.revalidate(); cartListPanel.repaint();
            updateRingkasanBelanja();
        }
        if (riwayatListPanel != null) {
            riwayatListPanel.removeAll();
            if (orderHistory.isEmpty()) {
                JLabel empty = new JLabel("Belum ada riwayat belanja.");
                empty.setFont(new Font("Segoe UI", Font.ITALIC, 15));
                empty.setForeground(TEXT_MUTED);
                empty.setBorder(new EmptyBorder(10, 0, 0, 0));
                riwayatListPanel.add(empty);
            } else {
                for (Order order : orderHistory) {
                    riwayatListPanel.add(createOrderCard(order, frame));
                    riwayatListPanel.add(Box.createRigidArea(new Dimension(0, 15)));
                }
            }
            riwayatListPanel.add(Box.createVerticalGlue());
            riwayatListPanel.revalidate(); riwayatListPanel.repaint();
            updateRingkasanRiwayat();
        }
    }

    static String currentSearchQuery() {
        if (katalogSearchField == null) return "";
        String txt = katalogSearchField.getText();
        return SEARCH_PLACEHOLDER.equals(txt) ? "" : txt;
    }

    static void refreshCategoryOptions() {
        if (katalogCategoryCombo == null) return;
        Object selected = katalogCategoryCombo.getSelectedItem();
        Set<String> categories = new LinkedHashSet<>();
        categories.add("Semua Kategori");
        for (Book b : allBooks) {
            if (b.category != null && !b.category.trim().isEmpty()) {
                categories.add(b.category.trim());
            }
        }
        java.awt.event.ActionListener[] listeners = katalogCategoryCombo.getActionListeners();
        for (java.awt.event.ActionListener l : listeners) katalogCategoryCombo.removeActionListener(l);
        katalogCategoryCombo.removeAllItems();
        for (String cat : categories) katalogCategoryCombo.addItem(cat);
        if (selected != null && categories.contains(selected.toString())) {
            katalogCategoryCombo.setSelectedItem(selected.toString());
        } else {
            katalogCategoryCombo.setSelectedIndex(0);
        }
        for (java.awt.event.ActionListener l : listeners) katalogCategoryCombo.addActionListener(l);
    }

    static void filterKatalog(String query, JFrame frame) {
        if (katalogGridPanel == null) return;
        katalogGridPanel.removeAll();
        
        String keyword = query == null ? "" : query.trim().toLowerCase();
        String selectedCat = katalogCategoryCombo == null || katalogCategoryCombo.getSelectedItem() == null
                ? "Semua Kategori" : katalogCategoryCombo.getSelectedItem().toString();
        boolean allCategories = "Semua Kategori".equalsIgnoreCase(selectedCat);
        boolean foundAny = false;

        for (Book b : allBooks) {
            boolean matchCat = allCategories || (b.category != null && b.category.equalsIgnoreCase(selectedCat));
            boolean matchKey = keyword.isEmpty()
                    || b.title.toLowerCase().contains(keyword)
                    || b.author.toLowerCase().contains(keyword)
                    || b.category.toLowerCase().contains(keyword);
            if (matchCat && matchKey) {
                katalogGridPanel.add(createBookCard(b, frame));
                foundAny = true;
            }
        }

        if (!foundAny) {
            if (katalogEmptyPanel != null && katalogEmptyLabel != null) {
                String msg;
                if (!keyword.isEmpty() && !allCategories) {
                    msg = "Tidak ada buku di kategori \"" + selectedCat + "\" yang cocok dengan \"" + query.trim() + "\"";
                } else if (!allCategories) {
                    msg = "Belum ada buku pada kategori \"" + selectedCat + "\"";
                } else {
                    msg = "Tidak ada buku yang cocok dengan \"" + (query == null ? "" : query.trim()) + "\"";
                }
                katalogEmptyLabel.setText(msg);
                katalogGridPanel.setVisible(false);
                katalogEmptyPanel.setVisible(true);
                katalogEmptyPanel.revalidate();
                katalogEmptyPanel.repaint();
            }
        } else {
            if (katalogEmptyPanel != null) katalogEmptyPanel.setVisible(false);
            katalogGridPanel.setVisible(true);
        }

        katalogGridPanel.revalidate();
        katalogGridPanel.repaint();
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

    static String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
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
        showNotificationToast(frame, book.title + " berhasil masuk keranjang!");
        updateNavbar();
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

    static void updateRingkasanBelanja() {
        if (labelTotalHarga != null) {
            long total = 0;
            for (CartItem item : cartData) {
                if (item.selected) total += ((long) item.book.price * item.qty);
            }
            labelTotalHarga.setText(formatRupiah(total));
        }
    }

    static String formatRupiah(long amount) {
        return "Rp " + String.format("%,d", amount).replace(',', '.');
    }

    static boolean isPendingOrderStatus(String status) {
        if (status == null) return false;
        String s = status.trim();
        return "Pending".equalsIgnoreCase(s) || "Diproses".equalsIgnoreCase(s);
    }

    static boolean isValidSpentOrderStatus(String status) {
        if (status == null) return false;
        String s = status.trim();
        return "Selesai".equalsIgnoreCase(s) || "Dikirim".equalsIgnoreCase(s) || "Diproses".equalsIgnoreCase(s);
    }

    static void updateRingkasanRiwayat() {
        int totalPesanan = orderHistory.size();
        int menungguCount = 0;
        long totalSpent = 0;
        for (Order o : orderHistory) {
            if (isPendingOrderStatus(o.status)) menungguCount++;
            if (isValidSpentOrderStatus(o.status)) totalSpent += o.total;
        }
        if (labelTotalPesanan != null) labelTotalPesanan.setText(String.valueOf(totalPesanan));
        if (labelMenungguDiproses != null) labelMenungguDiproses.setText(String.valueOf(menungguCount));
        if (labelTotalPengeluaran != null) labelTotalPengeluaran.setText(formatRupiah(totalSpent));
    }

    static JPanel createSummaryRow(String labelText, JLabel valueLabel) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(TEXT_MUTED);
        valueLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        row.add(lbl, BorderLayout.WEST);
        row.add(valueLabel, BorderLayout.EAST);
        return row;
    }

    static JPanel createDivider() {
        JPanel divider = new JPanel();
        divider.setBackground(new Color(228, 222, 215));
        divider.setPreferredSize(new Dimension(0, 1));
        divider.setMinimumSize(new Dimension(0, 1));
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);
        return divider;
    }

    static JPanel createStatusBadge(String rawStatus) {
        String status = (rawStatus == null || rawStatus.trim().isEmpty()) ? "Pending" : rawStatus.trim();
        Color bg;
        Color fg;
        if ("Selesai".equalsIgnoreCase(status)) {
            bg = new Color(220, 252, 231);
            fg = new Color(22, 101, 52);
        } else if ("Dikirim".equalsIgnoreCase(status)) {
            bg = new Color(209, 250, 229);
            fg = new Color(6, 95, 70);
        } else if ("Pending".equalsIgnoreCase(status) || "Diproses".equalsIgnoreCase(status)) {
            bg = new Color(254, 243, 199);
            fg = new Color(146, 64, 14);
        } else if ("Dibatalkan".equalsIgnoreCase(status)) {
            bg = new Color(254, 226, 226);
            fg = new Color(153, 27, 27);
        } else {
            bg = new Color(243, 244, 246);
            fg = TEXT_DARK;
        }

        RoundedPanel badge = new RoundedPanel(14, bg);
        badge.setLayout(new GridBagLayout());
        badge.setBorder(new EmptyBorder(5, 14, 5, 14));
        JLabel lblStatus = new JLabel(status);
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblStatus.setForeground(fg);
        badge.add(lblStatus);

        JPanel badgeWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        badgeWrapper.setOpaque(false);
        badgeWrapper.add(badge);
        return badgeWrapper;
    }

    // ================== HALAMAN RIWAYAT (DIPERBAIKI) ==================
    static JScrollPane createRiwayatPanel(JFrame frame) {
        JPanel container = new JPanel(new BorderLayout(25, 0));
        container.setBackground(BG_MAIN);
        container.setBorder(new EmptyBorder(25, 40, 25, 40));

        // LEFT PANEL - Daftar Pesanan
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Riwayat Belanja");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(TEXT_DARK);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftPanel.add(titleLabel);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        riwayatListPanel = new JPanel();
        riwayatListPanel.setLayout(new BoxLayout(riwayatListPanel, BoxLayout.Y_AXIS));
        riwayatListPanel.setOpaque(false);
        riwayatListPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        leftPanel.add(riwayatListPanel);
        leftPanel.add(Box.createVerticalGlue());

        // RIGHT PANEL - Ringkasan
        RoundedPanel summaryPanel = new RoundedPanel(18, CARD_BG);
        summaryPanel.setLayout(new BoxLayout(summaryPanel, BoxLayout.Y_AXIS));
        summaryPanel.setBorder(new EmptyBorder(25, 25, 25, 25));
        summaryPanel.setPreferredSize(new Dimension(320, 325));

        JLabel sumTitle = new JLabel("Ringkasan Belanja");
        sumTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sumTitle.setForeground(TEXT_DARK);
        sumTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        labelTotalPesanan = new JLabel("0");
        labelTotalPesanan.setFont(new Font("Segoe UI", Font.BOLD, 20));
        labelTotalPesanan.setForeground(COLOR_DARK_GREEN);

        labelMenungguDiproses = new JLabel("0");
        labelMenungguDiproses.setFont(new Font("Segoe UI", Font.BOLD, 20));
        labelMenungguDiproses.setForeground(new Color(180, 83, 9));

        labelTotalPengeluaran = new JLabel("Rp 0");
        labelTotalPengeluaran.setFont(new Font("Segoe UI", Font.BOLD, 20));
        labelTotalPengeluaran.setForeground(COLOR_PINK_SOLID);

        RoundedPanel infoCard = new RoundedPanel(12, COLOR_PINK_SOFT);
        infoCard.setLayout(new BorderLayout());
        infoCard.setBorder(new EmptyBorder(12, 14, 12, 14));
        infoCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        JLabel infoText = new JLabel("<html><div style='text-align: center;'>Terima kasih telah berbelanja di BukaBuku!</div></html>", SwingConstants.CENTER);
        infoText.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        infoText.setForeground(TEXT_DARK);
        infoCard.add(infoText, BorderLayout.CENTER);

        summaryPanel.add(sumTitle);
        summaryPanel.add(Box.createRigidArea(new Dimension(0, 18)));
        summaryPanel.add(createDivider());
        summaryPanel.add(Box.createRigidArea(new Dimension(0, 16)));
        summaryPanel.add(createSummaryRow("Total Pesanan", labelTotalPesanan));
        summaryPanel.add(Box.createRigidArea(new Dimension(0, 14)));
        summaryPanel.add(createSummaryRow("Menunggu Diproses", labelMenungguDiproses));
        summaryPanel.add(Box.createRigidArea(new Dimension(0, 14)));
        summaryPanel.add(createSummaryRow("Total Pengeluaran", labelTotalPengeluaran));
        summaryPanel.add(Box.createVerticalGlue());
        summaryPanel.add(Box.createRigidArea(new Dimension(0, 16)));
        summaryPanel.add(infoCard);

        JPanel rightWrapper = new JPanel(new BorderLayout());
        rightWrapper.setOpaque(false);
        rightWrapper.add(summaryPanel, BorderLayout.NORTH);

        updateRingkasanRiwayat();

        container.add(leftPanel, BorderLayout.CENTER);
        container.add(rightWrapper, BorderLayout.EAST);

        JPanel wrapperContent = new JPanel(new BorderLayout());
        wrapperContent.setBackground(BG_MAIN);
        wrapperContent.add(container, BorderLayout.CENTER);
        wrapperContent.add(createFooter(), BorderLayout.SOUTH);

        JScrollPane scrollPane = new JScrollPane(wrapperContent);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        return scrollPane;
    }

    static JPanel createOrderCard(Order order, JFrame frame) {
        RoundedPanel card = new RoundedPanel(18, CARD_BG);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(20, 24, 20, 24));
        card.setMaximumSize(new Dimension(1000, Integer.MAX_VALUE));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        JPanel leftHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftHeader.setOpaque(false);

        RoundedPanel iconReceipt = new RoundedPanel(10, COLOR_PINK_SOFT, COLOR_PINK_SOLID);
        iconReceipt.setLayout(new GridBagLayout());
        iconReceipt.setBorder(new EmptyBorder(6, 10, 6, 10));
        JLabel lblIcon = new JLabel("INV");
        lblIcon.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblIcon.setForeground(COLOR_PINK_SOLID);
        iconReceipt.add(lblIcon);

        JPanel textHeader = new JPanel();
        textHeader.setLayout(new BoxLayout(textHeader, BoxLayout.Y_AXIS));
        textHeader.setOpaque(false);

        JLabel lblOrder = new JLabel("Pesanan " + order.id);
        lblOrder.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblOrder.setForeground(TEXT_DARK);

        JLabel lblDate = new JLabel(order.date);
        lblDate.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDate.setForeground(TEXT_MUTED);

        textHeader.add(lblOrder);
        textHeader.add(Box.createRigidArea(new Dimension(0, 2)));
        textHeader.add(lblDate);
        leftHeader.add(iconReceipt);
        leftHeader.add(textHeader);

        header.add(leftHeader, BorderLayout.WEST);
        header.add(createStatusBadge(order.status), BorderLayout.EAST);

        card.add(header);
        card.add(Box.createRigidArea(new Dimension(0, 14)));
        card.add(createDivider());
        card.add(Box.createRigidArea(new Dimension(0, 14)));

        for (int i = 0; i < order.items.size(); i++) {
            CartItem item = order.items.get(i);
            JPanel itemPanel = new JPanel(new BorderLayout(16, 0));
            itemPanel.setOpaque(false);
            itemPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
            itemPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));

            JLabel imgLabel = loadIcon(item.book.imagePath, 48, 68);
            imgLabel.setPreferredSize(new Dimension(48, 68));
            imgLabel.setMinimumSize(new Dimension(48, 68));
            imgLabel.setHorizontalAlignment(SwingConstants.CENTER);
            imgLabel.setVerticalAlignment(SwingConstants.CENTER);
            imgLabel.setBorder(BorderFactory.createLineBorder(new Color(230, 224, 218), 1));
            if (imgLabel.getIcon() == null) {
                imgLabel.setText("Buku");
                imgLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                imgLabel.setForeground(TEXT_MUTED);
                imgLabel.setOpaque(true);
                imgLabel.setBackground(Color.WHITE);
            }

            JPanel textItem = new JPanel();
            textItem.setLayout(new BoxLayout(textItem, BoxLayout.Y_AXIS));
            textItem.setOpaque(false);

            JLabel title = new JLabel(item.book.title);
            title.setFont(new Font("Segoe UI", Font.BOLD, 14));
            title.setForeground(TEXT_DARK);
            title.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel qtyPrice = new JLabel("x " + item.qty + "  •  " + formatRupiah(item.book.price));
            qtyPrice.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            qtyPrice.setForeground(TEXT_MUTED);
            qtyPrice.setAlignmentX(Component.LEFT_ALIGNMENT);

            textItem.add(title);
            textItem.add(Box.createRigidArea(new Dimension(0, 4)));
            textItem.add(qtyPrice);

            JPanel centerHolder = new JPanel(new GridBagLayout());
            centerHolder.setOpaque(false);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.weightx = 1.0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.anchor = GridBagConstraints.WEST;
            centerHolder.add(textItem, gbc);

            JLabel itemSubtotal = new JLabel(formatRupiah((long) item.book.price * item.qty), SwingConstants.RIGHT);
            itemSubtotal.setFont(new Font("Segoe UI", Font.BOLD, 14));
            itemSubtotal.setForeground(TEXT_DARK);
            itemSubtotal.setVerticalAlignment(SwingConstants.CENTER);

            itemPanel.add(imgLabel, BorderLayout.WEST);
            itemPanel.add(centerHolder, BorderLayout.CENTER);
            itemPanel.add(itemSubtotal, BorderLayout.EAST);

            card.add(itemPanel);
            if (i < order.items.size() - 1) {
                card.add(Box.createRigidArea(new Dimension(0, 12)));
            }
        }

        card.add(Box.createRigidArea(new Dimension(0, 14)));
        card.add(createDivider());
        card.add(Box.createRigidArea(new Dimension(0, 14)));

        JPanel footerRow = new JPanel(new BorderLayout(16, 0));
        footerRow.setOpaque(false);
        footerRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        footerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        JPanel footerLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        footerLeft.setOpaque(false);

        JLabel itemCountInfo = new JLabel(order.items.size() + " produk");
        itemCountInfo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        itemCountInfo.setForeground(TEXT_MUTED);

        RoundedButton btnDownloadPdf = new RoundedButton("Unduh Struk (PDF)", COLOR_DARK_GREEN, Color.WHITE);
        btnDownloadPdf.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnDownloadPdf.setBorder(new EmptyBorder(6, 14, 6, 14));
        btnDownloadPdf.setPreferredSize(null);
        btnDownloadPdf.addActionListener(e -> exportOrderPdfWithChooser(order, frame));

        footerLeft.add(itemCountInfo);
        footerLeft.add(btnDownloadPdf);

        JPanel innerRight = new JPanel();
        innerRight.setLayout(new BoxLayout(innerRight, BoxLayout.Y_AXIS));
        innerRight.setOpaque(false);

        JLabel lblTotalText = new JLabel("TOTAL PEMBAYARAN");
        lblTotalText.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTotalText.setForeground(TEXT_MUTED);
        lblTotalText.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JLabel lblTotalSum = new JLabel(formatRupiah(order.total));
        lblTotalSum.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTotalSum.setForeground(COLOR_PINK_SOLID);
        lblTotalSum.setAlignmentX(Component.RIGHT_ALIGNMENT);

        innerRight.add(lblTotalText);
        innerRight.add(Box.createRigidArea(new Dimension(0, 2)));
        innerRight.add(lblTotalSum);

        footerRow.add(footerLeft, BorderLayout.WEST);
        footerRow.add(innerRight, BorderLayout.EAST);

        card.add(footerRow);
        return card;
    }

    static void exportOrderPdfWithChooser(Order order, JFrame frame) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Struk Pembelian (PDF)");
        chooser.setFileFilter(new FileNameExtensionFilter("Dokumen PDF (*.pdf)", "pdf"));
        chooser.setSelectedFile(new File("Struk-" + order.id + ".pdf"));
        if (chooser.showSaveDialog(frame) != JFileChooser.APPROVE_OPTION) return;

        File selected = chooser.getSelectedFile();
        if (!selected.getName().toLowerCase().endsWith(".pdf")) {
            selected = new File(selected.getParentFile(), selected.getName() + ".pdf");
        }
        if (selected.exists()) {
            int overwrite = JOptionPane.showConfirmDialog(frame,
                    "File \"" + selected.getName() + "\" sudah ada. Timpa file?",
                    "Konfirmasi Simpan", JOptionPane.YES_NO_OPTION);
            if (overwrite != JOptionPane.YES_OPTION) return;
        }
        try {
            writeOrderReceiptPdf(order, selected);
            showNotificationToast(frame, "Struk PDF disimpan: " + selected.getName());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(frame,
                    "Gagal menyimpan struk PDF:\n" + ex.getMessage(),
                    "Gagal Ekspor PDF", JOptionPane.ERROR_MESSAGE);
        }
    }

    static void writeOrderReceiptPdf(Order order, File outputFile) throws IOException {
        List<String[]> lines = new ArrayList<>();
        lines.add(new String[]{"B", "16", "BUKABUKU - STRUK PEMBELIAN"});
        lines.add(new String[]{"N", "10", "Toko Buku Online BukaBuku"});
        lines.add(new String[]{"LINE", "", ""});
        lines.add(new String[]{"B", "10", "No. Pesanan     : " + safePdfText(order.id)});
        lines.add(new String[]{"N", "10", "Tanggal         : " + safePdfText(order.date)});
        String customer = (order.customerName != null && !order.customerName.trim().isEmpty())
                ? order.customerName : (currentUser != null ? currentUser.fullName : "-");
        lines.add(new String[]{"N", "10", "Nama Pelanggan  : " + safePdfText(customer)});
        if (order.phone != null && !order.phone.trim().isEmpty()) {
            lines.add(new String[]{"N", "10", "No. Telepon     : " + safePdfText(order.phone)});
        }
        if (order.address != null && !order.address.trim().isEmpty()) {
            for (String addrLine : wrapText("Alamat          : " + safePdfText(order.address), 78)) {
                lines.add(new String[]{"N", "10", addrLine});
            }
        }
        if (order.paymentMethod != null && !order.paymentMethod.trim().isEmpty()) {
            lines.add(new String[]{"N", "10", "Pembayaran      : " + safePdfText(order.paymentMethod)});
        }
        lines.add(new String[]{"N", "10", "Status Pesanan  : " + safePdfText(order.status)});
        lines.add(new String[]{"LINE", "", ""});
        lines.add(new String[]{"B", "10", "RINCIAN PRODUK"});

        long itemsSubtotal = 0;
        for (CartItem item : order.items) {
            long lineSub = (long) item.book.price * item.qty;
            itemsSubtotal += lineSub;
            List<String> wrappedTitle = wrapText(safePdfText(item.book.title), 52);
            for (int i = 0; i < wrappedTitle.size(); i++) {
                lines.add(new String[]{"B", "10", (i == 0 ? "- " : "  ") + wrappedTitle.get(i)});
            }
            lines.add(new String[]{"N", "10", "  " + item.qty + " x " + formatRupiah(item.book.price)
                    + "  =  " + formatRupiah(lineSub)});
        }

        lines.add(new String[]{"LINE", "", ""});
        lines.add(new String[]{"N", "10", "Subtotal Produk : " + formatRupiah(itemsSubtotal)});
        long ongkir = Math.max(0, order.total - itemsSubtotal);
        if (ongkir > 0) {
            lines.add(new String[]{"N", "10", "Ongkos Kirim    : " + formatRupiah(ongkir)});
        }
        lines.add(new String[]{"B", "12", "TOTAL PEMBAYARAN: " + formatRupiah(order.total)});
        lines.add(new String[]{"LINE", "", ""});
        lines.add(new String[]{"N", "9", "Terima kasih telah berbelanja di BukaBuku!"});

        // Bangun halaman PDF 1.4 standar (A4: 595 x 842 pt)
        List<StringBuilder> pageStreams = new ArrayList<>();
        StringBuilder currentStream = new StringBuilder();
        int y = 790;
        for (String[] entry : lines) {
            if (y < 60) {
                pageStreams.add(currentStream);
                currentStream = new StringBuilder();
                y = 790;
            }
            if ("LINE".equals(entry[0])) {
                currentStream.append(String.format("0.8 w 50 %d m 545 %d l S\n", y + 4, y + 4));
                y -= 14;
            } else {
                String fontRef = "B".equals(entry[0]) ? "/F2" : "/F1";
                int fontSize = Integer.parseInt(entry[1]);
                currentStream.append("BT ")
                        .append(fontRef).append(" ").append(fontSize).append(" Tf ")
                        .append("50 ").append(y).append(" Td ")
                        .append("(").append(escapePdfString(entry[2])).append(") Tj ET\n");
                y -= (fontSize >= 14 ? 20 : 15);
            }
        }
        pageStreams.add(currentStream);

        int pageCount = pageStreams.size();
        // Objek: 1=Catalog, 2=Pages, 3=Helvetica, 4=Helvetica-Bold, lalu tiap halaman = (Page, Content)
        int totalObjects = 4 + pageCount * 2;
        List<byte[]> objects = new ArrayList<>();
        objects.add("<< /Type /Catalog /Pages 2 0 R >>".getBytes(StandardCharsets.ISO_8859_1));

        StringBuilder kids = new StringBuilder();
        for (int p = 0; p < pageCount; p++) {
            int pageObjNum = 5 + p * 2;
            if (p > 0) kids.append(" ");
            kids.append(pageObjNum).append(" 0 R");
        }
        objects.add(("<< /Type /Pages /Kids [ " + kids + " ] /Count " + pageCount + " >>")
                .getBytes(StandardCharsets.ISO_8859_1));
        objects.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>"
                .getBytes(StandardCharsets.ISO_8859_1));
        objects.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>"
                .getBytes(StandardCharsets.ISO_8859_1));

        for (int p = 0; p < pageCount; p++) {
            int contentObjNum = 6 + p * 2;
            String pageDict = "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] "
                    + "/Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> "
                    + "/Contents " + contentObjNum + " 0 R >>";
            objects.add(pageDict.getBytes(StandardCharsets.ISO_8859_1));

            byte[] streamBytes = pageStreams.get(p).toString().getBytes(StandardCharsets.ISO_8859_1);
            String streamObj = "<< /Length " + streamBytes.length + " >>\nstream\n"
                    + new String(streamBytes, StandardCharsets.ISO_8859_1) + "endstream";
            objects.add(streamObj.getBytes(StandardCharsets.ISO_8859_1));
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write("%PDF-1.4\n".getBytes(StandardCharsets.ISO_8859_1));
        int[] offsets = new int[totalObjects + 1];
        for (int i = 0; i < totalObjects; i++) {
            offsets[i + 1] = out.size();
            out.write(((i + 1) + " 0 obj\n").getBytes(StandardCharsets.ISO_8859_1));
            out.write(objects.get(i));
            out.write("\nendobj\n".getBytes(StandardCharsets.ISO_8859_1));
        }
        int xrefOffset = out.size();
        out.write(("xref\n0 " + (totalObjects + 1) + "\n").getBytes(StandardCharsets.ISO_8859_1));
        out.write("0000000000 65535 f \n".getBytes(StandardCharsets.ISO_8859_1));
        for (int i = 1; i <= totalObjects; i++) {
            out.write(String.format("%010d 00000 n \n", offsets[i]).getBytes(StandardCharsets.ISO_8859_1));
        }
        out.write(("trailer\n<< /Size " + (totalObjects + 1) + " /Root 1 0 R >>\n"
                + "startxref\n" + xrefOffset + "\n%%EOF\n").getBytes(StandardCharsets.ISO_8859_1));

        try (FileOutputStream fos = new FileOutputStream(outputFile)) {
            fos.write(out.toByteArray());
        }
    }

    private static String safePdfText(String text) {
        if (text == null) return "-";
        return text.replaceAll("[\\r\\n]+", " ").replaceAll("[^\\x20-\\xFF]", "?");
    }

    private static String escapePdfString(String text) {
        return text.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }

    private static List<String> wrapText(String text, int maxChars) {
        List<String> result = new ArrayList<>();
        String[] words = text.split("\\s+");
        StringBuilder line = new StringBuilder();
        for (String w : words) {
            if (line.length() > 0 && line.length() + 1 + w.length() > maxChars) {
                result.add(line.toString());
                line.setLength(0);
            }
            if (line.length() > 0) line.append(" ");
            line.append(w);
        }
        if (line.length() > 0) result.add(line.toString());
        if (result.isEmpty()) result.add("");
        return result;
    }

    // ================== HALAMAN KERANJANG ==================
    static JScrollPane createKeranjangPanel(JFrame frame) {
        JPanel container = new JPanel(new BorderLayout(20, 0));
        container.setBackground(BG_MAIN);
        container.setBorder(new EmptyBorder(25, 40, 0, 40));

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Keranjang Belanja");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(TEXT_DARK);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftPanel.add(titleLabel);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        cartListPanel = new JPanel();
        cartListPanel.setLayout(new BoxLayout(cartListPanel, BoxLayout.Y_AXIS));
        cartListPanel.setOpaque(false);
        cartListPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        leftPanel.add(cartListPanel);

        RoundedPanel summaryPanel = new RoundedPanel(18, CARD_BG);
        summaryPanel.setLayout(new BoxLayout(summaryPanel, BoxLayout.Y_AXIS));
        summaryPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        summaryPanel.setPreferredSize(new Dimension(340, 190));
        
        JLabel sumTitle = new JLabel("Ringkasan Belanja");
        sumTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        sumTitle.setForeground(TEXT_DARK);
        sumTitle.setAlignmentX(Component.LEFT_ALIGNMENT); 

        JPanel rowTotal = new JPanel(new BorderLayout());
        rowTotal.setOpaque(false);
        rowTotal.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblTeksTotal = new JLabel("Total Dipilih");
        lblTeksTotal.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblTeksTotal.setForeground(TEXT_MUTED);
        
        labelTotalHarga = new JLabel("Rp 0");
        labelTotalHarga.setFont(new Font("Segoe UI", Font.BOLD, 17));
        labelTotalHarga.setForeground(COLOR_PINK_SOLID);
        
        rowTotal.add(lblTeksTotal, BorderLayout.WEST);
        rowTotal.add(labelTotalHarga, BorderLayout.EAST);

        RoundedButton btnCheckout = new RoundedButton("Checkout Sekarang", COLOR_SAGE, TEXT_DARK);
        btnCheckout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
        btnCheckout.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnCheckout.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        btnCheckout.addActionListener(e -> {
            List<CartItem> selectedItems = new ArrayList<>();
            long subtotal = 0;
            for (CartItem item : cartData) {
                if (item.selected) {
                    selectedItems.add(item);
                    subtotal += ((long) item.book.price * item.qty);
                }
            }
            if (selectedItems.isEmpty()) {
                showNotificationToast(frame, "Pilih minimal 1 buku untuk di-checkout!");
                return;
            }
            
            new CheckoutDialog(frame, selectedItems, subtotal).setVisible(true);
        });

        summaryPanel.add(sumTitle);
        summaryPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        summaryPanel.add(rowTotal);
        summaryPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        summaryPanel.add(btnCheckout);

        JPanel rightWrapper = new JPanel(new BorderLayout());
        rightWrapper.setOpaque(false);
        rightWrapper.add(summaryPanel, BorderLayout.NORTH);

        container.add(leftPanel, BorderLayout.CENTER);
        container.add(rightWrapper, BorderLayout.EAST);

        JPanel wrapperContent = new JPanel(new BorderLayout());
        wrapperContent.setBackground(BG_MAIN);
        wrapperContent.add(container, BorderLayout.CENTER);
        wrapperContent.add(createFooter(), BorderLayout.SOUTH);

        JScrollPane scrollPane = new JScrollPane(wrapperContent);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        return scrollPane;
    }

    static JPanel createCartItemCard(CartItem item, JFrame frame) {
        RoundedPanel card = new RoundedPanel(15, CARD_BG);
        card.setLayout(new BorderLayout(15, 0));
        card.setBorder(new EmptyBorder(12, 15, 12, 15));
        card.setMaximumSize(new Dimension(800, 130));
        card.setPreferredSize(new Dimension(800, 130));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel leftArea = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftArea.setOpaque(false);
        
        JCheckBox chkBox = new JCheckBox();
        chkBox.setOpaque(false);
        chkBox.setSelected(item.selected);
        
        JLabel imgLabel = loadIcon(item.book.imagePath, 60, 90);
        if (imgLabel.getIcon() == null) {
            imgLabel.setText("Foto");
            imgLabel.setPreferredSize(new Dimension(60, 90));
            imgLabel.setOpaque(true);
            imgLabel.setBackground(Color.WHITE);
        }
        
        leftArea.add(chkBox);
        leftArea.add(imgLabel);

        JPanel centerArea = new JPanel();
        centerArea.setLayout(new BoxLayout(centerArea, BoxLayout.Y_AXIS));
        centerArea.setOpaque(false);

        JLabel title = new JLabel(item.book.title);
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(TEXT_DARK);

        JLabel price = new JLabel(String.format("Rp %,d", item.book.price).replace(',', '.'));
        price.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        price.setForeground(TEXT_MUTED);

        JPanel qtyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        qtyPanel.setOpaque(false);
        
        RoundedButton btnMin = new RoundedButton("−", COLOR_PINK_SOFT, TEXT_DARK);
        btnMin.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnMin.setPreferredSize(new Dimension(40, 40));
        
        JLabel lblQty = new JLabel(String.valueOf(item.qty));
        lblQty.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        RoundedButton btnPlus = new RoundedButton("+", COLOR_PINK_SOFT, TEXT_DARK);
        btnPlus.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnPlus.setPreferredSize(new Dimension(40, 40));

        qtyPanel.add(btnMin);
        qtyPanel.add(lblQty);
        qtyPanel.add(btnPlus);

        centerArea.add(Box.createRigidArea(new Dimension(0, 4)));
        centerArea.add(title);
        centerArea.add(price);
        centerArea.add(Box.createRigidArea(new Dimension(0, 8)));
        centerArea.add(qtyPanel);

        JPanel rightArea = new JPanel(new BorderLayout());
        rightArea.setOpaque(false);
        
        JLabel subtotal = new JLabel("<html><div style='text-align: right;'><span style='font-size:10px;color:gray;'>Subtotal</span><br/><b>" + 
                                     formatRupiah((long) item.book.price * item.qty) + "</b></div></html>");
        subtotal.setForeground(COLOR_PINK_SOLID);
        
        // TOMBOL HAPUS - Tanpa emoji, pakai RoundedButton
        RoundedButton btnDel = new RoundedButton("Hapus", new Color(220, 53, 69), Color.WHITE);
        btnDel.setPreferredSize(new Dimension(90, 35));
        btnDel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnDel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        rightArea.add(subtotal, BorderLayout.NORTH);
        rightArea.add(btnDel, BorderLayout.SOUTH);

        chkBox.addActionListener(e -> {
            item.selected = chkBox.isSelected();
            updateRingkasanBelanja();
        });

        btnMin.addActionListener(e -> {
            if (item.qty > 1) { 
                item.qty--; 
                final int q = item.qty;
                if (currentUser != null) {
                    new SwingWorker<Void, Void>() {
                        protected Void doInBackground() throws Exception {
                            Database.saveOrUpdateCartItem(currentUser.id, item.book.id, q);
                            return null;
                        }
                    }.execute();
                }
                lblQty.setText(String.valueOf(item.qty)); 
                subtotal.setText("<html><div style='text-align: right;'><span style='font-size:10px;color:gray;'>Subtotal</span><br/><b>" + 
                                 formatRupiah((long) item.book.price * item.qty) + "</b></div></html>");
                updateRingkasanBelanja(); 
            }
        });
        
        btnPlus.addActionListener(e -> {
            if (item.qty >= item.book.stock) {
                showNotificationToast(frame, "Stok buku tidak mencukupi.");
                return;
            }
            item.qty++; 
            final int q = item.qty;
            if (currentUser != null) {
                new SwingWorker<Void, Void>() {
                    protected Void doInBackground() throws Exception {
                        Database.saveOrUpdateCartItem(currentUser.id, item.book.id, q);
                        return null;
                    }
                }.execute();
            }
            lblQty.setText(String.valueOf(item.qty)); 
            subtotal.setText("<html><div style='text-align: right;'><span style='font-size:10px;color:gray;'>Subtotal</span><br/><b>" + 
                             formatRupiah((long) item.book.price * item.qty) + "</b></div></html>");
            updateRingkasanBelanja();
        });

        btnDel.addActionListener(e -> {
            cartData.remove(item);
            if (currentUser != null) {
                new SwingWorker<Void, Void>() {
                    protected Void doInBackground() throws Exception {
                        Database.removeFromCart(currentUser.id, item.book.id);
                        return null;
                    }
                }.execute();
            }
            refreshGrids(frame);
            updateNavbar();
        });

        card.add(leftArea, BorderLayout.WEST);
        card.add(centerArea, BorderLayout.CENTER);
        card.add(rightArea, BorderLayout.EAST);
        
        JPanel cardWrapper = new JPanel();
        cardWrapper.setLayout(new BoxLayout(cardWrapper, BoxLayout.Y_AXIS));
        cardWrapper.setOpaque(false);
        cardWrapper.add(card);
        cardWrapper.setBorder(new EmptyBorder(0, 0, 12, 0));
        return cardWrapper;
    }

    // ================== HALAMAN KATALOG & WISHLIST ==================
    static JScrollPane createKatalogPanel(JFrame frame) {
        JPanel heroPanel = new JPanel();
        heroPanel.setLayout(new BoxLayout(heroPanel, BoxLayout.Y_AXIS));
        heroPanel.setOpaque(false);
        heroPanel.setBorder(new EmptyBorder(25, 0, 25, 0));

        JLabel welcomeLabel = new JLabel("Temukan Bacaan Favoritmu");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        welcomeLabel.setForeground(TEXT_DARK);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Jelajahi koleksi buku terbaik untuk menemanimu setiap hari.");
        subtitleLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        subtitleLabel.setForeground(TEXT_MUTED);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        searchRow.setOpaque(false);
        searchRow.setMaximumSize(new Dimension(740, 44));
        searchRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel searchContainer = new RoundedPanel(20, Color.WHITE);
        searchContainer.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 8));
        searchContainer.setPreferredSize(new Dimension(430, 42));
        
        katalogSearchField = new JTextField(SEARCH_PLACEHOLDER);
        katalogSearchField.setBorder(null);
        katalogSearchField.setBackground(Color.WHITE);
        katalogSearchField.setForeground(TEXT_MUTED);
        katalogSearchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        katalogSearchField.setPreferredSize(new Dimension(370, 22));

        katalogSearchField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (katalogSearchField.getText().equals(SEARCH_PLACEHOLDER)) {
                    katalogSearchField.setText("");
                    katalogSearchField.setForeground(TEXT_DARK);
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (katalogSearchField.getText().trim().isEmpty()) {
                    katalogSearchField.setText(SEARCH_PLACEHOLDER);
                    katalogSearchField.setForeground(TEXT_MUTED);
                }
            }
        });

        katalogSearchField.getDocument().addDocumentListener(new DocumentListener() {
            private void triggerSearch() {
                filterKatalog(currentSearchQuery(), frame);
            }
            public void insertUpdate(DocumentEvent e) { triggerSearch(); }
            public void removeUpdate(DocumentEvent e) { triggerSearch(); }
            public void changedUpdate(DocumentEvent e) { triggerSearch(); }
        });
        
        searchContainer.add(new JLabel("🔍"));
        searchContainer.add(katalogSearchField);

        katalogCategoryCombo = new JComboBox<>();
        katalogCategoryCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        katalogCategoryCombo.setBackground(Color.WHITE);
        katalogCategoryCombo.setForeground(TEXT_DARK);
        katalogCategoryCombo.setPreferredSize(new Dimension(205, 42));
        katalogCategoryCombo.setBorder(BorderFactory.createLineBorder(COLOR_SAGE, 1, true));
        refreshCategoryOptions();
        katalogCategoryCombo.addActionListener(e -> filterKatalog(currentSearchQuery(), frame));

        searchRow.add(searchContainer);
        searchRow.add(katalogCategoryCombo);

        heroPanel.add(welcomeLabel);
        heroPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        heroPanel.add(subtitleLabel);
        heroPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        heroPanel.add(searchRow);

        katalogGridPanel = new JPanel(new GridLayout(0, 4, 20, 20));
        katalogGridPanel.setOpaque(false);
        katalogGridPanel.setBorder(new EmptyBorder(10, 35, 30, 35));
        for (Book b : allBooks) katalogGridPanel.add(createBookCard(b, frame));

        katalogEmptyPanel = new JPanel(new GridBagLayout());
        katalogEmptyPanel.setOpaque(false);
        katalogEmptyPanel.setBorder(new EmptyBorder(35, 35, 35, 35));
        katalogEmptyPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        katalogEmptyPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        katalogEmptyPanel.setVisible(false);

        katalogEmptyLabel = new JLabel("", SwingConstants.CENTER);
        katalogEmptyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 15));
        katalogEmptyLabel.setForeground(TEXT_MUTED);
        katalogEmptyPanel.add(katalogEmptyLabel);

        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBackground(BG_MAIN);
        container.add(heroPanel);
        container.add(katalogEmptyPanel);
        container.add(katalogGridPanel);
        container.add(Box.createVerticalGlue());

        JPanel wrapperContent = new JPanel(new BorderLayout());
        wrapperContent.setBackground(BG_MAIN);
        wrapperContent.add(container, BorderLayout.CENTER);
        wrapperContent.add(createFooter(), BorderLayout.SOUTH);

        JScrollPane scrollPane = new JScrollPane(wrapperContent);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        return scrollPane;
    }

    static JScrollPane createWishlistPanel(JFrame frame) {
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(25, 35, 10, 35));

        JLabel titleLabel = new JLabel("Wishlist Kamu");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(TEXT_DARK);
        headerPanel.add(titleLabel);

        wishlistGridPanel = new JPanel(new GridLayout(0, 4, 20, 20));
        wishlistGridPanel.setOpaque(false);
        wishlistGridPanel.setBorder(new EmptyBorder(10, 35, 30, 35));

        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBackground(BG_MAIN);
        container.add(headerPanel);
        container.add(wishlistGridPanel);

        JPanel wrapperContent = new JPanel(new BorderLayout());
        wrapperContent.setBackground(BG_MAIN);
        wrapperContent.add(container, BorderLayout.CENTER);
        wrapperContent.add(createFooter(), BorderLayout.SOUTH);

        JScrollPane scrollPane = new JScrollPane(wrapperContent);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        return scrollPane;
    }

    static JPanel createBookCard(Book book, JFrame parentFrame) {
        RoundedPanel card = new RoundedPanel(18, CARD_BG);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel imageContainer = new JPanel(new GridBagLayout());
        imageContainer.setOpaque(false);
        imageContainer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        imageContainer.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel imgLabel = loadIcon(book.imagePath, 130, 185);
        if (imgLabel.getIcon() == null) {
            imgLabel.setText("Gambar Kosong");
            imgLabel.setPreferredSize(new Dimension(130, 185));
            imgLabel.setOpaque(true);
            imgLabel.setBackground(Color.WHITE);
        }
        imageContainer.add(imgLabel);

        JLabel catLabel = new JLabel(book.category.toUpperCase());
        catLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        catLabel.setForeground(COLOR_DARK_GREEN);
        
        JLabel titleLabel = new JLabel("<html><body style='width: 150px;'>" + escapeHtml(book.title) + "</body></html>");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(TEXT_DARK);

        JLabel authorLabel = new JLabel("Oleh " + book.author);
        authorLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        authorLabel.setForeground(TEXT_MUTED);

        String shortDesc = book.description.length() > 60 ? book.description.substring(0, 60) + "..." : book.description;
        JLabel descLabel = new JLabel("<html><body style='width: 160px; color: #6B7280; font-size: 11px;'>"
                + escapeHtml(shortDesc) + "</body></html>");
        
        JLabel readMoreLabel = new JLabel("Baca Selengkapnya");
        readMoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        readMoreLabel.setForeground(COLOR_DARK_GREEN);
        readMoreLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        readMoreLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { new ModernDetailDialog(parentFrame, book).setVisible(true); }
        });

        RoundedButton btnAdd = new RoundedButton(
                book.stock > 0 ? "Tambah ke Keranjang" : "Stok Habis", COLOR_DARK_GREEN, Color.WHITE);
        btnAdd.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36)); 
        btnAdd.setEnabled(book.stock > 0);
        btnAdd.addActionListener(e -> addToCart(book, parentFrame));
        
        JPanel priceHeartPanel = new JPanel(new BorderLayout());
        priceHeartPanel.setOpaque(false);
        priceHeartPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JLabel priceLabel = new JLabel(String.format("Rp %,d", book.price).replace(',', '.'));
        priceLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        priceLabel.setForeground(TEXT_DARK);
        
        boolean isInWishlist = wishlistData.contains(book);
        JLabel heartLabel = new JLabel(isInWishlist ? "♥" : "♡");
        heartLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        heartLabel.setForeground(isInWishlist ? COLOR_PINK_SOLID : Color.LIGHT_GRAY);
        heartLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        heartLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (wishlistData.contains(book)) {
                    wishlistData.remove(book);
                    if (currentUser != null) {
                        new SwingWorker<Void, Void>() {
                            protected Void doInBackground() throws Exception {
                                Database.removeFromWishlist(currentUser.id, book.id);
                                return null;
                            }
                        }.execute();
                    }
                    showNotificationToast(parentFrame, "Dihapus dari Wishlist");
                } else {
                    wishlistData.add(book);
                    if (currentUser != null) {
                        new SwingWorker<Void, Void>() {
                            protected Void doInBackground() throws Exception {
                                Database.addToWishlist(currentUser.id, book.id);
                                return null;
                            }
                        }.execute();
                    }
                    showNotificationToast(parentFrame, "Ditambahkan ke Wishlist!");
                }
                refreshGrids(parentFrame);
                updateNavbar();
            }
        });

        priceHeartPanel.add(priceLabel, BorderLayout.WEST);
        priceHeartPanel.add(heartLabel, BorderLayout.EAST);

        JLabel stockLabel = new JLabel("Stok: " + book.stock);
        stockLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        stockLabel.setForeground(TEXT_MUTED);

        catLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        authorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        readMoreLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnAdd.setAlignmentX(Component.LEFT_ALIGNMENT);
        priceHeartPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        stockLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(imageContainer);
        card.add(Box.createRigidArea(new Dimension(0, 12)));
        card.add(catLabel);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(titleLabel);
        card.add(authorLabel);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(descLabel);
        card.add(Box.createRigidArea(new Dimension(0, 2)));
        card.add(readMoreLabel);
        card.add(Box.createVerticalGlue());
        card.add(Box.createRigidArea(new Dimension(0, 12)));
        card.add(btnAdd);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(priceHeartPanel);
        card.add(Box.createRigidArea(new Dimension(0, 3)));
        card.add(stockLabel);

        return card;
    }

    // ================== HALAMAN LOGIN & DAFTAR ==================
    static JPanel createLoginPanel(JFrame frame) {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(BG_MAIN);
        RoundedPanel loginCard = new RoundedPanel(22, CARD_BG);
        loginCard.setLayout(new BoxLayout(loginCard, BoxLayout.Y_AXIS));
        loginCard.setBorder(new EmptyBorder(35, 45, 35, 45));
        loginCard.setPreferredSize(new Dimension(420, 430));

        JLabel title = new JLabel("Masuk ke Akunmu");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel subtitle = new JLabel("Selamat datang kembali di BukaBuku!");
        subtitle.setForeground(TEXT_MUTED);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField emailField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JPanel emailWrapper = createInputWrapper("Email atau Username", emailField);
        JPanel passWrapper = createInputWrapper("Password", passField);

        RoundedButton btnLogin = new RoundedButton("Login", COLOR_DARK_GREEN, Color.WHITE);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogin.addActionListener(e -> {
            String loginInput = emailField.getText().trim();
            String passInput = new String(passField.getPassword());
            if (loginInput.isEmpty() || passInput.isEmpty()) {
                showNotificationToast(frame, "Email/username dan password wajib diisi.");
                return;
            }
            btnLogin.setEnabled(false);
            btnLogin.setText("Memproses...");
            new SwingWorker<Database.UserAccount, Void>() {
                protected Database.UserAccount doInBackground() throws Exception {
                    return Database.authenticate(loginInput, passInput);
                }
                protected void done() {
                    btnLogin.setEnabled(true);
                    btnLogin.setText("Login");
                    try {
                        Database.UserAccount user = get();
                        if (user == null) {
                            showNotificationToast(frame, "Email/username atau password tidak valid.");
                            return;
                        }
                        currentUser = user;
                        passField.setText("");

                        if ("Admin".equalsIgnoreCase(user.role)) {
                            mainFrame = null;
                            AdminDashboardApp.openFromFrame(frame);
                            return;
                        }

                        new SwingWorker<Void, Void>() {
                            protected Void doInBackground() throws Exception {
                                List<Book> dbWishlist = Database.getWishlist(user.id);
                                List<CartItem> dbCart = Database.getCart(user.id);
                                for (Book wb : wishlistData) {
                                    if (!dbWishlist.contains(wb)) {
                                        Database.addToWishlist(user.id, wb.id);
                                        dbWishlist.add(wb);
                                    }
                                }
                                for (CartItem ci : cartData) {
                                    boolean exists = false;
                                    for (CartItem dci : dbCart) {
                                        if (dci.book.id == ci.book.id) {
                                            exists = true;
                                            break;
                                        }
                                    }
                                    if (!exists) {
                                        Database.saveOrUpdateCartItem(user.id, ci.book.id, ci.qty);
                                        dbCart.add(ci);
                                    }
                                }
                                wishlistData = dbWishlist;
                                cartData = dbCart;
                                orderHistory = Database.getOrders(user.id, user.fullName);
                                return null;
                            }
                            protected void done() {
                                navigateTo("Katalog", frame);
                                updateNavbar();
                                showNotificationToast(frame, "Selamat datang, " + user.fullName + "!");
                            }
                        }.execute();
                    } catch (Exception ex) {
                        showDatabaseError(frame, ex);
                    }
                }
            }.execute();
        });

        JLabel linkRegister = new JLabel("Belum punya akun? Daftar sekarang.");
        linkRegister.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        linkRegister.setForeground(COLOR_DARK_GREEN);
        linkRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));
        linkRegister.setAlignmentX(Component.CENTER_ALIGNMENT);
        linkRegister.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { navigateTo("Daftar", frame); }
        });

        loginCard.add(title);
        loginCard.add(Box.createRigidArea(new Dimension(0, 4)));
        loginCard.add(subtitle);
        loginCard.add(Box.createRigidArea(new Dimension(0, 25)));
        loginCard.add(emailWrapper);
        loginCard.add(Box.createRigidArea(new Dimension(0, 12)));
        loginCard.add(passWrapper);
        loginCard.add(Box.createRigidArea(new Dimension(0, 25)));
        loginCard.add(btnLogin);
        loginCard.add(Box.createRigidArea(new Dimension(0, 12)));
        loginCard.add(linkRegister);
        wrapper.add(loginCard);

        JPanel wrapperContent = new JPanel(new BorderLayout());
        wrapperContent.setBackground(BG_MAIN);
        wrapperContent.add(wrapper, BorderLayout.CENTER);
        wrapperContent.add(createFooter(), BorderLayout.SOUTH);
        return wrapperContent;
    }

    static JPanel createRegisterPanel(JFrame frame) {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(BG_MAIN);
        RoundedPanel registerCard = new RoundedPanel(22, CARD_BG);
        registerCard.setLayout(new BoxLayout(registerCard, BoxLayout.Y_AXIS));
        registerCard.setBorder(new EmptyBorder(30, 45, 30, 45));
        registerCard.setPreferredSize(new Dimension(420, 510));

        JLabel title = new JLabel("Daftar Akun Baru");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField nameField = new JTextField();
        JTextField usernameField = new JTextField();
        JTextField emailField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JPanel nameWrapper = createInputWrapper("Nama Lengkap", nameField);
        JPanel userWrapper = createInputWrapper("Username", usernameField);
        JPanel emailWrapper = createInputWrapper("Email", emailField);
        JPanel passWrapper = createInputWrapper("Password (minimal 8 karakter)", passwordField);

        RoundedButton btnDaftar = new RoundedButton("Buat Akun", COLOR_DARK_GREEN, Color.WHITE);
        btnDaftar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnDaftar.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        btnDaftar.addActionListener(e -> {
            String nameText = nameField.getText().trim();
            String userText = usernameField.getText().trim();
            String emailText = emailField.getText().trim();
            String passText = new String(passwordField.getPassword());

            if (nameText.isEmpty() || userText.isEmpty() || emailText.isEmpty()) {
                showNotificationToast(frame, "Nama, username, dan email wajib diisi.");
                return;
            }
            if (passText.length() < 8) {
                showNotificationToast(frame, "Password harus memiliki minimal 8 karakter.");
                return;
            }

            btnDaftar.setEnabled(false);
            btnDaftar.setText("Mendaftar...");
            new SwingWorker<Database.UserAccount, Void>() {
                protected Database.UserAccount doInBackground() throws Exception {
                    return Database.registerUser(nameText, userText, emailText, passText);
                }
                protected void done() {
                    btnDaftar.setEnabled(true);
                    btnDaftar.setText("Buat Akun");
                    try {
                        get();
                        nameField.setText("");
                        usernameField.setText("");
                        emailField.setText("");
                        passwordField.setText("");
                        showNotificationToast(frame, "Pendaftaran berhasil! Silakan login.");
                        navigateTo("Login", frame);
                    } catch (Exception ex) {
                        showDatabaseError(frame, ex);
                    }
                }
            }.execute();
        });

        JLabel linkLogin = new JLabel("Sudah punya akun? Masuk di sini.");
        linkLogin.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        linkLogin.setForeground(COLOR_DARK_GREEN);
        linkLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        linkLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        linkLogin.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { navigateTo("Login", frame); }
        });

        registerCard.add(title);
        registerCard.add(Box.createRigidArea(new Dimension(0, 20)));
        registerCard.add(nameWrapper);
        registerCard.add(Box.createRigidArea(new Dimension(0, 8)));
        registerCard.add(userWrapper);
        registerCard.add(Box.createRigidArea(new Dimension(0, 8)));
        registerCard.add(emailWrapper);
        registerCard.add(Box.createRigidArea(new Dimension(0, 8)));
        registerCard.add(passWrapper);
        registerCard.add(Box.createRigidArea(new Dimension(0, 25)));
        registerCard.add(btnDaftar);
        registerCard.add(Box.createRigidArea(new Dimension(0, 12)));
        registerCard.add(linkLogin);
        wrapper.add(registerCard);

        JPanel wrapperContent = new JPanel(new BorderLayout());
        wrapperContent.setBackground(BG_MAIN);
        wrapperContent.add(wrapper, BorderLayout.CENTER);
        wrapperContent.add(createFooter(), BorderLayout.SOUTH);
        return wrapperContent;
    }

    // ================== HELPER UI METODE ==================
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
            new EmptyBorder(4, 8, 4, 8)
        ));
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

// ================== DATA STRUCTURES ==================
class Book {
    int id, stock;
    String title, author, category, imagePath, description;
    int price;
    public Book(int id, String title, String author, String category, int price,
                String imagePath, String description, int stock) {
        this.id = id; this.stock = stock;
        this.title = title; this.author = author; this.category = category;
        this.price = price; this.imagePath = imagePath; this.description = description;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Book)) return false;
        Book book = (Book) other;
        return id > 0 && id == book.id;
    }

    @Override
    public int hashCode() {
        return id > 0 ? Integer.hashCode(id) : System.identityHashCode(this);
    }
}

class CartItem {
    Book book;
    int qty;
    boolean selected = false; 
    public CartItem(Book book, int qty) {
        this.book = book; this.qty = qty;
    }
}

class Order {
    String id, date, status;
    String customerName = "";
    String phone = "";
    String address = "";
    String paymentMethod = "";
    List<CartItem> items;
    long total;
    public Order(String id, String date, List<CartItem> items, long total, String status) {
        this.id = id; this.date = date; this.items = new ArrayList<>(items); 
        this.total = total; this.status = status;
    }
}

// ================== 🟢 CLASS DIALOG CHECKOUT & PEMBAYARAN ==================
class CheckoutDialog extends JDialog {
    public CheckoutDialog(JFrame parent, List<CartItem> selectedItems, long subtotal) {
        super(parent, true);
        setUndecorated(true);
        setSize(500, 560);
        setLocationRelativeTo(parent);
        setBackground(new Color(0, 0, 0, 0));

        long ongkir = 10000L;
        long grandTotal = subtotal + ongkir;

        RoundedPanel mainCard = new RoundedPanel(25, Color.WHITE, new Color(200, 200, 200));
        mainCard.setLayout(new BorderLayout(15, 15));
        mainCard.setBorder(new EmptyBorder(22, 25, 22, 25));

        // 1. Header Dialog
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 15, 0));
        
        JLabel title = new JLabel("Pembayaran & Checkout");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(BukaBukuApp.TEXT_DARK);
        
        JSeparator separator = new JSeparator();
        separator.setForeground(new Color(230, 230, 230));

        // TOMBOL CLOSE - LEBIH BESAR & MERAH
        RoundedPanel closeBtnPanel = new RoundedPanel(15, new Color(254, 226, 228));
        closeBtnPanel.setPreferredSize(new Dimension(40, 40));
        closeBtnPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
        closeBtnPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JLabel closeIcon = new JLabel("×");
        closeIcon.setFont(new Font("Arial", Font.BOLD, 24));
        closeIcon.setForeground(new Color(220, 53, 69));
        closeBtnPanel.add(closeIcon);
        
        closeBtnPanel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { dispose(); }
            public void mouseEntered(MouseEvent e) { 
                closeBtnPanel.setBackground(new Color(220, 53, 69));
                closeIcon.setForeground(Color.WHITE);
            }
            public void mouseExited(MouseEvent e) { 
                closeBtnPanel.setBackground(new Color(254, 226, 228));
                closeIcon.setForeground(new Color(220, 53, 69));
            }
        });

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.add(title, BorderLayout.WEST);
        titlePanel.add(closeBtnPanel, BorderLayout.EAST);
        
        header.add(titlePanel, BorderLayout.CENTER);
        header.add(separator, BorderLayout.SOUTH);

        // 2. Body Form
        JPanel bodyPanel = new JPanel();
        bodyPanel.setLayout(new BoxLayout(bodyPanel, BoxLayout.Y_AXIS));
        bodyPanel.setOpaque(false);
        bodyPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Form Pengiriman
        JTextField txtNama = new JTextField(
                BukaBukuApp.currentUser == null ? "" : BukaBukuApp.currentUser.fullName);
        JTextField txtHp = new JTextField();
        JTextArea txtAlamat = new JTextArea(2, 20);
        txtAlamat.setLineWrap(true);
        txtAlamat.setWrapStyleWord(true);
        txtAlamat.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtAlamat.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BukaBukuApp.COLOR_SAGE, 1, true),
            new EmptyBorder(4, 6, 4, 6)
        ));

        bodyPanel.add(BukaBukuApp.createInputWrapper("Nama Penerima", txtNama));
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        bodyPanel.add(BukaBukuApp.createInputWrapper("No. Telepon / WhatsApp", txtHp));
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        // LABEL ALAMAT - PAKSA RATA KIRI
        JLabel lblAlamat = new JLabel("Alamat Lengkap Pengiriman");
        lblAlamat.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblAlamat.setForeground(BukaBukuApp.TEXT_DARK);
        lblAlamat.setHorizontalAlignment(SwingConstants.LEFT);

        bodyPanel.add(lblAlamat);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        bodyPanel.add(txtAlamat);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 12)));

        // LABEL METODE PEMBAYARAN - PAKSA RATA KIRI
        JLabel lblMethod = new JLabel("Pilih Metode Pembayaran");
        lblMethod.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblMethod.setForeground(BukaBukuApp.TEXT_DARK);
        lblMethod.setHorizontalAlignment(SwingConstants.LEFT);

        bodyPanel.add(lblMethod);

        String[] methods = {
            "Transfer Bank BCA (Virtual Account)",
            "Transfer Bank Mandiri (Virtual Account)",
            "QRIS / E-Wallet (GoPay, OVO, DANA)",
            "COD (Bayar Saat Barang Sampai)"
        };
        JComboBox<String> cbMethod = new JComboBox<>(methods);
        cbMethod.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cbMethod.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cbMethod.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblInfoPay = new JLabel("Pembayaran belum otomatis; pesanan akan menunggu konfirmasi admin.");
        lblInfoPay.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblInfoPay.setForeground(BukaBukuApp.COLOR_DARK_GREEN);
        lblInfoPay.setAlignmentX(Component.LEFT_ALIGNMENT);

        cbMethod.addActionListener(e -> {
            String selected = (String) cbMethod.getSelectedItem();
            if (selected.contains("BCA")) {
                lblInfoPay.setText("Transfer BCA belum terhubung; pesanan menunggu konfirmasi admin.");
            } else if (selected.contains("Mandiri")) {
                lblInfoPay.setText("Transfer Mandiri belum terhubung; pesanan menunggu konfirmasi admin.");
            } else if (selected.contains("QRIS")) {
                lblInfoPay.setText("QRIS belum terhubung; pesanan menunggu konfirmasi admin.");
            } else {
                lblInfoPay.setText("Pesanan COD menunggu konfirmasi admin.");
            }
        });

        bodyPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        bodyPanel.add(cbMethod);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        bodyPanel.add(lblInfoPay);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Rincian Biaya
        JSeparator sep = new JSeparator();
        bodyPanel.add(sep);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        JPanel summaryBox = new JPanel(new GridLayout(3, 2, 0, 4));
        summaryBox.setOpaque(false);
        summaryBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        summaryBox.add(new JLabel("Subtotal Buku:"));
        JLabel lblSub = new JLabel(BukaBukuApp.formatRupiah(subtotal), SwingConstants.RIGHT);
        summaryBox.add(lblSub);

        summaryBox.add(new JLabel("Ongkos Kirim:"));
        JLabel lblOngkir = new JLabel(BukaBukuApp.formatRupiah(ongkir), SwingConstants.RIGHT);
        summaryBox.add(lblOngkir);

        JLabel lblTotalTeks = new JLabel("Total Bayar:");
        lblTotalTeks.setFont(new Font("Segoe UI", Font.BOLD, 13));
        summaryBox.add(lblTotalTeks);

        JLabel lblGrand = new JLabel(BukaBukuApp.formatRupiah(grandTotal), SwingConstants.RIGHT);
        lblGrand.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblGrand.setForeground(BukaBukuApp.COLOR_PINK_SOLID);
        summaryBox.add(lblGrand);

        bodyPanel.add(summaryBox);

        // 3. Footer Action Button
        RoundedButton btnPay = new RoundedButton("Konfirmasi & Bayar Sekarang", BukaBukuApp.COLOR_DARK_GREEN, Color.WHITE);
        btnPay.setPreferredSize(new Dimension(0, 55));
        btnPay.setFont(new Font("Segoe UI", Font.BOLD, 15));
        
        btnPay.addActionListener(e -> {
            String nama = txtNama.getText().trim();
            String hp = txtHp.getText().trim();
            String alamat = txtAlamat.getText().trim();
            String method = String.valueOf(cbMethod.getSelectedItem());

            if (nama.isEmpty() || hp.isEmpty() || alamat.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Mohon lengkapi Nama, Telepon, dan Alamat pengiriman!",
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String hpDigits = hp.replaceAll("[^0-9]", "");
            if (!hp.matches("^[0-9+\\-\\s]+$") || hpDigits.length() < 9 || hpDigits.length() > 15) {
                JOptionPane.showMessageDialog(this,
                        "Nomor Telepon / WhatsApp harus berupa angka yang valid (9-15 digit).",
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            btnPay.setEnabled(false);
            btnPay.setText("Memproses Pesanan...");
            new SwingWorker<Order, Void>() {
                protected Order doInBackground() throws Exception {
                    return Database.createOrder(nama, hp, alamat, method, selectedItems,
                            BukaBukuApp.currentUser == null ? null : BukaBukuApp.currentUser.id);
                }
                protected void done() {
                    btnPay.setEnabled(true);
                    btnPay.setText("Konfirmasi & Bayar Sekarang");
                    try {
                        Order newOrder = get();
                        BukaBukuApp.orderHistory.add(0, newOrder);
                        BukaBukuApp.cartData.removeAll(selectedItems);
                        for (CartItem item : selectedItems) {
                            BukaBukuApp.syncBookStockLocally(item.book.id, item.qty);
                            BukaBukuApp.wishlistData.remove(item.book);
                        }
                        BukaBukuApp.updateNavbar();
                        dispose();
                        BukaBukuApp.showNotificationToast(parent, "Pesanan tersimpan dan menunggu diproses.");
                        BukaBukuApp.navigateTo("Riwayat", parent);
                    } catch (Exception ex) {
                        BukaBukuApp.showDatabaseError(parent, ex);
                    }
                }
            }.execute();
        });

        mainCard.add(header, BorderLayout.NORTH);
        mainCard.add(bodyPanel, BorderLayout.CENTER);
        mainCard.add(btnPay, BorderLayout.SOUTH);

        setContentPane(mainCard);
    }
}

// ================== DIALOG PROFIL PENGGUNA ==================
class ProfileDialog extends JDialog {
    public ProfileDialog(JFrame parent) {
        super(parent, true);
        setUndecorated(true);
        setSize(500, 650);
        setLocationRelativeTo(parent);
        setBackground(new Color(0, 0, 0, 0));

        Database.UserAccount user = BukaBukuApp.currentUser;

        RoundedPanel mainCard = new RoundedPanel(25, Color.WHITE, new Color(200, 200, 200));
        mainCard.setLayout(new BorderLayout(0, 14));
        mainCard.setBorder(new EmptyBorder(22, 26, 22, 26));

        // 1. Header Dialog
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);

        JLabel title = new JLabel("Profil Pengguna");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(BukaBukuApp.TEXT_DARK);

        JLabel subtitle = new JLabel("Kelola informasi akun dan keamananmu");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(BukaBukuApp.TEXT_MUTED);

        titleBox.add(title);
        titleBox.add(Box.createRigidArea(new Dimension(0, 2)));
        titleBox.add(subtitle);

        RoundedPanel closeBtnPanel = new RoundedPanel(15, new Color(254, 226, 228));
        closeBtnPanel.setPreferredSize(new Dimension(38, 38));
        closeBtnPanel.setLayout(new GridBagLayout());
        closeBtnPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel closeIcon = new JLabel("×");
        closeIcon.setFont(new Font("Arial", Font.BOLD, 22));
        closeIcon.setForeground(new Color(220, 53, 69));
        closeBtnPanel.add(closeIcon);

        closeBtnPanel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { dispose(); }
            public void mouseEntered(MouseEvent e) {
                closeBtnPanel.setBackground(new Color(220, 53, 69));
                closeIcon.setForeground(Color.WHITE);
            }
            public void mouseExited(MouseEvent e) {
                closeBtnPanel.setBackground(new Color(254, 226, 228));
                closeIcon.setForeground(new Color(220, 53, 69));
            }
        });

        JPanel closeWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        closeWrap.setOpaque(false);
        closeWrap.add(closeBtnPanel);

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.setBorder(new EmptyBorder(0, 0, 12, 0));
        titleRow.add(titleBox, BorderLayout.WEST);
        titleRow.add(closeWrap, BorderLayout.EAST);

        JSeparator headerSep = new JSeparator();
        headerSep.setForeground(new Color(230, 230, 230));

        header.add(titleRow, BorderLayout.CENTER);
        header.add(headerSep, BorderLayout.SOUTH);

        // 2. Body Form
        JPanel bodyPanel = new JPanel();
        bodyPanel.setLayout(new BoxLayout(bodyPanel, BoxLayout.Y_AXIS));
        bodyPanel.setOpaque(false);

        JTextField txtFullName = new JTextField(user == null ? "" : user.fullName);
        JTextField txtUsername = new JTextField(user == null ? "" : user.username);

        JTextField txtEmail = new JTextField(user == null ? "" : user.email);
        txtEmail.setEditable(false);
        txtEmail.setBackground(new Color(245, 245, 245));
        txtEmail.setForeground(BukaBukuApp.TEXT_MUTED);

        JTextField txtRole = new JTextField(user == null ? "" : user.role);
        txtRole.setEditable(false);
        txtRole.setBackground(new Color(245, 245, 245));
        txtRole.setForeground(BukaBukuApp.TEXT_MUTED);

        JPanel nameWrapper = BukaBukuApp.createInputWrapper("Nama Lengkap", txtFullName);
        nameWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel usernameWrapper = BukaBukuApp.createInputWrapper("Username", txtUsername);
        usernameWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel readOnlyRow = new JPanel(new GridLayout(1, 2, 12, 0));
        readOnlyRow.setOpaque(false);
        readOnlyRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        readOnlyRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        readOnlyRow.add(BukaBukuApp.createInputWrapper("Email", txtEmail));
        readOnlyRow.add(BukaBukuApp.createInputWrapper("Role", txtRole));

        JSeparator passSep = new JSeparator();
        passSep.setForeground(new Color(230, 230, 230));
        passSep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        passSep.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPassSection = new JLabel("Ubah Password (Opsional)");
        lblPassSection.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPassSection.setForeground(BukaBukuApp.TEXT_DARK);
        lblPassSection.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPassHint = new JLabel("Kosongkan semua kolom password jika tidak ingin mengganti password.");
        lblPassHint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblPassHint.setForeground(BukaBukuApp.TEXT_MUTED);
        lblPassHint.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPasswordField txtOldPass = new JPasswordField();
        JPasswordField txtNewPass = new JPasswordField();
        JPasswordField txtConfirmPass = new JPasswordField();
        char defaultEcho = txtOldPass.getEchoChar();

        JPanel oldPassWrapper = BukaBukuApp.createInputWrapper("Password Lama", txtOldPass);
        oldPassWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel newPassWrapper = BukaBukuApp.createInputWrapper("Password Baru (minimal 8 karakter)", txtNewPass);
        newPassWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel confirmPassWrapper = BukaBukuApp.createInputWrapper("Konfirmasi Password Baru", txtConfirmPass);
        confirmPassWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);

        JCheckBox chkShowPass = new JCheckBox("Tampilkan password");
        chkShowPass.setOpaque(false);
        chkShowPass.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkShowPass.setForeground(BukaBukuApp.TEXT_MUTED);
        chkShowPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        chkShowPass.setCursor(new Cursor(Cursor.HAND_CURSOR));
        chkShowPass.addActionListener(e -> {
            char echo = chkShowPass.isSelected() ? (char) 0 : defaultEcho;
            txtOldPass.setEchoChar(echo);
            txtNewPass.setEchoChar(echo);
            txtConfirmPass.setEchoChar(echo);
        });

        JLabel lblError = new JLabel(" ");
        lblError.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblError.setForeground(new Color(220, 53, 69));
        lblError.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblError.setPreferredSize(new Dimension(448, 32));
        lblError.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        bodyPanel.add(nameWrapper);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        bodyPanel.add(usernameWrapper);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        bodyPanel.add(readOnlyRow);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        bodyPanel.add(passSep);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        bodyPanel.add(lblPassSection);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 2)));
        bodyPanel.add(lblPassHint);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        bodyPanel.add(oldPassWrapper);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        bodyPanel.add(newPassWrapper);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        bodyPanel.add(confirmPassWrapper);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        bodyPanel.add(chkShowPass);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        bodyPanel.add(lblError);

        // 3. Footer Actions
        JPanel actions = new JPanel(new GridLayout(1, 2, 12, 0));
        actions.setOpaque(false);

        RoundedButton btnCancel = new RoundedButton("Batal", new Color(156, 163, 175), Color.WHITE);
        btnCancel.setPreferredSize(new Dimension(0, 44));
        btnCancel.addActionListener(e -> dispose());

        RoundedButton btnSave = new RoundedButton("Simpan Perubahan", BukaBukuApp.COLOR_DARK_GREEN, Color.WHITE);
        btnSave.setPreferredSize(new Dimension(0, 44));
        btnSave.addActionListener(e -> {
            if (user == null) {
                dispose();
                return;
            }
            lblError.setText(" ");
            String fullName = txtFullName.getText().trim();
            String username = txtUsername.getText().trim();
            String oldPass = new String(txtOldPass.getPassword());
            String newPass = new String(txtNewPass.getPassword());
            String confirmPass = new String(txtConfirmPass.getPassword());

            if (fullName.isEmpty()) {
                lblError.setText("<html>Nama lengkap wajib diisi.</html>");
                return;
            }
            if (username.isEmpty()) {
                lblError.setText("<html>Username wajib diisi.</html>");
                return;
            }
            if (username.matches(".*\\s+.*")) {
                lblError.setText("<html>Username tidak boleh mengandung spasi.</html>");
                return;
            }

            boolean wantsPasswordChange = !oldPass.isEmpty() || !newPass.isEmpty() || !confirmPass.isEmpty();
            if (wantsPasswordChange) {
                if (oldPass.isEmpty()) {
                    lblError.setText("<html>Password lama wajib diisi untuk mengubah password.</html>");
                    return;
                }
                if (newPass.isEmpty()) {
                    lblError.setText("<html>Password baru wajib diisi.</html>");
                    return;
                }
                if (newPass.length() < 8) {
                    lblError.setText("<html>Password baru harus memiliki minimal 8 karakter.</html>");
                    return;
                }
                if (!newPass.equals(confirmPass)) {
                    lblError.setText("<html>Konfirmasi password baru tidak cocok.</html>");
                    return;
                }
            }

            btnSave.setEnabled(false);
            btnSave.setText("Menyimpan...");
            new SwingWorker<Database.UserAccount, Void>() {
                protected Database.UserAccount doInBackground() throws Exception {
                    return Database.updateProfile(
                            user.id,
                            fullName,
                            username,
                            wantsPasswordChange ? oldPass : null,
                            wantsPasswordChange ? newPass : null);
                }

                protected void done() {
                    btnSave.setEnabled(true);
                    btnSave.setText("Simpan Perubahan");
                    try {
                        Database.UserAccount updated = get();
                        BukaBukuApp.currentUser = updated;
                        BukaBukuApp.updateNavbar();
                        dispose();
                        BukaBukuApp.showNotificationToast(parent, "Profil berhasil diperbarui!");
                    } catch (Exception ex) {
                        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                        lblError.setText("<html>" + cause.getMessage() + "</html>");
                    }
                }
            }.execute();
        });

        actions.add(btnCancel);
        actions.add(btnSave);

        mainCard.add(header, BorderLayout.NORTH);
        mainCard.add(bodyPanel, BorderLayout.CENTER);
        mainCard.add(actions, BorderLayout.SOUTH);

        setContentPane(mainCard);
        pack();
        setSize(new Dimension(500, Math.max(getPreferredSize().height, 640)));
        setLocationRelativeTo(parent);
    }
}

// ================== KELAS UI CUSTOM ==================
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

class RoundedPanel extends JPanel {
    private int radius;
    private Color bgColor;
    private Color borderColor;

    public RoundedPanel(int radius, Color bgColor) {
        this.radius = radius;
        this.bgColor = bgColor;
        setOpaque(false);
    }
    public RoundedPanel(int radius, Color bgColor, Color borderColor) {
        this.radius = radius;
        this.bgColor = bgColor;
        this.borderColor = borderColor;
        setOpaque(false);
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(bgColor);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        }
        g2.dispose();
    }
}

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