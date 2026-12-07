import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Halaman beranda katalog buku beserta pencarian real-time, filter kategori, dan kartu buku.
 */
class CatalogPanel extends JScrollPane {
    private static final String SEARCH_PLACEHOLDER = "Cari judul buku atau penulis...";

    private final JFrame parentFrame;
    private final JPanel gridPanel;
    private final JPanel emptyPanel;
    private final JLabel emptyLabel;
    private final JTextField searchField;
    private final JComboBox<String> categoryCombo;

    CatalogPanel(JFrame frame) {
        this.parentFrame = frame;

        JPanel heroPanel = new JPanel();
        heroPanel.setLayout(new BoxLayout(heroPanel, BoxLayout.Y_AXIS));
        heroPanel.setOpaque(false);
        heroPanel.setBorder(new EmptyBorder(25, 0, 25, 0));

        JLabel welcomeLabel = new JLabel("Temukan Bacaan Favoritmu");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        welcomeLabel.setForeground(BukaBukuApp.TEXT_DARK);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Jelajahi koleksi buku terbaik untuk menemanimu setiap hari.");
        subtitleLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        subtitleLabel.setForeground(BukaBukuApp.TEXT_MUTED);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        searchRow.setOpaque(false);
        searchRow.setMaximumSize(new Dimension(740, 44));
        searchRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel searchContainer = new RoundedPanel(20, Color.WHITE);
        searchContainer.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 8));
        searchContainer.setPreferredSize(new Dimension(430, 42));

        searchField = new JTextField(SEARCH_PLACEHOLDER);
        searchField.setBorder(null);
        searchField.setBackground(Color.WHITE);
        searchField.setForeground(BukaBukuApp.TEXT_MUTED);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setPreferredSize(new Dimension(370, 22));

        searchField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (searchField.getText().equals(SEARCH_PLACEHOLDER)) {
                    searchField.setText("");
                    searchField.setForeground(BukaBukuApp.TEXT_DARK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (searchField.getText().trim().isEmpty()) {
                    searchField.setText(SEARCH_PLACEHOLDER);
                    searchField.setForeground(BukaBukuApp.TEXT_MUTED);
                }
            }
        });

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            private void triggerSearch() {
                filter(currentSearchQuery());
            }

            public void insertUpdate(DocumentEvent e) { triggerSearch(); }
            public void removeUpdate(DocumentEvent e) { triggerSearch(); }
            public void changedUpdate(DocumentEvent e) { triggerSearch(); }
        });

        searchContainer.add(new JLabel("🔍"));
        searchContainer.add(searchField);

        categoryCombo = new JComboBox<>();
        categoryCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        categoryCombo.setBackground(Color.WHITE);
        categoryCombo.setForeground(BukaBukuApp.TEXT_DARK);
        categoryCombo.setPreferredSize(new Dimension(205, 42));
        categoryCombo.setBorder(BorderFactory.createLineBorder(BukaBukuApp.COLOR_SAGE, 1, true));
        refreshCategoryOptions();
        categoryCombo.addActionListener(e -> filter(currentSearchQuery()));

        searchRow.add(searchContainer);
        searchRow.add(categoryCombo);

        heroPanel.add(welcomeLabel);
        heroPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        heroPanel.add(subtitleLabel);
        heroPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        heroPanel.add(searchRow);

        gridPanel = new JPanel(new GridLayout(0, 4, 20, 20));
        gridPanel.setOpaque(false);
        gridPanel.setBorder(new EmptyBorder(10, 35, 30, 35));

        emptyPanel = new JPanel(new GridBagLayout());
        emptyPanel.setOpaque(false);
        emptyPanel.setBorder(new EmptyBorder(35, 35, 35, 35));
        emptyPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        emptyPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        emptyPanel.setVisible(false);

        emptyLabel = new JLabel("", SwingConstants.CENTER);
        emptyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 15));
        emptyLabel.setForeground(BukaBukuApp.TEXT_MUTED);
        emptyPanel.add(emptyLabel);

        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBackground(BukaBukuApp.BG_MAIN);
        container.add(heroPanel);
        container.add(emptyPanel);
        container.add(gridPanel);
        container.add(Box.createVerticalGlue());

        JPanel wrapperContent = new JPanel(new BorderLayout());
        wrapperContent.setBackground(BukaBukuApp.BG_MAIN);
        wrapperContent.add(container, BorderLayout.CENTER);
        wrapperContent.add(BukaBukuApp.createFooter(), BorderLayout.SOUTH);

        setViewportView(wrapperContent);
        setBorder(null);
        getVerticalScrollBar().setUnitIncrement(20);

        refresh();
    }

    String currentSearchQuery() {
        String txt = searchField.getText();
        return SEARCH_PLACEHOLDER.equals(txt) ? "" : txt;
    }

    void refreshCategoryOptions() {
        Object selected = categoryCombo.getSelectedItem();
        Set<String> categories = new LinkedHashSet<>();
        categories.add("Semua Kategori");
        for (Book b : BukaBukuApp.allBooks) {
            if (b.category != null && !b.category.trim().isEmpty()) {
                categories.add(b.category.trim());
            }
        }
        ActionListener[] listeners = categoryCombo.getActionListeners();
        for (ActionListener l : listeners) categoryCombo.removeActionListener(l);
        categoryCombo.removeAllItems();
        for (String cat : categories) categoryCombo.addItem(cat);
        if (selected != null && categories.contains(selected.toString())) {
            categoryCombo.setSelectedItem(selected.toString());
        } else {
            categoryCombo.setSelectedIndex(0);
        }
        for (ActionListener l : listeners) categoryCombo.addActionListener(l);
    }

    void refresh() {
        refreshCategoryOptions();
        filter(currentSearchQuery());
    }

    void filter(String query) {
        gridPanel.removeAll();

        String keyword = query == null ? "" : query.trim().toLowerCase();
        String selectedCat = categoryCombo.getSelectedItem() == null
                ? "Semua Kategori" : categoryCombo.getSelectedItem().toString();
        boolean allCategories = "Semua Kategori".equalsIgnoreCase(selectedCat);
        boolean foundAny = false;

        for (Book b : BukaBukuApp.allBooks) {
            boolean matchCat = allCategories || (b.category != null && b.category.equalsIgnoreCase(selectedCat));
            boolean matchKey = keyword.isEmpty()
                    || b.title.toLowerCase().contains(keyword)
                    || b.author.toLowerCase().contains(keyword)
                    || b.category.toLowerCase().contains(keyword);
            if (matchCat && matchKey) {
                gridPanel.add(createBookCard(b, parentFrame));
                foundAny = true;
            }
        }

        if (!foundAny) {
            String msg;
            if (!keyword.isEmpty() && !allCategories) {
                msg = "Tidak ada buku di kategori \"" + selectedCat + "\" yang cocok dengan \"" + query.trim() + "\"";
            } else if (!allCategories) {
                msg = "Belum ada buku pada kategori \"" + selectedCat + "\"";
            } else {
                msg = "Tidak ada buku yang cocok dengan \"" + (query == null ? "" : query.trim()) + "\"";
            }
            emptyLabel.setText(msg);
            gridPanel.setVisible(false);
            emptyPanel.setVisible(true);
            emptyPanel.revalidate();
            emptyPanel.repaint();
        } else {
            emptyPanel.setVisible(false);
            gridPanel.setVisible(true);
        }

        gridPanel.revalidate();
        gridPanel.repaint();
    }

    static JPanel createBookCard(Book book, JFrame parentFrame) {
        RoundedPanel card = new RoundedPanel(18, BukaBukuApp.CARD_BG);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel imageContainer = new JPanel(new GridBagLayout());
        imageContainer.setOpaque(false);
        imageContainer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        imageContainer.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel imgLabel = BukaBukuApp.loadIcon(book.imagePath, 130, 185);
        if (imgLabel.getIcon() == null) {
            imgLabel.setText("Gambar Kosong");
            imgLabel.setPreferredSize(new Dimension(130, 185));
            imgLabel.setOpaque(true);
            imgLabel.setBackground(Color.WHITE);
        }
        imageContainer.add(imgLabel);

        JLabel catLabel = new JLabel(book.category.toUpperCase());
        catLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        catLabel.setForeground(BukaBukuApp.COLOR_DARK_GREEN);

        JLabel titleLabel = new JLabel("<html><body style='width: 150px;'>"
                + BukaBukuApp.escapeHtml(book.title) + "</body></html>");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(BukaBukuApp.TEXT_DARK);

        JLabel authorLabel = new JLabel("Oleh " + book.author);
        authorLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        authorLabel.setForeground(BukaBukuApp.TEXT_MUTED);

        String shortDesc = book.description.length() > 60
                ? book.description.substring(0, 60) + "..." : book.description;
        JLabel descLabel = new JLabel("<html><body style='width: 160px; color: #6B7280; font-size: 11px;'>"
                + BukaBukuApp.escapeHtml(shortDesc) + "</body></html>");

        JLabel readMoreLabel = new JLabel("Baca Selengkapnya");
        readMoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        readMoreLabel.setForeground(BukaBukuApp.COLOR_DARK_GREEN);
        readMoreLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        readMoreLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { new ModernDetailDialog(parentFrame, book).setVisible(true); }
        });

        RoundedButton btnAdd = new RoundedButton(
                book.stock > 0 ? "Tambah ke Keranjang" : "Stok Habis", BukaBukuApp.COLOR_DARK_GREEN, Color.WHITE);
        btnAdd.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnAdd.setEnabled(book.stock > 0);
        btnAdd.addActionListener(e -> BukaBukuApp.addToCart(book, parentFrame));

        JPanel priceHeartPanel = new JPanel(new BorderLayout());
        priceHeartPanel.setOpaque(false);
        priceHeartPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JLabel priceLabel = new JLabel(BukaBukuApp.formatRupiah(book.price));
        priceLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        priceLabel.setForeground(BukaBukuApp.TEXT_DARK);

        boolean isInWishlist = BukaBukuApp.wishlistData.contains(book);
        JLabel heartLabel = new JLabel(isInWishlist ? "♥" : "♡");
        heartLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        heartLabel.setForeground(isInWishlist ? BukaBukuApp.COLOR_PINK_SOLID : Color.LIGHT_GRAY);
        heartLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        heartLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                WishlistPanel.toggleWishlist(book, parentFrame);
            }
        });

        priceHeartPanel.add(priceLabel, BorderLayout.WEST);
        priceHeartPanel.add(heartLabel, BorderLayout.EAST);

        JLabel stockLabel = new JLabel("Stok: " + book.stock);
        stockLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        stockLabel.setForeground(BukaBukuApp.TEXT_MUTED);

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
}
